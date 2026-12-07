package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.PlayerProgressEntity
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.ThemeMode
import com.example.notifications.AquaNotificationHelper
import com.example.ui.components.AeroGlassCard
import com.example.ui.components.ExpressiveSpringButton
import com.example.ui.theme.AeroCoral
import com.example.ui.theme.AeroCyan
import com.example.ui.theme.AeroCyanDeep
import com.example.ui.theme.AeroMint
import com.example.ui.theme.AeroSolarAmber
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
fun SettingsAndSaveSheetContent(
    progress: PlayerProgressEntity,
    onUpdateSettings: (Boolean?, Boolean?, Boolean?, Boolean?, ThemeMode?, AppLanguage?, Boolean?) -> Unit,
    onOpenCalendar: () -> Unit,
    onSendTestNotification: () -> Unit,
    onSaveNow: () -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onResetDemo: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var showRestoreDialog by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(AquaNotificationHelper.hasPermission(context))
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted || AquaNotificationHelper.hasPermission(context)
        if (hasNotifPermission) {
            onUpdateSettings(null, null, null, true, null, null, null)
            onSendTestNotification()
        } else {
            onUpdateSettings(null, null, null, false, null, null, null)
        }
    }

    val formattedTime = remember(progress.lastSavedAt) {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(progress.lastSavedAt))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(strings.settingsTitle, style = MaterialTheme.typography.headlineSmall)

        // Language Selector
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Language, contentDescription = null, tint = AeroCyanDeep)
            Spacer(modifier = Modifier.width(8.dp))
            Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AppLanguage.entries) { lang ->
                FilterChip(
                    selected = progress.language == lang,
                    onClick = { onUpdateSettings(null, null, null, null, null, lang, null) },
                    label = { Text("${lang.shortBadge} · ${lang.displayName}") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("lang_${lang.code}")
                )
            }
        }

        // Theme Mode
        Text(strings.themeLabel, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = progress.themeMode == mode,
                    onClick = { onUpdateSettings(null, null, null, null, mode, null, null) },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }

        // Real-Time Notifications & Permission Card
        AeroGlassCard(
            accentGlow = if (hasNotifPermission && progress.notificationsEnabled) AeroMint else AeroSolarAmber,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = strings.notificationsTitle,
                            tint = if (hasNotifPermission) AeroMint else AeroCoral
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(strings.notificationsTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                strings.notificationsDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = progress.notificationsEnabled && hasNotifPermission,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onUpdateSettings(null, null, null, wantEnabled, null, null, null)
                            }
                        },
                        modifier = Modifier.testTag("notifications_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        ExpressiveSpringButton(
                            text = strings.notifPermissionButton,
                            icon = Icons.Rounded.NotificationsActive,
                            onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            containerColor = AeroCoral,
                            hapticsEnabled = progress.hapticsEnabled,
                            testTag = "request_notifications_button",
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = AeroMint.copy(alpha = 0.22f)
                        ) {
                            Text(
                                text = "✓ ${strings.notifGrantedBadge}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    OutlinedButton(
                        onClick = {
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier.testTag("test_notification_button")
                    ) {
                        Text(strings.notifTestButton)
                    }
                }
            }
        }

        // Chrono-Calendar Shortcut
        ExpressiveSpringButton(
            text = strings.calendarTitle,
            icon = Icons.Rounded.CalendarMonth,
            onClick = onOpenCalendar,
            containerColor = AeroCyanDeep,
            hapticsEnabled = progress.hapticsEnabled,
            testTag = "settings_calendar_button",
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.soundTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    strings.soundDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = progress.soundEnabled,
                onCheckedChange = { onUpdateSettings(null, it, null, null, null, null, null) },
                modifier = Modifier.testTag("sound_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.ambientMusicTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    strings.ambientMusicDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = progress.ambientMusicEnabled,
                onCheckedChange = { onUpdateSettings(null, null, null, null, null, null, it) },
                modifier = Modifier.testTag("ambient_music_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.hapticsTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    strings.hapticsDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = progress.hapticsEnabled,
                onCheckedChange = { onUpdateSettings(it, null, null, null, null, null, null) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.dynamicColorTitle, style = MaterialTheme.typography.titleSmall)
                Text(
                    strings.dynamicColorDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = progress.dynamicColorEnabled,
                onCheckedChange = { onUpdateSettings(null, null, it, null, null, null, null) }
            )
        }

        // Save & Backup Data Section
        AeroGlassCard(
            accentGlow = AeroMint,
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.saveDataTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${strings.lastSavedPrefix}: $formattedTime",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                ExpressiveSpringButton(
                    text = strings.saveNowButton,
                    icon = Icons.Rounded.Save,
                    onClick = onSaveNow,
                    containerColor = AeroMint,
                    hapticsEnabled = progress.hapticsEnabled,
                    testTag = "save_now_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExpressiveSpringButton(
                        text = strings.exportBackupButton,
                        icon = Icons.Rounded.ContentCopy,
                        onClick = {
                            scope.launch {
                                val json = onExportBackup()
                                clipboard.setText(AnnotatedString(json))
                                onShowMessage(strings.backupCopiedMsg)
                            }
                        },
                        containerColor = AeroCyan,
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "export_backup_button",
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveSpringButton(
                        text = strings.importBackupButton,
                        icon = Icons.Rounded.Restore,
                        onClick = { showRestoreDialog = true },
                        containerColor = AeroCyanDeep,
                        hapticsEnabled = progress.hapticsEnabled,
                        testTag = "import_backup_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        AeroGlassCard(contentPadding = PaddingValues(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AeroCyanDeep)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    "Feed: ${progress.totalFeedings} · Evo: ${progress.totalEvolutions}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedButton(
            onClick = onResetDemo,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reset_demo_button")
        ) {
            Text(strings.resetDemoButton)
        }
    }

    if (showRestoreDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRestoreDialog = false },
            title = { Text(strings.restoreDialogTitle) },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text(strings.restoreHint) },
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onImportBackup(jsonInput)
                    showRestoreDialog = false
                }) {
                    Text(strings.restoreConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreDialog = false }) {
                    Text(strings.cancelLabel)
                }
            }
        )
    }
}
