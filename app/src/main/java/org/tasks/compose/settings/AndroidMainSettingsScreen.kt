package org.tasks.compose.settings

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.tasks.BuildConfig
import org.tasks.data.entity.CaldavAccount

@Composable
fun AndroidMainSettingsScreen(
    accounts: List<CaldavAccount>,
    proCardState: ProCardState?,
    environmentLabel: String? = null,
    showBackupWarning: Boolean,
    showWidgets: Boolean,
    isDebug: Boolean = BuildConfig.DEBUG,
    onAccountClick: (CaldavAccount) -> Unit,
    onAddAccountClick: () -> Unit,
    onSettingsClick: (SettingsDestination) -> Unit,
    onProCardClick: () -> Unit,
    showDesktopLinking: Boolean = false,
    onLinkDesktopClick: () -> Unit = {},
) {
    MainSettingsScreen(
        accounts = accounts,
        proCardState = proCardState,
        environmentLabel = environmentLabel,
        showBackupWarning = showBackupWarning,
        showWidgets = showWidgets,
        isDebug = isDebug,
        onAccountClick = onAccountClick,
        onAddAccountClick = onAddAccountClick,
        onSettingsClick = onSettingsClick,
        onProCardClick = onProCardClick,
        showDesktopLinking = showDesktopLinking,
        onLinkDesktopClick = onLinkDesktopClick,
        bottomContent = {
            PermissionsAndReliabilityCard()
            Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        },
    )
}

@Composable
private fun PermissionsAndReliabilityCard() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var refreshTrigger by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTrigger++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationsGranted = remember(refreshTrigger) {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val exactAlarmsGranted = remember(refreshTrigger) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager)?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }
    val batteryUnrestricted = remember(refreshTrigger) {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isIgnoringBatteryOptimizations(context.packageName) == true
    }
    val prefs = remember { org.tasks.preferences.Preferences(context) }
    var stickyKeepAlive by remember {
        mutableStateOf(prefs.getBoolean(org.tasks.notifications.NaggingForegroundService.PREF_STICKY_NOTIFICATION, false))
    }
    var naggingInterval by remember {
        mutableIntStateOf(prefs.getInt(org.tasks.notifications.NaggingForegroundService.PREF_NAGGING_INTERVAL, 5))
    }
    var showCustomIntervalDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Permissions & Reliability",
                style = MaterialTheme.typography.titleMedium,
            )
            PermissionRow(
                title = "Notifications",
                granted = notificationsGranted,
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                    context.startActivity(intent)
                },
            )
            PermissionRow(
                title = "Exact Alarms",
                granted = exactAlarmsGranted,
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        context.startActivity(intent)
                    }
                },
            )
            PermissionRow(
                title = "Unrestricted Battery (Never Kill)",
                granted = batteryUnrestricted,
                onClick = {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                },
            )
            PermissionRow(
                title = "Auto-Start & App Info (${Build.MANUFACTURER})",
                granted = true,
                subtitle = "Tap to allow background auto-start on ${Build.MANUFACTURER}",
                onClick = {
                    val oemIntents = listOf(
                        // ColorOS / Realme / OPPO
                        Intent().setClassName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
                        Intent().setClassName("com.oplus.safecenter", "com.oplus.safecenter.permission.startup.StartupAppListActivity"),
                        Intent().setClassName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity"),
                        // Xiaomi / MIUI
                        Intent().setClassName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
                        // Vivo
                        Intent().setClassName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
                        // Samsung
                        Intent().setClassName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity"),
                    )
                    val launched = oemIntents.any { intent ->
                        try {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(intent)
                            true
                        } catch (_: Exception) {
                            false
                        }
                    }
                    if (!launched) {
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                        )
                    }
                },
            )
            PermissionRow(
                title = "Notification Sound & Ringtone",
                granted = true,
                subtitle = "Choose custom sound or ringtone for reminders",
                onClick = {
                    val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        putExtra(Settings.EXTRA_CHANNEL_ID, org.tasks.notifications.NotificationManager.NOTIFICATION_CHANNEL_DEFAULT)
                    }
                    context.startActivity(intent)
                },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Persistent Keep-Alive Notification",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Show a silent notification so OS never kills reminders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                androidx.compose.material3.Switch(
                    checked = stickyKeepAlive,
                    onCheckedChange = { enabled ->
                        stickyKeepAlive = enabled
                        prefs.setBoolean(org.tasks.notifications.NaggingForegroundService.PREF_STICKY_NOTIFICATION, enabled)
                        org.tasks.notifications.NaggingForegroundService.setKeepAlive(context, enabled)
                    },
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(
                    text = "Auto-Repeat & Swipe Snooze",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Re-rings unacted or swiped reminders every $naggingInterval min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val presets = listOf(5, 10, 15)
                    presets.forEach { mins ->
                        androidx.compose.material3.FilterChip(
                            selected = naggingInterval == mins,
                            onClick = {
                                naggingInterval = mins
                                prefs.setInt(org.tasks.notifications.NaggingForegroundService.PREF_NAGGING_INTERVAL, mins)
                            },
                            label = { Text("${mins}m") },
                        )
                    }
                    val isCustom = naggingInterval !in presets
                    androidx.compose.material3.FilterChip(
                        selected = isCustom,
                        onClick = { showCustomIntervalDialog = true },
                        label = { Text(if (isCustom) "${naggingInterval}m" else "Custom") },
                    )
                }
            }
            if (showCustomIntervalDialog) {
                var customInput by remember(showCustomIntervalDialog) {
                    mutableStateOf(naggingInterval.toString())
                }
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showCustomIntervalDialog = false },
                    title = { Text("Custom Repeat Interval") },
                    text = {
                        androidx.compose.material3.OutlinedTextField(
                            value = customInput,
                            onValueChange = { input ->
                                if (input.all { it.isDigit() }) {
                                    customInput = input
                                }
                            },
                            label = { Text("Minutes (1 - 1440)") },
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                            ),
                        )
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(
                            onClick = {
                                val parsed = customInput.toIntOrNull()?.coerceIn(1, 1440) ?: naggingInterval
                                naggingInterval = parsed
                                prefs.setInt(org.tasks.notifications.NaggingForegroundService.PREF_NAGGING_INTERVAL, parsed)
                                showCustomIntervalDialog = false
                            }
                        ) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(
                            onClick = { showCustomIntervalDialog = false }
                        ) {
                            Text("Cancel")
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(
    title: String,
    granted: Boolean,
    subtitle: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (granted) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
            contentDescription = null,
            tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle ?: if (granted) "Granted" else "Tap to grant",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
