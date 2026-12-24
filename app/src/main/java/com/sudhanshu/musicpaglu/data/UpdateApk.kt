package com.sudhanshu.musicpaglu.data

private val KNOWN_ABIS = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

private fun String.isFor(abi: String): Boolean =
    contains(abi, ignoreCase = true) &&
        // "x86" is also the start of "x86_64".
        (abi != "x86" || !contains("x86_64", ignoreCase = true))

private fun String.isVivoOriginApk(): Boolean {
    val lower = lowercase()
    return lower.contains("vivo-origin") ||
        lower.contains("vivo_origin") ||
        lower.contains("vivoorigin") ||
        lower.contains("originos") ||
        Regex("(^|[-_. ])vivo($|[-_. ])").containsMatchIn(lower)
}

private fun String.isLiteApk(): Boolean {
    val lower = lowercase()
    return Regex("(^|[-_. ])lite($|[-_. ])").containsMatchIn(lower)
}

/**
 * Picks the exact APK asset for this phone's installed edition AND CPU ABI:
 * - Vivo Origin builds ONLY match Vivo Origin APKs.
 * - Lite builds ONLY match Lite APKs.
 * - Standard / Universal builds ONLY match Standard / Universal APKs (never Vivo or Lite).
 * Returns null if the release has no APK for this exact installed edition or ABI.
 */
fun pickUpdateApk(
    assetNames: List<String>,
    supportedAbis: List<String>,
    isVivoOrigin: Boolean = false,
    isLite: Boolean = false,
): String? {
    val apks = assetNames
        .filter { it.endsWith(".apk", ignoreCase = true) }
        .filter { name ->
            val origin = name.isVivoOriginApk()
            val lite = name.isLiteApk()
            when {
                isVivoOrigin -> origin && !lite
                isLite -> lite && !origin
                else -> !origin && !lite
            }
        }
    if (apks.isEmpty()) return null
    for (abi in supportedAbis) {
        apks.firstOrNull { it.isFor(abi) }?.let { return it }
    }
    return apks.firstOrNull { it.contains("universal", ignoreCase = true) }
        ?: apks.firstOrNull { name -> KNOWN_ABIS.none { name.isFor(it) } }
}
