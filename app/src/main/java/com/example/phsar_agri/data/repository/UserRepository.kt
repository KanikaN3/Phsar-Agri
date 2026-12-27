package com.example.phsar_agri.data.repository
//// Handles user profile data and updates.
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Changes to the logged-in user's own profile. */
class UserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /** Update name, phone and location of users/{myUid}. */
    suspend fun updateProfile(
        name: String,
        phoneNumber: String,
        location: String
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Please log in again.")
        db.collection(AuthRepository.USERS).document(uid)
            .update(
                mapOf(
                    "name" to name.trim(),
                    "phoneNumber" to phoneNumber.trim(),
                    "location" to location.trim()
                )
            )
            .await()
        Unit
    }

    /** Save the link of the new profile photo (from Cloudinary). */
    suspend fun updateProfilePhoto(imageUrl: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Please log in again.")
        db.collection(AuthRepository.USERS).document(uid)
            .update("profileImageUrl", imageUrl)
            .await()
        Unit
    }
}