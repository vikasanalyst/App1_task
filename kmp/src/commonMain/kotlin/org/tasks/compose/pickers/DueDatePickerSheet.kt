package org.tasks.compose.pickers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.tasks.data.entity.Task
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import org.tasks.time.ONE_HOUR
import org.tasks.time.ONE_MINUTE
import org.tasks.time.millisOfDay
import org.tasks.time.startOfDay
import org.tasks.time.startOfMinute
import org.tasks.time.withMillisOfDay
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueDatePickerSheet(
    initialDay: Long,
    initialTime: Int,
    is24Hour: Boolean,
    autoClose: Boolean = false,
    showNoDate: Boolean = true,
    showNoTime: Boolean = true,
    times: QuickPickTimes = QuickPickTimes(),
    initialDateInputMode: Boolean = false,
    onDateInputModeChange: (Boolean) -> Unit = {},
    initialTimeInputMode: Boolean = false,
    onTimeInputModeChange: (Boolean) -> Unit = {},
    onSelected: (day: Long, time: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = remember { currentTimeMillis().startOfDay() }
    val nowTime = remember { currentTimeMillis().startOfMinute().millisOfDay + TIME_MARKER }
    val effectiveDay = if (initialDay == NO_DAY) today else initialDay
    val effectiveTime = if (initialDay == NO_DAY && initialTime <= NO_TIME) nowTime else initialDueTime(initialTime)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dismiss = rememberDismissWithAnimation(sheetState)
    var selectedTab by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = { dismiss(onDismiss) },
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Remind in") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Date & Time") },
                )
            }

            if (selectedTab == 0) {
                var showCustom by remember { mutableStateOf(false) }
                var customValue by remember { mutableStateOf("10") }
                var isHours by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val offsets = listOf(
                        "In 15 minutes" to 15 * ONE_MINUTE,
                        "In 30 minutes" to 30 * ONE_MINUTE,
                        "In 1 hour" to ONE_HOUR,
                        "In 2 hours" to 2 * ONE_HOUR,
                        "In 3 hours" to 3 * ONE_HOUR,
                    )
                    offsets.forEach { (label, offsetMs) ->
                        FilledTonalButton(
                            onClick = {
                                val target = (currentTimeMillis() + offsetMs).startOfMinute()
                                dismiss {
                                    onSelected(target.startOfDay(), target.millisOfDay + TIME_MARKER)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(label)
                        }
                    }

                    OutlinedButton(
                        onClick = { showCustom = !showCustom },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(if (showCustom) "Hide custom" else "Custom minutes / hours...")
                    }

                    if (showCustom) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = customValue,
                                onValueChange = { input ->
                                    customValue = input.filter { it.isDigit() }.take(4)
                                },
                                label = { Text("Amount") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            FilterChip(
                                selected = !isHours,
                                onClick = { isHours = false },
                                label = { Text("Min") },
                            )
                            FilterChip(
                                selected = isHours,
                                onClick = { isHours = true },
                                label = { Text("Hr") },
                            )
                            Button(
                                onClick = {
                                    val amount = customValue.toLongOrNull()?.coerceAtLeast(1L) ?: 1L
                                    val offsetMs = amount * if (isHours) ONE_HOUR else ONE_MINUTE
                                    val target = (currentTimeMillis() + offsetMs).startOfMinute()
                                    dismiss {
                                        onSelected(target.startOfDay(), target.millisOfDay + TIME_MARKER)
                                    }
                                }
                            ) {
                                Text("Set")
                            }
                        }
                    }

                    if (showNoDate) {
                        OutlinedButton(
                            onClick = {
                                dismiss { onSelected(NO_DAY, NO_TIME) }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("No date & time")
                        }
                    }
                }
            } else {
                var selectedDay by remember { mutableStateOf(effectiveDay) }
                var showCalendarDialog by remember { mutableStateOf(false) }

                val currentMillis = if (effectiveTime > NO_TIME) effectiveTime else nowTime
                val totalMinutes = (currentMillis / ONE_MINUTE).toInt()
                val timePickerState = rememberTimePickerState(
                    initialHour = (totalMinutes / 60) % 24,
                    initialMinute = totalMinutes % 60,
                    is24Hour = is24Hour,
                )

                val formattedDate = remember(selectedDay) {
                    DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(selectedDay))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    OutlinedButton(
                        onClick = { showCalendarDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Date: $formattedDate")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TimePicker(state = timePickerState)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        if (showNoTime) {
                            TextButton(
                                onClick = {
                                    dismiss { onSelected(selectedDay, NO_TIME) }
                                }
                            ) {
                                Text("No time")
                            }
                        }
                        TextButton(onClick = { dismiss(onDismiss) }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val time = (timePickerState.hour * 60 + timePickerState.minute) * ONE_MINUTE.toInt() + TIME_MARKER
                                dismiss { onSelected(selectedDay, time) }
                            }
                        ) {
                            Text("OK")
                        }
                    }
                }

                if (showCalendarDialog) {
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = selectedDay,
                        initialDisplayMode = DisplayMode.Picker,
                    )
                    DatePickerDialog(
                        onDismissRequest = { showCalendarDialog = false },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    datePickerState.selectedDateMillis?.startOfDay()?.let {
                                        selectedDay = it
                                    }
                                    showCalendarDialog = false
                                }
                            ) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCalendarDialog = false }) {
                                Text("Cancel")
                            }
                        },
                    ) {
                        DatePicker(
                            state = datePickerState,
                            showModeToggle = false,
                        )
                    }
                }
            }
        }
    }
}

internal fun initialDueTime(time: Int): Int =
    time.takeIf { it == MULTIPLE_TIMES || Task.hasDueTime(it.toLong()) } ?: NO_TIME

internal fun dayForAppliedTime(selectedDay: Long, today: Long, millisOfDay: Int): Long =
    if (selectedDay == NO_DAY && millisOfDay > NO_TIME) dayForNewTime(today, millisOfDay) else selectedDay

fun dueDateFromSelection(day: Long, time: Int): Long = when {
    day == NO_DAY -> 0L
    time <= NO_TIME -> day
    else -> day.withMillisOfDay(time)
}

fun dueDateToSelection(dueDate: Long): Pair<Long, Int> =
    (if (dueDate > 0) dueDate.startOfDay() else NO_DAY) to dueDate.millisOfDay

fun alarmToSelection(timestamp: Long): Pair<Long, Int> =
    if (timestamp > 0) {
        timestamp.startOfDay() to timestamp.startOfMinute().millisOfDay + TIME_MARKER
    } else {
        NO_DAY to NO_TIME
    }

fun alarmFromSelection(day: Long, time: Int): Long =
    dueDateFromSelection(day, time).takeIf { it > 0 }?.startOfMinute() ?: 0L
