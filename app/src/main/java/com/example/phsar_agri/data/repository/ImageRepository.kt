package com.example.phsar_agri.data.repository
// Handles image compression and Cloudinary uploads.
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException

/** Your Cloudinary account (NOT secret: only the cloud name and an unsigned preset). */
object CloudinaryConfig {
    const val CLOUD_NAME = "g877aohz"
    const val UPLOAD_PRESET = "phsar_agri_unsigned"
}

/** Uploads photos to Cloudinary and returns their https link. */
class ImageRepository(
    private val client: OkHttpClient = OkHttpClient()
) {

    suspend fun uploadImage(context: Context, uri: Uri): Result<String> = runCatching {
        // Network and image work must NOT run on the main (UI) thread
        withContext(Dispatchers.IO) {
            val bytes = compressImage(context, uri)

            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", CloudinaryConfig.UPLOAD_PRESET)
                .addFormDataPart(
                    "file", "photo.jpg",
                    bytes.toRequestBody("image/jpeg".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/${CloudinaryConfig.CLOUD_NAME}/image/upload")
                .post(body)
                .build()

            try {
                client.newCall(request).execute().use { response ->
                    val text = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        error("Photo upload failed (${response.code}). Please try again.")
                    }
                    JSONObject(text).getString("secure_url")   // the https link of the photo
                }
            } catch (e: IOException) {
                throw IOException("No internet connection. Please try again.", e)
            }
        }
    }

    /**
     * Make the photo smaller before uploading:
     * max 1080 px on the longest side, JPEG quality 80 → usually 150–400 KB instead of 3–8 MB.
     * Faster upload, less mobile data, and it stays inside Cloudinary's free plan.
     */
    private fun compressImage(context: Context, uri: Uri, maxSize: Int = 1080, quality: Int = 80): ByteArray {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val width = info.size.width
            val height = info.size.height
            val scale = minOf(1f, maxSize.toFloat() / maxOf(width, height))
            decoder.setTargetSize(
                (width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1)
            )
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE   // needed to compress the bitmap
        }
        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            out.toByteArray()
        }
    }
}