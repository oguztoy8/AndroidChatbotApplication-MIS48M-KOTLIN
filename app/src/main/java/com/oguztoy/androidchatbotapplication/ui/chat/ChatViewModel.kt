package com.oguztoy.androidchatbotapplication.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.oguztoy.androidchatbotapplication.BuildConfig
import com.oguztoy.androidchatbotapplication.data.local.ChatDatabase
import com.oguztoy.androidchatbotapplication.data.local.ConversationEntity
import com.oguztoy.androidchatbotapplication.data.local.MessageEntity
import com.oguztoy.androidchatbotapplication.data.remote.RetrofitClient
import com.oguztoy.androidchatbotapplication.data.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ChatDatabase.getInstance(application)
    private val repository = ChatRepository(
        db.conversationDao(),
        db.messageDao(),
        RetrofitClient.apiService,
        BuildConfig.GEMINI_API_KEY
    )

    val conversations: StateFlow<List<ConversationEntity>> = repository.getConversations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _activeConversationId = MutableStateFlow<Long?>(null)
    val activeConversationId: StateFlow<Long?> = _activeConversationId.asStateFlow()

    private var messagesJob: Job? = null

    fun startNewConversation() {
        _activeConversationId.value = null
        _messages.value = emptyList()
        _error.value = null
    }

    fun openConversation(id: Long) {
        _activeConversationId.value = id
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            repository.getMessages(id).collect { _messages.value = it }
        }
    }

    fun sendMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val convId = _activeConversationId.value ?: run {
                val newId = repository.createConversation(trimmed)
                _activeConversationId.value = newId
                messagesJob?.cancel()
                messagesJob = viewModelScope.launch {
                    repository.getMessages(newId).collect { _messages.value = it }
                }
                newId
            }

            repository.sendMessage(convId, trimmed)
                .onFailure { _error.value = it.message ?: "Unknown error" }

            _isLoading.value = false
        }
    }

    fun deleteConversation(id: Long) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_activeConversationId.value == id) {
                _activeConversationId.value = null
                _messages.value = emptyList()
            }
        }
    }

    fun dismissError() {
        _error.value = null
    }
}
