package com.sudhanshu.musicpaglu.data.settings

import android.content.Context
import android.os.Build
import android.os.PowerManager
import com.sudhanshu.musicpaglu.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Monitors device thermal status (API 29+) and Battery Saver mode in real time
 * via a zero-polling [PowerManager.OnThermalStatusChangedListener], pacing
 * background animations and glass/blur capture scales so all themes and player
 * styles stay fluid without heating the device during long listening sessions.
 */
object ThermalGuard {

    enum class Level { NORMAL, WARM, HOT }

    private val _level = MutableStateFlow(Level.NORMAL)
    val level: StateFlow<Level> = _level.asStateFlow()

    private val _throttled = MutableStateFlow(false)
    val throttled: StateFlow<Boolean> = _throttled.asStateFlow()

    private val _pauseDecorative = MutableStateFlow(false)
    val pauseDecorative: StateFlow<Boolean> = _pauseDecorative.asStateFlow()

    private var thermalListener: Any? = null

    fun attach(context: Context) {
        val appContext = context.applicationContext
        refresh(appContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && thermalListener == null) {
            val pm = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            val listener = PowerManager.OnThermalStatusChangedListener { status ->
                update(status, runCatching { pm.isPowerSaveMode }.getOrDefault(false))
            }
            runCatching {
                pm.addThermalStatusListener(listener)
                thermalListener = listener
            }
        }
    }

    fun detach(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val listener = thermalListener as? PowerManager.OnThermalStatusChangedListener ?: return
            val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
            runCatching { pm?.removeThermalStatusListener(listener) }
            thermalListener = null
        }
    }

    fun refresh(context: Context) {
        val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
        val powerSave = runCatching { pm.isPowerSaveMode }.getOrDefault(false)
        val status = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { pm.currentThermalStatus }.getOrDefault(PowerManager.THERMAL_STATUS_NONE)
        } else {
            0
        }
        update(status, powerSave)
    }

    val isWarmOrHot: Boolean
        get() = _level.value != Level.NORMAL

    private fun update(thermalStatus: Int, powerSave: Boolean) {
        val next = when {
            BuildConfig.LITE_MODE -> Level.HOT
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                thermalStatus >= PowerManager.THERMAL_STATUS_SEVERE -> Level.HOT
            powerSave || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                thermalStatus >= PowerManager.THERMAL_STATUS_MODERATE) -> Level.WARM
            else -> Level.NORMAL
        }
        _level.value = next
        _throttled.value = next != Level.NORMAL
        _pauseDecorative.value = next == Level.HOT
    }

    fun ambientStepMs(baseMs: Long = 420L): Long = when (_level.value) {
        Level.NORMAL -> maxOf(baseMs, 420L)
        Level.WARM -> maxOf(baseMs * 3L, 1_100L)
        Level.HOT -> maxOf(baseMs * 6L, 2_500L)
    }

    fun glassScale(baseScale: Float): Float = when {
        BuildConfig.LITE_MODE -> 0.20f
        _level.value == Level.NORMAL -> baseScale
        _level.value == Level.WARM -> (baseScale * 0.65f).coerceAtLeast(0.25f)
        else -> 0.25f
    }

    fun allowExtraGlassLayers(userEnabled: Boolean): Boolean =
        userEnabled && _level.value != Level.HOT
}
