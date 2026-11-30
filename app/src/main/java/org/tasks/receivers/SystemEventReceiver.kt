package org.tasks.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import org.tasks.LocalBroadcastManager
import org.tasks.jobs.MissedNotificationWatchdogWorker
import org.tasks.location.RegisterGeofencesWork
import org.tasks.notifications.NaggingForegroundService
import org.tasks.preferences.Preferences
import org.tasks.scheduling.NotificationSchedulerIntentService
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class SystemEventReceiver : BroadcastReceiver() {

    @Inject lateinit var localBroadcastManager: LocalBroadcastManager
    @Inject lateinit var preferences: Preferences

    override fun onReceive(context: Context, intent: Intent) {
        Timber.d("onReceive(context, %s)", intent)
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                localBroadcastManager.broadcastRefresh()
                RegisterGeofencesWork.enqueue(context)
                NotificationSchedulerIntentService.enqueueWork(context)
                MissedNotificationWatchdogWorker.schedule(context)
                if (preferences.getBoolean(NaggingForegroundService.PREF_STICKY_NOTIFICATION, false)) {
                    NaggingForegroundService.setKeepAlive(context, true)
                }
            }
            Intent.ACTION_USER_PRESENT -> {
                localBroadcastManager.broadcastRefresh()
            }
        }
    }
}
