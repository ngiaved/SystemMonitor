package com.systemmonitor.data.repository

import android.content.Context
import com.systemmonitor.data.model.HistoryEntry
import com.systemmonitor.data.model.SystemSnapshot
import com.systemmonitor.utils.CpuReader
import com.systemmonitor.utils.DiskReader
import com.systemmonitor.utils.MemoryReader
import com.systemmonitor.utils.NetworkReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Central data source — delegates to individual hardware readers and returns
 * a combined [SystemSnapshot].  All filesystem I/O runs on [Dispatchers.IO].
 *
 * Also maintains an in-memory circular buffer of the last [MAX_HISTORY] samples
 * for chart rendering — no database needed, avoids I/O overhead.
 */
class MonitorRepository(context: Context) {

    companion object {
        const val MAX_HISTORY = 120     // 2 min at 1-s interval; 4 min at 2-s interval
    }

    private val cpuReader     = CpuReader()
    private val memoryReader  = MemoryReader(context)
    private val diskReader    = DiskReader()
    private val networkReader = NetworkReader()

    // Thread-safe circular buffer
    private val lock    = Any()
    private val history = ArrayDeque<SystemSnapshot>(MAX_HISTORY)

    // ── Public API ─────────────────────────────────────────────────────────────

    /**
     * Reads all four resource classes, stores the result in history, and
     * returns the combined snapshot.
     */
    suspend fun collect(): SystemSnapshot = withContext(Dispatchers.IO) {
        val snapshot = SystemSnapshot(
            cpu     = cpuReader.read(),
            memory  = memoryReader.read(),
            disk    = diskReader.read(),
            network = networkReader.read()
        )
        pushHistory(snapshot)
        snapshot
    }

    /**
     * Returns an immutable copy of the history list, oldest first.
     */
    fun getHistory(): List<SystemSnapshot> = synchronized(lock) { history.toList() }

    /**
     * Returns history as a list of [HistoryEntry] (flat model for charts).
     */
    fun getHistoryEntries(): List<HistoryEntry> = synchronized(lock) {
        history.map { snap ->
            HistoryEntry(
                timestamp    = snap.timestamp,
                cpuUsage     = snap.cpu.usagePercent,
                memUsage     = snap.memory.usagePercent,
                diskUsage    = snap.disk.internalUsagePercent,
                rxSpeedBps   = snap.network.rxSpeedBps,
                txSpeedBps   = snap.network.txSpeedBps
            )
        }
    }

    /**
     * Clears the in-memory history buffer.
     */
    fun clearHistory() = synchronized(lock) { history.clear() }

    // ── Private ────────────────────────────────────────────────────────────────

    private fun pushHistory(snapshot: SystemSnapshot) = synchronized(lock) {
        if (history.size >= MAX_HISTORY) history.removeFirst()
        history.addLast(snapshot)
    }
}
