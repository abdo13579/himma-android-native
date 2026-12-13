package com.himma.app.features.settings

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.himma.app.BuildConfig
import com.himma.app.R
import com.himma.app.core.datastore.UserPreferences
import com.himma.app.core.locale.dayOfWeekFullName
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.core.updater.UpdateCheckUiState
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.ThemeMode
import com.himma.app.domain.model.WeekScheduleHelper
import com.himma.app.domain.model.WeightUnit
import java.time.DayOfWeek

@Composable
internal fun ProfileSettingsCard(
    displayNameInput: String,
    bodyWeightInput: String,
    bodyWeightError: Boolean,
    weightUnit: WeightUnit,
    onDisplayNameChange: (String) -> Unit,
    onBodyWeightChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.settings_section_profile),
                style = MaterialTheme.typography.titleMedium,
            )

            OutlinedTextField(
                value = displayNameInput,
                onValueChange = onDisplayNameChange,
                label = { Text(stringResource(id = R.string.onboarding_name_label)) },
                placeholder = { Text(stringResource(id = R.string.onboarding_name_placeholder)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = bodyWeightInput,
                onValueChange = onBodyWeightChange,
                label = {
                    val unitText = when (weightUnit) {
                        WeightUnit.KG -> stringResource(id = R.string.unit_kg)
                        WeightUnit.LBS -> stringResource(id = R.string.unit_lbs)
                    }
                    Text("${stringResource(id = R.string.onboarding_body_weight_label)} ($unitText)")
                },
                placeholder = { Text(stringResource(id = R.string.onboarding_body_weight_placeholder)) },
                isError = bodyWeightError,
                supportingText = if (bodyWeightError) {
                    { Text(stringResource(id = R.string.validation_invalid_weight)) }
                } else {
                    null
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            FilledTonalButton(
                onClick = onSaveProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(id = R.string.settings_save_profile))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrainingPreferencesCard(
    language: AppLanguage,
    weightUnit: WeightUnit,
    defaultRestSeconds: Int,
    weekStartDay: DayOfWeek,
    onLanguageChange: (AppLanguage) -> Unit,
    onWeightUnitChange: (WeightUnit) -> Unit,
    onDefaultRestSecondsChange: (Int) -> Unit,
    onWeekStartDayChange: (DayOfWeek) -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(id = R.string.settings_section_preferences),
                style = MaterialTheme.typography.titleMedium,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.onboarding_language_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    AppLanguage.entries.forEachIndexed { index, lang ->
                        SegmentedButton(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = AppLanguage.entries.size,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.ARABIC -> stringResource(id = R.string.language_ar)
                                    AppLanguage.ENGLISH -> stringResource(id = R.string.language_en)
                                },
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.onboarding_unit_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    WeightUnit.entries.forEachIndexed { index, unit ->
                        SegmentedButton(
                            selected = weightUnit == unit,
                            onClick = { onWeightUnitChange(unit) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = WeightUnit.entries.size,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = when (unit) {
                                    WeightUnit.KG -> stringResource(id = R.string.unit_kg)
                                    WeightUnit.LBS -> stringResource(id = R.string.unit_lbs)
                                },
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.onboarding_rest_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    UserPreferences.REST_PRESETS.forEach { preset ->
                        FilterChip(
                            selected = defaultRestSeconds == preset,
                            onClick = { onDefaultRestSecondsChange(preset) },
                            label = {
                                Text(stringResource(id = R.string.seconds_short, preset))
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.settings_week_start_label),
                    style = MaterialTheme.typography.titleSmall,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WeekScheduleHelper.orderedDaysStartingFrom(DayOfWeek.SATURDAY).forEach { day ->
                        FilterChip(
                            selected = weekStartDay == day,
                            onClick = { onWeekStartDayChange(day) },
                            label = { Text(dayOfWeekFullName(day)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AppearanceSettingsCard(
    themeMode: ThemeMode,
    animationsEnabled: Boolean,
    useDynamicColor: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAnimationsEnabledChange: (Boolean) -> Unit,
    onUseDynamicColorChange: (Boolean) -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.settings_section_appearance),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text = stringResource(id = R.string.settings_theme_label),
                style = MaterialTheme.typography.titleSmall,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChange(mode) },
                        label = {
                            val labelRes = when (mode) {
                                ThemeMode.AMOLED_DARK -> R.string.theme_amoled_dark
                                ThemeMode.DARK -> R.string.theme_dark
                                ThemeMode.LIGHT -> R.string.theme_light
                                ThemeMode.SYSTEM -> R.string.theme_system
                                ThemeMode.FROST -> R.string.theme_frost
                            }
                            Text(stringResource(id = labelRes))
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.settings_animations_label),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(id = R.string.settings_animations_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = animationsEnabled,
                    onCheckedChange = onAnimationsEnabledChange,
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .toggleable(
                            value = useDynamicColor,
                            role = Role.Switch,
                            onValueChange = onUseDynamicColorChange,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.settings_dynamic_color),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(id = R.string.settings_dynamic_color_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = useDynamicColor,
                        onCheckedChange = null,
                    )
                }
            }
        }
    }
}

@Composable
internal fun BackupRestoreCard(
    isBackupBusy: Boolean,
    autoBackupEnabled: Boolean,
    hasLocalAutoSnapshot: Boolean,
    onOpenCustomExportDialog: () -> Unit,
    onRestoreJsonClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onAutoBackupEnabledChange: (Boolean) -> Unit,
    onTriggerManualAutoSnapshot: () -> Unit,
    onInspectAutoSnapshotForRestore: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(id = R.string.settings_section_backup),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(id = R.string.settings_backup_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isBackupBusy) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            FilledTonalButton(
                onClick = onOpenCustomExportDialog,
                enabled = !isBackupBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Outlined.Backup,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.backup_export_json))
            }

            OutlinedButton(
                onClick = onRestoreJsonClick,
                enabled = !isBackupBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Outlined.Restore,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.backup_restore_json))
            }

            OutlinedButton(
                onClick = onExportCsvClick,
                enabled = !isBackupBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Outlined.TableChart,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.backup_export_csv))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = autoBackupEnabled,
                        role = Role.Switch,
                        onValueChange = onAutoBackupEnabledChange,
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.backup_auto_snapshot_title),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(id = R.string.backup_auto_snapshot_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = autoBackupEnabled,
                    onCheckedChange = null,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onTriggerManualAutoSnapshot,
                    enabled = !isBackupBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.backup_auto_snapshot_now),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = onInspectAutoSnapshotForRestore,
                    enabled = !isBackupBusy && hasLocalAutoSnapshot,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.backup_auto_snapshot_restore),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppUpdatesCard(
    autoCheckUpdates: Boolean,
    updateCheckState: UpdateCheckUiState,
    onAutoCheckUpdatesChange: (Boolean) -> Unit,
    onCheckForUpdates: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(id = R.string.settings_updates_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            if (!BuildConfig.SUPPORTS_IN_APP_UPDATES) {
                Text(
                    text = stringResource(id = R.string.settings_updates_managed_by_store),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(
                    text = stringResource(id = R.string.settings_updates_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.settings_auto_check_updates),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = stringResource(id = R.string.settings_auto_check_updates_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = autoCheckUpdates,
                        onCheckedChange = onAutoCheckUpdatesChange,
                    )
                }

                FilledTonalButton(
                    onClick = onCheckForUpdates,
                    enabled = updateCheckState !is UpdateCheckUiState.Checking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    if (updateCheckState is UpdateCheckUiState.Checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(id = R.string.settings_checking_updates))
                    } else {
                        Icon(
                            imageVector = HimmaIcons.Rounded.CloudSync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(id = R.string.settings_check_updates))
                    }
                }

                when (val check = updateCheckState) {
                    is UpdateCheckUiState.UpToDate -> {
                        Text(
                            text = stringResource(id = R.string.settings_up_to_date, check.currentVersion),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    is UpdateCheckUiState.UpdateAvailable -> {
                        Text(
                            text = stringResource(id = R.string.settings_update_available, check.info.remoteVersion),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    is UpdateCheckUiState.Error -> {
                        Text(
                            text = check.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}

@Composable
internal fun AboutLinksCard(
    onOpenGitHubRepo: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenFeedbackEmail: () -> Unit,
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(id = R.string.settings_section_about),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Text(
                text = stringResource(id = R.string.settings_about_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            FilledTonalButton(
                onClick = onOpenGitHubRepo,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.Code,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.settings_view_github_repo))
            }

            OutlinedButton(
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.PrivacyTip,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.settings_privacy_policy))
            }

            OutlinedButton(
                onClick = onOpenFeedbackEmail,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.Feedback,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.settings_send_feedback))
            }
        }
    }
}
