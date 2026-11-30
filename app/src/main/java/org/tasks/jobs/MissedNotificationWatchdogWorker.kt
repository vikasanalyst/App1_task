package org.tasks.jobs

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager as AndroidWorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import org.tasks.analytics.Firebase
import org.tasks.data.dao.NotificationDao
import org.tasks.injection.BaseWorker
import org.tasks.scheduling.NotificationSchedulerIntentService
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * Periodic WorkManager watchdog that verifies scheduled/active notifications
 * have not been dropped by the OS and re-triggers notification scheduling.
 */
@HiltWorker
class MissedNotificationWatchdogWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    firebase: Firebase,
    private val notificationDao: NotificationDao,
    private val workManager: WorkManager,
) : BaseWorker(context, workerParams, firebase) {

    override suspend fun run(): Result {
        Timber.d("MissedNotificationWatchdogWorker running")
        NotificationSchedulerIntentService.enqueueWork(context, false)
        if (notificationDao.getAll().isNotEmpty()) {
            workManager.triggerNotifications()
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "missed_notification_watchdog"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<MissedNotificationWatchdogWorker>(
                15,
                TimeUnit.MINUTES,
            ).build()
            AndroidWorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}
