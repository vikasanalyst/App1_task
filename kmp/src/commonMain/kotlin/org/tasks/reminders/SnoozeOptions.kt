package org.tasks.reminders

import org.jetbrains.compose.resources.StringResource
import org.tasks.compose.pickers.QuickPickTimes
import org.tasks.time.DateTimeUtils2.currentTimeMillis
import org.tasks.time.ONE_HOUR
import org.tasks.time.ONE_MINUTE
import org.tasks.time.plusDays
import org.tasks.time.startOfMinute
import org.tasks.time.withMillisOfDay
import tasks.kmp.generated.resources.Res
import tasks.kmp.generated.resources.date_shortcut_afternoon
import tasks.kmp.generated.resources.date_shortcut_evening
import tasks.kmp.generated.resources.date_shortcut_hour
import tasks.kmp.generated.resources.date_shortcut_morning
import tasks.kmp.generated.resources.date_shortcut_night
import tasks.kmp.generated.resources.date_shortcut_tomorrow_afternoon
import tasks.kmp.generated.resources.date_shortcut_tomorrow_evening
import tasks.kmp.generated.resources.date_shortcut_tomorrow_morning
import tasks.kmp.generated.resources.date_shortcut_tomorrow_night
import tasks.kmp.generated.resources.snooze_option_10_min
import tasks.kmp.generated.resources.snooze_option_15_min
import tasks.kmp.generated.resources.snooze_option_30_min
import tasks.kmp.generated.resources.snooze_option_45_min
import tasks.kmp.generated.resources.snooze_option_1_hour
import tasks.kmp.generated.resources.snooze_option_2_hours

import tasks.kmp.generated.resources.none_option
import tasks.kmp.generated.resources.snooze_dialog_option

data class SnoozeOption(
    val label: StringResource,
    val timestamp: Long,
)

private const val CUTOFF_MINUTES = 75

const val SNOOZE_KEY_10M = "10m"
const val SNOOZE_KEY_15M = "15m"
const val SNOOZE_KEY_30M = "30m"
const val SNOOZE_KEY_45M = "45m"
const val SNOOZE_KEY_1H = "1h"
const val SNOOZE_KEY_2H = "2h"
const val SNOOZE_KEY_MORNING = "morning"
const val SNOOZE_KEY_AFTERNOON = "afternoon"
const val SNOOZE_KEY_EVENING = "evening"
const val SNOOZE_KEY_NIGHT = "night"
// Legacy keys for backwards compatibility
const val SNOOZE_KEY_TOMORROW_MORNING = "tomorrow_morning"
const val SNOOZE_KEY_TOMORROW_AFTERNOON = "tomorrow_afternoon"

const val NOTIFICATION_ACTION_KEY_NONE = "none"
const val NOTIFICATION_ACTION_KEY_SNOOZE_DIALOG = "snooze_dialog"
const val DEFAULT_NOTIFICATION_ACTION_2 = SNOOZE_KEY_15M
const val DEFAULT_NOTIFICATION_ACTION_3 = SNOOZE_KEY_1H

data class SnoozeOptionDefinition(
    val key: String,
    val label: StringResource,
)

val ALL_SNOOZE_OPTION_DEFINITIONS = listOf(
    SnoozeOptionDefinition(SNOOZE_KEY_10M, Res.string.snooze_option_10_min),
    SnoozeOptionDefinition(SNOOZE_KEY_15M, Res.string.snooze_option_15_min),
    SnoozeOptionDefinition(SNOOZE_KEY_30M, Res.string.snooze_option_30_min),
    SnoozeOptionDefinition(SNOOZE_KEY_45M, Res.string.snooze_option_45_min),
    SnoozeOptionDefinition(SNOOZE_KEY_1H, Res.string.snooze_option_1_hour),
    SnoozeOptionDefinition(SNOOZE_KEY_2H, Res.string.snooze_option_2_hours),
    SnoozeOptionDefinition(SNOOZE_KEY_MORNING, Res.string.date_shortcut_morning),
    SnoozeOptionDefinition(SNOOZE_KEY_AFTERNOON, Res.string.date_shortcut_afternoon),
    SnoozeOptionDefinition(SNOOZE_KEY_EVENING, Res.string.date_shortcut_evening),
    SnoozeOptionDefinition(SNOOZE_KEY_NIGHT, Res.string.date_shortcut_night),
)

