package com.oguztoy.androidchatbotapplication.data.repository

import com.oguztoy.androidchatbotapplication.data.local.ConversationDao
import com.oguztoy.androidchatbotapplication.data.local.ConversationEntity
import com.oguztoy.androidchatbotapplication.data.local.MessageDao
import com.oguztoy.androidchatbotapplication.data.local.MessageEntity
import com.oguztoy.androidchatbotapplication.data.remote.Content
import com.oguztoy.androidchatbotapplication.data.remote.GeminiApiService
import com.oguztoy.androidchatbotapplication.data.remote.GeminiRequest
import com.oguztoy.androidchatbotapplication.data.remote.Part
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val apiService: GeminiApiService,
    private val apiKey: String
) {
    fun getConversations(): Flow<List<ConversationEntity>> = conversationDao.getAll()

    fun getMessages(conversationId: Long): Flow<List<MessageEntity>> =
        messageDao.getByConversationId(conversationId)

    suspend fun createConversation(firstMessage: String): Long {
        val title = if (firstMessage.length > 40) firstMessage.take(40) + "…" else firstMessage
        return conversationDao.insert(ConversationEntity(title = title))
    }

    suspend fun sendMessage(conversationId: Long, userText: String): Result<String> {
        messageDao.insert(
            MessageEntity(
                conversationId = conversationId,
                content = userText,
                isFromUser = true
            )
        )

        val history = messageDao.getByConversationIdOnce(conversationId)
        val contents = history.map { msg ->
            Content(
                role = if (msg.isFromUser) "user" else "model",
                parts = listOf(Part(msg.content))
            )
        }

        return try {
            val response = apiService.generateContent(apiKey, GeminiRequest(contents))
            val aiText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(Exception("Empty response from Gemini"))

            messageDao.insert(
                MessageEntity(
                    conversationId = conversationId,
                    content = aiText,
                    isFromUser = false
                )
            )
            Result.success(aiText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(id: Long) {
        messageDao.deleteByConversationId(id)
        conversationDao.deleteById(id)
    }
}
