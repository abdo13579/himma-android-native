package com.himma.app.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.himma.app.core.database.entity.AiChatMessageEntity
import com.himma.app.core.database.entity.AiConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AiChatDao {

    @Query("SELECT * FROM ai_conversations ORDER BY updated_at DESC")
    fun observeConversations(): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations ORDER BY updated_at DESC")
    suspend fun getAllConversationsOnce(): List<AiConversationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConversation(conversation: AiConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllConversations(conversations: List<AiConversationEntity>)

    @Query("DELETE FROM ai_conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: String)

    @Query("DELETE FROM ai_chat_messages WHERE conversation_id = :conversationId")
    suspend fun deleteMessagesByConversation(conversationId: String)

    @Query("SELECT * FROM ai_chat_messages WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    fun observeMessagesForConversation(conversationId: String): Flow<List<AiChatMessageEntity>>

    @Query("SELECT * FROM ai_chat_messages ORDER BY created_at ASC")
    suspend fun getAllMessagesOnce(): List<AiChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMessage(message: AiChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<AiChatMessageEntity>)

    @Query("DELETE FROM ai_chat_messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)

    @Query("DELETE FROM ai_chat_messages WHERE conversation_id = :conversationId AND created_at >= :fromCreatedAt")
    suspend fun deleteMessagesFrom(conversationId: String, fromCreatedAt: Long)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAllMessages()

    @Query("DELETE FROM ai_conversations")
    suspend fun clearAllConversations()
}
