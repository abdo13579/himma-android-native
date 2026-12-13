package com.himma.app.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiPermissions
import com.himma.app.domain.model.AiProvider

@Composable
internal fun AiSettingsCard(
    state: SettingsUiState,
    onProviderChange: (AiProvider) -> Unit,
    onModelNameChange: (String) -> Unit,
    onCustomBaseUrlChange: (String) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onTestConnection: (String) -> Unit,
    onFetchModels: (String) -> Unit,
    onPermissionsChange: (AiPermissions) -> Unit,
) {
    val prefs = state.preferences
    var apiKeyInput by remember(prefs.aiProvider) { mutableStateOf("") }
    var showKey by remember(prefs.aiProvider) { mutableStateOf(false) }
    var modelInput by rememberSaveable(prefs.aiProvider) { mutableStateOf(prefs.aiModelName) }
    var baseUrlInput by rememberSaveable(prefs.aiProvider) { mutableStateOf(prefs.aiCustomBaseUrl) }

    LaunchedEffect(prefs.aiModelName) {
        if (modelInput != prefs.aiModelName) {
            modelInput = prefs.aiModelName
        }
    }
    LaunchedEffect(prefs.aiCustomBaseUrl) {
        if (baseUrlInput != prefs.aiCustomBaseUrl) {
            baseUrlInput = prefs.aiCustomBaseUrl
        }
    }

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
                    imageVector = HimmaIcons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(id = R.string.settings_section_ai),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Text(
                text = stringResource(id = R.string.settings_ai_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                AiProvider.entries.forEachIndexed { index, provider ->
                    val label = when (provider) {
                        AiProvider.GEMINI -> stringResource(id = R.string.ai_provider_gemini)
                        AiProvider.OPENAI -> stringResource(id = R.string.ai_provider_openai)
                        AiProvider.CUSTOM_OPENAI -> stringResource(id = R.string.ai_provider_custom)
                    }
                    SegmentedButton(
                        selected = prefs.aiProvider == provider,
                        onClick = { onProviderChange(provider) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = AiProvider.entries.size,
                        ),
                    ) {
                        Text(label, maxLines = 1)
                    }
                }
            }

            OutlinedTextField(
                value = apiKeyInput,
                onValueChange = { apiKeyInput = it },
                label = { Text(stringResource(id = R.string.settings_ai_api_key_label)) },
                placeholder = {
                    Text(
                        if (state.aiHasApiKey) {
                            stringResource(id = R.string.settings_ai_api_key_saved_hint)
                        } else {
                            stringResource(id = R.string.settings_ai_api_key_placeholder)
                        },
                    )
                },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) HimmaIcons.Rounded.VisibilityOff else HimmaIcons.Rounded.Visibility,
                            contentDescription = stringResource(id = R.string.settings_ai_toggle_key_visibility),
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = {
                        onSaveApiKey(apiKeyInput)
                        apiKeyInput = ""
                    },
                    enabled = apiKeyInput.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.settings_ai_save_key))
                }
                OutlinedButton(
                    onClick = { onTestConnection(apiKeyInput) },
                    enabled = state.aiTestStatus !is AiTestStatus.Testing && (state.aiHasApiKey || apiKeyInput.isNotBlank()),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    if (state.aiTestStatus is AiTestStatus.Testing) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(id = R.string.settings_ai_test_connection))
                    }
                }
            }

            if (state.aiHasApiKey) {
                OutlinedButton(
                    onClick = {
                        apiKeyInput = ""
                        onClearApiKey()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.settings_ai_clear_key))
                }
            }

            when (val status = state.aiTestStatus) {
                is AiTestStatus.Success -> {
                    Text(
                        text = stringResource(id = R.string.settings_ai_test_success),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                is AiTestStatus.Error -> {
                    val errText = when (status.code) {
                        AiErrorCode.MISSING_API_KEY -> stringResource(id = R.string.settings_ai_error_missing_key)
                        AiErrorCode.INVALID_API_KEY -> stringResource(id = R.string.settings_ai_error_invalid_key)
                        AiErrorCode.INVALID_MODEL_OR_URL -> stringResource(id = R.string.settings_ai_error_invalid_model_url)
                        AiErrorCode.RATE_LIMITED -> stringResource(id = R.string.settings_ai_error_rate_limited)
                        AiErrorCode.NETWORK_UNAVAILABLE -> stringResource(id = R.string.settings_ai_error_network)
                        else -> stringResource(id = R.string.settings_ai_error_generic, status.detail)
                    }
                    Text(
                        text = if (status.detail.isNotBlank() && status.code != AiErrorCode.BAD_REQUEST) {
                            "$errText\n(${status.detail})"
                        } else {
                            errText
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                else -> Unit
            }

            OutlinedTextField(
                value = modelInput,
                onValueChange = {
                    modelInput = it
                    onModelNameChange(it)
                },
                label = { Text(stringResource(id = R.string.settings_ai_model_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = { onFetchModels(apiKeyInput) },
                enabled = !state.isFetchingAiModels && (state.aiHasApiKey || apiKeyInput.isNotBlank()),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                if (state.isFetchingAiModels) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(id = R.string.settings_ai_fetch_models))
                }
            }

            if (state.aiAvailableModels.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.aiAvailableModels) { model ->
                        FilterChip(
                            selected = modelInput == model,
                            onClick = {
                                modelInput = model
                                onModelNameChange(model)
                            },
                            label = { Text(model, maxLines = 1) },
                        )
                    }
                }
            }

            if (prefs.aiProvider == AiProvider.CUSTOM_OPENAI) {
                OutlinedTextField(
                    value = baseUrlInput,
                    onValueChange = {
                        baseUrlInput = it
                        onCustomBaseUrlChange(it)
                    },
                    label = { Text(stringResource(id = R.string.settings_ai_base_url_label)) },
                    placeholder = { Text("https://api.openai.com/v1") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(id = R.string.settings_ai_permissions_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )

            val perms = prefs.aiPermissions
            AiPermissionSwitchRow(
                label = stringResource(id = R.string.settings_ai_perm_read),
                checked = perms.allowReadWorkoutData,
                onCheckedChange = { onPermissionsChange(perms.copy(allowReadWorkoutData = it)) },
            )
            AiPermissionSwitchRow(
                label = stringResource(id = R.string.settings_ai_perm_create),
                checked = perms.allowCreate,
                onCheckedChange = { onPermissionsChange(perms.copy(allowCreate = it)) },
            )
            AiPermissionSwitchRow(
                label = stringResource(id = R.string.settings_ai_perm_edit),
                checked = perms.allowEdit,
                onCheckedChange = { onPermissionsChange(perms.copy(allowEdit = it)) },
            )
            AiPermissionSwitchRow(
                label = stringResource(id = R.string.settings_ai_perm_delete),
                checked = perms.allowDelete,
                onCheckedChange = { onPermissionsChange(perms.copy(allowDelete = it)) },
            )
        }
    }
}

@Composable
internal fun AiPermissionSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 4.dp),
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
        Switch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}
