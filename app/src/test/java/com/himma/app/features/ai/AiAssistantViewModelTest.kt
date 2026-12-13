package com.himma.app.features.ai

import com.himma.app.core.ai.AiApiClient
import com.himma.app.core.ai.AiChatRepository
import com.himma.app.core.ai.AiCompletionResult
import com.himma.app.core.ai.AiCryptoStorage
import com.himma.app.core.ai.AiToolCall
import com.himma.app.core.ai.AiWorkoutToolExecutor
import com.himma.app.core.ai.ToolExecutionOutcome
import com.himma.app.core.database.dao.AiChatDao
import com.himma.app.core.database.entity.AiChatMessageEntity
import com.himma.app.core.database.entity.AiConversationEntity
import com.himma.app.domain.model.AiApiException
import com.himma.app.domain.model.AiErrorCode
import com.himma.app.domain.model.AiMessageRole
import com.himma.app.domain.model.AiProvider
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.PendingAiConfirmation
import com.himma.app.features.onboarding.FakeUserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito

@OptIn(ExperimentalCoroutinesApi::class)
class AiAssistantViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeDao: FakeAiChatDao
    private lateinit var chatRepository: AiChatRepository
    private lateinit var fakePrefsRepo: FakeUserPreferencesRepository
    private lateinit var cryptoStorage: AiCryptoStorage
    private lateinit var apiClient: AiApiClient
    private lateinit var toolExecutor: AiWorkoutToolExecutor
    private val configuredProvidersFlow = MutableStateFlow(setOf(AiProvider.GEMINI))

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeDao = FakeAiChatDao()
        chatRepository = AiChatRepository(fakeDao, testDispatcher)
        fakePrefsRepo = FakeUserPreferencesRepository()
        configuredProvidersFlow.value = setOf(AiProvider.GEMINI)

        cryptoStorage = Mockito.mock(AiCryptoStorage::class.java)
        Mockito.`when`(cryptoStorage.configuredProvidersFlow).thenReturn(configuredProvidersFlow)
        Mockito.`when`(cryptoStorage.hasApiKey(anyNonNull())).thenAnswer { invocation ->
            val provider = invocation.arguments[0] as AiProvider
            provider in configuredProvidersFlow.value
        }
        runBlocking {
            Mockito.`when`(cryptoStorage.getApiKey(anyNonNull())).thenAnswer { invocation ->
                val provider = invocation.arguments[0] as AiProvider
                if (provider in configuredProvidersFlow.value) "test-api-key" else null
            }
        }

        apiClient = Mockito.mock(AiApiClient::class.java)
        toolExecutor = Mockito.mock(AiWorkoutToolExecutor::class.java)
        Mockito.`when`(toolExecutor.availableTools(anyNonNull())).thenReturn(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): AiAssistantViewModel = AiAssistantViewModel(
        aiChatRepository = chatRepository,
        preferencesRepository = fakePrefsRepo,
        cryptoStorage = cryptoStorage,
        apiClient = apiClient,
        toolExecutor = toolExecutor,
    )

    @Test
    fun `init loads most recent existing conversation`() = runTest {
        fakeDao.seedConversation(
            AiConversationEntity(id = "conv_old", title = "Old", createdAt = 100L, updatedAt = 100L),
            AiConversationEntity(id = "conv_new", title = "Newest", createdAt = 200L, updatedAt = 300L),
        )

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        assertEquals("conv_new", viewModel.uiState.value.activeConversationId)
        assertEquals(2, viewModel.uiState.value.conversations.size)
        collector.cancel()
    }

    @Test
    fun `sendMessage persists user and assistant replies on success`() = runTest {
        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(AiCompletionResult(text = "Start with 3x10 bench press.", toolCalls = emptyList()))

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Suggest a chest workout")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isSending)
        assertEquals(1, state.conversations.size)
        assertEquals(2, state.messages.size)
        assertEquals(AiMessageRole.USER, state.messages[0].role)
        assertEquals("Suggest a chest workout", state.messages[0].content)
        assertEquals(AiMessageRole.ASSISTANT, state.messages[1].role)
        assertEquals("Start with 3x10 bench press.", state.messages[1].content)
        assertFalse(state.messages[1].isError)
        collector.cancel()
    }

    @Test
    fun `sendMessage without api key flags settings attention and saves error message`() = runTest {
        configuredProvidersFlow.value = emptySet()
        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Hello coach")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.needsSettingsAttention)
        assertEquals(2, state.messages.size)
        assertTrue(state.messages.last().isError)
        collector.cancel()
    }

    @Test
    fun `sendMessage sets needsSettingsAttention when provider returns INVALID_API_KEY`() = runTest {
        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenAnswer { throw AiApiException(AiErrorCode.INVALID_API_KEY, "Unauthorized") }

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.needsSettingsAttention)
        viewModel.sendMessage("Help me train")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.needsSettingsAttention)
        assertTrue(viewModel.uiState.value.messages.last().isError)
        collector.cancel()
    }

    @Test
    fun `tool call requiring confirmation pauses until confirmed and then resumes`() = runTest {
        val deleteCall = AiToolCall(id = "tc_1", name = "delete_routine", argumentsJson = """{"routineId":"r1"}""")
        val confirmation = PendingAiConfirmation(
            id = "tc_1",
            toolName = "delete_routine",
            title = "Delete Routine",
            description = "Delete Push Routine",
            argumentsJson = """{"routineId":"r1"}""",
        )

        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(
            AiCompletionResult(text = null, toolCalls = listOf(deleteCall)),
            AiCompletionResult(text = "Routine deleted.", toolCalls = emptyList()),
        )
        Mockito.`when`(
            toolExecutor.executeTool(anyNonNull(), anyNonNull(), Mockito.anyBoolean()),
        ).thenReturn(ToolExecutionOutcome.NeedsConfirmation(confirmation))
        Mockito.`when`(
            toolExecutor.executeConfirmedDelete(anyNonNull(), anyNonNull(), Mockito.anyBoolean()),
        ).thenReturn(ToolExecutionOutcome.Completed(resultJson = """{"ok":true}""", actionSummary = "Deleted Push"))

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Delete my push routine")
        advanceUntilIdle()

        assertEquals(confirmation, viewModel.uiState.value.pendingConfirmation)

        viewModel.confirmPendingAction()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingConfirmation)
        val assistantReply = viewModel.uiState.value.messages.last()
        assertEquals("Routine deleted.", assistantReply.content)
        assertEquals(listOf("Deleted Push"), assistantReply.actionsSummary)
        collector.cancel()
    }

    @Test
    fun `dismissPendingAction cancels deletion and resumes conversation`() = runTest {
        val deleteCall = AiToolCall(id = "tc_2", name = "delete_routine", argumentsJson = """{"routineId":"r1"}""")
        val confirmation = PendingAiConfirmation(
            id = "tc_2",
            toolName = "delete_routine",
            title = "Delete Routine",
            description = "Details",
            argumentsJson = """{"routineId":"r1"}""",
        )

        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(
            AiCompletionResult(text = null, toolCalls = listOf(deleteCall)),
            AiCompletionResult(text = "Okay, kept your routine.", toolCalls = emptyList()),
        )
        Mockito.`when`(
            toolExecutor.executeTool(anyNonNull(), anyNonNull(), Mockito.anyBoolean()),
        ).thenReturn(ToolExecutionOutcome.NeedsConfirmation(confirmation))

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Delete routine")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.pendingConfirmation)

        viewModel.dismissPendingAction()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingConfirmation)
        assertEquals("Okay, kept your routine.", viewModel.uiState.value.messages.last().content)
        collector.cancel()
    }

    @Test
    fun `conversation management selects, starts new, deletes, and clears chat`() = runTest {
        fakeDao.seedConversation(
            AiConversationEntity(id = "c1", title = "Conv 1", createdAt = 100L, updatedAt = 200L),
            AiConversationEntity(id = "c2", title = "Conv 2", createdAt = 100L, updatedAt = 150L),
        )
        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        assertEquals("c1", viewModel.uiState.value.activeConversationId)

        viewModel.selectConversation("c2")
        advanceUntilIdle()
        assertEquals("c2", viewModel.uiState.value.activeConversationId)

        viewModel.startNewConversation()
        advanceUntilIdle()
        assertNotEquals("c1", viewModel.uiState.value.activeConversationId)
        assertNotEquals("c2", viewModel.uiState.value.activeConversationId)

        viewModel.selectConversation("c1")
        advanceUntilIdle()
        viewModel.clearChat()
        advanceUntilIdle()
        assertEquals(listOf("c2"), viewModel.uiState.value.conversations.map { it.id })
        assertEquals("c2", viewModel.uiState.value.activeConversationId)
        collector.cancel()
    }

    @Test
    fun `deleteMessage and editAndResendMessage update message history`() = runTest {
        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(
            AiCompletionResult(text = "First answer", toolCalls = emptyList()),
            AiCompletionResult(text = "Updated answer", toolCalls = emptyList()),
        )

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Initial question")
        advanceUntilIdle()
        val userMsg = viewModel.uiState.value.messages.first()
        val assistantMsg = viewModel.uiState.value.messages.last()

        viewModel.deleteMessage(assistantMsg.id)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.messages.size)

        viewModel.editAndResendMessage(userMsg, "Edited question")
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.messages.size)
        assertEquals("Edited question", viewModel.uiState.value.messages[0].content)
        assertEquals("Updated answer", viewModel.uiState.value.messages[1].content)
        collector.cancel()
    }

    @Test
    fun `formatErrorMessage returns distinct localized Arabic and English messages for every error code`() {
        val viewModel = createViewModel()
        AiErrorCode.entries.forEach { code ->
            val ar = viewModel.formatErrorMessage(AiApiException(code, "detail"), isArabic = true)
            val en = viewModel.formatErrorMessage(AiApiException(code, "detail"), isArabic = false)
            assertTrue("Arabic message blank for $code", ar.isNotBlank())
            assertTrue("English message blank for $code", en.isNotBlank())
            assertNotEquals("Arabic and English should differ for $code", ar, en)
        }
    }

    @Test
    fun `language preference propagates to error formatting`() = runTest {
        configuredProvidersFlow.value = emptySet()
        fakePrefsRepo.setLanguage(AppLanguage.ENGLISH)
        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("Hi")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.messages.last().content.contains("API key"))
        collector.cancel()
    }

    @Test
    fun `switching conversations preserves pendingConfirmation per conversation`() = runTest {
        val deleteCall = AiToolCall(id = "tc_keep", name = "delete_routine", argumentsJson = """{"routineId":"r1"}""")
        val confirmation = PendingAiConfirmation(
            id = "tc_keep",
            toolName = "delete_routine",
            title = "Delete Routine",
            description = "Delete Push",
            argumentsJson = """{"routineId":"r1"}""",
        )
        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(AiCompletionResult(text = null, toolCalls = listOf(deleteCall)))
        Mockito.`when`(
            toolExecutor.executeTool(anyNonNull(), anyNonNull(), Mockito.anyBoolean()),
        ).thenReturn(ToolExecutionOutcome.NeedsConfirmation(confirmation))

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()
        val conv1Id = viewModel.uiState.value.activeConversationId

        viewModel.sendMessage("Delete push")
        advanceUntilIdle()
        assertEquals(confirmation, viewModel.uiState.value.pendingConfirmation)

        viewModel.startNewConversation()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.pendingConfirmation)

        viewModel.selectConversation(conv1Id)
        advanceUntilIdle()
        assertEquals(confirmation, viewModel.uiState.value.pendingConfirmation)
        collector.cancel()
    }

    @Test
    fun `rapid double sendMessage only dispatches once while sending`() = runTest {
        Mockito.`when`(
            apiClient.streamChat(anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull(), anyNonNull()),
        ).thenReturn(AiCompletionResult(text = "Answer", toolCalls = emptyList()))

        val viewModel = createViewModel()
        val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }
        advanceUntilIdle()

        viewModel.sendMessage("First tap")
        viewModel.sendMessage("Second rapid tap")
        advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.messages.size)
        assertEquals("First tap", viewModel.uiState.value.messages[0].content)
        collector.cancel()
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> anyNonNull(): T {
        Mockito.any<T>()
        return null as T
    }
}

