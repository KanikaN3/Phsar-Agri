package com.example.phsar_agri.data.model
//// Defines the data structure of a user.
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp


data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val roles: List<String> = emptyList(),   // "farmer", "buyer", or both
    val activeRole: String = "",             // the role the user is using right now
    val profileImageUrl: String = "",
    val location: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null  // filled in by the Firebase server
)

object UserRole {
    const val FARMER = "farmer"
    const val BUYER = "buyer"
}