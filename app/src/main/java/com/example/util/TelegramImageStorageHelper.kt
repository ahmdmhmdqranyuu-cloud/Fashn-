package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CancellationException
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
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.concurrent.TimeUnit

data class TelegramUploadResult(
    val fileId: String,
    val imageUrl: String,
    val messageId: Long? = null
)

data class TelegramProxyHealth(
    val reachable: Boolean,
    val configured: Boolean,
    val message: String
)

/**
 * Handles product image uploads/reads/deletes through the free-tier Cloudflare Worker proxy
 * backed by Telegram Bot API (`file_id`).
 *
 * Security invariants:
 * - Zero Telegram Bot Token is ever stored in or read by the Android APK.
 * - All uploads authenticate with the signed-in admin's Firebase Auth ID Token.
 * - Never fabricates mock `file_id`s or returns local filesystem paths when upload/sync fails.
 */
object TelegramImageStorageHelper {
    private const val TAG = "TelegramImageStorage"
    private const val MAX_DIMENSION = 1024
    private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
    private val SAFE_FILE_ID_REGEX = Regex("^[A-Za-z0-9_-]{10,256}$")
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    private val JPEG_MEDIA_TYPE = "image/jpeg".toMediaType()

    val defaultClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    fun isValidTelegramFileId(fileId: String?): Boolean {
        val clean = fileId?.trim().orEmpty()
        return clean.isNotEmpty() && SAFE_FILE_ID_REGEX.matches(clean)
    }

    fun isTelegramProxyImageUrl(url: String?): Boolean {
        val clean = url?.trim().orEmpty()
        return clean.startsWith("https://") && clean.contains("/image/")
    }

    fun normalizeProxyBaseUrl(
        raw: String?,
        allowInsecureForTests: Boolean = false
    ): String {
        val trimmed = raw?.trim().orEmpty().trimEnd('/')
        if (trimmed.isEmpty()) return ""
        return try {
            val parsed = URI(trimmed)
            val scheme = parsed.scheme?.lowercase().orEmpty()
            val schemeAllowed = scheme == "https" || (allowInsecureForTests && scheme == "http")
            if (!schemeAllowed || parsed.host.isNullOrBlank()) return ""
            if (!parsed.userInfo.isNullOrBlank() || parsed.rawQuery != null || parsed.rawFragment != null) {
                return ""
            }
            val path = parsed.rawPath.orEmpty().trimEnd('/')
            "$scheme://${parsed.authority}$path"
        } catch (_: Exception) {
            ""
        }
    }

    fun buildProxyImageUrl(
        proxyBaseUrl: String?,
        fileId: String?,
        allowInsecureForTests: Boolean = false
    ): String? {
        val base = normalizeProxyBaseUrl(proxyBaseUrl, allowInsecureForTests)
        val cleanId = fileId?.trim().orEmpty()
        if (base.isEmpty() || !isValidTelegramFileId(cleanId)) return null
        val encoded = URLEncoder.encode(cleanId, StandardCharsets.UTF_8.name())
        return "$base/image/$encoded"
    }

    fun resolveEffectiveImageUrl(
        imageUrl: String?,
        telegramFileId: String?,
        proxyBaseUrl: String?
    ): String? {
        val cleanUrl = imageUrl?.trim().orEmpty()
        if (cleanUrl.startsWith("https://")) return cleanUrl
        return buildProxyImageUrl(proxyBaseUrl, telegramFileId)
    }

    suspend fun uploadProductImage(
        context: Context,
        localUri: Uri,
        productId: String,
        proxyBaseUrl: String,
        idToken: String?,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false
    ): Result<TelegramUploadResult> = withContext(Dispatchers.IO) {
        val jpegBytes = try {
            compressUriToJpeg(context, localUri)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read/compress image URI", e)
            null
        } ?: return@withContext Result.failure(
            IllegalArgumentException("تعذر قراءة أو ضغط الصورة المختارة. جرّب صورة أخرى.")
        )

        uploadProductImageBytes(
            jpegBytes = jpegBytes,
            productId = productId,
            proxyBaseUrl = proxyBaseUrl,
            idToken = idToken,
            client = client,
            allowInsecureForTests = allowInsecureForTests
        )
    }

