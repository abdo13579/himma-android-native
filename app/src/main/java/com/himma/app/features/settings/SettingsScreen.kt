package com.himma.app.features.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.BuildConfig
import com.himma.app.R
import com.himma.app.core.updater.UpdateCheckUiState
import com.himma.app.core.updater.UpdateDownloadState
import com.himma.app.domain.model.BackupValidationError
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SettingsScreen(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateCheckState by viewModel.updateCheckState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val openLinkErrorMsg = stringResource(id = R.string.settings_open_link_error)
    val openEmailErrorMsg = stringResource(id = R.string.settings_open_email_error)
    val openExternalUrl: (String) -> Unit = { url ->
        runCatching { uriHandler.openUri(url) }
            .onFailure { onShowMessage(openLinkErrorMsg) }
    }
    val openFeedbackEmail: () -> Unit = {
        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf(DEVELOPER_EMAIL))
            putExtra(Intent.EXTRA_SUBJECT, buildFeedbackEmailSubject())
        }
        runCatching { context.startActivity(emailIntent) }
            .onFailure { onShowMessage(openEmailErrorMsg) }
    }

    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var pendingInstallPath by rememberSaveable { mutableStateOf<String?>(null) }
    var handledCompletedPath by rememberSaveable { mutableStateOf<String?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    if (BuildConfig.SUPPORTS_IN_APP_UPDATES) {
        LaunchedEffect(downloadState, showUpdateDialog) {
            if (!showUpdateDialog) return@LaunchedEffect
            val completed = downloadState as? UpdateDownloadState.Completed ?: return@LaunchedEffect
            val path = completed.apkFile.absolutePath
            if (handledCompletedPath == path) return@LaunchedEffect
            handledCompletedPath = path
            if (viewModel.canInstallPackages(context)) {
                viewModel.startApkInstallation(context, completed.apkFile)
                    .onFailure { onShowMessage(openLinkErrorMsg) }
            } else {
                pendingInstallPath = path
                showPermissionDialog = true
            }
        }

        DisposableEffect(lifecycleOwner, pendingInstallPath) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    val path = pendingInstallPath
                    if (path != null && viewModel.canInstallPackages(context)) {
                        pendingInstallPath = null
                        val file = File(path)
                        if (file.exists()) {
                            viewModel.startApkInstallation(context, file)
                                .onFailure { onShowMessage(openLinkErrorMsg) }
                        }
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportJsonToUri(uri)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsvToUri(uri)
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.inspectRestoreUri(uri)
        }
    }

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            val message = when (event) {
                SettingsEvent.ProfileSaved -> context.getString(R.string.settings_profile_saved)
                SettingsEvent.AiKeySaved -> context.getString(R.string.settings_ai_key_saved)
                SettingsEvent.JsonExported -> context.getString(R.string.backup_export_json_success)
                SettingsEvent.CsvExported -> context.getString(R.string.backup_export_csv_success)
                SettingsEvent.SnapshotCreated -> context.getString(R.string.backup_snapshot_success)
                is SettingsEvent.BackupRestored -> context.getString(
                    R.string.backup_restore_success,
                    event.summary.restoredCustomExercises,
                    event.summary.restoredRoutines,
                    event.summary.restoredWorkouts,
                    event.summary.restoredSets,
                )
                is SettingsEvent.BackupError -> {
                    val resId = when (event.validationError) {
                        BackupValidationError.EMPTY_FILE -> R.string.backup_error_empty
                        BackupValidationError.INVALID_JSON -> R.string.backup_error_invalid_json
                        BackupValidationError.UNSUPPORTED_FORMAT -> R.string.backup_error_unsupported_format
                        BackupValidationError.UNSUPPORTED_VERSION -> R.string.backup_error_unsupported_version
                        BackupValidationError.CORRUPT_STRUCTURE -> R.string.backup_error_corrupt
                        null -> R.string.backup_error_io
                    }
                    context.getString(resId)
                }
            }
            onShowMessage(message)
        }
    }

    state.pendingRestore?.let { inspection ->
        RestoreConfirmationDialog(
            inspection = inspection,
            onConfirmRestore = viewModel::confirmRestore,
            onDismiss = viewModel::dismissPendingRestore,
        )
    }

    if (state.showCustomExportDialog) {
        CustomExportDialog(
            options = state.customExportOptions,
            onOptionsChange = viewModel::updateCustomExportOptions,
            onDismiss = viewModel::dismissCustomExportDialog,
            onConfirmExport = {
                viewModel.dismissCustomExportDialog()
                val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                exportJsonLauncher.launch("himma-backup-$date.himma.json")
            },
        )
    }

    if (BuildConfig.SUPPORTS_IN_APP_UPDATES) {
        if (showPermissionDialog) {
            InstallPermissionDialog(
                onGrantClick = {
                    showPermissionDialog = false
                    viewModel.openInstallPermissionSettings(context)
                        .onFailure { onShowMessage(openLinkErrorMsg) }
                },
                onDismiss = { showPermissionDialog = false },
            )
        }

        if (showUpdateDialog && updateCheckState is UpdateCheckUiState.UpdateAvailable) {
            val info = (updateCheckState as UpdateCheckUiState.UpdateAvailable).info
            AppUpdateDialog(
                info = info,
                downloadState = downloadState,
                onDownloadClick = { viewModel.startDownload(info) },
                onInstallClick = { file ->
                    if (viewModel.canInstallPackages(context)) {
                        viewModel.startApkInstallation(context, file)
                            .onFailure { onShowMessage(openLinkErrorMsg) }
                    } else {
                        pendingInstallPath = file.absolutePath
                        showPermissionDialog = true
                    }
                },
                onDismiss = viewModel::dismissUpdateDialog,
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "profile") {
            ProfileSettingsCard(
                displayNameInput = state.displayNameInput,
                bodyWeightInput = state.bodyWeightInput,
                bodyWeightError = state.bodyWeightError,
                weightUnit = state.preferences.weightUnit,
                onDisplayNameChange = viewModel::updateDisplayName,
                onBodyWeightChange = viewModel::updateBodyWeightInput,
                onSaveProfile = viewModel::saveProfile,
            )
        }

        item(key = "preferences") {
            TrainingPreferencesCard(
                language = state.preferences.language,
                weightUnit = state.preferences.weightUnit,
                defaultRestSeconds = state.preferences.defaultRestSeconds,
                weekStartDay = state.preferences.weekStartDay,
                onLanguageChange = viewModel::setLanguage,
                onWeightUnitChange = viewModel::setWeightUnit,
                onDefaultRestSecondsChange = viewModel::setDefaultRestSeconds,
                onWeekStartDayChange = viewModel::setWeekStartDay,
            )
        }

        item(key = "appearance") {
            AppearanceSettingsCard(
                themeMode = state.preferences.themeMode,
                animationsEnabled = state.preferences.animationsEnabled,
                useDynamicColor = state.preferences.useDynamicColor,
                onThemeModeChange = viewModel::setThemeMode,
                onAnimationsEnabledChange = viewModel::setAnimationsEnabled,
                onUseDynamicColorChange = viewModel::setUseDynamicColor,
            )
        }

        item(key = "backup") {
            BackupRestoreCard(
                isBackupBusy = state.isBackupBusy,
                autoBackupEnabled = state.preferences.autoBackupEnabled,
                hasLocalAutoSnapshot = state.hasLocalAutoSnapshot,
                onOpenCustomExportDialog = viewModel::openCustomExportDialog,
                onRestoreJsonClick = {
                    restoreJsonLauncher.launch(arrayOf("application/json", "*/*"))
                },
                onExportCsvClick = {
                    val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                    exportCsvLauncher.launch("himma-workouts-$date.csv")
                },
                onAutoBackupEnabledChange = viewModel::setAutoBackupEnabled,
                onTriggerManualAutoSnapshot = viewModel::triggerManualAutoSnapshot,
                onInspectAutoSnapshotForRestore = viewModel::inspectAutoSnapshotForRestore,
            )
        }

        item(key = "updates") {
            AppUpdatesCard(
                autoCheckUpdates = state.preferences.autoCheckUpdates,
                updateCheckState = updateCheckState,
                onAutoCheckUpdatesChange = viewModel::setAutoCheckUpdates,
                onCheckForUpdates = viewModel::checkForUpdates,
            )
        }

        item(key = "ai") {
            AiSettingsCard(
                state = state,
                onProviderChange = viewModel::setAiProvider,
                onModelNameChange = viewModel::setAiModelName,
                onCustomBaseUrlChange = viewModel::setAiCustomBaseUrl,
                onSaveApiKey = viewModel::saveAiApiKey,
                onClearApiKey = viewModel::clearAiApiKey,
                onTestConnection = viewModel::testAiConnection,
                onFetchModels = viewModel::fetchAiModels,
                onPermissionsChange = viewModel::setAiPermissions,
            )
        }

        item(key = "about") {
            AboutLinksCard(
                onOpenGitHubRepo = { openExternalUrl(GITHUB_REPO_URL) },
                onOpenPrivacyPolicy = { openExternalUrl(PRIVACY_POLICY_URL) },
                onOpenFeedbackEmail = openFeedbackEmail,
            )
        }

        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private const val DEVELOPER_EMAIL = "abdulrahman.a.alfeel@gmail.com"
private const val GITHUB_REPO_URL = "https://github.com/abdo13579/himma-android-native"
private const val PRIVACY_POLICY_URL =
    "https://github.com/abdo13579/himma-android-native/blob/main/PRIVACY_POLICY.md"

/** Builds an email subject containing app and device details for user feedback. */
private fun buildFeedbackEmailSubject(): String {
    val manufacturer = Build.MANUFACTURER.trim()
    val model = Build.MODEL.trim()
    val deviceName = if (model.startsWith(manufacturer, ignoreCase = true)) {
        model
    } else {
        "$manufacturer $model".trim()
    }
    return "Himma Feedback — v${BuildConfig.VERSION_NAME} (${BuildConfig.FLAVOR}) | " +
        "$deviceName | Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
}
