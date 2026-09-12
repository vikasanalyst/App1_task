package org.tasks.compose.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.tasks.data.entity.Alarm
import org.tasks.reminders.alarmText
import org.tasks.viewmodel.TaskDefaultsViewModel
import org.tasks.viewmodel.TaskDefaultsViewModel.ListPickerTarget
import tasks.kmp.generated.resources.EPr_default_reminders_mode_title
import tasks.kmp.generated.resources.Res
import tasks.kmp.generated.resources.default_due_date
import tasks.kmp.generated.resources.no_reminders
import tasks.kmp.generated.resources.repeats_from

@Composable
fun TaskDefaultsContent(
    viewModel: TaskDefaultsViewModel,
    is24HourFormat: Boolean,
    onDefaultList: () -> Unit,
    onCalendar: () -> Unit,
    onRecurrence: () -> Unit,
    onReminders: () -> Unit,
    bottomInsets: @Composable () -> Unit = {},
) {
    if (!viewModel.loaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }
    val settings = viewModel.settings
    TaskDefaultsScreen(
        settings = settings,
        defaultListName = viewModel.defaultListName,
        calendarName = viewModel.calendarName,
        recurrenceSummary = viewModel.recurrenceSummary,
        remindersSummary = remindersSummary(settings.defaultAlarms, is24HourFormat),
        showCalendar = viewModel.showCalendar,
        showRingMode = viewModel.showRingMode,
        onAddToTop = { viewModel.updateAddToTop(it) },
        onDefaultList = onDefaultList,
        onDueDate = { viewModel.openListPicker(ListPickerTarget.DUE_DATE) },
        onCalendar = onCalendar,
        onRecurrence = onRecurrence,
        onReminders = onReminders,
        onRemindersMode = { viewModel.openListPicker(ListPickerTarget.RING_MODE) },
        bottomInsets = bottomInsets,
    )

    viewModel.listPickerTarget?.let { target ->
        key(target) {
            ListPreferenceDialog(
                title = stringResource(target.title),
                options = target.options,
                selected = viewModel.listPickerValue(target),
                onSelect = { viewModel.setListPickerValue(target, it) },
                onDismiss = { viewModel.dismissListPicker() },
            )
        }
    }
}

@Composable
private fun remindersSummary(alarms: List<Alarm>, is24HourFormat: Boolean): String {
    if (alarms.isEmpty()) {
        return stringResource(Res.string.no_reminders)
    }
    return alarms
        .map { alarmText(it, is24HourFormat).replace("\n", ", ") }
        .joinToString("\n")
}

private val ListPickerTarget.title: StringResource
    get() = when (this) {
        ListPickerTarget.PRIORITY -> error("Removed")
        ListPickerTarget.START_DATE -> error("Removed")
        ListPickerTarget.DUE_DATE -> Res.string.default_due_date
        ListPickerTarget.REPEAT_FROM -> Res.string.repeats_from
        ListPickerTarget.RING_MODE -> Res.string.EPr_default_reminders_mode_title
        ListPickerTarget.LOCATION_REMINDER -> error("Removed")
        ListPickerTarget.LOCATION_UPDATE_INTERVAL -> error("Removed")
    }

private val ListPickerTarget.options: List<Pair<Int, StringResource>>
    get() = when (this) {
        ListPickerTarget.PRIORITY -> emptyList()
        ListPickerTarget.START_DATE -> emptyList()
        ListPickerTarget.DUE_DATE -> DueDateOptions
        ListPickerTarget.REPEAT_FROM -> RepeatFromOptions
        ListPickerTarget.RING_MODE -> RingModeOptions
        ListPickerTarget.LOCATION_REMINDER -> emptyList()
        ListPickerTarget.LOCATION_UPDATE_INTERVAL -> emptyList()
    }