val ALL_NOTIFICATION_ACTION_DEFINITIONS = listOf(
    SnoozeOptionDefinition(SNOOZE_KEY_10M, Res.string.snooze_option_10_min),
    SnoozeOptionDefinition(SNOOZE_KEY_15M, Res.string.snooze_option_15_min),
    SnoozeOptionDefinition(SNOOZE_KEY_30M, Res.string.snooze_option_30_min),
    SnoozeOptionDefinition(SNOOZE_KEY_45M, Res.string.snooze_option_45_min),
    SnoozeOptionDefinition(SNOOZE_KEY_1H, Res.string.snooze_option_1_hour),
    SnoozeOptionDefinition(SNOOZE_KEY_2H, Res.string.snooze_option_2_hours),
    SnoozeOptionDefinition(SNOOZE_KEY_MORNING, Res.string.date_shortcut_morning),
    SnoozeOptionDefinition(SNOOZE_KEY_AFTERNOON, Res.string.date_shortcut_afternoon),
    SnoozeOptionDefinition(SNOOZE_KEY_EVENING, Res.string.date_shortcut_evening),
    SnoozeOptionDefinition(SNOOZE_KEY_NIGHT, Res.string.date_shortcut_night),
    SnoozeOptionDefinition(NOTIFICATION_ACTION_KEY_SNOOZE_DIALOG, Res.string.snooze_dialog_option),
    SnoozeOptionDefinition(NOTIFICATION_ACTION_KEY_NONE, Res.string.none_option),
)

fun notificationActionLabelResource(key: String): StringResource =
    ALL_NOTIFICATION_ACTION_DEFINITIONS.firstOrNull { it.key == key }?.label ?: Res.string.none_option

fun notificationActionButtonLabel(key: String): String = when (key) {
    SNOOZE_KEY_10M -> "+10min"
    SNOOZE_KEY_15M -> "+15min"
    SNOOZE_KEY_30M -> "+30min"
    SNOOZE_KEY_45M -> "+45min"
    SNOOZE_KEY_1H -> "+1hr"
    SNOOZE_KEY_2H -> "+2hr"
    SNOOZE_KEY_MORNING -> "Morning"
    SNOOZE_KEY_AFTERNOON -> "Afternoon"
    SNOOZE_KEY_EVENING -> "Evening"
    SNOOZE_KEY_NIGHT -> "Night"
    NOTIFICATION_ACTION_KEY_SNOOZE_DIALOG -> "Snooze"
    else -> ""
}

fun resolveNotificationAction(
    key: String,
    times: QuickPickTimes,
    now: Long = currentTimeMillis(),
): SnoozeOption? {
    val morning = now.withMillisOfDay(times.morning)
    val afternoon = now.withMillisOfDay(times.afternoon)
    val evening = now.withMillisOfDay(times.evening)
    val night = now.withMillisOfDay(times.night)
    val cutoff = now + CUTOFF_MINUTES * ONE_MINUTE

    fun morningOption(): SnoozeOption =
        if (morning > cutoff) SnoozeOption(Res.string.date_shortcut_morning, morning)
        else SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1))

    fun afternoonOption(): SnoozeOption =
        if (afternoon > cutoff) SnoozeOption(Res.string.date_shortcut_afternoon, afternoon)
        else SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1))

    fun eveningOption(): SnoozeOption =
        if (evening > cutoff) SnoozeOption(Res.string.date_shortcut_evening, evening)
        else SnoozeOption(Res.string.date_shortcut_tomorrow_evening, evening.plusDays(1))

    fun nightOption(): SnoozeOption =
        if (night > cutoff) SnoozeOption(Res.string.date_shortcut_night, night)
        else SnoozeOption(Res.string.date_shortcut_tomorrow_night, night.plusDays(1))

    return when (key) {
        SNOOZE_KEY_10M -> SnoozeOption(Res.string.snooze_option_10_min, (now + 10 * ONE_MINUTE).startOfMinute())
        SNOOZE_KEY_15M -> SnoozeOption(Res.string.snooze_option_15_min, (now + 15 * ONE_MINUTE).startOfMinute())
        SNOOZE_KEY_30M -> SnoozeOption(Res.string.snooze_option_30_min, (now + 30 * ONE_MINUTE).startOfMinute())
        SNOOZE_KEY_45M -> SnoozeOption(Res.string.snooze_option_45_min, (now + 45 * ONE_MINUTE).startOfMinute())
        SNOOZE_KEY_1H -> SnoozeOption(Res.string.snooze_option_1_hour, (now + ONE_HOUR).startOfMinute())
        SNOOZE_KEY_2H -> SnoozeOption(Res.string.snooze_option_2_hours, (now + 2 * ONE_HOUR).startOfMinute())
        SNOOZE_KEY_MORNING, SNOOZE_KEY_TOMORROW_MORNING -> morningOption()
        SNOOZE_KEY_AFTERNOON, SNOOZE_KEY_TOMORROW_AFTERNOON -> afternoonOption()
        SNOOZE_KEY_EVENING -> eveningOption()
        SNOOZE_KEY_NIGHT -> nightOption()
        else -> null
    }
}

