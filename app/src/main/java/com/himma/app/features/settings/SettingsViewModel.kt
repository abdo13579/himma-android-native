package com.himma.app.features.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himma.app.core.ai.AiApiClient
import com.himma.app.core.ai.AiCryptoStorage
import com.himma.app.core.backup.AutoBackupScheduler
import com.himma.app.core.backup.BackupInspection
import com.himma.app.core.backup.BackupRepository
import com.himma.app.core.database.AnalyticsRepository
import com.himma.app.core.database.UserProfileRepository
import com.himma.app.core.datastore.UserPreferences
import com.himma.app.core.datastore.UserPreferencesRepository
import com.himma.app.core.updater.AppUpdateInfo
import com.himma.app.core.updater.AppUpdateRepository
import com.himma.app.core.updater.UpdateCheckUiState
import com.himma.app.core.updater.UpdateDownloadState
import com.himma.app.core.updater.UpdateInstaller
import com.himma.app.domain.model.AiApiException
import com.himma.app.domain.model.AiConfig
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiPermissions
import com.himma.app.domain.model.AiProvider
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.BackupValidationError
import com.himma.app.domain.model.BackupValidationException
import com.himma.app.domain.model.CustomExportOptions
import com.himma.app.domain.model.RestoreMode
import com.himma.app.domain.model.RestoreSummary
import com.himma.app.domain.model.ThemeMode
import com.himma.app.domain.model.WeightUnit
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import java.time.DayOfWeek
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

sealed interface AiTestStatus {
    data object Idle : AiTestStatus
    data object Testing : AiTestStatus
    data object Success : AiTestStatus
    data class Error(val code: AiErrorCode, val detail: String) : AiTestStatus
}

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val displayNameInput: String = "",
    val bodyWeightInput: String = "",
    val bodyWeightError: Boolean = false,
    val isInitialized: Boolean = false,
    val isBackupBusy: Boolean = false,
    val hasLocalAutoSnapshot: Boolean = false,
    val pendingRestore: BackupInspection? = null,
    val showCustomExportDialog: Boolean = false,
    val customExportOptions: CustomExportOptions = CustomExportOptions(),
    val aiHasApiKey: Boolean = false,
    val aiTestStatus: AiTestStatus = AiTestStatus.Idle,
    val aiAvailableModels: List<String> = emptyList(),
    val isFetchingAiModels: Boolean = false,
)

