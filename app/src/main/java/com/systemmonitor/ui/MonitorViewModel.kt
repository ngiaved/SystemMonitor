package com.systemmonitor.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.systemmonitor.data.model.SystemSnapshot
import com.systemmonitor.service.MonitorService
import com.systemmonitor.utils.PreferenceHelper
import com.systemmonitor.utils.startServiceCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Shared ViewModel for all fragments.
 *
 * Owns the service binding lifecycle so that:
 *  - Any fragment can observe [snapshot] without knowing about the service.
 *  - The service binding is released only when the ViewModel is cleared (i.e.,
 *    all associated fragments are gone), not when a single fragment pauses.
 */
class MonitorViewModel(app: Application) : AndroidViewModel(app) {

    // ── Exposed state ─────────────────────────────────────────────────────────
    private val _snapshot = MutableStateFlow<SystemSnapshot?>(null)
    val snapshot: StateFlow<SystemSnapshot?> = _snapshot.asStateFlow()

    private val _serviceRunning = MutableStateFlow(false)
    val serviceRunning: StateFlow<Boolean> = _serviceRunning.asStateFlow()

    // ── Service binding ───────────────────────────────────────────────────────
    private var monitorService: MonitorService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, binder: IBinder) {
            val svc = (binder as MonitorService.LocalBinder).getService()
            monitorService = svc
            _serviceRunning.value = true
            // Forward every snapshot the service emits to our own StateFlow
            viewModelScope.launch {
                svc.latestSnapshot.collect { snap ->
                    snap?.let { _snapshot.value = it }
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName) {
            monitorService = null
            _serviceRunning.value = false
            isBound = false
        }
    }

    // ── Public control API ────────────────────────────────────────────────────

    fun startService() {
        val ctx = getApplication<Application>()
        val interval = PreferenceHelper.getInterval(ctx)
        val intent = MonitorService.buildStartIntent(ctx, interval)
        ctx.startServiceCompat(intent)
        bindToService()
    }

    fun stopService() {
        val ctx = getApplication<Application>()
        ctx.startService(MonitorService.buildStopIntent(ctx))
        unbindFromService()
        _serviceRunning.value = false
    }

    fun toggleService() {
        if (_serviceRunning.value) stopService() else startService()
    }

    // ── Internal binding helpers ──────────────────────────────────────────────

    private fun bindToService() {
        if (isBound) return
        val ctx = getApplication<Application>()
        val intent = Intent(ctx, MonitorService::class.java)
        ctx.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        isBound = true
    }

    private fun unbindFromService() {
        if (!isBound) return
        try {
            getApplication<Application>().unbindService(connection)
        } catch (_: IllegalArgumentException) { /* service already unbound */ }
        monitorService = null
        isBound = false
    }

    override fun onCleared() {
        unbindFromService()
        super.onCleared()
    }
}
