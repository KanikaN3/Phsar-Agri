package com.example.phsar_agri.data.repository
// Retrieves market price data from Firestore.

import com.example.phsar_agri.data.model.MarketPrice
import com.google.firebase.firestore.DocumentSnapshot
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
                        runCatching {
                            val (low, high) = readRangeHistory(doc)
                            doc.toObject(MarketPrice::class.java)?.copy(
                                priceId = doc.id,
                                minHistory = low,
                                maxHistory = high
                            )
                        }.getOrNull()
                    }
                    .orEmpty()
                    .sortedBy { it.cropName.lowercase() }
                trySend(prices)
            }
        awaitClose { registration.remove() }
    }

    /**
     * Reads "minHistory" and "maxHistory" and makes them the same length.
     * If only one of them exists, it is used for both (a single line instead of a band).
     */
    private fun readRangeHistory(doc: DocumentSnapshot): Pair<List<Double>, List<Double>> {
        val low = readNumbers(doc.get(MIN_HISTORY))
        val high = readNumbers(doc.get(MAX_HISTORY))
        return when {
            low.isEmpty() -> high to high
            high.isEmpty() -> low to low
            else -> {
                val n = minOf(low.size, high.size)
                val l = low.takeLast(n)
                val h = high.takeLast(n)
                // if someone typed them the wrong way round, fix it
                l.zip(h).map { minOf(it.first, it.second) } to l.zip(h).map { maxOf(it.first, it.second) }
            }
        }
    }

    /** Accepts whole numbers (1) and decimals (0.55); skips text and empty values. */
    private fun readNumbers(raw: Any?): List<Double> =
        (raw as? List<*>)
            ?.mapNotNull { (it as? Number)?.toDouble() }
            ?.filter { it > 0 }
            .orEmpty()

    companion object {
        const val MARKET_PRICES = "marketPrices"
        const val MIN_HISTORY = "minHistory"
        const val MAX_HISTORY = "maxHistory"
    }
}