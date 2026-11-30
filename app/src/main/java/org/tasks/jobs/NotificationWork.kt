package org.tasks.jobs

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.todoroo.astrid.alarms.AlarmService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.tasks.Notifier
import org.tasks.R
import org.tasks.analytics.Firebase
import org.tasks.date.DateTimeUtils.toDateTime
import org.tasks.data.dao.NotificationDao
import org.tasks.notifications.NotificationManager
import org.tasks.preferences.Preferences
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import timber.log.Timber

@HiltWorker
class NotificationWork @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    firebase: Firebase,
    private val workManager: WorkManager,
    private val alarmService: AlarmService,
    private val notifier: Notifier,
    private val notificationDao: NotificationDao,
    private val preferences: Preferences,
) : RepeatingWorker(context, workerParams, firebase) {
    private var nextAlarm: Long = 0

    override suspend fun run(): Result {
        nextAlarm = alarmService.triggerAlarms {
            notifier.triggerNotifications(it)
        }
        if (preferences.getBoolean(R.string.p_rmd_persistent, true)) {
            val activeNotifications = notificationDao.getAllOrdered()
            if (activeNotifications.isNotEmpty()) {
                notifier.triggerNotifications(activeNotifications)
            }
        }
        return Result.success()
    }

    override suspend fun scheduleNext() {
        val intervalMs = preferences.swipeToSnoozeIntervalMS().takeIf { it > 0 } ?: 60_000L
        val activeNotifications = notificationDao.getAll()
        val nagAlarm = if (activeNotifications.isNotEmpty()) {
            currentTimeMillis() + intervalMs
        } else {
            0L
        }

        val targetAlarm = when {
            nextAlarm > 0 && nagAlarm > 0 -> minOf(nextAlarm, nagAlarm)
            nextAlarm > 0 -> nextAlarm
            nagAlarm > 0 -> nagAlarm
            else -> 0L
        }

        if (targetAlarm > 0) {
            Timber.d("targetAlarm=${targetAlarm.toDateTime()} (nextAlarm=${nextAlarm.toDateTime()}, nagAlarm=${nagAlarm.toDateTime()}, activeCount=${activeNotifications.size})")
            workManager.scheduleNotification(targetAlarm)
        }
    }

    // Foreground service for Android 11 and below
    override fun getForegroundInfo() = ForegroundInfo(
        -1,
        NotificationCompat.Builder(context, NotificationManager.NOTIFICATION_CHANNEL_MISCELLANEOUS)
            .setSound(null)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSmallIcon(R.drawable.ic_check_white_24dp)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(context.getString(R.string.building_notifications))
            .build()
    )
}
