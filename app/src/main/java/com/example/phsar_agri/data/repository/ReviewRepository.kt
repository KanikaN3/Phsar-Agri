package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.Review
import com.example.phsar_agri.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ReviewRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /** The logged-in user's ID (null = guest). */
    val myId: String? get() = auth.currentUser?.uid

    /** My review of this farmer, or null if I haven't reviewed them yet. */
    suspend fun getMyReview(farmerId: String): Result<Review?> = runCatching {
        val me = myId ?: return@runCatching null
        val doc = db.collection(REVIEWS).document(reviewIdFor(farmerId, me)).get().await()
        doc.toObject(Review::class.java)?.copy(reviewId = doc.id)
    }

    /** Creates my review, or updates it if I already reviewed this farmer. */
    suspend fun saveReview(farmerId: String, rating: Int, comment: String): Result<Unit> = runCatching {
        val me = myId ?: throw IllegalStateException("Please log in to write a review.")
        if (farmerId == me) throw IllegalStateException("You can't review yourself.")
        if (rating !in 1..5) throw IllegalArgumentException("Choose 1 to 5 stars.")

        // My name and photo are saved with the review so others can see who wrote it
        val myUser = db.collection("users").document(me).get().await()
            .toObject(User::class.java)
        val myName = myUser?.name.orEmpty()
        val myPhoto = myUser?.profileImageUrl.orEmpty()

        val ref = db.collection(REVIEWS).document(reviewIdFor(farmerId, me))
        val exists = ref.get().await().exists()

        if (exists) {
            // Edit: keep createdAt, change the rest
            ref.update(
                mapOf(
                    "rating" to rating,
                    "comment" to comment.trim(),
                    "reviewerName" to myName,
                    "reviewerPhotoUrl" to myPhoto,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            // New review
            ref.set(
                mapOf(
                    "farmerId" to farmerId,
                    "reviewerId" to me,
                    "reviewerName" to myName,
                    "reviewerPhotoUrl" to myPhoto,
                    "rating" to rating,
                    "comment" to comment.trim(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    /** Deletes my review of this farmer. */
    suspend fun deleteMyReview(farmerId: String): Result<Unit> = runCatching {
        val me = myId ?: throw IllegalStateException("Please log in again.")
        db.collection(REVIEWS).document(reviewIdFor(farmerId, me)).delete().await()
        Unit
    }

    /** All reviews of one farmer, newest first. Updates live. */
    fun observeFarmerReviews(farmerId: String): Flow<List<Review>> = callbackFlow {
        val registration = db.collection(REVIEWS)
            .whereEqualTo("farmerId", farmerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val reviews = snapshot?.documents.orEmpty()
                    .mapNotNull { doc -> doc.toObject(Review::class.java)?.copy(reviewId = doc.id) }
                    .sortedByDescending { it.updatedAt?.seconds ?: Long.MAX_VALUE }
                trySend(reviews)
            }
        awaitClose { registration.remove() }
    }

    companion object {
        const val REVIEWS = "reviews"

        /** One review per person per farmer: the ID is always farmerId_reviewerId. */
        fun reviewIdFor(farmerId: String, reviewerId: String): String = "${farmerId}_$reviewerId"
    }
}