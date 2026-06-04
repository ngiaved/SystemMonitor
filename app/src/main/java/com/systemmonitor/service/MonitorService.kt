package com.systemmonitor.service

import android.content.Context
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.systemmonitor.data.model.SystemSnapshot
import com.systemmonitor.data.repository.MonitorRepository
import com.systemmonitor.ui.MainActivity
import com.systemmonitor.utils.FormatUtils
import com.systemmonitor.utils.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Foreground service that continuously polls system metrics and exposes them
 * via a [StateFlow].
 *
 * Battery-optimisation highlights:
 *  - Runs on coroutines — no blocked threads, no WakeLocks.
 *  - [LifecycleService] cancels all coroutines automatically on destroy.
 *  - Notification uses IMPORTANCE_LOW / PRIORITY_LOW → silent, no wake screen.
 *  - Default polling interval: 2 s; configurable by the caller.
 *  - Returns [START_STICKY] so the OS restarts it after memory pressure.
 */
class MonitorService : LifecycleService() {

    // ── Public binder API ──────────────────────────────────────────────────────
    inner class LocalBinder : Binder() {
        fun getService(): MonitorService = this@MonitorService
    }

    private val binder = LocalBinder()

    override fun onBind(intent: Intent): IBinder {
        super.onBind(intent)
        return binder
    }

    // ── Exposed data ───────────────────────────────────────────────────────────
    val latestSnapshot: StateFlow<SystemSnapshot?> get() = _snapshot.asStateFlow()
    private val _snapshot = MutableStateFlow<SystemSnapshot?>(null)

    // ── Internal state ─────────────────────────────────────────────────────────
    private lateinit var repo: MonitorRepository
    private var pollingJob: Job? = null
    private var intervalMs: Long = DEFAULT_INTERVAL_MS

    // ── Companion / factory ────────────────────────────────────────────────────
    companion object {
        const val DEFAULT_INTERVAL_MS = 2_000L

        const val ACTION_START   = "com.systemmonitor.ACTION_START"
        const val ACTION_STOP    = "com.systemmonitor.ACTION_STOP"
        const val EXTRA_INTERVAL = "extra_interval_ms"

        fun buildStartIntent(ctx: Context, intervalMs: Long = DEFAULT_INTERVAL_MS): Intent =
            Intent(ctx, MonitorService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_INTERVAL, intervalMs)
            }

        fun buildStopIntent(ctx: Context): Intent =
            Intent(ctx, MonitorService::class.java).apply {
                action = ACTION_STOP
            }
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────────
    override fun onCreate() {
        super.onCreate()
        repo = MonitorRepository(applicationContext)
        NotificationHelper.createChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_STOP -> {
                stopPolling()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                intervalMs = intent?.getLongExtra(EXTRA_INTERVAL, DEFAULT_INTERVAL_MS)
                    ?: DEFAULT_INTERVAL_MS

                val (openPi, stopPi) = NotificationHelper.buildPendingIntents(
                    this, MainActivity::class.java
                )
                val notification = NotificationHelper.build(
                    this, "Iniciando monitoreo…", openPi, stopPi
                )
                startForeground(NotificationHelper.NOTIF_ID, notification)
                startPolling(openPi, stopPi)
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        stopPolling()
        super.onDestroy()
    }

    // ── Polling ────────────────────────────────────────────────────────────────
    private fun startPolling(openPi: android.app.PendingIntent, stopPi: android.app.PendingIntent) {
        pollingJob?.cancel()
        pollingJob = lifecycleScope.launch {
            while (true) {
                val snap = repo.collect()
                _snapshot.value = snap
                refreshNotification(snap, openPi, stopPi)
                delay(intervalMs)
            }
        }
    }

    private fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun refreshNotification(
        snap: SystemSnapshot,
        openPi: android.app.PendingIntent,
        stopPi: android.app.PendingIntent
    ) {
        val text = buildString {
            append("CPU ")
            append(FormatUtils.formatPercent(snap.cpu.usagePercent))
            append("  RAM ")
            append(FormatUtils.formatPercent(snap.memory.usagePercent))
            append("  ↓")
            append(FormatUtils.formatSpeed(snap.network.rxSpeedBps))
            append("  ↑")
            append(FormatUtils.formatSpeed(snap.network.txSpeedBps))
        }
        val notif = NotificationHelper.build(this, text, openPi, stopPi)
        NotificationHelper.update(this, notif)
    }
}
