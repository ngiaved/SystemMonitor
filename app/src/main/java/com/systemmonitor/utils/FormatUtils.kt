package com.systemmonitor.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object FormatUtils {

    /** Formats bytes → human-readable (KB, MB, GB, TB) */
    fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val units = arrayOf("KB", "MB", "GB", "TB")
        val exp = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceIn(1, units.size)
        val value = bytes / 1024.0.pow(exp.toDouble())
        return "%.1f %s".format(value, units[exp - 1])
    }

    /** Formats bytes/second → human-readable speed */
    fun formatSpeed(bps: Long): String {
        if (bps < 1024) return "$bps B/s"
        val units = arrayOf("KB/s", "MB/s", "GB/s")
        val exp = (log10(bps.toDouble()) / log10(1024.0)).toInt().coerceIn(1, units.size)
        val value = bps / 1024.0.pow(exp.toDouble())
        return "%.1f %s".format(value, units[exp - 1])
    }

    /** Formats a percentage float to "XX.X%" */
    fun formatPercent(value: Float): String = "%.1f%%".format(value)

    /** Formats epoch millis to HH:mm:ss */
    fun formatTime(epochMs: Long): String =
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(epochMs))

    /** Formats epoch millis to readable date-time */
    fun formatDateTime(epochMs: Long): String =
        SimpleDateFormat("dd/MM/yy HH:mm", Locale.getDefault()).format(Date(epochMs))
}
