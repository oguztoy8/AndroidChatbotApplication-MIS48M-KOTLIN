package com.oguztoy.androidchatbotapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.oguztoy.androidchatbotapplication.ui.chat.ChatScreen
import com.oguztoy.androidchatbotapplication.ui.chat.ChatViewModel
import com.oguztoy.androidchatbotapplication.ui.chat.HistoryScreen
import com.oguztoy.androidchatbotapplication.ui.theme.ChatbotTheme

class MainActivity : ComponentActivity() {

    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatbotTheme {
                val conversations by viewModel.conversations.collectAsState()
                val messages by viewModel.messages.collectAsState()
                val isLoading by viewModel.isLoading.collectAsState()
                val error by viewModel.error.collectAsState()
                val activeConversationId by viewModel.activeConversationId.collectAsState()

                var showChat by remember { mutableStateOf(false) }

                LaunchedEffect(activeConversationId) {
                    if (activeConversationId != null) showChat = true
                }

                if (showChat) {
                    val title = conversations.find { it.id == activeConversationId }?.title
                        ?: "New Chat"
                    ChatScreen(
                        title = title,
                        messages = messages,
                        isLoading = isLoading,
                        error = error,
                        onSend = viewModel::sendMessage,
                        onBack = {
                            showChat = false
                            viewModel.startNewConversation()
                        },
                        onDismissError = viewModel::dismissError
                    )
                } else {
                    HistoryScreen(
                        conversations = conversations,
                        onNewChat = {
                            viewModel.startNewConversation()
                            showChat = true
                        },
                        onOpenChat = { id ->
                            viewModel.openConversation(id)
                        },
                        onDeleteChat = viewModel::deleteConversation
                    )
                }
            }
        }
    }
}
