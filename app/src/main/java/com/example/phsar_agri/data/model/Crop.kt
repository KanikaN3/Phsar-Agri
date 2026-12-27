package com.example.phsar_agri.data.model
//// Defines the data structure of a crop product.
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

/**
 * One product listing in the Firestore "crops" collection.
 * Every field has a default value so Firestore can create a Crop automatically.
 */
data class Crop(
    val cropId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",          // copied from the farmer's profile, for fast display
    val name: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),   // Cloudinary links (max 5)
    val price: Double = 0.0,
    val priceUnit: String = "kg",          // price per kg, bunch, piece...
    val quantity: Double = 0.0,
    val quantityUnit: String = "kg",
    val category: String = "",
    val location: String = "",             // province
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)