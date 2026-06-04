package com.systemmonitor.utils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.systemmonitor.R
import com.systemmonitor.service.MonitorService

/**
 * Creates and updates the persistent foreground notification for [MonitorService].
 *
 * Separated from the service itself to keep each class focused on one responsibility.
 */
object NotificationHelper {

    const val CHANNEL_ID   = "system_monitor_channel"
    const val NOTIF_ID     = 1001

    /**
     * Must be called once — idempotent on repeated calls.
     * On Android O+ registers the notification channel.
     */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_LOW          // no sound, no vibration
        ).apply {
            description      = context.getString(R.string.notif_channel_desc)
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    /**
     * Builds (or rebuilds) the foreground notification.
     *
     * @param context  used to resolve resources
     * @param text     one-line summary shown in the collapsed notification
     * @param openIntent  tapping the notification opens this PendingIntent
     * @param stopIntent  "Detener" action PendingIntent
     */
    fun build(
        context: Context,
        text: String,
        openIntent: PendingIntent,
        stopIntent: PendingIntent
    ): Notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_monitor)
        .setContentTitle(context.getString(R.string.app_name))
        .setContentText(text)
        .setContentIntent(openIntent)
        .addAction(
            R.drawable.ic_stop,
            "Detener",
            stopIntent
        )
        .setOngoing(true)
        .setSilent(true)
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .build()

    /**
     * Convenience — posts an updated notification without changing the channel.
     */
    fun update(context: Context, notification: Notification) {
        context.getSystemService(NotificationManager::class.java)
            .notify(NOTIF_ID, notification)
    }

    /** Builds the two [PendingIntent]s needed for [build]. */
    fun buildPendingIntents(
        context: Context,
        mainActivityClass: Class<*>
    ): Pair<PendingIntent, PendingIntent> {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        val openPi = PendingIntent.getActivity(
            context, 0,
            Intent(context, mainActivityClass),
            flags
        )
        val stopPi = PendingIntent.getService(
            context, 1,
            MonitorService.buildStopIntent(context),
            flags
        )
        return Pair(openPi, stopPi)
    }
}
