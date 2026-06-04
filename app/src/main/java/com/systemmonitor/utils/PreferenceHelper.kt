package com.systemmonitor.utils

import android.content.Context
import androidx.core.content.edit
import com.systemmonitor.service.MonitorService

/**
 * Typed, null-safe wrapper around the app's SharedPreferences.
 * Keeps all preference keys and defaults in one place.
 */
object PreferenceHelper {

    private const val PREFS_NAME = "settings"

    // ── Keys ───────────────────────────────────────────────────────────────────
    private const val KEY_INTERVAL      = "sample_interval"
    private const val KEY_START_ON_BOOT = "start_on_boot"
    private const val KEY_FIRST_RUN     = "first_run"

    // ── Defaults ───────────────────────────────────────────────────────────────
    private val DEFAULT_INTERVAL = MonitorService.DEFAULT_INTERVAL_MS   // 2000 ms
    private const val DEFAULT_BOOT   = false
    private const val DEFAULT_FIRST  = true

    // ── Access helpers ─────────────────────────────────────────────────────────

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Monitoring interval in milliseconds. */
    fun getInterval(ctx: Context): Long =
        prefs(ctx).getString(KEY_INTERVAL, DEFAULT_INTERVAL.toString())
            ?.toLongOrNull() ?: DEFAULT_INTERVAL

    fun setInterval(ctx: Context, ms: Long) =
        prefs(ctx).edit { putString(KEY_INTERVAL, ms.toString()) }

    /** Whether the service should restart after device boot. */
    fun getStartOnBoot(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_START_ON_BOOT, DEFAULT_BOOT)

    fun setStartOnBoot(ctx: Context, enabled: Boolean) =
        prefs(ctx).edit { putBoolean(KEY_START_ON_BOOT, enabled) }

    /** True if this is the very first launch (for onboarding, if needed). */
    fun isFirstRun(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_FIRST_RUN, DEFAULT_FIRST)

    fun markFirstRunDone(ctx: Context) =
        prefs(ctx).edit { putBoolean(KEY_FIRST_RUN, false) }
}
