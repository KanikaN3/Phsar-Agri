package com.example.phsar_agri.data.model

import com.google.firebase.Timestamp

/** One conversation between 2 users (document in the "chats" collection). */
data class Chat(
    val chatId: String = "",
    val participants: List<String> = emptyList(),            // the 2 user IDs
    val participantNames: Map<String, String> = emptyMap(),  // uid -> name
    val participantPhotos: Map<String, String> = emptyMap(), // uid -> photo link
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val updatedAt: Timestamp? = null,
    val unread: Map<String, Long> = emptyMap()               // uid -> messages not read yet
) {
    /** The ID of the other person (not me). */
    fun otherUserId(myId: String): String = participants.firstOrNull { it != myId }.orEmpty()

    /** The other person's name. */
    fun otherName(myId: String): String = participantNames[otherUserId(myId)].orEmpty()

    /** The other person's photo link ("" if none). */
    fun otherPhoto(myId: String): String = participantPhotos[otherUserId(myId)].orEmpty()

    /** How many messages I haven't read yet in this chat. */
    fun myUnread(myId: String): Int = (unread[myId] ?: 0L).toInt()
}