package com.systemmonitor.utils

import android.app.ActivityManager
import android.content.Context
import android.net.TrafficStats
import android.os.Environment
import android.os.StatFs
import com.systemmonitor.data.model.DiskStats
import com.systemmonitor.data.model.MemoryStats
import com.systemmonitor.data.model.NetworkStats
import java.io.File

// ══════════════════════════════════════════════
// Memory Reader  (ActivityManager)
// ══════════════════════════════════════════════

class MemoryReader(context: Context) {

    private val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager

    fun read(): MemoryStats {
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return MemoryStats(
            totalBytes           = info.totalMem,
            availableBytes       = info.availMem,
            isLowMemory          = info.lowMemory,
            lowMemThresholdBytes = info.threshold
        )
    }
}

// ══════════════════════════════════════════════
// Disk Reader  (StatFs)
// ══════════════════════════════════════════════

class DiskReader {

    fun read(): DiskStats {
        val internal = statFs(Environment.getDataDirectory())
        val external = statFsOrNull(Environment.getExternalStorageDirectory())

        return DiskStats(
            internalTotalBytes    = internal.first,
            internalFreeBytes     = internal.second,
            externalTotalBytes    = external?.first  ?: 0L,
            externalFreeBytes     = external?.second ?: 0L
        )
    }

    private fun statFs(path: File): Pair<Long, Long> {
        val fs = StatFs(path.absolutePath)
        val block = fs.blockSizeLong
        return Pair(fs.blockCountLong * block, fs.availableBlocksLong * block)
    }

    private fun statFsOrNull(path: File?): Pair<Long, Long>? {
        if (path == null || !path.exists()) return null
        return try {
            statFs(path)
        } catch (_: Exception) { null }
    }
}

// ══════════════════════════════════════════════
// Network Reader  (TrafficStats)
// ══════════════════════════════════════════════

class NetworkReader {

    private var lastRx = 0L
    private var lastTx = 0L
    private var lastTime = 0L

    fun read(): NetworkStats {
        val rx = TrafficStats.getTotalRxBytes().takeIf { it != TrafficStats.UNSUPPORTED.toLong() } ?: 0L
        val tx = TrafficStats.getTotalTxBytes().takeIf { it != TrafficStats.UNSUPPORTED.toLong() } ?: 0L

        val now = System.currentTimeMillis()
        val elapsedMs = now - lastTime

        val rxSpeed: Long
        val txSpeed: Long

        if (lastTime == 0L || elapsedMs <= 0) {
            rxSpeed = 0L
            txSpeed = 0L
        } else {
            val elapsedSec = elapsedMs / 1000.0
            rxSpeed = ((rx - lastRx) / elapsedSec).toLong().coerceAtLeast(0L)
            txSpeed = ((tx - lastTx) / elapsedSec).toLong().coerceAtLeast(0L)
        }

        lastRx   = rx
        lastTx   = tx
        lastTime = now

        val mobileRx = TrafficStats.getMobileRxBytes().takeIf { it != TrafficStats.UNSUPPORTED.toLong() } ?: 0L
        val mobileTx = TrafficStats.getMobileTxBytes().takeIf { it != TrafficStats.UNSUPPORTED.toLong() } ?: 0L

        return NetworkStats(
            rxBytes      = rx,
            txBytes      = tx,
            rxSpeedBps   = rxSpeed,
            txSpeedBps   = txSpeed,
            mobileRxBytes = mobileRx,
            mobileTxBytes = mobileTx,
            wifiRxBytes  = (rx - mobileRx).coerceAtLeast(0L),
            wifiTxBytes  = (tx - mobileTx).coerceAtLeast(0L)
        )
    }
}
