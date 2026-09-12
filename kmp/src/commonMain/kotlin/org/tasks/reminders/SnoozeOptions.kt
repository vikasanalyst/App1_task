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
const val SNOOZE_KEY_EVENING = "evening"
const val SNOOZE_KEY_NIGHT = "night"
const val SNOOZE_KEY_TOMORROW_MORNING = "tomorrow_morning"
const val SNOOZE_KEY_TOMORROW_AFTERNOON = "tomorrow_afternoon"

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
    SnoozeOptionDefinition(SNOOZE_KEY_EVENING, Res.string.date_shortcut_evening),
    SnoozeOptionDefinition(SNOOZE_KEY_NIGHT, Res.string.date_shortcut_night),
    SnoozeOptionDefinition(SNOOZE_KEY_TOMORROW_MORNING, Res.string.date_shortcut_tomorrow_morning),
    SnoozeOptionDefinition(SNOOZE_KEY_TOMORROW_AFTERNOON, Res.string.date_shortcut_tomorrow_afternoon),
)

fun parseSnoozeOptionKeys(config: String?): List<String> {
    if (config.isNullOrBlank()) {
        return listOf(
            SNOOZE_KEY_15M,
            SNOOZE_KEY_30M,
            SNOOZE_KEY_1H,
            SNOOZE_KEY_EVENING,
            SNOOZE_KEY_NIGHT,
            SNOOZE_KEY_TOMORROW_MORNING,
            SNOOZE_KEY_TOMORROW_AFTERNOON,
        )
    }
    return config.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

fun snoozeOptions(
    times: QuickPickTimes,
    now: Long = currentTimeMillis(),
    configuredKeys: List<String>? = null,
): List<SnoozeOption> {
    if (configuredKeys != null) {
        val morning = now.withMillisOfDay(times.morning)
        val afternoon = now.withMillisOfDay(times.afternoon)
        val evening = now.withMillisOfDay(times.evening)
        val night = now.withMillisOfDay(times.night)
        val cutoff = now + CUTOFF_MINUTES * ONE_MINUTE

        return configuredKeys.mapNotNull { key ->
            when (key) {
                SNOOZE_KEY_10M -> SnoozeOption(Res.string.snooze_option_10_min, (now + 10 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_15M -> SnoozeOption(Res.string.snooze_option_15_min, (now + 15 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_30M -> SnoozeOption(Res.string.snooze_option_30_min, (now + 30 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_45M -> SnoozeOption(Res.string.snooze_option_45_min, (now + 45 * ONE_MINUTE).startOfMinute())
                SNOOZE_KEY_1H -> SnoozeOption(Res.string.snooze_option_1_hour, (now + ONE_HOUR).startOfMinute())
                SNOOZE_KEY_2H -> SnoozeOption(Res.string.snooze_option_2_hours, (now + 2 * ONE_HOUR).startOfMinute())
                SNOOZE_KEY_EVENING -> {
                    val ts = if (evening > cutoff) evening else evening.plusDays(1)
                    SnoozeOption(Res.string.date_shortcut_evening, ts)
                }
                SNOOZE_KEY_NIGHT -> {
                    val ts = if (night > cutoff) night else night.plusDays(1)
                    SnoozeOption(Res.string.date_shortcut_night, ts)
                }
                SNOOZE_KEY_TOMORROW_MORNING -> {
                    SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1))
                }
                SNOOZE_KEY_TOMORROW_AFTERNOON -> {
                    SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1))
                }
                else -> null
            }
        }
    }

    val morning = now.withMillisOfDay(times.morning)
    val afternoon = now.withMillisOfDay(times.afternoon)
    val evening = now.withMillisOfDay(times.evening)
    val night = now.withMillisOfDay(times.night)
    val cutoff = now + CUTOFF_MINUTES * ONE_MINUTE
    return buildList {
        add(SnoozeOption(Res.string.date_shortcut_hour, (now + ONE_HOUR).startOfMinute()))
        when {
            morning > cutoff -> {
                add(SnoozeOption(Res.string.date_shortcut_morning, morning))
                add(SnoozeOption(Res.string.date_shortcut_afternoon, afternoon))
                add(SnoozeOption(Res.string.date_shortcut_evening, evening))
                add(SnoozeOption(Res.string.date_shortcut_night, night))
            }
            afternoon > cutoff -> {
                add(SnoozeOption(Res.string.date_shortcut_afternoon, afternoon))
                add(SnoozeOption(Res.string.date_shortcut_evening, evening))
                add(SnoozeOption(Res.string.date_shortcut_night, night))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1)))
            }
            evening > cutoff -> {
                add(SnoozeOption(Res.string.date_shortcut_evening, evening))
                add(SnoozeOption(Res.string.date_shortcut_night, night))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1)))
            }
            night > cutoff -> {
                add(SnoozeOption(Res.string.date_shortcut_night, night))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_evening, evening.plusDays(1)))
            }
            else -> {
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_morning, morning.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_afternoon, afternoon.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_evening, evening.plusDays(1)))
                add(SnoozeOption(Res.string.date_shortcut_tomorrow_night, night.plusDays(1)))
            }
        }
    }
}
