package org.tasks.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.todoroo.astrid.activity.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.tasks.R
import org.tasks.data.dao.NotificationDao
import org.tasks.jobs.WorkManager
import org.tasks.preferences.Preferences
import org.tasks.scheduling.NotificationSchedulerIntentService
import timber.log.Timber
import javax.inject.Inject

/**
 * Foreground service that ensures nagging reminders continue ringing until
 * completed or snoozed, optionally maintains a sticky keep-alive notification,
 * and reschedules/restarts if the app is swiped away from recents.
 */
@AndroidEntryPoint
class NaggingForegroundService : Service() {

    @Inject lateinit var notificationDao: NotificationDao
    @Inject lateinit var workManager: WorkManager
    @Inject lateinit var notifier: org.tasks.Notifier
    @Inject lateinit var preferences: Preferences

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var nagLoopJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_KEEP_ALIVE -> {
                if (nagLoopJob?.isActive != true) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_START_NAG -> {
                startAsForeground(isNagging = true)
                startNaggingLoop()
            }
            ACTION_START_KEEP_ALIVE -> {
                startAsForeground(isNagging = false)
            }
            else -> {
                val stickyEnabled = preferences.getBoolean(PREF_STICKY_NOTIFICATION, false)
                if (stickyEnabled) {
                    startAsForeground(isNagging = false)
                } else {
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
        }
        return START_STICKY
    }

    private fun startAsForeground(isNagging: Boolean) {
        ensureChannel()
        val notification = buildForegroundNotification(isNagging)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startNaggingLoop() {
        if (nagLoopJob?.isActive == true) return
        nagLoopJob = serviceScope.launch {
            while (isActive) {
                val active = notificationDao.getAll()
                if (active.isEmpty()) {
                    Timber.d("No active notifications left; stopping nag loop")
                    break
                }
                val intervalMinutes = preferences
                    .getInt(PREF_NAGGING_INTERVAL, 5)
                    .coerceAtLeast(1)
                delay(intervalMinutes * 60_000L)
                val activeNotifications = notificationDao.getAllOrdered()
                if (activeNotifications.isNotEmpty()) {
                    Timber.d("NaggingForegroundService re-ringing ${activeNotifications.size} active reminders")
                    notifier.triggerNotifications(activeNotifications)
                }
            }
            val stickyEnabled = preferences.getBoolean(PREF_STICKY_NOTIFICATION, false)
            if (stickyEnabled) {
                startAsForeground(isNagging = false)
            } else {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        Timber.d("onTaskRemoved: rescheduling alarms and restarting service if needed")
        NotificationSchedulerIntentService.enqueueWork(applicationContext)
        val stickyEnabled = preferences.getBoolean(PREF_STICKY_NOTIFICATION, false)
        if (stickyEnabled || nagLoopJob?.isActive == true) {
            val restartIntent = Intent(applicationContext, NaggingForegroundService::class.java).apply {
                action = if (nagLoopJob?.isActive == true) ACTION_START_NAG else ACTION_START_KEEP_ALIVE
            }
            val pendingIntent = PendingIntent.getService(
                applicationContext,
                REQUEST_RESTART,
                restartIntent,
                PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
            )
            val alarmManager = getSystemService(ALARM_SERVICE) as AlarmManager
            alarmManager.set(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 1000L,
                pendingIntent,
            )
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun ensureChannel() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Background Reminder Service",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Keeps reminder alarms reliable in the background"
                setShowBadge(false)
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(isNagging: Boolean): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_check_white_24dp)
            .setContentTitle(if (isNagging) "Active Reminder" else "Tasks is running")
            .setContentText(
                if (isNagging) "Tap to view or snooze your reminder"
                else "Keeping reminders reliable in background"
            )
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        const val CHANNEL_ID = "tasks_keep_alive"
        const val NOTIFICATION_ID = 9001
        const val PREF_STICKY_NOTIFICATION = "p_sticky_keep_alive_notification"
        const val PREF_NAGGING_INTERVAL = "p_rmd_nagging_interval"
        const val ACTION_START_NAG = "org.tasks.action.START_NAG"
        const val ACTION_START_KEEP_ALIVE = "org.tasks.action.START_KEEP_ALIVE"
        const val ACTION_STOP_KEEP_ALIVE = "org.tasks.action.STOP_KEEP_ALIVE"
        private const val REQUEST_RESTART = 9002

        fun startNagging(context: Context) {
            val intent = Intent(context, NaggingForegroundService::class.java).apply {
                action = ACTION_START_NAG
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun setKeepAlive(context: Context, enabled: Boolean) {
            val intent = Intent(context, NaggingForegroundService::class.java).apply {
                action = if (enabled) ACTION_START_KEEP_ALIVE else ACTION_STOP_KEEP_ALIVE
            }
            if (enabled) {
                ContextCompat.startForegroundService(context, intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
