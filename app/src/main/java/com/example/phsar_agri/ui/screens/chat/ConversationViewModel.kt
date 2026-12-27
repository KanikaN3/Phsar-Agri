package com.example.phsar_agri.ui.screens.chat

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.ChatMessage
import com.example.phsar_agri.data.model.User
import com.example.phsar_agri.data.repository.ChatRepository
import com.example.phsar_agri.data.repository.FarmerRepository
import com.example.phsar_agri.data.repository.ImageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConversationUiState(
    val isLoading: Boolean = true,
    val otherUser: User? = null,              // the person I'm chatting with
    val chatId: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val isSendingPhoto: Boolean = false,      // photo is uploading to Cloudinary
    val errorMessage: String? = null
)

class ConversationViewModel(
    private val chatRepo: ChatRepository = ChatRepository(),
    private val farmerRepo: FarmerRepository = FarmerRepository(),
    private val imageRepo: ImageRepository = ImageRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConversationUiState())
    val uiState: StateFlow<ConversationUiState> = _uiState.asStateFlow()

    /** My user ID, used to know which bubbles are mine. */
    val myId: String get() = chatRepo.myId.orEmpty()

    private var loadedFor: String? = null

    /** 1. Load the other person  2. Open (or create) the chat  3. Watch the messages live */
    fun load(otherUserId: String) {
        if (loadedFor == otherUserId) return
        loadedFor = otherUserId

        viewModelScope.launch {
            // 1. Who am I talking to? (name, photo, role)
            val other = farmerRepo.getFarmer(otherUserId).getOrNull()
            if (other == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "This user isn't available.") }
                return@launch
            }
            _uiState.update { it.copy(otherUser = other) }

            // 2. Open the chat (creates it the first time)
            val chatId = chatRepo.openChat(other).getOrElse { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Could not open the chat.") }
                return@launch
            }
            _uiState.update { it.copy(isLoading = false, chatId = chatId) }

            // I opened the chat → my unread number goes back to 0
            chatRepo.markRead(chatId)

            // 3. Messages, live
            chatRepo.observeMessages(chatId)
                .catch { e -> _uiState.update { it.copy(errorMessage = e.message ?: "Could not load messages.") } }
                .collect { list ->
                    _uiState.update { it.copy(messages = list, errorMessage = null) }
                    // A new message from the other person arrived while I'm looking → it's already read
                    val last = list.lastOrNull()
                    if (last != null && last.senderId != myId) {
                        chatRepo.markRead(chatId)
                    }
                }
        }
    }

    /** Sends a text message. It appears right away, because the live list shows it before the server confirms. */
    fun send(text: String) {
        val chatId = _uiState.value.chatId ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            chatRepo.sendMessage(chatId, text).onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message ?: "Message not sent. Please try again.") }
            }
        }
    }

    /** Uploads a photo to Cloudinary, then sends it as a message. */
    fun sendPhoto(context: Context, uri: Uri) {
        val chatId = _uiState.value.chatId ?: return
        if (_uiState.value.isSendingPhoto) return
        val appContext = context.applicationContext
        _uiState.update { it.copy(isSendingPhoto = true, errorMessage = null) }
        viewModelScope.launch {
            imageRepo.uploadImage(appContext, uri)
                .onSuccess { url ->
                    chatRepo.sendMessage(chatId, text = "", imageUrl = url).onFailure { e ->
                        _uiState.update { it.copy(errorMessage = e.message ?: "Photo not sent. Please try again.") }
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = e.message ?: "Photo upload failed. Please try again.") }
                }
            _uiState.update { it.copy(isSendingPhoto = false) }
        }
    }

    /** Deletes one of my messages (for both people). The live list removes it by itself. */
    fun deleteMessage(messageId: String) {
        val chatId = _uiState.value.chatId ?: return
        viewModelScope.launch {
            chatRepo.deleteMessage(chatId, messageId).onFailure { e ->
                _uiState.update { it.copy(errorMessage = e.message ?: "Could not delete the message.") }
            }
        }
    }
}