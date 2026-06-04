package com.systemmonitor.data.model

/**
 * Snapshot of all monitored resources captured at a single point in time.
 */
data class SystemSnapshot(
    val timestamp: Long = System.currentTimeMillis(),
    val cpu: CpuStats,
    val memory: MemoryStats,
    val disk: DiskStats,
    val network: NetworkStats
)

// ──────────────────────────────────────────────
// CPU
// ──────────────────────────────────────────────

data class CpuStats(
    /** Overall CPU usage 0–100 */
    val usagePercent: Float,
    /** Per-core usage list (may be empty on restricted devices) */
    val coreUsages: List<Float> = emptyList(),
    /** Number of available cores */
    val coreCount: Int = Runtime.getRuntime().availableProcessors(),
    /** CPU frequency in MHz (–1 if unavailable) */
    val frequencyMhz: Long = -1L
)

// ──────────────────────────────────────────────
// Memory / RAM
// ──────────────────────────────────────────────

data class MemoryStats(
    /** Total physical RAM in bytes */
    val totalBytes: Long,
    /** Available (free) RAM in bytes */
    val availableBytes: Long,
    /** Memory under low-memory pressure */
    val isLowMemory: Boolean,
    /** Low-memory threshold reported by the OS */
    val lowMemThresholdBytes: Long
) {
    val usedBytes: Long get() = totalBytes - availableBytes
    val usagePercent: Float
        get() = if (totalBytes == 0L) 0f else (usedBytes.toFloat() / totalBytes) * 100f
}

// ──────────────────────────────────────────────
// Disk / Storage
// ──────────────────────────────────────────────

data class DiskStats(
    /** Internal storage total bytes */
    val internalTotalBytes: Long,
    /** Internal storage free bytes */
    val internalFreeBytes: Long,
    /** External storage total bytes (0 if not present) */
    val externalTotalBytes: Long = 0L,
    /** External storage free bytes (0 if not present) */
    val externalFreeBytes: Long = 0L
) {
    val internalUsedBytes: Long get() = internalTotalBytes - internalFreeBytes
    val internalUsagePercent: Float
        get() = if (internalTotalBytes == 0L) 0f
        else (internalUsedBytes.toFloat() / internalTotalBytes) * 100f

    val externalUsedBytes: Long get() = externalTotalBytes - externalFreeBytes
    val externalUsagePercent: Float
        get() = if (externalTotalBytes == 0L) 0f
        else (externalUsedBytes.toFloat() / externalTotalBytes) * 100f
}

// ──────────────────────────────────────────────
// Network
// ──────────────────────────────────────────────

data class NetworkStats(
    /** Total bytes received since boot */
    val rxBytes: Long,
    /** Total bytes transmitted since boot */
    val txBytes: Long,
    /** Receive speed in bytes/second (delta between two snapshots) */
    val rxSpeedBps: Long = 0L,
    /** Transmit speed in bytes/second */
    val txSpeedBps: Long = 0L,
    /** Mobile-only rx bytes */
    val mobileRxBytes: Long = 0L,
    /** Mobile-only tx bytes */
    val mobileTxBytes: Long = 0L,
    /** Wi-Fi rx bytes */
    val wifiRxBytes: Long = 0L,
    /** Wi-Fi tx bytes */
    val wifiTxBytes: Long = 0L
)

// ──────────────────────────────────────────────
// History entry for Room (simplified flat model)
// ──────────────────────────────────────────────

data class HistoryEntry(
    val timestamp: Long,
    val cpuUsage: Float,
    val memUsage: Float,
    val diskUsage: Float,
    val rxSpeedBps: Long,
    val txSpeedBps: Long
)
