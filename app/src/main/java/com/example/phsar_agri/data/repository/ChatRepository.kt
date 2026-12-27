package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.Chat
import com.example.phsar_agri.data.model.ChatMessage
import com.example.phsar_agri.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class ChatRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /** The logged-in user's ID (null = guest). */
    val myId: String? get() = auth.currentUser?.uid

    /**
     * Opens the chat with another user. Creates it the first time.
     * Returns the chatId.
     */
    suspend fun openChat(otherUser: User): Result<String> = runCatching {
        val me = myId ?: throw IllegalStateException("Please log in again.")
        if (otherUser.uid == me) throw IllegalStateException("You can't chat with yourself.")

        val chatId = chatIdFor(me, otherUser.uid)
        val chatRef = db.collection(CHATS).document(chatId)

        // Only create it if it doesn't exist yet
        if (!chatRef.get().await().exists()) {
            val myUser = db.collection("users").document(me).get().await()
                .toObject(User::class.java)

            chatRef.set(
                mapOf(
                    "participants" to listOf(me, otherUser.uid).sorted(),
                    "participantNames" to mapOf(
                        me to (myUser?.name ?: ""),
                        otherUser.uid to otherUser.name
                    ),
                    "participantPhotos" to mapOf(
                        me to (myUser?.profileImageUrl ?: ""),
                        otherUser.uid to otherUser.profileImageUrl
                    ),
                    "lastMessage" to "",
                    "lastSenderId" to "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "unread" to mapOf(me to 0L, otherUser.uid to 0L)
                )
            ).await()
        }
        chatId
    }

    /**
     * Sends a text OR a photo (imageUrl), updates the chat's "last message",
     * and adds 1 to the OTHER person's unread number — all at the same time.
     */
    suspend fun sendMessage(chatId: String, text: String, imageUrl: String = ""): Result<Unit> = runCatching {
        val me = myId ?: throw IllegalStateException("Please log in again.")
        val clean = text.trim()
        if (clean.isEmpty() && imageUrl.isBlank()) throw IllegalArgumentException("Type a message first.")

        // chatId = "uidA_uidB" → the other one is the receiver
        val otherId = chatId.split("_").firstOrNull { it != me }.orEmpty()

        val chatRef = db.collection(CHATS).document(chatId)
        val messageRef = chatRef.collection(MESSAGES).document()

        val messageData = mutableMapOf<String, Any>(
            "senderId" to me,
            "text" to clean,
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (imageUrl.isNotBlank()) messageData["imageUrl"] = imageUrl

        // A batch saves all changes together: either all succeed or all fail
        db.runBatch { batch ->
            batch.set(messageRef, messageData)
            val chatChanges = mutableMapOf<String, Any>(
                "lastMessage" to if (imageUrl.isNotBlank()) PHOTO_MARKER else clean.take(100),
                "lastSenderId" to me,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (otherId.isNotBlank()) {
                chatChanges["unread.$otherId"] = FieldValue.increment(1)   // +1 for the receiver
            }
            batch.update(chatRef, chatChanges)
        }.await()
    }

    /**
     * Deletes one of MY messages (text or photo) for both people.
     * If it was the last message, the chat list shows the message before it.
     */
    suspend fun deleteMessage(chatId: String, messageId: String): Result<Unit> = runCatching {
        val me = myId ?: throw IllegalStateException("Please log in again.")
        val chatRef = db.collection(CHATS).document(chatId)
        val messageRef = chatRef.collection(MESSAGES).document(messageId)

        // Safety: only the sender can delete
        val message = messageRef.get().await()
        if (message.getString("senderId") != me) {
            throw IllegalStateException("You can only delete your own messages.")
        }
        messageRef.delete().await()

        // Update "last message" to the newest message that is left
        val latest = chatRef.collection(MESSAGES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(1)
            .get().await()
            .documents.firstOrNull()

        val latestText = when {
            latest == null -> ""
            !latest.getString("imageUrl").isNullOrBlank() -> PHOTO_MARKER
            else -> latest.getString("text").orEmpty().take(100)
        }
        chatRef.update(
            mapOf(
                "lastMessage" to latestText,
                "lastSenderId" to (latest?.getString("senderId") ?: "")
            )
        ).await()
    }

    /** I opened the chat → my unread number goes back to 0. */
    suspend fun markRead(chatId: String): Result<Unit> = runCatching {
        val me = myId ?: return@runCatching
        db.collection(CHATS).document(chatId)
            .update("unread.$me", 0)
            .await()
    }

    /** All messages in one chat, oldest first. Updates live. */
    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val registration = db.collection(CHATS).document(chatId)
            .collection(MESSAGES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val messages = snapshot?.documents.orEmpty()
                    .map { doc ->
                        ChatMessage(
                            messageId = doc.id,
                            senderId = doc.getString("senderId").orEmpty(),
                            text = doc.getString("text").orEmpty(),
                            imageUrl = doc.getString("imageUrl").orEmpty(),
                            // ESTIMATE: a message I just sent gets a time right away
                            createdAt = doc.getTimestamp(
                                "createdAt",
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        )
                    }
                    .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                trySend(messages)
            }
        awaitClose { registration.remove() }
    }

    /** All my chats that have at least one message, newest first. Updates live. */
    fun observeMyChats(): Flow<List<Chat>> = callbackFlow {
        val me = myId
        if (me == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = db.collection(CHATS)
            .whereArrayContains("participants", me)   // only chats I'm in (the rules require this)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val chats = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.toObject(Chat::class.java)?.copy(chatId = doc.id) }
                    .filter { it.lastMessage.isNotBlank() }     // hide empty chats
                    .sortedByDescending { it.updatedAt?.seconds ?: Long.MAX_VALUE }
                trySend(chats)
            }
        awaitClose { registration.remove() }
    }

    /** Total unread messages in all my chats (for the number on the Chat tab). */
    fun observeUnreadTotal(): Flow<Int> =
        observeMyChats()
            .map { chats ->
                val me = myId.orEmpty()
                chats.sumOf { it.myUnread(me) }
            }
            .catch { emit(0) }   // logged out or no permission → just show nothing

    companion object {
        const val CHATS = "chats"
        const val MESSAGES = "messages"

        /** Saved as "last message" for photos; the chat list shows it as "📷 Photo" / "📷 រូបថត". */
        const val PHOTO_MARKER = "📷"

        /** Same ID whoever starts the chat: the 2 user IDs sorted and joined. */
        fun chatIdFor(userA: String, userB: String): String =
            listOf(userA, userB).sorted().joinToString("_")
    }
}