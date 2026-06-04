package com.systemmonitor.utils

import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.systemmonitor.R

// ── View helpers ──────────────────────────────────────────────────────────────

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

// ── Context ───────────────────────────────────────────────────────────────────

fun Context.color(@ColorRes res: Int) = ContextCompat.getColor(this, res)

/**
 * Starts a service the correct way based on Android version.
 * On O+ uses [Context.startForegroundService], below uses [Context.startService].
 */
fun Context.startServiceCompat(intent: Intent) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        startForegroundService(intent)
    } else {
        startService(intent)
    }
}

// ── ProgressBar ───────────────────────────────────────────────────────────────

/**
 * Sets the progress and tints the bar according to the usage level.
 */
fun ProgressBar.setUsageProgress(context: Context, percent: Float) {
    progress = percent.toInt().coerceIn(0, 100)
    val tint = ContextCompat.getColor(context, when {
        percent < 40f -> R.color.usage_low
        percent < 60f -> R.color.usage_medium
        percent < 80f -> R.color.usage_high
        else          -> R.color.usage_critical
    })
    progressTintList = android.content.res.ColorStateList.valueOf(tint)
}

// ── TextView ─────────────────────────────────────────────────────────────────

/** Sets text to a formatted percentage and colours it by usage level. */
fun TextView.setUsageText(context: Context, percent: Float) {
    text = FormatUtils.formatPercent(percent)
    val colorRes = when {
        percent < 40f -> R.color.usage_low
        percent < 60f -> R.color.usage_medium
        percent < 80f -> R.color.usage_high
        else          -> R.color.usage_critical
    }
    setTextColor(ContextCompat.getColor(context, colorRes))
}

// ── Number ────────────────────────────────────────────────────────────────────

/** Clamps a Float to [0, 100]. */
fun Float.clampPercent() = coerceIn(0f, 100f)

/** Converts bytes to MiB as a Float. */
fun Long.toMiB() = this / (1024f * 1024f)

/** Converts bytes to GiB as a Float. */
fun Long.toGiB() = this / (1024f * 1024f * 1024f)
