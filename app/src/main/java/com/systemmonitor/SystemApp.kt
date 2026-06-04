package com.systemmonitor

import android.app.Application
import com.systemmonitor.utils.NotificationHelper

/**
 * Application class — initialises global singletons that must exist
 * before any Activity or Service starts.
 */
class SystemApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Create the notification channel as early as possible.
        // Safe to call multiple times — NotificationHelper.createChannel() is idempotent.
        NotificationHelper.createChannel(this)
    }
}
