package com.example.phsar_agri.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.phsar_agri.data.model.Chat
import com.example.phsar_agri.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatListUiState(
    val isLoading: Boolean = true,
    val chats: List<Chat> = emptyList(),   // after search
    val totalCount: Int = 0,               // all my chats
    val errorMessage: String? = null
)

class ChatListViewModel(
    private val repo: ChatRepository = ChatRepository()
) : ViewModel() {

    /** My user ID, used to find "the other person" in each chat. */
    val myId: String get() = repo.myId.orEmpty()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val allChats = MutableStateFlow<List<Chat>?>(null)   // null = loading
    private val error = MutableStateFlow<String?>(null)

    init {
        // Live list of my chats, newest first (includes the unread numbers)
        viewModelScope.launch {
            repo.observeMyChats()
                .catch { e ->
                    error.value = e.message ?: "Could not load your chats."
                    allChats.value = emptyList()
                }
                .collect { allChats.value = it }
        }
    }

    val uiState: StateFlow<ChatListUiState> =
        combine(allChats, _query, error) { chats, q, err ->
            val all = chats.orEmpty()
            val text = q.trim()
            ChatListUiState(
                isLoading = chats == null,
                chats = if (text.isEmpty()) all else all.filter {
                    it.otherName(myId).contains(text, ignoreCase = true) ||
                            it.lastMessage.contains(text, ignoreCase = true)
                },
                totalCount = all.size,
                errorMessage = err
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatListUiState())

    fun onQueryChange(text: String) { _query.value = text }
}