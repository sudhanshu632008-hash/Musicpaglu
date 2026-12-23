package com.sudhanshu.musicpaglu

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color

/** The colours the home-screen icon comes in. */
enum class AppIconColor(val labelRes: Int) {
    Teal(R.string.app_icon_color_teal),
    Red(R.string.app_icon_color_red),
    Blue(R.string.app_icon_color_blue),
    Green(R.string.app_icon_color_green),
    Pink(R.string.app_icon_color_pink),
    Orange(R.string.app_icon_color_orange),
    Purple(R.string.app_icon_color_purple),
    Yellow(R.string.app_icon_color_yellow),
    Cyan(R.string.app_icon_color_cyan),
    Indigo(R.string.app_icon_color_indigo),
    Charcoal(R.string.app_icon_color_charcoal),
    Cream(R.string.app_icon_color_cream),
    Mono(R.string.app_icon_color_mono),
    Glass(R.string.app_icon_color_glass),

    /** Material's adaptive icon in the wallpaper's colours; follows Themed icons too. */
    Adaptive(R.string.app_icon_color_adaptive),
}

/**
 * The home-screen icon choices. Each is an `<activity-alias>` in the manifest
 * carrying the launcher intent filter; exactly one is enabled at a time.
 * Every [color] comes as a pair, a dark icon and a bright one.
 */
