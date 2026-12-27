package com.example.phsar_agri.data.repository

/**
 * Sign-up details kept in the app until the email is confirmed.
 * Only then is the profile saved to Firestore — so fake/unconfirmed emails never get a profile.
 * (If the app is closed before confirming, the user fills "Complete your profile" instead.)
 */
object PendingProfile {
    var uid: String? = null
        private set
    var name: String = ""
        private set
    var role: String = ""
        private set
    var phone: String = ""
        private set

    fun save(uid: String, name: String, role: String, phone: String) {
        this.uid = uid
        this.name = name
        this.role = role
        this.phone = phone
    }

    fun clear() {
        uid = null
        name = ""
        role = ""
        phone = ""
    }
}