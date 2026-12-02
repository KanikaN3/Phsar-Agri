package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Everything about accounts: register, log in, log out, read the user profile.
 * Screens never call Firebase directly — they call this class.
 */
class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    /** The logged-in user's id, or null for a guest. */
    val currentUserId: String?
        get() = auth.currentUser?.uid

    val isLoggedIn: Boolean
        get() = auth.currentUser != null

    /**
     * 1. Create the account in Firebase Authentication (email + password).
     * 2. Save the profile in Firestore: users/{uid}.
     * If step 2 fails, delete the account from step 1 so no "half account" is left.
     */
    suspend fun register(
        name: String,
        email: String,
        password: String,
        phoneNumber: String,
        roles: List<String>
    ): Result<User> = runCatching {
        require(roles.isNotEmpty()) { "Select at least one role." }

        val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val firebaseUser = authResult.user ?: error("Registration failed. Please try again.")

        val user = User(
            uid = firebaseUser.uid,
            name = name.trim(),
            email = email.trim(),
            phoneNumber = phoneNumber.trim(),
            roles = roles,
            activeRole = roles.first()
        )

        try {
            db.collection(USERS).document(user.uid).set(user).await()
        } catch (e: Exception) {
            firebaseUser.delete().await()   // undo step 1
            throw e
        }
        user
    }

    /** Log in with email + password. */
    suspend fun login(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    /** Read a user's profile from Firestore. */
    suspend fun getUser(uid: String): Result<User> = runCatching {
        db.collection(USERS).document(uid).get().await()
            .toObject(User::class.java)
            ?: error("User profile not found.")
    }

    fun logout() {
        auth.signOut()
    }

    companion object {
        const val USERS = "users"   // Firestore collection name
    }
}