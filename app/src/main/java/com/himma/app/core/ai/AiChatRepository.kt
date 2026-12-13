package com.himma.app.core.ai

import com.himma.app.core.database.dao.AiChatDao
import com.himma.app.core.database.entity.AiChatMessageEntity
import com.himma.app.core.database.entity.AiConversationEntity
import com.himma.app.domain.model.AiChatMessage
import com.himma.app.domain.model.AiConversation
import com.himma.app.domain.model.AiMessageRole
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Singleton
class AiChatRepository internal constructor(
    private val aiChatDao: AiChatDao,
    private val ioDispatcher: CoroutineDispatcher,
) {
    @Inject
    constructor(aiChatDao: AiChatDao) : this(aiChatDao, Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true }

    fun observeConversations(): Flow<List<AiConversation>> =
        aiChatDao.observeConversations().map { entities ->
            entities.map {
                AiConversation(
                    id = it.id,
                    title = it.title,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt,
                )
            }
        }

    fun observeMessages(conversationId: String): Flow<List<AiChatMessage>> =
        aiChatDao.observeMessagesForConversation(conversationId).map { entities ->
            entities.map { it.toDomain() }
        }

    suspend fun upsertConversation(conversation: AiConversation) = withContext(ioDispatcher) {
        aiChatDao.upsertConversation(
            AiConversationEntity(
                id = conversation.id,
                title = conversation.title,
                createdAt = conversation.createdAt,
                updatedAt = conversation.updatedAt,
            ),
        )
    }

    suspend fun saveMessage(message: AiChatMessage) = withContext(ioDispatcher) {
        aiChatDao.upsertMessage(message.toEntity())
    }

    suspend fun deleteMessage(messageId: String) = withContext(ioDispatcher) {
        aiChatDao.deleteMessageById(messageId)
    }

    suspend fun deleteMessagesFrom(conversationId: String, fromCreatedAt: Long) = withContext(ioDispatcher) {
        aiChatDao.deleteMessagesFrom(conversationId, fromCreatedAt)
    }

    suspend fun deleteConversation(conversationId: String) = withContext(ioDispatcher) {
        aiChatDao.deleteMessagesByConversation(conversationId)
        aiChatDao.deleteConversationById(conversationId)
    }

    suspend fun clearHistory() = withContext(ioDispatcher) {
        aiChatDao.clearAllMessages()
        aiChatDao.clearAllConversations()
    }

    private fun AiChatMessageEntity.toDomain(): AiChatMessage {
        val actions = runCatching {
            json.decodeFromString<List<String>>(actionsSummaryJson)
        }.getOrDefault(emptyList())
        return AiChatMessage(
            id = id,
            conversationId = conversationId,
            role = AiMessageRole.fromWireName(role),
            content = content,
            actionsSummary = actions,
            isError = isError,
            createdAt = createdAt,
        )
    }

    private fun AiChatMessage.toEntity(): AiChatMessageEntity = AiChatMessageEntity(
        id = id,
        conversationId = conversationId,
        role = role.wireName,
        content = content,
        actionsSummaryJson = json.encodeToString(actionsSummary),
        isError = isError,
        createdAt = createdAt,
    )
}
