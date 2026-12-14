package com.himma.app.features.ai

import com.himma.app.core.theme.HimmaIcons
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.R
import com.himma.app.domain.model.AiChatMessage
import com.himma.app.domain.model.AiConversation
import com.himma.app.domain.model.AiMessageRole
import com.himma.app.domain.model.PendingAiConfirmation
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AiAssistantViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var inputText by rememberSaveable { mutableStateOf("") }
    var editingMessage by remember { mutableStateOf<AiChatMessage?>(null) }
    var showConversationsSheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(state.messages.size, state.pendingConfirmation, state.streamingText) {
        if (state.messages.isNotEmpty() || state.streamingText != null) {
            val targetIdx = (state.messages.size - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    if (showConversationsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConversationsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            ConversationsSheetContent(
                conversations = state.conversations,
                activeConversationId = state.activeConversationId,
                onSelect = { convId ->
                    viewModel.selectConversation(convId)
                    showConversationsSheet = false
                },
                onNewChat = {
                    viewModel.startNewConversation()
                    showConversationsSheet = false
                },
                onDelete = viewModel::deleteConversation,
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                OutlinedButton(
                    onClick = { showConversationsSheet = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.heightIn(min = 40.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(id = R.string.ai_conversations_btn),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                IconButton(
                    onClick = viewModel::startNewConversation,
                    modifier = Modifier.size(44.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.AddComment,
                        contentDescription = stringResource(id = R.string.ai_new_chat),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text(
                text = state.config.modelName,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 4.dp),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (!state.config.hasApiKey &&
                !state.config.provider.allowsEmptyApiKey(state.config.customBaseUrl) &&
                state.messages.isEmpty()
            ) {
                AiNotConfiguredCard(
                    onOpenSettings = onOpenSettings,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )
            } else if (state.messages.isEmpty()) {
                AiEmptyPromptsView(
                    onPromptClick = { prompt ->
                        viewModel.sendMessage(prompt)
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp),
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(
                        items = state.messages,
                        key = { it.id },
                    ) { message ->
                        AiMessageBubble(
                            message = message,
                            showOpenSettings = message.isError && state.needsSettingsAttention,
                            onOpenSettings = onOpenSettings,
                            onEdit = {
                                editingMessage = message
                                inputText = message.content
                            },
                            onResend = { viewModel.resendMessage(message) },
                            onCopy = { clipboardManager.setText(AnnotatedString(message.content)) },
                            onDelete = { viewModel.deleteMessage(message.id) },
                        )
                    }

                    state.pendingConfirmation?.let { pending ->
                        item(key = "pending_${pending.id}") {
                            AiConfirmationCard(
                                confirmation = pending,
                                onConfirm = viewModel::confirmPendingAction,
                                onCancel = viewModel::dismissPendingAction,
                            )
                        }
                    }

                    if (state.isSending) {
                        val streaming = state.streamingText
                        if (!streaming.isNullOrEmpty()) {
                            item(key = "streaming_bubble") {
                                AiStreamingBubble(text = streaming)
                            }
                        } else {
                            item(key = "typing_indicator") {
                                val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (isRtl) Arrangement.End else Arrangement.Start,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Text(
                                            text = stringResource(id = R.string.ai_thinking),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        editingMessage?.let { editing ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                shape = RoundedCornerShape(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.ai_editing_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(
                        onClick = {
                            editingMessage = null
                            inputText = ""
                        },
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.ai_confirm_cancel),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(stringResource(id = R.string.ai_input_placeholder)) },
                maxLines = 4,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (inputText.isNotBlank() && !state.isSending && state.pendingConfirmation == null) {
                            val text = inputText
                            val editing = editingMessage
                            inputText = ""
                            editingMessage = null
                            if (editing != null) {
                                viewModel.editAndResendMessage(editing, text)
                            } else {
                                viewModel.sendMessage(text)
                            }
                        }
                    },
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f),
            )
            if (state.isSending) {
                FilledIconButton(
                    onClick = viewModel::stopRequest,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.Stop,
                        contentDescription = stringResource(id = R.string.ai_stop),
                    )
                }
            } else {
                FilledIconButton(
                    onClick = {
                        val text = inputText
                        val editing = editingMessage
                        inputText = ""
                        editingMessage = null
                        if (editing != null) {
                            viewModel.editAndResendMessage(editing, text)
                        } else {
                            viewModel.sendMessage(text)
                        }
                    },
                    enabled = inputText.isNotBlank() && state.pendingConfirmation == null,
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(id = R.string.ai_send),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConversationsSheetContent(
    conversations: List<AiConversation>,
    activeConversationId: String,
    onSelect: (String) -> Unit,
    onNewChat: () -> Unit,
    onDelete: (String) -> Unit,
) {
    val formatter = remember {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(id = R.string.ai_conversations_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            FilledTonalButton(
                onClick = onNewChat,
                modifier = Modifier.heightIn(min = 44.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.AddComment,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(stringResource(id = R.string.ai_new_chat))
            }
        }

        if (conversations.isEmpty()) {
            Text(
                text = stringResource(id = R.string.ai_conversations_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = conversations,
                    key = { it.id },
                ) { conv ->
                    val isActive = conv.id == activeConversationId
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(conv.id) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = conv.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = Instant.ofEpochMilli(conv.updatedAt)
                                        .atZone(ZoneId.systemDefault())
                                        .format(formatter),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onDelete(conv.id) },
                                modifier = Modifier.size(44.dp),
                            ) {
                                Icon(
                                    imageVector = HimmaIcons.Rounded.DeleteOutline,
                                    contentDescription = stringResource(id = R.string.ai_delete_conversation),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiNotConfiguredCard(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = HimmaIcons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = stringResource(id = R.string.ai_setup_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(id = R.string.ai_setup_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            FilledTonalButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(id = R.string.ai_open_settings))
            }
        }
    }
}

@Composable
private fun AiEmptyPromptsView(
    onPromptClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prompts = listOf(
        stringResource(id = R.string.ai_prompt_1),
        stringResource(id = R.string.ai_prompt_2),
        stringResource(id = R.string.ai_prompt_3),
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = HimmaIcons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp),
        )
        Text(
            text = stringResource(id = R.string.ai_welcome_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
        ) {
            items(prompts) { prompt ->
                AssistChip(
                    onClick = { onPromptClick(prompt) },
                    label = { Text(prompt) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AiMessageBubble(
    message: AiChatMessage,
    showOpenSettings: Boolean,
    onOpenSettings: () -> Unit,
    onEdit: () -> Unit,
    onResend: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    val isUser = message.role == AiMessageRole.USER
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    var menuExpanded by remember { mutableStateOf(false) }
    val containerColor = when {
        message.isError -> MaterialTheme.colorScheme.errorContainer
        isUser -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        message.isError -> MaterialTheme.colorScheme.onErrorContainer
        isUser -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    // Keep user messages on the Right and AI messages on the Left in both Arabic (RTL) and English (LTR)
    val bubbleArrangement = if (isUser) {
        if (isRtl) Arrangement.Start else Arrangement.End
    } else {
        if (isRtl) Arrangement.End else Arrangement.Start
    }
    val sharpOnStart = isRtl == isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = bubbleArrangement,
    ) {
        Box {
            Surface(
                color = containerColor,
                contentColor = contentColor,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (sharpOnStart) 4.dp else 18.dp,
                    bottomEnd = if (sharpOnStart) 18.dp else 4.dp,
                ),
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = { menuExpanded = true },
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (isUser || message.isError) {
                        SelectionContainer {
                            Text(
                                text = message.content,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    } else {
                        SelectionContainer {
                            AiMarkdownText(
                                markdown = message.content,
                                color = contentColor,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = HimmaIcons.Rounded.ContentCopy,
                                    contentDescription = stringResource(id = R.string.ai_msg_copy),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    if (message.actionsSummary.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            message.actionsSummary.forEach { action ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = HimmaIcons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = action,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                    if (showOpenSettings) {
                        Spacer(modifier = Modifier.height(2.dp))
                        OutlinedButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(id = R.string.ai_open_settings))
                        }
                    }
                }
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                if (isUser) {
                    DropdownMenuItem(
                        text = { Text(stringResource(id = R.string.ai_msg_edit)) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Edit, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(id = R.string.ai_msg_resend)) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                        },
                        onClick = {
                            menuExpanded = false
                            onResend()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(id = R.string.ai_msg_copy)) },
                    leadingIcon = {
                        Icon(imageVector = HimmaIcons.Rounded.ContentCopy, contentDescription = null)
                    },
                    onClick = {
                        menuExpanded = false
                        onCopy()
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(id = R.string.ai_msg_delete),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = HimmaIcons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun AiConfirmationCard(
    confirmation: PendingAiConfirmation,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
                Text(
                    text = confirmation.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = confirmation.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.ai_confirm_cancel))
                }
                Button(
                    onClick = onConfirm,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.ai_confirm_delete))
                }
            }
        }
    }
}

@Composable
private fun AiStreamingBubble(text: String) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isRtl) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isRtl) 18.dp else 4.dp,
                bottomEnd = if (isRtl) 4.dp else 18.dp,
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AiMarkdownText(
                    markdown = text,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 1.5.dp,
                    )
                    Text(
                        text = stringResource(id = R.string.ai_thinking),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
