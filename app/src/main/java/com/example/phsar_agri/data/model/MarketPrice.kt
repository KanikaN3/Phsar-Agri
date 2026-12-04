package com.example.phsar_agri.data.model

import com.google.firebase.Timestamp

/** One sample price range in the marketPrices collection (national price for Cambodia). */
data class MarketPrice(
    val priceId: String = "",
    val cropName: String = "",
    val minPrice: Double = 0.0,
    val maxPrice: Double = 0.0,
    val price: Double = 0.0,          // old single price, only used if min/max are missing
    val unit: String = "kg",
    val source: String = "Sample data",
    val imageUrl: String = "",
    val updatedAt: Timestamp? = null
)

/** "$0.45 – $0.60", or "$0.80" if there is only one price. */
fun MarketPrice.priceRangeLabel(): String {
    val low = if (minPrice > 0) minPrice else price
    val high = if (maxPrice > 0) maxPrice else low
    return if (high <= low) {
        "\$%.2f".format(low)
    } else {
        "\$%.2f – \$%.2f".format(low, high)
    }
}