package com.example.phsar_agri.data.model

import com.google.firebase.Timestamp

/** One message inside a chat (document in chats/{chatId}/messages). Text OR a photo. */
data class ChatMessage(
    val messageId: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String = "",          // Cloudinary link ("" = text message)
    val createdAt: Timestamp? = null
) {
    val isPhoto: Boolean get() = imageUrl.isNotBlank()
}