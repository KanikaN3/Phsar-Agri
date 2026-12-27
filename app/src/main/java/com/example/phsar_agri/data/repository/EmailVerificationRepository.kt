package com.example.phsar_agri.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Sends the "confirm your email" link, checks if the user tapped it, and removes wrong sign-ups. */
class EmailVerificationRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /** The logged-in user's email. */
    val email: String get() = auth.currentUser?.email.orEmpty()

    /** True if this account's email is already confirmed. */
    val isVerified: Boolean get() = auth.currentUser?.isEmailVerified == true

    /** Firebase sends an email with a confirmation link. */
    suspend fun sendVerificationEmail(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("Please log in again.")
        user.sendEmailVerification().await()
        Unit
    }

    /**
     * Asks Firebase again whether the link was tapped.
     * If yes, it also refreshes the login token, so the security rules see "email_verified = true" right away.
     */
    suspend fun checkVerified(): Result<Boolean> = runCatching {
        val user = auth.currentUser ?: return@runCatching false
        user.reload().await()
        val verified = auth.currentUser?.isEmailVerified == true
        if (verified) auth.currentUser?.getIdToken(true)?.await()
        verified
    }

    /**
     * "Wrong email?" → delete this NOT-confirmed account, so fake/mistyped emails
     * don't stay in Firebase. Confirmed accounts are never deleted here.
     */
    suspend fun deleteUnverifiedAccount(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: return@runCatching
        if (user.isEmailVerified) return@runCatching          // safety: never delete a real, confirmed account

        // 1. The profile in Firestore (skip quietly if the rules don't allow it)
        runCatching { db.collection("users").document(user.uid).delete().await() }

        // 2. The login account itself
        user.delete().await()
    }
}