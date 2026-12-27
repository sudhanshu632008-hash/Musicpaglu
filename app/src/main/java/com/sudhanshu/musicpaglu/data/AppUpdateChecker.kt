package com.sudhanshu.musicpaglu.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.sudhanshu.musicpaglu.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Call
import okhttp3.Protocol
import okhttp3.Request
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * BitChord ships as a sideloaded APK off GitHub Releases rather than through
 * a store, so there's nothing to push an update notice on its own — this
 * polls the repo's "latest release" once per launch and compares its tag
 * against the running build.
 *
 * The update itself is also handled here: the release's `.apk` asset is
 * downloaded into the app's cache and handed to the system package installer,
 * so the whole round trip stays inside the app instead of bouncing out to a
 * browser.
 */
object AppUpdateChecker {

    /**
     * Whether the notice for [latest] comes up by itself: always, unless the
     * listener skipped a version ([skipped]) and [latest] is not newer than it.
     * Settings' Check for updates shows it whatever this says.
     */
    fun noticeWanted(latest: String, skipped: String?): Boolean = skipped.isNullOrBlank() || isNewer(latest, skipped)

    /** Skips [version]: no notice comes up by itself again until a newer one is out. */
    fun skip(version: String) = com.sudhanshu.musicpaglu.data.settings.CustomizationSettings.setSkippedUpdate(version)

    /** The first picture in a release's Markdown or HTML notes, or null with none. */
    fun releaseHeaderImage(notes: String?): String? {
        if (notes.isNullOrBlank()) return null
        MARKDOWN_IMAGE.find(notes)?.let { return it.groupValues[1].trim() }
        return HTML_IMAGE.find(notes)?.groupValues?.get(1)?.trim()
    }

    /** [notes] with the picture at [url] taken out (it heads the notice instead). */
    internal fun withoutImage(notes: String, url: String?): String {
        if (url == null) return notes
        val md = MARKDOWN_IMAGE.find(notes)?.takeIf { it.groupValues[1].trim() == url }
        if (md != null) return notes.removeRange(md.range).trim()
        val html = HTML_IMAGE_TAG.find(notes)?.takeIf { it.value.contains(url) }
        return if (html != null) notes.removeRange(html.range).trim() else notes
    }

