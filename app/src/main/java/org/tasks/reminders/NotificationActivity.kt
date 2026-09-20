package org.tasks.reminders

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import org.tasks.R
import org.tasks.analytics.Firebase
import org.tasks.compose.pickers.NotificationActionDialog
import org.tasks.data.dao.TaskDao
import org.tasks.extensions.Context.toast
import org.tasks.intents.TaskIntents
import org.tasks.notifications.CancelReason
import org.tasks.notifications.NotificationManager
import org.tasks.service.TaskCompleter
import org.tasks.themes.TasksTheme
import org.tasks.themes.Theme
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActivity : AppCompatActivity() {
    @Inject lateinit var taskDao: TaskDao
    @Inject lateinit var taskCompleter: TaskCompleter
    @Inject lateinit var notificationManager: NotificationManager
    @Inject lateinit var firebase: Firebase
    @Inject lateinit var theme: Theme

    private var taskId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intent = intent
        taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TITLE)
        val readOnly = intent.getBooleanExtra(EXTRA_READ_ONLY, false)

        setContent {
            TasksTheme(
                theme = theme.themeBase.index,
                primary = theme.themeColor.primaryColor,
            ) {
                var visible by remember { mutableStateOf(true) }
                NotificationActionDialog(
                    visible = visible,
                    title = title,
                    readOnly = readOnly,
                    onComplete = {
                        visible = false
                        complete()
                    },
                    onSnooze = {
                        visible = false
                        snooze()
                    },
                    onEdit = {
                        visible = false
                        edit()
                    },
                    onDismiss = {
                        dismiss()
                    },
                )
            }
        }
    }

    private fun dismiss() {
        firebase.logEvent(R.string.event_notification, R.string.param_type to "dismiss")
        finish()
    }

    private fun edit() {
        firebase.logEvent(R.string.event_notification, R.string.param_type to "edit")
        lifecycleScope.launch {
            taskDao.fetch(taskId)
                ?.let {
                    startActivity(
                        TaskIntents.getEditTaskIntent(this@NotificationActivity, null, it)
                    )
                }
                ?: Timber.e("Failed to find task $taskId")
            finish()
        }
    }

    private fun snooze() {
        firebase.logEvent(R.string.event_notification, R.string.param_type to "snooze")
        finish()
        startActivity(SnoozeActivity.newIntent(this, taskId))
    }

    private fun complete() {
        firebase.logEvent(R.string.event_notification, R.string.param_type to "complete")
        toast(R.string.task_completed, duration = Toast.LENGTH_SHORT)
        lifecycleScope.launch(NonCancellable) {
            notificationManager.cancel(taskId, CancelReason.COMPLETE)
            taskCompleter.setComplete(taskId)
            firebase.completeTask("notification")
        }
        finish()
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_READ_ONLY = "extra_read_only"
        const val EXTRA_COMPLETE_LABEL = "extra_complete_label"
        const val EXTRA_SNOOZE_LABEL = "extra_snooze_label"

        fun newIntent(context: Context?, title: String?, id: Long, readOnly: Boolean): Intent {
            val intent = Intent(context, NotificationActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra(EXTRA_TASK_ID, id)
            intent.putExtra(EXTRA_TITLE, title)
            intent.putExtra(EXTRA_READ_ONLY, readOnly)
            return intent
        }
    }
}
