package com.claude.galaxywatch.data.repository

import com.claude.galaxywatch.data.db.MessageDao
import com.claude.galaxywatch.data.db.MessageEntity
import com.claude.galaxywatch.data.network.ApiResult
import com.claude.galaxywatch.data.network.ClaudeApiClient
import com.claude.galaxywatch.data.network.ClaudeMessage
import kotlinx.coroutines.flow.Flow

class ConversationRepository(
    private val dao: MessageDao,
    private val apiClient: ClaudeApiClient
) {

    val messages: Flow<List<MessageEntity>> = dao.getAllMessages()

    suspend fun sendMessage(userText: String): ApiResult<String> {
        dao.insert(MessageEntity(role = "user", content = userText))

        val history = dao.getRecentMessages(20).map {
            ClaudeMessage(role = it.role, content = it.content)
        }

        val result = apiClient.sendMessage(history)
        if (result is ApiResult.Success) {
            dao.insert(MessageEntity(role = "assistant", content = result.data))
        }
        return result
    }

    suspend fun clearHistory() {
        dao.clearAll()
    }
}