enum class AppIcon(
    val alias: String,
    val iconRes: Int,
    val color: AppIconColor,
    val dark: Boolean,
    val splashBgHex: Int,
) {
    TealDark("LauncherTealDark", R.mipmap.ic_launcher_teal_dark, AppIconColor.Teal, true, 0xFF0A1416.toInt()),
    Teal("LauncherTeal", R.mipmap.ic_launcher_teal, AppIconColor.Teal, false, 0xFF0A2428.toInt()),
    Dark("LauncherDark", R.mipmap.ic_launcher_dark, AppIconColor.Red, true, 0xFF1A0B0E.toInt()),
    Bright("LauncherDefault", R.mipmap.ic_launcher_red, AppIconColor.Red, false, 0xFF2B0E14.toInt()),
    BlueDark("LauncherBlueDark", R.mipmap.ic_launcher_blue_dark, AppIconColor.Blue, true, 0xFF0A1224.toInt()),
    Blue("LauncherBlue", R.mipmap.ic_launcher_blue, AppIconColor.Blue, false, 0xFF102044.toInt()),
    GreenDark("LauncherGreenDark", R.mipmap.ic_launcher_green_dark, AppIconColor.Green, true, 0xFF0A1A11.toInt()),
    Green("LauncherGreen", R.mipmap.ic_launcher_green, AppIconColor.Green, false, 0xFF0F2D1B.toInt()),
    PinkDark("LauncherPinkDark", R.mipmap.ic_launcher_pink_dark, AppIconColor.Pink, true, 0xFF1F0B17.toInt()),
    Pink("LauncherPink", R.mipmap.ic_launcher_pink, AppIconColor.Pink, false, 0xFF331026.toInt()),
    OrangeDark("LauncherOrangeDark", R.mipmap.ic_launcher_orange_dark, AppIconColor.Orange, true, 0xFF1F1108.toInt()),
    Orange("LauncherOrange", R.mipmap.ic_launcher_orange, AppIconColor.Orange, false, 0xFF331B0B.toInt()),
    PurpleDark("LauncherPurpleDark", R.mipmap.ic_launcher_purple_dark, AppIconColor.Purple, true, 0xFF160B24.toInt()),
    Purple("LauncherPurple", R.mipmap.ic_launcher_purple, AppIconColor.Purple, false, 0xFF26123E.toInt()),
    YellowDark("LauncherYellowDark", R.mipmap.ic_launcher_yellow_dark, AppIconColor.Yellow, true, 0xFF1E1907.toInt()),
    Yellow("LauncherYellow", R.mipmap.ic_launcher_yellow, AppIconColor.Yellow, false, 0xFF2E260B.toInt()),
    CyanDark("LauncherCyanDark", R.mipmap.ic_launcher_cyan_dark, AppIconColor.Cyan, true, 0xFF071A21.toInt()),
    Cyan("LauncherCyan", R.mipmap.ic_launcher_cyan, AppIconColor.Cyan, false, 0xFF0B2C38.toInt()),
    IndigoDark("LauncherIndigoDark", R.mipmap.ic_launcher_indigo_dark, AppIconColor.Indigo, true, 0xFF0E122B.toInt()),
    Indigo("LauncherIndigo", R.mipmap.ic_launcher_indigo, AppIconColor.Indigo, false, 0xFF181F4A.toInt()),
    CharcoalDark("LauncherCharcoalDark", R.mipmap.ic_launcher_charcoal_dark, AppIconColor.Charcoal, true, 0xFF111317.toInt()),
    Charcoal("LauncherCharcoal", R.mipmap.ic_launcher_charcoal, AppIconColor.Charcoal, false, 0xFF1C2026.toInt()),
    CreamDark("LauncherCreamDark", R.mipmap.ic_launcher_cream_dark, AppIconColor.Cream, true, 0xFF1C1915.toInt()),
    Cream("LauncherCream", R.mipmap.ic_launcher_cream, AppIconColor.Cream, false, 0xFFF5ECE0.toInt()),
    MonoDark("LauncherMonoDark", R.mipmap.ic_launcher_mono_dark, AppIconColor.Mono, true, 0xFF0A0A0C.toInt()),
    Mono("LauncherMono", R.mipmap.ic_launcher_mono, AppIconColor.Mono, false, 0xFFF4F4F6.toInt()),
    GlassDark("LauncherGlassIconDark", R.mipmap.ic_launcher_glass_dark, AppIconColor.Glass, true, 0xFF0D1117.toInt()),
    Glass("LauncherGlassIcon", R.mipmap.ic_launcher_glass, AppIconColor.Glass, false, 0xFFEBF0F7.toInt()),
    AdaptiveDark("LauncherAdaptiveDark", R.mipmap.ic_launcher_adaptive_dark, AppIconColor.Adaptive, true, 0xFF121318.toInt()),
    Adaptive("LauncherAdaptive", R.mipmap.ic_launcher_adaptive, AppIconColor.Adaptive, false, 0xFFE8EEFA.toInt());

    /**
     * Background colour for the opening splash animation, harmonized with this
     * chosen icon so the launch screen always matches the user's icon style.
     */
    fun splashBackgroundColor(darkTheme: Boolean): Int {
        if (color == AppIconColor.Adaptive) {
            return if (darkTheme) Color.BLACK else Color.WHITE
        }
        return splashBgHex
    }

    // The aliases are declared against the namespace, not the flavour's
    // applicationId, so the class name is fixed while the package is not.
    private fun component(context: Context) =
        ComponentName(context.packageName, "com.sudhanshu.musicpaglu.$alias")

    companion object {
        /** The icon of [color] in its dark or bright version. */
        fun of(color: AppIconColor, dark: Boolean): AppIcon =
            entries.first { it.color == color && it.dark == dark }

        /**
         * The answer of [current], kept: each question is one call into the
         * package manager per icon, and the widget asks at every refresh. Only
         * [apply] changes which alias is on, and it writes the new answer here.
         */
        @Volatile
        private var known: AppIcon? = null

        fun current(context: Context): AppIcon {
            known?.let { return it }
            val pm = context.packageManager
            return (entries.firstOrNull {
                pm.getComponentEnabledSetting(it.component(context)) ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } ?: Teal).also { known = it }
        }

        /**
         * Retired aliases stay in the manifest only so an install that had picked
         * one is never left without a home-screen entry. Moves such an install
         * onto Teal and switches the retired alias off.
         */
        fun migrateRetired(context: Context) {
            val prefs = context.getSharedPreferences("bitchord_settings", Context.MODE_PRIVATE)
            val done = RETIRED_ALIASES.hashCode()
            if (prefs.getInt(KEY_RETIRED_MIGRATED, 0) == done) return
            val pm = context.packageManager
            val retired = RETIRED_ALIASES.map { ComponentName(context.packageName, "com.sudhanshu.musicpaglu.$it") }
            val anyRetiredEnabled = retired.any {
                runCatching { pm.getComponentEnabledSetting(it) }.getOrNull() ==
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            }
            if (anyRetiredEnabled) {
                apply(context, Teal)
                retired.forEach {
                    runCatching {
                        pm.setComponentEnabledSetting(
                            it,
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP,
                        )
                    }
                }
            }
            prefs.edit().putInt(KEY_RETIRED_MIGRATED, done).apply()
        }

        private const val KEY_RETIRED_MIGRATED = "app_icon_retired_migrated"

        private val RETIRED_ALIASES = listOf(
            "LauncherNeoDark",
            "LauncherNeoLight",
            "LauncherGlassLight",
            "LauncherGlassDark",
            "LauncherBitChord",
            "LauncherBitChordMonochrome",
            "LauncherBitChordGlass",
            "LauncherBitChordGlassDark",
            "LauncherBitChordGlassClear",
            "LauncherBitChordGlassClearDark",
            "LauncherBitChordSamsungGlass",
            "LauncherBitChordSamsungGlassDark",
            "LauncherBitChordSamsungGlassClear",
            "LauncherBitChordSamsungGlassClearDark",
            "LauncherBitChordPixelGlass",
            "LauncherBitChordPixelGlassDark",
            "LauncherBitChordPixelGlassClear",
            "LauncherBitChordPixelGlassClearDark",
            "LauncherBitChordNeonSilver",
            "LauncherBitChordNeonCyan",
            "LauncherBitChordNeonViolet",
            "LauncherBitChordSamsungNeonSilver",
            "LauncherBitChordSamsungNeonCyan",
            "LauncherBitChordSamsungNeonViolet",
            "LauncherBitChordPixelNeonSilver",
            "LauncherBitChordPixelNeonCyan",
            "LauncherBitChordPixelNeonViolet",
        )

        /** Enables [icon] before disabling the rest so there is never a moment with no launcher entry. */
        fun apply(context: Context, icon: AppIcon) {
            known = null
            val pm = context.packageManager
            pm.setComponentEnabledSetting(
                icon.component(context),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP,
            )
            entries.filter { it != icon }.forEach {
                pm.setComponentEnabledSetting(
                    it.component(context),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP,
                )
            }
            known = icon
        }
    }
}
