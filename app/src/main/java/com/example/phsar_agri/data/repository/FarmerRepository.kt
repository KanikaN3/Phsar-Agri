package com.example.phsar_agri.data.repository
// Retrieves public farmer information.
import com.example.phsar_agri.data.model.User
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/** Reads public farmer info (name, phone, province). Used by Product details and Farmer profile. */
class FarmerRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getFarmer(uid: String): Result<User?> = runCatching {
        val doc = db.collection("users").document(uid).get().await()
        doc.toObject(User::class.java)?.copy(uid = doc.id)
    }
}