private class FakeAiChatDao : AiChatDao {
    private val conversations = MutableStateFlow<List<AiConversationEntity>>(emptyList())
    private val messages = MutableStateFlow<List<AiChatMessageEntity>>(emptyList())

    fun seedConversation(vararg items: AiConversationEntity) {
        conversations.value = (conversations.value + items).sortedByDescending { it.updatedAt }
    }

    override fun observeConversations(): Flow<List<AiConversationEntity>> =
        conversations.map { list -> list.sortedByDescending { it.updatedAt } }

    override suspend fun getAllConversationsOnce(): List<AiConversationEntity> =
        conversations.value.sortedByDescending { it.updatedAt }

    override suspend fun upsertConversation(conversation: AiConversationEntity) {
        conversations.value = (conversations.value.filterNot { it.id == conversation.id } + conversation)
            .sortedByDescending { it.updatedAt }
    }

    override suspend fun insertAllConversations(conversations: List<AiConversationEntity>) {
        conversations.forEach { upsertConversation(it) }
    }

    override suspend fun deleteConversationById(conversationId: String) {
        conversations.value = conversations.value.filterNot { it.id == conversationId }
    }

    override suspend fun deleteMessagesByConversation(conversationId: String) {
        messages.value = messages.value.filterNot { it.conversationId == conversationId }
    }

    override fun observeMessagesForConversation(conversationId: String): Flow<List<AiChatMessageEntity>> =
        messages.map { list ->
            list.filter { it.conversationId == conversationId }.sortedBy { it.createdAt }
        }

    override suspend fun getAllMessagesOnce(): List<AiChatMessageEntity> =
        messages.value.sortedBy { it.createdAt }

    override suspend fun upsertMessage(message: AiChatMessageEntity) {
        messages.value = (messages.value.filterNot { it.id == message.id } + message)
            .sortedBy { it.createdAt }
    }

    override suspend fun insertAll(messages: List<AiChatMessageEntity>) {
        messages.forEach { upsertMessage(it) }
    }

    override suspend fun deleteMessageById(messageId: String) {
        messages.value = messages.value.filterNot { it.id == messageId }
    }

    override suspend fun deleteMessagesFrom(conversationId: String, fromCreatedAt: Long) {
        messages.value = messages.value.filterNot {
            it.conversationId == conversationId && it.createdAt >= fromCreatedAt
        }
    }

    override suspend fun clearAllMessages() {
        messages.value = emptyList()
    }

    override suspend fun clearAllConversations() {
        conversations.value = emptyList()
    }
}
