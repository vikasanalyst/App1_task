package org.tasks.compose.chips

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import org.tasks.kmp.org.tasks.time.DateFormatter
import org.tasks.themes.TasksIcons
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import org.tasks.time.ONE_DAY
import org.tasks.time.ONE_HOUR
import org.tasks.time.ONE_MINUTE
import org.tasks.time.startOfDay

@Composable
fun SnoozeChip(
    snoozeTime: Long,
    dateFormatter: DateFormatter?,
    onClick: () -> Unit,
) {
    val text by remember(snoozeTime, dateFormatter) {
        derivedStateOf {
            val now = currentTimeMillis()
            val diff = snoozeTime - now
            val relativeInterval = when {
                diff <= 0 -> "now"
                diff < ONE_MINUTE -> "<1m"
                diff < ONE_HOUR -> "${diff / ONE_MINUTE}m"
                diff < ONE_DAY -> "${diff / ONE_HOUR}h"
                else -> "${diff / ONE_DAY}d"
            }
            val formattedTime = if (dateFormatter != null) {
                if (now.startOfDay() == snoozeTime.startOfDay()) {
                    dateFormatter.time(snoozeTime)
                } else {
                    "${dateFormatter.relativeDay(snoozeTime, org.tasks.kmp.org.tasks.time.DateStyle.SHORT)} ${dateFormatter.time(snoozeTime)}"
                }
            } else {
                ""
            }

            if (formattedTime.isNotBlank()) {
                "Snoozed · in $relativeInterval ($formattedTime)"
            } else {
                "Snoozed · in $relativeInterval"
            }
        }
    }

    Chip(
        icon = TasksIcons.SNOOZE,
        text = text,
        color = Color(0xFFEF6C00), // Amber / Pumpkin distinct tone
        onClick = onClick,
    )
}