fun parseSnoozeOptionKeys(config: String?): List<String> {
    if (config.isNullOrBlank()) {
        return listOf(
            SNOOZE_KEY_15M,
            SNOOZE_KEY_30M,
            SNOOZE_KEY_1H,
            SNOOZE_KEY_MORNING,
            SNOOZE_KEY_AFTERNOON,
            SNOOZE_KEY_EVENING,
            SNOOZE_KEY_NIGHT,
        )
    }
    return config.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { key ->
            // Map legacy tomorrow keys to dynamic slot keys
            when (key) {
                SNOOZE_KEY_TOMORROW_MORNING -> SNOOZE_KEY_MORNING
                SNOOZE_KEY_TOMORROW_AFTERNOON -> SNOOZE_KEY_AFTERNOON
                else -> key
            }
        }
        .distinct()
}

fun snoozeOptions(
    times: QuickPickTimes,
    now: Long = currentTimeMillis(),
    configuredKeys: List<String>? = null,
): List<SnoozeOption> {
    val morning = now.withMillisOfDay(times.morning)
    val afternoon = now.withMillisOfDay(times.afternoon)
    val evening = now.withMillisOfDay(times.evening)
    val night = now.withMillisOfDay(times.night)
    val cutoff = now + CUTOFF_MINUTES * ONE_MINUTE

    fun morningOption(): SnoozeOption =
        if (morning > cutoff) {
            SnoozeOption(Res.string.date_shortcut_morning, morning)
        } else {
            SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1))
        }

    fun afternoonOption(): SnoozeOption =
        if (afternoon > cutoff) {
            SnoozeOption(Res.string.date_shortcut_afternoon, afternoon)
        } else {
            SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1))
        }

    fun eveningOption(): SnoozeOption =
        if (evening > cutoff) {
            SnoozeOption(Res.string.date_shortcut_evening, evening)
        } else {
            SnoozeOption(Res.string.date_shortcut_tomorrow_evening, evening.plusDays(1))
        }

    fun nightOption(): SnoozeOption =
        if (night > cutoff) {
            SnoozeOption(Res.string.date_shortcut_night, night)
        } else {
            SnoozeOption(Res.string.date_shortcut_tomorrow_night, night.plusDays(1))
        }

    if (configuredKeys != null) {
        return configuredKeys.mapNotNull { key ->
            when (key) {
                SNOOZE_KEY_10M -> SnoozeOption(Res.string.snooze_option_10_min, (now + 10 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_15M -> SnoozeOption(Res.string.snooze_option_15_min, (now + 15 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_30M -> SnoozeOption(Res.string.snooze_option_30_min, (now + 30 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_45M -> SnoozeOption(Res.string.snooze_option_45_min, (now + 45 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_1H -> SnoozeOption(Res.string.snooze_option_1_hour, (now + ONE_HOUR).startOfMinute())
                SNOOZE_KEY_2H -> SnoozeOption(Res.string.snooze_option_2_hours, (now + 2 * ONE_HOUR).startOfMinute())
                SNOOZE_KEY_MORNING, SNOOZE_KEY_TOMORROW_MORNING -> morningOption()
                SNOOZE_KEY_AFTERNOON, SNOOZE_KEY_TOMORROW_AFTERNOON -> afternoonOption()
                SNOOZE_KEY_EVENING -> eveningOption()
                SNOOZE_KEY_NIGHT -> nightOption()
                else -> null
            }
        }.sortedBy { it.timestamp }
    }

    return listOf(
        SnoozeOption(Res.string.date_shortcut_hour, (now + ONE_HOUR).startOfMinute()),
        morningOption(),
        afternoonOption(),
        eveningOption(),
        nightOption(),
    ).sortedBy { it.timestamp }
}