sealed interface SettingsEvent {
    data object ProfileSaved : SettingsEvent
    data object AiKeySaved : SettingsEvent
    data object JsonExported : SettingsEvent
    data object CsvExported : SettingsEvent
    data object SnapshotCreated : SettingsEvent
    data class BackupRestored(val summary: RestoreSummary) : SettingsEvent
    data class BackupError(val validationError: BackupValidationError?) : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val profileRepository: UserProfileRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val backupRepository: BackupRepository,
    private val autoBackupScheduler: AutoBackupScheduler,
    private val appUpdateRepository: AppUpdateRepository,
    private val updateInstaller: UpdateInstaller,
    private val aiCryptoStorage: AiCryptoStorage,
    private val aiApiClient: AiApiClient,
) : ViewModel() {

    private val _updateCheckState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Idle)
    val updateCheckState: StateFlow<UpdateCheckUiState> = _updateCheckState

    private val _downloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val downloadState: StateFlow<UpdateDownloadState> = _downloadState

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog

    private var downloadJob: Job? = null
    private val backupMutex = Mutex()

    private data class DraftInputs(
        val displayName: String? = null,
        val bodyWeight: String? = null,
        val bodyWeightError: Boolean = false,
    )

    private data class BackupUiStatus(
        val isBusy: Boolean = false,
        val hasSnapshot: Boolean = false,
        val pendingRestore: BackupInspection? = null,
        val showCustomExportDialog: Boolean = false,
        val customExportOptions: CustomExportOptions = CustomExportOptions(),
    )

    private val drafts = MutableStateFlow(DraftInputs())
    private val backupStatus = MutableStateFlow(BackupUiStatus())
    private val aiTestStatus = MutableStateFlow<AiTestStatus>(AiTestStatus.Idle)
    private val aiAvailableModels = MutableStateFlow<List<String>>(emptyList())
    private val isFetchingAiModels = MutableStateFlow(false)
    private val _events = MutableSharedFlow<SettingsEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<SettingsEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val hasSnapshot = withContext(Dispatchers.IO) {
                backupRepository.hasLocalAutoSnapshot()
            }
            backupStatus.update { it.copy(hasSnapshot = hasSnapshot) }
        }
    }

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            preferencesRepository.preferences,
            profileRepository.profile,
            drafts,
            backupStatus,
        ) { prefs, profile, draft, backup ->
            Quad(prefs, profile, draft, backup)
        },
        combine(
            aiCryptoStorage.configuredProvidersFlow,
            aiTestStatus,
            aiAvailableModels,
            isFetchingAiModels,
        ) { configuredProviders, testStatus, models, fetching ->
            Quad(configuredProviders, testStatus, models, fetching)
        },
    ) { (prefs, profile, draft, backup), (configuredProviders, testStatus, models, fetching) ->
        val defaultWeightText = profile?.bodyWeightKg?.let { kg ->
            WeightUnit.toDisplayWeight(kg, prefs.weightUnit).toString()
        }.orEmpty()

        SettingsUiState(
            preferences = prefs,
            displayNameInput = draft.displayName ?: profile?.displayName.orEmpty(),
            bodyWeightInput = draft.bodyWeight ?: defaultWeightText,
            bodyWeightError = draft.bodyWeightError,
            isInitialized = true,
            isBackupBusy = backup.isBusy,
            hasLocalAutoSnapshot = backup.hasSnapshot || prefs.lastAutoBackupAt != null,
            pendingRestore = backup.pendingRestore,
            showCustomExportDialog = backup.showCustomExportDialog,
            customExportOptions = backup.customExportOptions,
            aiHasApiKey = prefs.aiProvider in configuredProviders,
            aiTestStatus = testStatus,
            aiAvailableModels = models,
            isFetchingAiModels = fetching,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setWeightUnit(unit: WeightUnit) {
        viewModelScope.launch {
            preferencesRepository.setWeightUnit(unit)
            drafts.update { it.copy(bodyWeight = null, bodyWeightError = false) }
        }
    }

    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            preferencesRepository.setDefaultRestSeconds(seconds)
        }
    }

    fun setWeekStartDay(dayOfWeek: DayOfWeek) {
        viewModelScope.launch {
            preferencesRepository.setWeekStartDay(dayOfWeek)
        }
    }

    fun setThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(themeMode)
        }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setUseDynamicColor(enabled)
        }
    }

    fun updateDisplayName(name: String) {
        drafts.update { it.copy(displayName = name) }
    }

    fun updateBodyWeightInput(input: String) {
        drafts.update { it.copy(bodyWeight = input, bodyWeightError = false) }
    }

    fun saveProfile() {
        val draftSnapshot = drafts.value
        val stateSnapshot = uiState.value
        val rawName = draftSnapshot.displayName ?: stateSnapshot.displayNameInput
        val rawWeight = draftSnapshot.bodyWeight ?: stateSnapshot.bodyWeightInput

        val parsedResult = WeightUnit.parseOptionalPositiveWeight(rawWeight)
        if (parsedResult.isFailure) {
            drafts.update { it.copy(bodyWeightError = true) }
            return
        }

        viewModelScope.launch {
            val activeUnit = preferencesRepository.preferences.first().weightUnit
            val weightKg = parsedResult.getOrNull()?.let { entered ->
                WeightUnit.toStorageKg(entered, activeUnit)
            }
            val previousWeightKg = profileRepository.profile.first()?.bodyWeightKg
            profileRepository.saveProfile(
                displayName = rawName,
                bodyWeightKg = weightKg,
            )
            if (weightKg != null && weightKg > 0.0 && previousWeightKg != weightKg) {
                analyticsRepository.logBodyWeight(weightKg)
            }
            drafts.update { current ->
                current.copy(
                    displayName = if (current.displayName == draftSnapshot.displayName) null else current.displayName,
                    bodyWeight = if (current.bodyWeight == draftSnapshot.bodyWeight) null else current.bodyWeight,
                    bodyWeightError = false,
                )
            }
            _events.emit(SettingsEvent.ProfileSaved)
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoBackupEnabled(enabled)
            if (enabled) {
                autoBackupScheduler.scheduleDailySnapshot()
            } else {
                autoBackupScheduler.cancelDailySnapshot()
            }
        }
    }

    fun openCustomExportDialog() {
        backupStatus.update { it.copy(showCustomExportDialog = true) }
    }

    fun dismissCustomExportDialog() {
        backupStatus.update { it.copy(showCustomExportDialog = false) }
    }

    fun updateCustomExportOptions(options: CustomExportOptions) {
        backupStatus.update { it.copy(customExportOptions = options) }
    }

    fun exportJsonToUri(uri: Uri) {
        val options = backupStatus.value.customExportOptions
        runBackupOperation {
            backupRepository.exportBackupToUri(uri, options)
                .onSuccess { _events.emit(SettingsEvent.JsonExported) }
                .onFailure { emitError(it) }
        }
    }

    fun exportCsvToUri(uri: Uri) {
        runBackupOperation {
            backupRepository.exportCsvToUri(uri)
                .onSuccess { _events.emit(SettingsEvent.CsvExported) }
                .onFailure { emitError(it) }
        }
    }

    fun inspectRestoreUri(uri: Uri) {
        runBackupOperation {
            backupRepository.inspectBackupUri(uri)
                .onSuccess { inspection ->
                    backupStatus.update { it.copy(pendingRestore = inspection) }
                }
                .onFailure { emitError(it) }
        }
    }

    fun inspectAutoSnapshotForRestore() {
        runBackupOperation {
            backupRepository.inspectLatestAutoSnapshot()
                .onSuccess { inspection ->
                    backupStatus.update { it.copy(pendingRestore = inspection) }
                }
                .onFailure { emitError(it) }
        }
    }

    fun dismissPendingRestore() {
        backupStatus.update { it.copy(pendingRestore = null) }
    }

    fun confirmRestore(mode: RestoreMode) {
        val inspection = backupStatus.value.pendingRestore ?: return
        backupStatus.update { it.copy(pendingRestore = null) }
        runBackupOperation {
            backupRepository.restoreBackup(inspection.document, mode)
                .onSuccess { summary ->
                    drafts.value = DraftInputs()
                    _events.emit(SettingsEvent.BackupRestored(summary))
                }
                .onFailure { emitError(it) }
        }
    }

    fun triggerManualAutoSnapshot() {
        runBackupOperation {
            backupRepository.createLocalAutoSnapshot()
                .onSuccess {
                    backupStatus.update { it.copy(hasSnapshot = true) }
                    _events.emit(SettingsEvent.SnapshotCreated)
                }
                .onFailure { emitError(it) }
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckUiState.Checking
            appUpdateRepository.checkForUpdate()
                .onSuccess { info ->
                    if (info.isUpdateAvailable) {
                        _updateCheckState.value = UpdateCheckUiState.UpdateAvailable(info)
                        _showUpdateDialog.value = true
                    } else {
                        _updateCheckState.value = UpdateCheckUiState.UpToDate(info.remoteVersion)
                    }
                }
                .onFailure { error ->
                    _updateCheckState.value = UpdateCheckUiState.Error(
                        error.message ?: "Failed to check for updates"
                    )
                }
        }
    }

    fun startDownload(updateInfo: AppUpdateInfo) {
        if (downloadJob?.isActive == true) return
        val fileName = "himma-v${updateInfo.remoteVersion}.apk"
        downloadJob = viewModelScope.launch {
            _downloadState.value = UpdateDownloadState.Downloading(0, 0, updateInfo.apkSizeBytes)
            appUpdateRepository.downloadUpdate(
                downloadUrl = updateInfo.apkDownloadUrl,
                fileName = fileName,
                onProgress = { percent, downloaded, total ->
                    _downloadState.value = UpdateDownloadState.Downloading(percent, downloaded, total)
                },
            ).onSuccess { file ->
                _downloadState.value = UpdateDownloadState.Completed(file)
            }.onFailure { error ->
                _downloadState.value = UpdateDownloadState.Error(
                    error.message ?: "Download failed",
                )
            }
        }
    }

    fun dismissUpdateDialog() {
        downloadJob?.cancel()
        downloadJob = null
        _showUpdateDialog.value = false
        _downloadState.value = UpdateDownloadState.Idle
    }

    fun canInstallPackages(context: Context): Boolean =
        updateInstaller.canInstallPackages(context)

    fun openInstallPermissionSettings(context: Context): Result<Unit> =
        updateInstaller.openInstallPermissionSettings(context)

    fun startApkInstallation(context: Context, apkFile: File): Result<Unit> =
        updateInstaller.startApkInstallation(context, apkFile)

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCheckUpdates(enabled)
        }
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAnimationsEnabled(enabled)
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setOnboardingCompleted(false)
        }
    }

    fun setAiProvider(provider: AiProvider) {
        aiTestStatus.value = AiTestStatus.Idle
        aiAvailableModels.value = emptyList()
        viewModelScope.launch {
            preferencesRepository.setAiProvider(provider)
        }
    }

    fun setAiModelName(modelName: String) {
        aiTestStatus.value = AiTestStatus.Idle
        viewModelScope.launch {
            preferencesRepository.setAiModelName(modelName)
        }
    }

    fun setAiCustomBaseUrl(baseUrl: String) {
        aiTestStatus.value = AiTestStatus.Idle
        viewModelScope.launch {
            preferencesRepository.setAiCustomBaseUrl(baseUrl)
        }
    }

    fun setAiPermissions(permissions: AiPermissions) {
        viewModelScope.launch {
            preferencesRepository.setAiPermissions(permissions)
        }
    }

    fun saveAiApiKey(rawKey: String) {
        aiTestStatus.value = AiTestStatus.Idle
        viewModelScope.launch {
            val provider = preferencesRepository.preferences.first().aiProvider
            aiCryptoStorage.saveApiKey(provider, rawKey)
            _events.emit(SettingsEvent.AiKeySaved)
        }
    }

    fun clearAiApiKey() {
        aiTestStatus.value = AiTestStatus.Idle
        viewModelScope.launch {
            val provider = preferencesRepository.preferences.first().aiProvider
            aiCryptoStorage.clearApiKey(provider)
        }
    }

    fun testAiConnection(unsavedKey: String) {
        viewModelScope.launch {
            aiTestStatus.value = AiTestStatus.Testing
            val prefs = preferencesRepository.preferences.first()
            val keyToUse = unsavedKey.trim().ifEmpty { aiCryptoStorage.getApiKey(prefs.aiProvider).orEmpty() }
            if (keyToUse.isEmpty() && !prefs.aiProvider.allowsEmptyApiKey(prefs.aiCustomBaseUrl)) {
                aiTestStatus.value = AiTestStatus.Error(AiErrorCode.MISSING_API_KEY, "")
                return@launch
            }
            val config = AiConfig(
                provider = prefs.aiProvider,
                modelName = prefs.aiModelName,
                customBaseUrl = prefs.aiCustomBaseUrl,
                hasApiKey = keyToUse.isNotEmpty(),
                permissions = prefs.aiPermissions,
            )
            val result = aiApiClient.testConnection(config, keyToUse)
            aiTestStatus.value = result.fold(
                onSuccess = { AiTestStatus.Success },
                onFailure = { err ->
                    val aiErr = err as? AiApiException
                    AiTestStatus.Error(
                        code = aiErr?.code ?: AiErrorCode.NETWORK_UNAVAILABLE,
                        detail = err.message.orEmpty(),
                    )
                },
            )
        }
    }

    fun fetchAiModels(unsavedKey: String) {
        viewModelScope.launch {
            isFetchingAiModels.value = true
            aiTestStatus.value = AiTestStatus.Idle
            val prefs = preferencesRepository.preferences.first()
            val keyToUse = unsavedKey.trim().ifEmpty { aiCryptoStorage.getApiKey(prefs.aiProvider).orEmpty() }
            if (keyToUse.isEmpty() && !prefs.aiProvider.allowsEmptyApiKey(prefs.aiCustomBaseUrl)) {
                isFetchingAiModels.value = false
                aiTestStatus.value = AiTestStatus.Error(AiErrorCode.MISSING_API_KEY, "")
                return@launch
            }
            val config = AiConfig(
                provider = prefs.aiProvider,
                modelName = prefs.aiModelName,
                customBaseUrl = prefs.aiCustomBaseUrl,
                hasApiKey = keyToUse.isNotEmpty(),
                permissions = prefs.aiPermissions,
            )
            val result = aiApiClient.fetchAvailableModels(config, keyToUse)
            result.fold(
                onSuccess = { models ->
                    aiAvailableModels.value = models
                },
                onFailure = { err ->
                    val aiErr = err as? AiApiException
                    aiTestStatus.value = AiTestStatus.Error(
                        code = aiErr?.code ?: AiErrorCode.NETWORK_UNAVAILABLE,
                        detail = err.message.orEmpty(),
                    )
                },
            )
            isFetchingAiModels.value = false
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private fun runBackupOperation(block: suspend () -> Unit) {
        viewModelScope.launch {
            if (!backupMutex.tryLock()) return@launch
            backupStatus.update { it.copy(isBusy = true) }
            try {
                block()
            } finally {
                val hasSnapshot = withContext(Dispatchers.IO) {
                    backupRepository.hasLocalAutoSnapshot()
                }
                backupStatus.update {
                    it.copy(
                        isBusy = false,
                        hasSnapshot = hasSnapshot,
                    )
                }
                backupMutex.unlock()
            }
        }
    }

    private suspend fun emitError(throwable: Throwable) {
        val validationError = (throwable as? BackupValidationException)?.error
        _events.emit(SettingsEvent.BackupError(validationError))
    }
}
