package com.example.phsar_agri.data.repository

import com.example.phsar_agri.data.model.MarketPrice
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MarketPriceRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /** All sample prices, A to Z. Updates live when you edit them in the Firebase console. */
    fun observePrices(): Flow<List<MarketPrice>> = callbackFlow {
        val registration = db.collection(MARKET_PRICES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val prices = snapshot?.documents
                    ?.mapNotNull { doc ->
                        // runCatching: one badly typed document (e.g. price saved as text) won't crash the app
                        runCatching { doc.toObject(MarketPrice::class.java)?.copy(priceId = doc.id) }.getOrNull()
                    }
                    .orEmpty()
                    .sortedBy { it.cropName.lowercase() }
                trySend(prices)
            }
        awaitClose { registration.remove() }
    }

    companion object {
        const val MARKET_PRICES = "marketPrices"
    }
}