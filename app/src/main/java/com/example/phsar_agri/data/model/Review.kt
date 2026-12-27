package com.example.phsar_agri.data.model

import com.google.firebase.Timestamp

/** One review of a farmer (document in the "reviews" collection, ID = farmerId_reviewerId). */
data class Review(
    val reviewId: String = "",
    val farmerId: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val reviewerPhotoUrl: String = "",   // reviewer's profile photo ("" = no photo)
    val rating: Int = 0,                 // 1 to 5 stars
    val comment: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)