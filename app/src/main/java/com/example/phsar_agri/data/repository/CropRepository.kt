package com.example.phsar_agri.data.repository
// Handles crop product operations with Firestore.
import android.content.Context
import android.net.Uri
import com.example.phsar_agri.data.model.Crop
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/** What the farmer types in the Post / Edit product form. */
data class CropInput(
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val unit: String,
    val quantity: Double,
    val location: String
)

class CropRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val imageRepo: ImageRepository = ImageRepository()
) {

    // ---------- Create ----------

    /** Uploads the photos to Cloudinary, then saves the product. Returns the new cropId. */
    suspend fun createCrop(
        context: Context,
        input: CropInput,
        farmerName: String,
        photos: List<Uri>
    ): Result<String> = runCatching {
        val uid = auth.currentUser?.uid ?: throw IllegalStateException("Please log in again.")

        val imageUrls = uploadAll(context, photos)

        val docRef = db.collection(CROPS).document()   // new empty document with an auto id
        val crop = Crop(
            cropId = docRef.id,
            farmerId = uid,
            farmerName = farmerName,
            name = input.name,
            description = input.description,
            imageUrls = imageUrls,
            price = input.price,
            priceUnit = input.unit,
            quantity = input.quantity,
            quantityUnit = input.unit,
            category = input.category,
            location = input.location
            // createdAt and updatedAt are filled by the server (@ServerTimestamp)
        )
        docRef.set(crop).await()
        docRef.id
    }

    // ---------- Update ----------

    /** Keeps the old photos the farmer didn't remove, uploads the new ones, and saves the changes. */
    suspend fun updateCrop(
        context: Context,
        cropId: String,
        input: CropInput,
        keptImageUrls: List<String>,
        newPhotos: List<Uri>
    ): Result<Unit> = runCatching {
        val newUrls = uploadAll(context, newPhotos)

        val changes = mapOf(
            "name" to input.name,
            "description" to input.description,
            "category" to input.category,
            "price" to input.price,
            "priceUnit" to input.unit,
            "quantity" to input.quantity,
            "quantityUnit" to input.unit,
            "location" to input.location,
            "imageUrls" to keptImageUrls + newUrls,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection(CROPS).document(cropId).update(changes).await()
        Unit
    }

    // ---------- Delete ----------

    /** Deletes the product from Firestore. (Photos stay in Cloudinary.) */
    suspend fun deleteCrop(cropId: String): Result<Unit> = runCatching {
        db.collection(CROPS).document(cropId).delete().await()
        Unit
    }

    // ---------- Read ----------

    /** One product. Returns null inside the Result if it doesn't exist. */
    suspend fun getCrop(cropId: String): Result<Crop?> = runCatching {
        val doc = db.collection(CROPS).document(cropId).get().await()
        doc.toObject(Crop::class.java)?.copy(cropId = doc.id)
    }

    /** The logged-in farmer's products, newest first. Updates live. Used by My Products. */
    fun observeMyCrops(farmerId: String): Flow<List<Crop>> = callbackFlow {
        val registration = db.collection(CROPS)
            .whereEqualTo("farmerId", farmerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val crops = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Crop::class.java)?.copy(cropId = doc.id) }
                    .orEmpty()
                    // New products have createdAt = null for a moment, so keep them on top
                    .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                trySend(crops)
            }
        awaitClose { registration.remove() }
    }

    /** All products from all farmers, newest first. Updates live. Used by Home. */
    fun observeAllCrops(): Flow<List<Crop>> = callbackFlow {
        val registration = db.collection(CROPS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val crops = snapshot?.documents
                    ?.mapNotNull { doc -> doc.toObject(Crop::class.java)?.copy(cropId = doc.id) }
                    .orEmpty()
                    .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                trySend(crops)
            }
        awaitClose { registration.remove() }
    }

    // ---------- Helpers ----------

    /** Uploads photos one by one. If one fails, the whole save stops with that error. */
    private suspend fun uploadAll(context: Context, photos: List<Uri>): List<String> =
        photos.map { uri -> imageRepo.uploadImage(context, uri).getOrThrow() }

    companion object {
        const val CROPS = "crops"
    }
}