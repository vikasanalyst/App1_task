package org.tasks.compose.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.tasks.compose.edit.ringModeString
import org.tasks.compose.pickers.RING_FIVE_TIMES
import org.tasks.compose.pickers.RING_NONSTOP
import org.tasks.compose.pickers.RING_ONCE
import org.tasks.data.entity.Task
import org.tasks.preferences.TaskDefaultSettings
import tasks.kmp.generated.resources.EPr_default_reminders_mode_title
import tasks.kmp.generated.resources.EPr_default_reminders_title
import tasks.kmp.generated.resources.Res
import tasks.kmp.generated.resources.TEA_control_reminders
import tasks.kmp.generated.resources.TEA_control_repeat
import tasks.kmp.generated.resources.day_after_tomorrow
import tasks.kmp.generated.resources.default_calendar
import tasks.kmp.generated.resources.default_due_date
import tasks.kmp.generated.resources.default_list
import tasks.kmp.generated.resources.default_recurrence
import tasks.kmp.generated.resources.due_date
import tasks.kmp.generated.resources.google_tasks_add_to_top
import tasks.kmp.generated.resources.next_week
import tasks.kmp.generated.resources.no_due_date
import tasks.kmp.generated.resources.repeat_type_completion_capitalized
import tasks.kmp.generated.resources.repeats_from
import tasks.kmp.generated.resources.today
import tasks.kmp.generated.resources.tomorrow

val DueDateOptions: List<Pair<Int, StringResource>> = listOf(
    Task.URGENCY_NONE to Res.string.no_due_date,
    Task.URGENCY_TODAY to Res.string.today,
    Task.URGENCY_TOMORROW to Res.string.tomorrow,
    Task.URGENCY_DAY_AFTER to Res.string.day_after_tomorrow,
    Task.URGENCY_NEXT_WEEK to Res.string.next_week,
)

val RepeatFromOptions: List<Pair<Int, StringResource>> = listOf(
    Task.RepeatFrom.DUE_DATE to Res.string.due_date,
    Task.RepeatFrom.COMPLETION_DATE to Res.string.repeat_type_completion_capitalized,
)

val RingModeOptions: List<Pair<Int, StringResource>> = listOf(
    0 to ringModeString(RING_ONCE),
    Task.NOTIFY_MODE_FIVE to ringModeString(RING_FIVE_TIMES),
    Task.NOTIFY_MODE_NONSTOP to ringModeString(RING_NONSTOP),
)

@Composable
private fun List<Pair<Int, StringResource>>.label(value: Int): String =
    stringResource(firstOrNull { it.first == value }?.second ?: first().second)

@Composable
fun TaskDefaultsScreen(
    settings: TaskDefaultSettings,
    defaultListName: String,
    calendarName: String,
    recurrenceSummary: String,
    remindersSummary: String,
    showCalendar: Boolean,
    showRingMode: Boolean,
    onAddToTop: (Boolean) -> Unit,
    onDefaultList: () -> Unit,
    onDueDate: () -> Unit,
    onCalendar: () -> Unit,
    onRecurrence: () -> Unit,
    onReminders: () -> Unit,
    onRemindersMode: () -> Unit,
    bottomInsets: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(SettingsContentPadding))

        SettingsItemCard(modifier = Modifier.padding(horizontal = SettingsContentPadding)) {
            SwitchPreferenceRow(
                title = stringResource(Res.string.google_tasks_add_to_top),
                icon = Icons.Outlined.VerticalAlignTop,
                checked = settings.addTasksToTop,
                onCheckedChange = onAddToTop,
            )
        }

        Spacer(modifier = Modifier.height(SettingsContentPadding))

        CardGroup(
            listOfNotNull(
                DefaultRow.LIST,
                DefaultRow.DUE_DATE,
                DefaultRow.CALENDAR.takeIf { showCalendar },
            )
        ) { row ->
            when (row) {
                DefaultRow.LIST ->
                    PreferenceRow(
                        title = stringResource(Res.string.default_list),
                        icon = Icons.AutoMirrored.Outlined.List,
                        summary = defaultListName,
                        onClick = onDefaultList,
                    )
                DefaultRow.DUE_DATE ->
                    PreferenceRow(
                        title = stringResource(Res.string.default_due_date),
                        icon = Icons.Outlined.Schedule,
                        summary = DueDateOptions.label(settings.defaultDueDate),
                        onClick = onDueDate,
                    )
                DefaultRow.CALENDAR ->
                    PreferenceRow(
                        title = stringResource(Res.string.default_calendar),
                        icon = Icons.Outlined.Event,
                        summary = calendarName,
                        onClick = onCalendar,
                    )
            }
        }

        SectionHeader(
            stringResource(Res.string.TEA_control_reminders),
            modifier = Modifier.padding(horizontal = SettingsContentPadding),
        )
        CardGroup(
            listOfNotNull(
                ReminderRow.REMINDERS,
                ReminderRow.RING_MODE.takeIf { showRingMode },
            )
        ) { row ->
            when (row) {
                ReminderRow.REMINDERS ->
                    PreferenceRow(
                        title = stringResource(Res.string.EPr_default_reminders_title),
                        icon = Icons.Outlined.Notifications,
                        summary = remindersSummary,
                        summaryMaxLines = Int.MAX_VALUE,
                        onClick = onReminders,
                    )
                ReminderRow.RING_MODE ->
                    PreferenceRow(
                        title = stringResource(Res.string.EPr_default_reminders_mode_title),
                        summary = RingModeOptions.label(settings.defaultRingMode),
                        onClick = onRemindersMode,
                    )
            }
        }

        SectionHeader(
            stringResource(Res.string.TEA_control_repeat),
            modifier = Modifier.padding(horizontal = SettingsContentPadding),
        )
        CardGroup(listOf(RecurrenceRow.RECURRENCE)) { row ->
            when (row) {
                RecurrenceRow.RECURRENCE ->
                    PreferenceRow(
                        title = stringResource(Res.string.default_recurrence),
                        icon = Icons.Outlined.Repeat,
                        summary = recurrenceSummary,
                        onClick = onRecurrence,
                    )
                else -> {}
            }
        }

        Spacer(modifier = Modifier.height(SettingsContentPadding))
        bottomInsets()
    }
}

private enum class DefaultRow {
    LIST,
    DUE_DATE,
    CALENDAR,
}

private enum class ReminderRow {
    REMINDERS,
    RING_MODE,
}

private enum class RecurrenceRow {
    RECURRENCE,
    REPEAT_FROM,
}

@Composable
private fun <T : Any> CardGroup(rows: List<T>, row: @Composable (T) -> Unit) {
    if (rows.isEmpty()) return
    Column(
        modifier = Modifier.padding(horizontal = SettingsContentPadding),
        verticalArrangement = Arrangement.spacedBy(SettingsCardGap),
    ) {
        rows.forEachIndexed { index, item ->
            key(item) {
                SettingsItemCard(position = CardPosition.forIndex(index, rows.size)) {
                    row(item)
                }
            }
        }
    }
}

@Composable
fun ListPreferenceDialog(
    title: String,
    options: List<Pair<Int, StringResource>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = value == selected,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelect(value)
                                    onDismiss()
                                },
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = value == selected,
                            onClick = null,
                        )
                        Text(
                            text = stringResource(label),
                            modifier = Modifier.padding(start = 8.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        },
        confirmButton = {},
    )
}
