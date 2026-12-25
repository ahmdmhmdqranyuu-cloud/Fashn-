package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.google.firebase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

/**
 * Handles real cloud upload/deletion of product images using Firebase Cloud Storage.
 * Never returns local filesystem paths as synced cloud URLs.
 */
object CloudImageStorageHelper {
    private const val TAG = "CloudImageStorage"
    private const val PRODUCTS_FOLDER = "products"
    private const val MAX_DIMENSION = 1024
    private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024

    fun isCloudImageUrl(url: String?): Boolean {
        val clean = url?.trim().orEmpty()
        return clean.startsWith("https://") &&
            (clean.contains("firebasestorage.googleapis.com") || clean.contains("firebasestorage.app"))
    }

    suspend fun uploadProductImage(
        context: Context,
        localUri: Uri,
        productId: String,
        storage: FirebaseStorage = Firebase.storage
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val safeProductId = productId
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .ifBlank { "prod_${UUID.randomUUID().toString().take(8)}" }

            val jpegBytes = compressUriToJpeg(context, localUri)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("تعذر قراءة أو ضغط الصورة المختارة. جرّب صورة أخرى.")
                )

            if (jpegBytes.size > MAX_UPLOAD_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("حجم الصورة كبير جداً (الحد الأقصى 5 ميجابايت).")
                )
            }

            val objectPath = "$PRODUCTS_FOLDER/$safeProductId/${UUID.randomUUID()}.jpg"
            val ref = storage.reference.child(objectPath)
            val metadata = StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build()

            ref.putBytes(jpegBytes, metadata).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            if (!downloadUrl.startsWith("https://")) {
                return@withContext Result.failure(
                    IllegalStateException("لم يرجع التخزين السحابي رابط صورة دائماً صالحاً.")
                )
            }
            Result.success(downloadUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Product image upload failed", e)
            val friendly = when {
                e.message?.contains("403", ignoreCase = true) == true ||
                    e.message?.contains("permission", ignoreCase = true) == true ||
                    e.message?.contains("unauthorized", ignoreCase = true) == true ->
                    "تعذر رفع الصورة: لا توجد صلاحية للرفع. تأكد من تسجيل الدخول بحساب المدير العام وتفعيل Firebase Storage."
                e.message?.contains("404", ignoreCase = true) == true ||
                    e.message?.contains("not exist", ignoreCase = true) == true ||
                    e.message?.contains("bucket", ignoreCase = true) == true ->
                    "خدمة التخزين السحابي (Firebase Storage) غير مفعّلة بعد في مشروع Firebase. يرجى تفعيلها من لوحة Firebase Console."
                e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("Unable to resolve", ignoreCase = true) == true ->
                    "تعذر الاتصال بالإنترنت أثناء رفع الصورة. تحقق من الاتصال وأعد المحاولة."
                else -> "فشل رفع الصورة إلى التخزين السحابي: ${e.localizedMessage ?: "خطأ غير متوقع"}"
            }
            Result.failure(IllegalStateException(friendly, e))
        }
    }

    /**
     * Safely deletes an old product image from Firebase Storage ONLY when:
     * 1. It is a Firebase Storage URL inside this app's bucket under `/products/`.
     * 2. No other product references the same URL.
     */
    suspend fun deleteProductImageIfUnused(
        imageUrl: String?,
        allRemainingImageUrls: Set<String>,
        storage: FirebaseStorage = Firebase.storage
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val clean = imageUrl?.trim().orEmpty()
        if (!isCloudImageUrl(clean)) return@withContext Result.success(Unit)
        if (clean in allRemainingImageUrls) return@withContext Result.success(Unit)

        try {
            val ref = storage.getReferenceFromUrl(clean)
            if (!ref.path.trimStart('/').startsWith("$PRODUCTS_FOLDER/")) {
                Log.w(TAG, "Skipping delete outside $PRODUCTS_FOLDER/: ${ref.path}")
                return@withContext Result.success(Unit)
            }
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Non-fatal failure deleting old product image: ${e.message}")
            Result.failure(e)
        }
    }

    private fun compressUriToJpeg(context: Context, uri: Uri): ByteArray? {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        } ?: return null

        val sampleSize = calculateInSampleSize(
            boundsOpts.outWidth,
            boundsOpts.outHeight,
            MAX_DIMENSION,
            MAX_DIMENSION
        )
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 84, baos)
        if (!bitmap.isRecycled) bitmap.recycle()
        return baos.toByteArray()
    }

    private fun calculateInSampleSize(rawW: Int, rawH: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (rawH > reqH || rawW > reqW) {
            val halfHeight = rawH / 2
            val halfWidth = rawW / 2
            while ((halfHeight / inSampleSize) >= reqH && (halfWidth / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