    suspend fun uploadProductImageBytes(
        jpegBytes: ByteArray,
        productId: String,
        proxyBaseUrl: String,
        idToken: String?,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false
    ): Result<TelegramUploadResult> = withContext(Dispatchers.IO) {
        try {
            val base = normalizeProxyBaseUrl(proxyBaseUrl, allowInsecureForTests)
            if (base.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException(
                        "لم يتم ضبط رابط وسيط تيليجرام (Cloudflare Worker) بعد. أضف الرابط من تبويب واتساب ← إعدادات تخزين صور تيليجرام."
                    )
                )
            }
            val cleanToken = idToken?.trim().orEmpty()
            if (cleanToken.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("يجب تسجيل الدخول بحساب مدير معتمد قبل رفع صور المنتجات إلى تيليجرام.")
                )
            }
            if (jpegBytes.isEmpty() || jpegBytes.size > MAX_UPLOAD_BYTES) {
                return@withContext Result.failure(
                    IllegalArgumentException("حجم الصورة غير صالح (الحد الأقصى 5 ميجابايت).")
                )
            }

            val safeProductId = productId
                .replace(Regex("[^a-zA-Z0-9_-]"), "_")
                .ifBlank { "prod_${UUID.randomUUID().toString().take(8)}" }

            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("productId", safeProductId)
                .addFormDataPart(
                    name = "photo",
                    filename = "${safeProductId}_${UUID.randomUUID().toString().take(8)}.jpg",
                    body = jpegBytes.toRequestBody(JPEG_MEDIA_TYPE)
                )
                .build()

            val request = Request.Builder()
                .url("$base/upload")
                .header("Authorization", "Bearer $cleanToken")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                val json = try {
                    if (rawBody.isNotBlank()) JSONObject(rawBody) else JSONObject()
                } catch (_: Exception) {
                    JSONObject()
                }

                if (!response.isSuccessful) {
                    val serverError = json.optString("error").takeIf { it.isNotBlank() }
                    val friendly = when (response.code) {
                        401 -> serverError ?: "انتهت جلسة تسجيل الدخول. أعد تسجيل الدخول وحاول مجدداً."
                        403 -> serverError ?: "هذا الحساب غير مصرح له برفع صور المنتجات إلى تيليجرام."
                        404 -> "مسار الرفع (/upload) غير موجود على رابط الوسيط المحدد."
                        413 -> "حجم الصورة أكبر من الحد المسموح به."
                        else -> serverError ?: "فشل رفع الصورة إلى تيليجرام (رمز الخطأ ${response.code})."
                    }
                    return@withContext Result.failure(IllegalStateException(friendly))
                }

                if (!json.optBoolean("ok", false)) {
                    val err = json.optString("error").ifBlank { "لم يؤكد وسيط تيليجرام نجاح رفع الصورة." }
                    return@withContext Result.failure(IllegalStateException(err))
                }

                val fileId = json.optString("file_id").trim()
                if (!isValidTelegramFileId(fileId)) {
                    return@withContext Result.failure(
                        IllegalStateException("لم يرجع تيليجرام معرّف صورة (file_id) صالحاً.")
                    )
                }

                val rawImageUrl = json.optString("image_url").trim()
                val normalizedReturnedUrl = normalizeProxyBaseUrl(rawImageUrl, allowInsecureForTests)
                    .takeIf { it.contains("/image/") }
                    ?: buildProxyImageUrl(base, fileId, allowInsecureForTests)

                if (normalizedReturnedUrl.isNullOrBlank()) {
                    return@withContext Result.failure(
                        IllegalStateException("تعذر إنشاء رابط عرض صالح لصورة تيليجرام.")
                    )
                }

                val messageId = if (json.has("message_id") && !json.isNull("message_id")) {
                    json.optLong("message_id").takeIf { it > 0L }
                } else {
                    null
                }

