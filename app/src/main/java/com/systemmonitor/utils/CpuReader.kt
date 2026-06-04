package com.systemmonitor.utils

import com.systemmonitor.data.model.CpuStats
import java.io.BufferedReader
import java.io.FileReader
import java.io.IOException

/**
 * Reads CPU usage from /proc/stat — the standard Linux interface available on all Android devices.
 *
 * Usage pattern:
 *   val reader = CpuReader()
 *   delay(1000)
 *   val stats = reader.read()   // returns usage since last call
 */
class CpuReader {

    private data class RawCpu(
        val user: Long, val nice: Long, val system: Long, val idle: Long,
        val iowait: Long, val irq: Long, val softirq: Long, val steal: Long
    ) {
        val total: Long get() = user + nice + system + idle + iowait + irq + softirq + steal
        val busy: Long  get() = total - idle - iowait
    }

    private var prevTotal: RawCpu? = null
    private val prevCores = mutableMapOf<Int, RawCpu>()

    /** Returns a [CpuStats] snapshot relative to the previous call. */
    fun read(): CpuStats {
        val lines = readProcStat() ?: return CpuStats(0f)

        var overallUsage = 0f
        val coreUsages = mutableListOf<Float>()
        var newTotal: RawCpu? = null

        lines.forEach { line ->
            when {
                line.startsWith("cpu ") -> {
                    newTotal = parseLine(line)
                    overallUsage = calcUsage(prevTotal, newTotal)
                    prevTotal = newTotal
                }
                line.startsWith("cpu") && line[3].isDigit() -> {
                    val idx = line.substring(3, line.indexOf(' ')).toIntOrNull() ?: return@forEach
                    val core = parseLine(line)
                    coreUsages.add(calcUsage(prevCores[idx], core))
                    prevCores[idx] = core
                }
            }
        }

        val freq = readCpuFrequency()
        return CpuStats(
            usagePercent = overallUsage.coerceIn(0f, 100f),
            coreUsages = coreUsages,
            frequencyMhz = freq
        )
    }

    private fun calcUsage(prev: RawCpu?, curr: RawCpu?): Float {
        if (prev == null || curr == null) return 0f
        val deltaTotal = curr.total - prev.total
        val deltaBusy  = curr.busy  - prev.busy
        if (deltaTotal <= 0) return 0f
        return (deltaBusy.toFloat() / deltaTotal) * 100f
    }

    private fun parseLine(line: String): RawCpu {
        val parts = line.trim().split("\\s+".toRegex())
        fun get(i: Int) = parts.getOrNull(i)?.toLongOrNull() ?: 0L
        return RawCpu(get(1), get(2), get(3), get(4), get(5), get(6), get(7), get(8))
    }

    private fun readProcStat(): List<String>? = try {
        BufferedReader(FileReader("/proc/stat")).use { reader ->
            reader.readLines().filter { it.startsWith("cpu") }
        }
    } catch (e: IOException) {
        null
    }

    /** Reads the current frequency of CPU core 0 in MHz. */
    private fun readCpuFrequency(): Long = try {
        val raw = java.io.File(
            "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq"
        ).readText().trim().toLongOrNull() ?: -1L
        if (raw > 0) raw / 1000L else -1L   // kHz → MHz
    } catch (_: Exception) { -1L }
}
