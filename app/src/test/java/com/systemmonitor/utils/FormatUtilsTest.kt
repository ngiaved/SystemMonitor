package com.systemmonitor.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FormatUtilsTest {

    // ── formatBytes ───────────────────────────────────────────────────────────

    @Test fun `formatBytes returns B for sub-KB values`() {
        assertEquals("512 B", FormatUtils.formatBytes(512))
    }

    @Test fun `formatBytes returns KB for kilobyte range`() {
        val result = FormatUtils.formatBytes(1024)
        assertTrue("Expected KB, got: $result", result.endsWith("KB"))
    }

    @Test fun `formatBytes returns MB for megabyte range`() {
        val result = FormatUtils.formatBytes(1_048_576)  // 1 MiB
        assertTrue("Expected MB, got: $result", result.endsWith("MB"))
    }

    @Test fun `formatBytes returns GB for gigabyte range`() {
        val result = FormatUtils.formatBytes(1_073_741_824L)  // 1 GiB
        assertTrue("Expected GB, got: $result", result.endsWith("GB"))
    }

    @Test fun `formatBytes handles zero`() {
        assertEquals("0 B", FormatUtils.formatBytes(0))
    }

    // ── formatSpeed ───────────────────────────────────────────────────────────

    @Test fun `formatSpeed shows B-per-s for small values`() {
        val result = FormatUtils.formatSpeed(500)
        assertTrue(result.endsWith("B/s"))
    }

    @Test fun `formatSpeed shows KB-per-s for kilobyte range`() {
        val result = FormatUtils.formatSpeed(2048)
        assertTrue("Expected KB/s, got: $result", result.endsWith("KB/s"))
    }

    @Test fun `formatSpeed shows MB-per-s for megabyte range`() {
        val result = FormatUtils.formatSpeed(2_097_152L)
        assertTrue("Expected MB/s, got: $result", result.endsWith("MB/s"))
    }

    // ── formatPercent ─────────────────────────────────────────────────────────

    @Test fun `formatPercent shows one decimal place`() {
        assertEquals("73.5%", FormatUtils.formatPercent(73.5f))
    }

    @Test fun `formatPercent handles zero`() {
        assertEquals("0.0%", FormatUtils.formatPercent(0f))
    }

    @Test fun `formatPercent handles 100`() {
        assertEquals("100.0%", FormatUtils.formatPercent(100f))
    }
}
