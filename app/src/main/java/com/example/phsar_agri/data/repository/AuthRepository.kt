package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Everything about accounts: register, log in, log out, password reset, roles, read the user profile.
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

    /** "Forgot password?" → Firebase emails the user a link to choose a new password. */
    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    /** Read a user's profile from Firestore (once). */
    suspend fun getUser(uid: String): Result<User> = runCatching {
        db.collection(USERS).document(uid).get().await()
            .toObject(User::class.java)
            ?: error("User profile not found.")
    }

    /** Emits the logged-in user id every time someone logs in or out (null = guest). */
    fun observeAuthUserId(): Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /** Emits the user's profile, and again every time it changes in Firestore. */
    fun observeUser(uid: String): Flow<User?> = callbackFlow {
        val registration = db.collection(USERS).document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(snapshot?.toObject(User::class.java))
            }
        awaitClose { registration.remove() }
    }

    /** Switch between roles the user already has (e.g. farmer → buyer). */
    suspend fun switchActiveRole(role: String): Result<Unit> = runCatching {
        val uid = currentUserId ?: error("Please log in again.")
        db.collection(USERS).document(uid).update("activeRole", role).await()
        Unit
    }

    /** Add a new role to the account and start using it (e.g. a buyer becomes a farmer too). */
    suspend fun activateRole(role: String, phoneNumber: String = ""): Result<Unit> = runCatching {
        val uid = currentUserId ?: error("Please log in again.")
        val updates = mutableMapOf<String, Any>(
            "roles" to FieldValue.arrayUnion(role),   // add to the list without duplicates
            "activeRole" to role
        )
        if (phoneNumber.isNotBlank()) updates["phoneNumber"] = phoneNumber.trim()
        db.collection(USERS).document(uid).update(updates).await()
        Unit
    }

    fun logout() {
        auth.signOut()
    }

    companion object {
        const val USERS = "users"   // Firestore collection name
    }
}