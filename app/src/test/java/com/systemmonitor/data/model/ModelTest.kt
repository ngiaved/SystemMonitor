package com.systemmonitor.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTest {

    // ── MemoryStats ───────────────────────────────────────────────────────────

    @Test fun `MemoryStats usedBytes is total minus available`() {
        val m = MemoryStats(
            totalBytes = 8_000_000_000L,
            availableBytes = 3_000_000_000L,
            isLowMemory = false,
            lowMemThresholdBytes = 500_000_000L
        )
        assertEquals(5_000_000_000L, m.usedBytes)
    }

    @Test fun `MemoryStats usagePercent is correct`() {
        val m = MemoryStats(
            totalBytes = 1000L,
            availableBytes = 250L,
            isLowMemory = false,
            lowMemThresholdBytes = 100L
        )
        assertEquals(75f, m.usagePercent, 0.01f)
    }

    @Test fun `MemoryStats usagePercent is 0 when totalBytes is 0`() {
        val m = MemoryStats(0L, 0L, false, 0L)
        assertEquals(0f, m.usagePercent, 0.001f)
    }

    // ── DiskStats ─────────────────────────────────────────────────────────────

    @Test fun `DiskStats internalUsedBytes is correct`() {
        val d = DiskStats(
            internalTotalBytes = 64_000_000_000L,
            internalFreeBytes  = 20_000_000_000L
        )
        assertEquals(44_000_000_000L, d.internalUsedBytes)
    }

    @Test fun `DiskStats internalUsagePercent is correct`() {
        val d = DiskStats(
            internalTotalBytes = 1000L,
            internalFreeBytes  = 600L
        )
        assertEquals(40f, d.internalUsagePercent, 0.01f)
    }

    @Test fun `DiskStats externalUsagePercent is 0 when no external storage`() {
        val d = DiskStats(1000L, 500L)
        assertEquals(0f, d.externalUsagePercent, 0.001f)
    }

    // ── NetworkStats ──────────────────────────────────────────────────────────

    @Test fun `NetworkStats default speeds are 0`() {
        val n = NetworkStats(rxBytes = 1000L, txBytes = 500L)
        assertEquals(0L, n.rxSpeedBps)
        assertEquals(0L, n.txSpeedBps)
    }

    @Test fun `NetworkStats speed values are set correctly`() {
        val n = NetworkStats(
            rxBytes    = 5_000_000L,
            txBytes    = 1_000_000L,
            rxSpeedBps = 512_000L,
            txSpeedBps = 128_000L
        )
        assertEquals(512_000L, n.rxSpeedBps)
        assertEquals(128_000L, n.txSpeedBps)
    }

    // ── CpuStats ──────────────────────────────────────────────────────────────

    @Test fun `CpuStats usagePercent within valid range`() {
        val c = CpuStats(usagePercent = 55.3f, coreCount = 8)
        assertTrue(c.usagePercent in 0f..100f)
    }
}