                Result.success(
                    TelegramUploadResult(
                        fileId = fileId,
                        imageUrl = normalizedReturnedUrl,
                        messageId = messageId
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network error uploading product image to Telegram proxy", e)
            Result.failure(
                IllegalStateException("تعذر الاتصال بوسيط تيليجرام. تحقق من الإنترنت وأعد المحاولة.", e)
            )
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error uploading product image to Telegram proxy", e)
            Result.failure(
                IllegalStateException("فشل رفع الصورة إلى تيليجرام: ${e.localizedMessage ?: "خطأ غير متوقع"}", e)
            )
        }
    }

    /**
     * Checks whether a Telegram image is safe to clean up (not shared by any other product),
     * and optionally requests best-effort deletion on the Cloudflare Worker if a `messageId` is known.
     * Telegram `file_id` references are free to retain if `messageId` is unavailable.
     */
    suspend fun deleteProductImageIfUnused(
        fileId: String?,
        imageUrl: String?,
        allRemainingFileIds: Set<String>,
        allRemainingImageUrls: Set<String>,
        messageId: Long? = null,
        proxyBaseUrl: String? = null,
        idToken: String? = null,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanFileId = fileId?.trim().orEmpty()
        val cleanUrl = imageUrl?.trim().orEmpty()

        val stillUsedByFileId = cleanFileId.isNotEmpty() && cleanFileId in allRemainingFileIds
        val stillUsedByUrl = cleanUrl.isNotEmpty() && cleanUrl in allRemainingImageUrls
        if (stillUsedByFileId || stillUsedByUrl) {
            // Keep shared image intact so other products are unaffected
            return@withContext Result.success(false)
        }

        if (messageId == null || messageId <= 0L) {
            // No Telegram message ID stored for this legacy/external record; safe no-op
            return@withContext Result.success(false)
        }

        val base = normalizeProxyBaseUrl(proxyBaseUrl, allowInsecureForTests)
        val cleanToken = idToken?.trim().orEmpty()
        if (base.isEmpty() || cleanToken.isEmpty()) {
            return@withContext Result.success(false)
        }

        try {
            val payload = JSONObject().put("message_id", messageId).toString()
            val request = Request.Builder()
                .url("$base/delete")
                .header("Authorization", "Bearer $cleanToken")
                .post(payload.toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("تعذر حذف الرسالة القديمة من تيليجرام (${response.code}).")
                    )
                }
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Non-fatal error cleaning up unused Telegram message: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun checkHealth(
        proxyBaseUrl: String,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false
    ): TelegramProxyHealth = withContext(Dispatchers.IO) {
        val base = normalizeProxyBaseUrl(proxyBaseUrl, allowInsecureForTests)
        if (base.isEmpty()) {
            return@withContext TelegramProxyHealth(
                reachable = false,
                configured = false,
                message = "أدخل رابط وسيط تيليجرام صالحاً يبدأ بـ https://"
            )
        }
        try {
            val request = Request.Builder()
                .url("$base/health")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext TelegramProxyHealth(
                        reachable = false,
                        configured = false,
                        message = "استجاب الوسيط بخطأ (${response.code}). تحقق من رابط Cloudflare Worker."
                    )
                }
                val json = JSONObject(response.body?.string().orEmpty())
                val ok = json.optBoolean("ok", false)
                val configured = json.optBoolean("configured", false)
                when {
                    ok && configured -> TelegramProxyHealth(
                        reachable = true,
                        configured = true,
                        message = "الاتصال بوسيط تيليجرام ناجح وجاهز لرفع وعرض الصور."
                    )
                    ok -> TelegramProxyHealth(
                        reachable = true,
                        configured = false,
                        message = "الوسيط يعمل لكن أسرار تيليجرام لم تُضبط بعد في Cloudflare Worker."
                    )
                    else -> TelegramProxyHealth(
                        reachable = false,
                        configured = false,
                        message = "استجابة غير متوقعة من وسيط تيليجرام."
                    )
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            TelegramProxyHealth(
                reachable = false,
                configured = false,
                message = "تعذر الوصول إلى وسيط تيليجرام. تحقق من الرابط والإنترنت."
            )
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