    private val MARKDOWN_IMAGE = Regex("""!\[[^\]]*]\(\s*([^)\s]+)[^)]*\)""")
    private val HTML_IMAGE = Regex("""<img[^>]*\bsrc\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
    private val HTML_IMAGE_TAG = Regex("""<img[^>]*>""", RegexOption.IGNORE_CASE)

    data class UpdateInfo(
        val version: String,
        val releaseUrl: String,
        val apkUrl: String?,
        /** The release's own Markdown body, shown as this update's "what's new". */
        val notes: String?,
        /** The first picture in the release's notes, shown at the head of the notice; null for the built-in one. */
        val headerImage: String? = null,
    )

    private const val CACHE_SUBDIR = "updates"

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/sudhanshu632008-hash/Musicpaglu/releases/latest"

    private val json = Json { ignoreUnknownKeys = true }

    // Dedicated HTTP/1.1 client for large APK downloads to avoid HTTP/2 RST_STREAM PROTOCOL_ERROR on mobile CDN paths.
    private val downloadClient by lazy {
        Http.client.newBuilder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val _available = MutableStateFlow<UpdateInfo?>(null)
    val available = _available.asStateFlow()

    /** Where this update's APK download currently stands, for the dialog's progress row. */
    sealed interface DownloadState {
        data object Idle : DownloadState
        data class Downloading(val fraction: Float) : DownloadState
        data class Ready(val file: File) : DownloadState
        data class Failed(val message: String) : DownloadState
    }

    private val _download = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val download = _download.asStateFlow()

    /** Set from the UI thread when the user cancels; polled between network reads and aborts the active socket. */
    @Volatile
    private var downloadCancelled = false

    @Volatile
    private var activeCall: Call? = null

    /** What asking for the latest release came back with. */
    enum class CheckResult { UPDATE, UP_TO_DATE, NO_RELEASES, FAILED }

    suspend fun check(): CheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(LATEST_RELEASE_URL)
                .header("Accept", "application/vnd.github+json")
                .build()
            val (code, body) = Http.client.newCall(request).execute().use { response ->
                response.code to if (response.isSuccessful) response.body?.string() else null
            }
            // No release published yet answers 404.
            if (code == 404) return@runCatching CheckResult.NO_RELEASES
            body ?: return@runCatching CheckResult.FAILED
            val release = json.parseToJsonElement(body) as? JsonObject ?: return@runCatching CheckResult.FAILED
            val tag = release["tag_name"]?.jsonPrimitive?.contentOrNull ?: return@runCatching CheckResult.FAILED
            val url = release["html_url"]?.jsonPrimitive?.contentOrNull ?: return@runCatching CheckResult.FAILED
            val apkUrl = apkAssetUrl(release)
            val notesBody = release["body"]?.jsonPrimitive?.contentOrNull
            val header = releaseHeaderImage(notesBody)
            // The picture heads the notice; the notes go on without it.
            val notes = notesBody?.let { withoutImage(it, header) }?.let(::dialReleaseNotes)?.let(::withoutVersionTitle)?.takeIf { it.isNotBlank() }
            val latest = tag.removePrefix("v").removePrefix("V")
            // Only notify when this exact installed edition (Universal / Vivo Origin / Lite) has a matching APK in the release.
            if (apkUrl != null && isNewer(latest, BuildConfig.VERSION_NAME)) {
                _available.value = UpdateInfo(latest, url, apkUrl, notes, header)
                CheckResult.UPDATE
            } else {
                CheckResult.UP_TO_DATE
            }
        }.getOrDefault(CheckResult.FAILED)
    }

    /**
     * Wipes any APK left over from a previous run. Called once at cold start
     * so a downloaded update is only ever "Install Now" for the session that
     * downloaded it — the next launch starts clean rather than trying to work
     * out whether a leftover file is still good.
     */
    suspend fun clearCache(context: Context) = withContext(Dispatchers.IO) {
        File(context.cacheDir, CACHE_SUBDIR).listFiles()?.forEach { it.delete() }
    }

    /**
     * The direct download URL of the release's `.apk` for this phone: a
     * release carries one for each ABI (see [pickUpdateApk]). A release with
     * none that fits leaves [UpdateInfo.apkUrl] null and the UI falls back to
     * opening the releases page.
     */
    private fun apkAssetUrl(release: JsonObject): String? = runCatching {
        val assets = release["assets"]?.jsonArray
            ?.mapNotNull { it as? JsonObject }
            ?.filter { it["state"]?.jsonPrimitive?.contentOrNull == "uploaded" }
            .orEmpty()
        val name = pickUpdateApk(
            assets.mapNotNull { it["name"]?.jsonPrimitive?.contentOrNull },
            Build.SUPPORTED_ABIS.toList(),
            isVivoOrigin = BuildConfig.VIVO_ORIGIN,
            isLite = BuildConfig.LITE_MODE,
        )
        assets.firstOrNull { it["name"]?.jsonPrimitive?.contentOrNull == name }
            ?.get("browser_download_url")
            ?.jsonPrimitive
            ?.contentOrNull
    }.getOrNull()

    /**
     * Streams the current update's APK into the app cache, reporting progress
     * through [download]. A finished file survives a cancelled dialog: until
     * the state is reset, "Install Now" comes straight back without a second
     * download.
     */
    suspend fun downloadApk(context: Context): Unit = withContext(Dispatchers.IO) {
        val info = _available.value ?: return@withContext
        val url = info.apkUrl ?: return@withContext
        downloadCancelled = false
        _download.value = DownloadState.Downloading(0f)

        runCatching {
            val dir = File(context.cacheDir, CACHE_SUBDIR).apply { mkdirs() }
            val target = File(dir, "musicpaglu-${info.version}.apk")
            // Reuse an already-downloaded, valid APK for this exact version immediately.
            if (target.exists() && target.length() >= 1_000_000L && hasZipMagic(target) && isValidApk(context, target)) {
                _download.value = DownloadState.Ready(target)
                return@withContext
            }
            // Drop stale files from earlier versions or failed attempts.
            dir.listFiles()?.forEach { it.delete() }
            val temp = File(dir, "musicpaglu-${info.version}.apk.tmp")

            suspend fun streamOnce(): Pair<Long?, Long> {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/octet-stream")
                    .build()
                var expectedLength: Long? = null
                var downloadedBytes = 0L
                val call = downloadClient.newCall(request)
                activeCall = call
                try {
                    call.execute().use { response ->
                        check(response.isSuccessful) { "Download failed: HTTP ${response.code}" }
                        val body = response.body ?: error("Empty download body")
                        expectedLength = body.contentLength().takeIf { it > 0 }
                        var lastEmitMs = 0L
                        var lastEmitPct = -1

                        body.byteStream().use { input ->
                            BufferedOutputStream(temp.outputStream(), 256 * 1024).use { output ->
                                val buffer = ByteArray(256 * 1024)
                                while (true) {
                                    if (downloadCancelled) {
                                        temp.delete()
                                        _download.value = DownloadState.Idle
                                        return expectedLength to -1L
                                    }
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    output.write(buffer, 0, read)
                                    downloadedBytes += read
                                    expectedLength?.let { total ->
                                        val frac = (downloadedBytes.toFloat() / total).coerceIn(0f, 1f)
                                        val pct = (frac * 100f).toInt()
                                        val now = System.currentTimeMillis()
                                        if (pct != lastEmitPct && (now - lastEmitMs >= 80L || pct >= 100)) {
                                            lastEmitPct = pct
                                            lastEmitMs = now
                                            _download.value = DownloadState.Downloading(frac)
                                        }
                                    }
                                }
                                output.flush()
                            }
                        }
                    }
                } finally {
                    if (activeCall === call) activeCall = null
                }
                return expectedLength to downloadedBytes
            }

            val (expectedLength, downloadedBytes) = try {
                streamOnce()
            } catch (io: IOException) {
                if (downloadCancelled) {
                    temp.delete()
                    _download.value = DownloadState.Idle
                    return@withContext
                }
                // Auto-retry once over IPv4-first DNS on dual-stack mobile network hiccups.
                temp.delete()
                Http.enableIpv4Fallback()
                _download.value = DownloadState.Downloading(0f)
                streamOnce()
            }

            if (downloadCancelled || downloadedBytes < 0L) {
                temp.delete()
                _download.value = DownloadState.Idle
                return@withContext
            }
            if (expectedLength != null && downloadedBytes != expectedLength) {
                temp.delete()
                error("Incomplete APK download ($downloadedBytes / $expectedLength bytes)")
            }
            if (downloadedBytes < 1_000_000L || !hasZipMagic(temp)) {
                temp.delete()
                error("Downloaded file is not a valid APK package")
            }
            if (!isValidApk(context, temp)) {
                temp.delete()
                error("Downloaded APK could not be parsed by Android")
            }
            if (target.exists()) target.delete()
            check(temp.renameTo(target)) { "Could not finalize APK file" }
            _download.value = DownloadState.Ready(target)
        }.onFailure { error ->
            _download.value = if (downloadCancelled) {
                DownloadState.Idle
            } else {
                DownloadState.Failed(error.message ?: "Download failed")
            }
        }
    }

    private fun isValidApk(context: Context, file: File): Boolean {
        val archiveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.PackageInfoFlags.of(0L),
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(file.absolutePath, 0)
        }
        return archiveInfo != null
    }

    /** Stops an in-flight download immediately by cancelling the active socket. */
    fun cancelDownload() {
        downloadCancelled = true
        runCatching { activeCall?.cancel() }
    }

    /** Back to square one after a failure, so the dialog offers Download again. */
    fun resetDownload() {
        _download.value = DownloadState.Idle
    }

    /**
     * Hands a downloaded APK to the system installer.
     *
     * Sideloaded apps need the user's blessing per app ("install unknown apps");
     * without it the installer intent silently does nothing on most ROMs, so
     * the user is sent to that one switch first and taps Install again after.
     */
    const val ACTION_UPDATE_INSTALL_STATUS = "com.sudhanshu.musicpaglu.UPDATE_INSTALL_STATUS"

    /** Handles callbacks from PackageInstaller.Session so the system install dialog always appears. */
    @Suppress("DEPRECATION")
    fun handleInstallIntent(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_UPDATE_INSTALL_STATUS) return
        val status = intent.getIntExtra(
            android.content.pm.PackageInstaller.EXTRA_STATUS,
            android.content.pm.PackageInstaller.STATUS_FAILURE,
        )
        when (status) {
            android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirm != null) {
                    val activity = context.findActivity()
                    val launchContext = activity ?: context
                    val launchIntent = if (activity != null) confirm else confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching {
                        launchContext.startActivity(launchIntent)
                    }.onFailure {
                        _download.value = DownloadState.Failed(
                            "Could not open installer. Please install from browser.",
                        )
                    }
                }
            }
            android.content.pm.PackageInstaller.STATUS_SUCCESS -> {
                _download.value = DownloadState.Idle
            }
            android.content.pm.PackageInstaller.STATUS_FAILURE_ABORTED -> {
                // User cancelled — keep Install Now ready without showing an error.
            }
            else -> {
                val msg = intent.getStringExtra(android.content.pm.PackageInstaller.EXTRA_STATUS_MESSAGE)
                _download.value = DownloadState.Failed(
                    msg?.takeIf { it.isNotBlank() } ?: "Install failed. Try opening in browser.",
                )
            }
        }
    }

    private tailrec fun Context.findActivity(): android.app.Activity? = when (this) {
        is android.app.Activity -> this
        is android.content.ContextWrapper -> baseContext.findActivity()
        else -> null
    }

    @Suppress("DEPRECATION")
    fun installApk(context: Context, file: File) {
        val activity = context.findActivity()
        val launchContext: Context = activity ?: context
        val taskFlag = if (activity != null) 0 else Intent.FLAG_ACTIVITY_NEW_TASK

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val openedSettings = runCatching {
                launchContext.startActivity(
                    Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                        .setData(Uri.parse("package:${context.packageName}"))
                        .addFlags(taskFlag),
                )
                true
            }.getOrDefault(false)
            if (!openedSettings) {
                runCatching {
                    launchContext.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.parse("package:${context.packageName}"))
                            .addFlags(taskFlag),
                    )
                }
            }
            return
        }
        if (!file.exists() || file.length() < 1_000_000L || !hasZipMagic(file)) {
            _download.value = DownloadState.Failed("Update file missing or incomplete. Please download again.")
            return
        }

        val uri = runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull()

        if (uri != null) {
            val pm = context.packageManager

            // 1. Primary path: ACTION_VIEW with explicit URI grants to every resolved installer
            //    (handles Vivo OriginOS, MIUI/HyperOS, ColorOS, Samsung & Pixel proxy installers).
            //    Never gated on queryIntentActivities being non-empty in case a ROM restricts queries.
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                clipData = ClipData.newRawUri("", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or taskFlag)
            }
            val viewHandlers = runCatching {
                pm.queryIntentActivities(viewIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrDefault(emptyList())
            for (ri in viewHandlers) {
                runCatching {
                    context.grantUriPermission(
                        ri.activityInfo.packageName,
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
            }
            val launchedView = runCatching {
                launchContext.startActivity(viewIntent)
                true
            }.getOrDefault(false)
            if (launchedView) return

            // 2. Secondary path: ACTION_INSTALL_PACKAGE for OEMs that don't bind ACTION_VIEW.
            val installIntent = Intent(Intent.ACTION_INSTALL_PACKAGE).apply {
                data = uri
                clipData = ClipData.newRawUri("", uri)
                putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
                putExtra(Intent.EXTRA_INSTALLER_PACKAGE_NAME, context.packageName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or taskFlag)
            }
            val installHandlers = runCatching {
                pm.queryIntentActivities(installIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrDefault(emptyList())
            for (ri in installHandlers) {
                runCatching {
                    context.grantUriPermission(
                        ri.activityInfo.packageName,
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
            }
            val launchedInstall = runCatching {
                launchContext.startActivity(installIntent)
                true
            }.getOrDefault(false)
            if (launchedInstall) return
        }

        // 3. Tertiary fallback: PackageInstaller session streamed on IO dispatcher (never blocks UI).
        val appContext = context.applicationContext
        val apkUrl = _available.value?.apkUrl
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            val installedViaSession = runCatching {
                val installer = appContext.packageManager.packageInstaller
                val params = android.content.pm.PackageInstaller.SessionParams(
                    android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL,
                ).apply {
                    setAppPackageName(appContext.packageName)
                    if (!apkUrl.isNullOrBlank()) {
                        setOriginatingUri(Uri.parse(apkUrl))
                    }
                    setReferrerUri(Uri.parse("https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest"))
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        setRequireUserAction(android.content.pm.PackageInstaller.SessionParams.USER_ACTION_REQUIRED)
                    }
                }
                val sessionId = installer.createSession(params)
                installer.openSession(sessionId).use { session ->
                    session.openWrite("musicpaglu_update.apk", 0, file.length()).use { out ->
                        file.inputStream().use { ins -> ins.copyTo(out, bufferSize = 128 * 1024) }
                        session.fsync(out)
                    }
                    val intent = Intent(appContext, Class.forName("com.sudhanshu.musicpaglu.MainActivity")).apply {
                        action = ACTION_UPDATE_INSTALL_STATUS
                    }
                    val pendingIntent = android.app.PendingIntent.getActivity(
                        appContext,
                        sessionId,
                        intent,
                        android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) android.app.PendingIntent.FLAG_MUTABLE else 0,
                    )
                    session.commit(pendingIntent.intentSender)
                }
                true
            }.getOrDefault(false)

            if (!installedViaSession) {
                _download.value = DownloadState.Failed("Could not open installer. Please install from browser.")
            }
        }
    }

    /** Opens the APK (or GitHub release page) directly in the browser to bypass self-updater warnings. */
    fun openInBrowser(context: Context) {
        val url = _available.value?.apkUrl
            ?: "https://github.com/sudhanshu632008-hash/Musicpaglu/releases/latest"
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    private fun hasZipMagic(file: File): Boolean = runCatching {
        file.inputStream().use { ins ->
            val header = ByteArray(4)
            ins.read(header) == 4 &&
                header[0] == 0x50.toByte() &&
                header[1] == 0x4B.toByte() &&
                header[2] == 0x03.toByte() &&
                header[3] == 0x04.toByte()
        }
    }.getOrDefault(false)

    /** A version split into its numeric dotted parts and whether it carries a "-suffix" (e.g. "-beta2"). */
    private data class ParsedVersion(val parts: List<Int>, val isPreRelease: Boolean)

    private fun parseVersion(raw: String): ParsedVersion {
        // Edition suffixes like "-vivo-origin" identify the APK variant, not a pre-release build.
        val normalized = raw
            .removePrefix("v").removePrefix("V")
            .replace(Regex("""-(?:vivo-origin|origin|standard|universal|lite)$""", RegexOption.IGNORE_CASE), "")
        val dash = normalized.indexOf('-')
        val base = if (dash >= 0) normalized.substring(0, dash) else normalized
        return ParsedVersion(base.split(".").map { it.toIntOrNull() ?: 0 }, dash >= 0)
    }

    /**
     * Numeric, dot-separated comparison — "1.10" outranks "1.9" — with one
     * extra rule: a "-betaN" build (see the debug build type's
     * `versionNameSuffix` in app/build.gradle.kts) is treated as older than a
     * plain release of the same numbers, since the beta by definition predates
     * the tag it was testing toward. Without this, a beta and the release it
     * matches compare equal and testers never get nudged onto the real build.
     */
    private fun stripEditionSuffix(version: String): String =
        version
            .replace(Regex("-(vivo-origin|vivo_origin|lite|universal|dev)$", RegexOption.IGNORE_CASE), "")

    internal fun isNewer(latest: String, current: String): Boolean {
        val l = parseVersion(stripEditionSuffix(latest))
        val c = parseVersion(stripEditionSuffix(current))
        for (i in 0 until maxOf(l.parts.size, c.parts.size)) {
            val a = l.parts.getOrElse(i) { 0 }
            val b = c.parts.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return c.isPreRelease && !l.isPreRelease
    }
}
