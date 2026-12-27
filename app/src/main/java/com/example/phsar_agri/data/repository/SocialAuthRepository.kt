package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.User
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** All the ways to sign in: email + password, Google and phone. */
class SocialAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // ---------- Email + password ----------

    suspend fun loginWithEmail(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    /**
     * Creates the login account only. The profile (name, role, phone) is saved to Firestore
     * AFTER the user confirms their email — see createPendingProfileIfNeeded().
     */
    suspend fun registerWithEmail(
        name: String,
        email: String,
        password: String,
        phoneNumber: String,
        role: String
    ): Result<Unit> = runCatching {
        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: throw IllegalStateException("Could not create the account. Please try again.")
        try {
            // Save the name on the Firebase account → the email says "Hello Kanika,"
            user.updateProfile(
                UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
            ).await()
            // Keep the details in the app until the email is confirmed
            PendingProfile.save(user.uid, name.trim(), role, phoneNumber.trim())
        } catch (e: Exception) {
            user.delete().await()   // no half-created accounts
            throw e
        }
    }

    /**
     * Called when the email is confirmed: saves the profile from sign-up to Firestore.
     * If there is no saved sign-up (app was closed), nothing happens here and the app
     * shows "Complete your profile" instead.
     */
    suspend fun createPendingProfileIfNeeded(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: return@runCatching
        if (hasProfile()) {
            PendingProfile.clear()
            return@runCatching
        }
        if (PendingProfile.uid == user.uid && PendingProfile.role.isNotBlank()) {
            createProfile(PendingProfile.name, PendingProfile.role, PendingProfile.phone).getOrThrow()
            PendingProfile.clear()
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    // ---------- Google / phone ----------

    /** Signs in with the token Google gives us. Returns true if the user already has a profile. */
    suspend fun signInWithGoogle(idToken: String): Result<Boolean> =
        signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))

    /** Signs in with a Google or phone credential. Returns true if the user already has a profile. */
    suspend fun signInWithCredential(credential: AuthCredential): Result<Boolean> = runCatching {
        auth.signInWithCredential(credential).await()
        hasProfile()
    }

    /** Does this user already have a document in "users"? (No = first time → "Complete your profile") */
    suspend fun hasProfile(): Boolean {
        val uid = auth.currentUser?.uid ?: return false
        return db.collection(USERS).document(uid).get().await().exists()
    }

    /** Name from the account (Google name, or the name typed at sign-up). */
    val suggestedName: String get() = auth.currentUser?.displayName.orEmpty()

    /** Phone number used to sign in ("" for Google users). */
    val suggestedPhone: String get() = auth.currentUser?.phoneNumber.orEmpty()

    // ---------- Profile ----------

    /** Creates the user's document in "users". */
    suspend fun createProfile(name: String, role: String, phoneNumber: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("Please log in again.")
        val profile = User(
            uid = user.uid,
            name = name.trim(),
            email = user.email.orEmpty(),                       // "" for phone users
            phoneNumber = phoneNumber.trim(),
            roles = listOf(role),
            activeRole = role,
            profileImageUrl = user.photoUrl?.toString().orEmpty() // Google profile photo, if any
        )
        db.collection(USERS).document(user.uid).set(profile).await()
        Unit
    }

    companion object {
        const val USERS = "users"
    }
}