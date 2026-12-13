package com.himma.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.backup.BackupInspection
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.core.updater.AppUpdateInfo
import com.himma.app.core.updater.UpdateDownloadState
import com.himma.app.domain.model.CustomExportOptions
import com.himma.app.domain.model.RestoreMode
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun RestoreConfirmationDialog(
    inspection: BackupInspection,
    onConfirmRestore: (RestoreMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val preview = inspection.preview
    val formattedDate = formatTimestamp(preview.exportedAt)
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(imageVector = HimmaIcons.Outlined.Restore, contentDescription = null)
        },
        title = {
            Text(stringResource(id = R.string.backup_restore_dialog_title))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(
                        id = R.string.backup_restore_dialog_meta,
                        formattedDate,
                        preview.appVersion,
                        preview.schemaVersion,
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        id = R.string.backup_restore_dialog_counts,
                        preview.customExerciseCount,
                        preview.routineCount,
                        preview.workoutCount,
                        preview.setCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = stringResource(id = R.string.backup_restore_dialog_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilledTonalButton(
                    onClick = { onConfirmRestore(RestoreMode.MERGE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.backup_restore_merge))
                }
                OutlinedButton(
                    onClick = { onConfirmRestore(RestoreMode.REPLACE) },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.backup_restore_replace))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.exercise_cancel))
            }
        },
    )
}

@Composable
internal fun InstallPermissionDialog(
    onGrantClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = HimmaIcons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.update_permission_required_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.update_permission_required_desc),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onGrantClick) {
                Text(stringResource(id = R.string.update_permission_grant))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.exercise_cancel))
            }
        },
    )
}

@Composable
internal fun AppUpdateDialog(
    info: AppUpdateInfo,
    downloadState: UpdateDownloadState,
    onDownloadClick: () -> Unit,
    onInstallClick: (File) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = HimmaIcons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.update_dialog_title, info.remoteVersion),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (info.releaseTitle.isNotBlank()) {
                    Text(
                        text = info.releaseTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }

                if (info.releaseNotes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = info.releaseNotes,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                val sizeMb = info.apkSizeBytes / (1024.0 * 1024.0)
                if (sizeMb > 0) {
                    Text(
                        text = stringResource(id = R.string.update_dialog_size_mb, sizeMb),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                when (downloadState) {
                    is UpdateDownloadState.Downloading -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(id = R.string.update_downloading),
                                style = MaterialTheme.typography.labelSmall,
                            )
                            LinearProgressIndicator(
                                progress = { downloadState.progressPercent / 100f },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            val downloadedMb = downloadState.downloadedBytes / (1024.0 * 1024.0)
                            val totalMb = downloadState.totalBytes / (1024.0 * 1024.0)
                            Text(
                                text = stringResource(
                                    id = R.string.update_download_progress_mb,
                                    downloadedMb,
                                    totalMb,
                                    downloadState.progressPercent,
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    is UpdateDownloadState.Error -> {
                        Text(
                            text = stringResource(id = R.string.update_download_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    is UpdateDownloadState.Completed -> {
                        Text(
                            text = stringResource(id = R.string.update_download_ready),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    UpdateDownloadState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            when (downloadState) {
                is UpdateDownloadState.Completed -> {
                    Button(
                        onClick = { onInstallClick(downloadState.apkFile) },
                    ) {
                        Text(stringResource(id = R.string.update_dialog_action_install))
                    }
                }
                is UpdateDownloadState.Downloading -> {
                    // Downloading in progress
                }
                else -> {
                    Button(
                        onClick = onDownloadClick,
                    ) {
                        Text(stringResource(id = R.string.update_dialog_action_download))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(
                        id = if (downloadState is UpdateDownloadState.Downloading) {
                            R.string.dialog_cancel
                        } else {
                            R.string.update_dialog_action_later
                        },
                    ),
                )
            }
        },
    )
}

internal fun formatTimestamp(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
}

@Composable
internal fun CustomExportDialog(
    options: CustomExportOptions,
    onOptionsChange: (CustomExportOptions) -> Unit,
    onDismiss: () -> Unit,
    onConfirmExport: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = HimmaIcons.Outlined.Backup,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.backup_custom_export_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.backup_custom_export_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(6.dp))

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_routines),
                    checked = options.exportRoutines,
                    onCheckedChange = { onOptionsChange(options.copy(exportRoutines = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_weekly_schedule),
                    checked = options.exportWeeklySchedule,
                    onCheckedChange = { onOptionsChange(options.copy(exportWeeklySchedule = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_custom_exercises),
                    checked = options.exportCustomExercises,
                    onCheckedChange = { onOptionsChange(options.copy(exportCustomExercises = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_theme_prefs),
                    checked = options.exportPreferences,
                    onCheckedChange = { onOptionsChange(options.copy(exportPreferences = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_history),
                    checked = options.exportWorkouts,
                    onCheckedChange = { onOptionsChange(options.copy(exportWorkouts = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_profile_stats),
                    checked = options.exportProfileAndStats,
                    onCheckedChange = { onOptionsChange(options.copy(exportProfileAndStats = it)) },
                )

                ExportOptionCheckboxRow(
                    label = stringResource(id = R.string.backup_export_ai_chat),
                    checked = options.exportAiChat,
                    onCheckedChange = { onOptionsChange(options.copy(exportAiChat = it)) },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirmExport,
                enabled = options.isAnySelected,
            ) {
                Text(
                    text = stringResource(id = R.string.backup_export_action),
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.dialog_cancel))
            }
        },
    )
}

@Composable
internal fun ExportOptionCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 6.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Checkbox(
            checked = checked,
            onCheckedChange = null,
        )
    }
}
