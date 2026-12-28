package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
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
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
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

data class PreparedProductImage(
    val bytes: ByteArray,
    val mimeType: String,
    val extension: String,
    val width: Int,
    val height: Int
)

private data class DetectedImageFormat(
    val mimeType: String,
    val extension: String
)

private class ImageStageException(
    val stage: String,
    override val message: String,
    cause: Throwable? = null
) : IllegalStateException(message, cause)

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
    private const val TEMP_DIR_NAME = "upload_tmp"
    private const val MAX_RAW_BYTES = 25 * 1024 * 1024L // 25 MB raw gallery image cap
    private const val MAX_DIMENSION = 1280
    private const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024 // 5 MB proxy limit
    private const val COPY_BUFFER_BYTES = 16 * 1024
    private val SAFE_FILE_ID_REGEX = Regex("^[A-Za-z0-9_-]{10,256}$")
    private val ALLOWED_UPLOAD_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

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

    /**
     * Copies an Android Content/File URI ONCE into a private temp cache file so it can be
     * inspected, decoded, compressed, and retried safely even if the picker revokes its URI grant.
     */
    suspend fun copyUriToTempFile(context: Context, uri: Uri): Result<File> =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, TEMP_DIR_NAME)
            if (!dir.exists() && !dir.mkdirs()) {
                return@withContext Result.failure(
                    ImageStageException("READ", "تعذر إنشاء مجلد مؤقت لقراءة الصورة على الجهاز.")
                )
            }
            val tmpFile = File(dir, "pick_${UUID.randomUUID().toString().take(12)}.tmp")
            try {
                val resolver = context.contentResolver
                val openedStream = try {
                    resolver.openInputStream(uri)
                } catch (se: SecurityException) {
                    Log.e(TAG, "stage=READ openInputStream SecurityException for scheme=${uri.scheme}", se)
                    null
                } catch (fnf: FileNotFoundException) {
                    Log.e(TAG, "stage=READ openInputStream FileNotFoundException for scheme=${uri.scheme}", fnf)
                    null
                } ?: try {
                    resolver.openAssetFileDescriptor(uri, "r")?.createInputStream()
                } catch (e: Exception) {
                    Log.w(TAG, "stage=READ openAssetFileDescriptor fallback failed: ${e.javaClass.simpleName}")
                    null
                } ?: try {
                    val pfd = resolver.openFileDescriptor(uri, "r")
                    if (pfd != null) {
                        object : FileInputStream(pfd.fileDescriptor) {
                            override fun close() {
                                try {
                                    super.close()
                                } finally {
                                    try { pfd.close() } catch (_: Exception) {}
                                }
                            }
                        }
                    } else null
                } catch (e: Exception) {
                    Log.w(TAG, "stage=READ openFileDescriptor fallback failed: ${e.javaClass.simpleName}")
                    null
                } ?: run {
                    return@withContext Result.failure(
                        ImageStageException(
                            "READ",
                            "تعذر قراءة الصورة المختارة من الجهاز (تحقق من صلاحية الوصول للمعرض أو أن الملف ما زال موجوداً)."
                        )
                    )
                }

                var totalBytes = 0L
                openedStream.use { input ->
                    FileOutputStream(tmpFile).use { output ->
                        val buffer = ByteArray(COPY_BUFFER_BYTES)
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            totalBytes += read
                            if (totalBytes > MAX_RAW_BYTES) {
                                tmpFile.delete()
                                return@withContext Result.failure(
                                    ImageStageException(
                                        "READ",
                                        "حجم الصورة الأصلي كبير جداً (الحد الأقصى 25 ميجابايت قبل الضغط)."
                                    )
                                )
                            }
                            output.write(buffer, 0, read)
                        }
                    }
                }

                if (totalBytes <= 0L) {
                    tmpFile.delete()
                    return@withContext Result.failure(
                        ImageStageException("READ", "ملف الصورة المختار فارغ ولا يمكن رفعه.")
                    )
                }

                Log.i(TAG, "stage=READ ok scheme=${uri.scheme} rawBytes=$totalBytes resolverMime=${resolver.getType(uri)}")
                Result.success(tmpFile)
            } catch (e: CancellationException) {
                tmpFile.delete()
                throw e
            } catch (e: SecurityException) {
                tmpFile.delete()
                Log.e(TAG, "stage=READ SecurityException", e)
                Result.failure(
                    ImageStageException("READ", "لا توجد صلاحية لقراءة الصورة المختارة من هذا التطبيق.", e)
                )
            } catch (e: FileNotFoundException) {
                tmpFile.delete()
                Log.e(TAG, "stage=READ FileNotFoundException", e)
                Result.failure(
                    ImageStageException("READ", "ملف الصورة غير موجود أو تم نقله من المعرض.", e)
                )
            } catch (oom: OutOfMemoryError) {
                tmpFile.delete()
                Log.e(TAG, "stage=READ OutOfMemoryError", oom)
                Result.failure(
                    ImageStageException("COMPRESS", "الذاكرة غير كافية لقراءة هذه الصورة الكبيرة. جرّب صورة أصغر.", oom)
                )
            } catch (e: Exception) {
                tmpFile.delete()
                Log.e(TAG, "stage=READ unexpected error: ${e.javaClass.simpleName}", e)
                Result.failure(
                    ImageStageException("READ", "تعذر قراءة ملف الصورة من الجهاز (${e.javaClass.simpleName}).", e)
                )
            }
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
        val resolverMime = try {
            context.contentResolver.getType(localUri)
        } catch (_: Exception) {
            null
        }
        val tempFile = copyUriToTempFile(context, localUri).getOrElse { err ->
            return@withContext Result.failure(err)
        }
        try {
            uploadProductImageFile(
                sourceFile = tempFile,
                resolverMimeHint = resolverMime,
                productId = productId,
                proxyBaseUrl = proxyBaseUrl,
                idToken = idToken,
                client = client,
                allowInsecureForTests = allowInsecureForTests
            )
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    suspend fun uploadProductImageFile(
        sourceFile: File,
        resolverMimeHint: String?,
        productId: String,
        proxyBaseUrl: String,
        idToken: String?,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false
    ): Result<TelegramUploadResult> = withContext(Dispatchers.IO) {
        val prepared = prepareImageFromFile(sourceFile, resolverMimeHint).getOrElse { err ->
            return@withContext Result.failure(err)
        }

        uploadProductImageBytes(
            jpegBytes = prepared.bytes,
            productId = productId,
            proxyBaseUrl = proxyBaseUrl,
            idToken = idToken,
            client = client,
            allowInsecureForTests = allowInsecureForTests,
            mimeType = prepared.mimeType,
            fileExtension = prepared.extension
        )
    }

    fun prepareImageFromFile(
        sourceFile: File,
        resolverMimeHint: String? = null
    ): Result<PreparedProductImage> {
        if (!sourceFile.exists() || sourceFile.length() <= 0L) {
            return Result.failure(
                ImageStageException("READ", "ملف الصورة المؤقت غير موجود أو فارغ.")
            )
        }

        val format = detectImageFormat(sourceFile, resolverMimeHint)
        if (format == null) {
            Log.e(TAG, "stage=FORMAT unsupported/invalid file size=${sourceFile.length()} hint=$resolverMimeHint")
            return Result.failure(
                ImageStageException(
                    "FORMAT",
                    "صيغة الصورة غير مدعومة أو الملف تالف. اختر صورة JPG أو PNG أو WEBP."
                )
            )
        }
        Log.i(TAG, "stage=FORMAT detected mime=${format.mimeType} ext=${format.extension} rawBytes=${sourceFile.length()}")

        // Decode with progressive memory-safe downscaling
        val attemptDims = intArrayOf(MAX_DIMENSION, 900, 640)
        var bitmap: Bitmap? = null
        var lastDecodeError: Throwable? = null
        for (dim in attemptDims) {
            try {
                bitmap = decodeBitmapSafely(sourceFile, dim)
                if (bitmap != null) break
            } catch (oom: OutOfMemoryError) {
                lastDecodeError = oom
                Log.w(TAG, "stage=COMPRESS OOM decoding at maxDim=$dim, retrying smaller")
            } catch (e: Exception) {
                lastDecodeError = e
                Log.w(TAG, "stage=COMPRESS decode failed at maxDim=$dim: ${e.javaClass.simpleName}: ${e.message}")
            }
        }

        val decoded = bitmap ?: return Result.failure(
            when (lastDecodeError) {
                is OutOfMemoryError -> ImageStageException(
                    "COMPRESS",
                    "الذاكرة غير كافية لمعالجة هذه الصورة الكبيرة. جرّب صورة أصغر.",
                    lastDecodeError
                )
                else -> ImageStageException(
                    "FORMAT",
                    "تعذر فك تشفير الصورة (${format.extension.uppercase()}). قد تكون الصيغة غير مدعومة على الجهاز أو الملف تالفاً.",
                    lastDecodeError
                )
            }
        )

        return try {
            val encoded = encodeBitmapRespectingFormat(decoded, sourceFile, format)
            if (encoded == null) {
                Result.failure(
                    ImageStageException(
                        "COMPRESS",
                        "تعذر ضغط الصورة بالحجم المطلوب (أقل من 5 ميجابايت). جرّب صورة أخرى."
                    )
                )
            } else {
                Log.i(
                    TAG,
                    "stage=COMPRESS ok mime=${encoded.mimeType} ext=${encoded.extension} outBytes=${encoded.bytes.size} size=${encoded.width}x${encoded.height}"
                )
                Result.success(encoded)
            }
        } catch (oom: OutOfMemoryError) {
            Log.e(TAG, "stage=COMPRESS OutOfMemoryError during encode", oom)
            Result.failure(
                ImageStageException("COMPRESS", "نفدت الذاكرة أثناء ضغط الصورة. جرّب صورة أصغر.", oom)
            )
        } catch (e: Exception) {
            Log.e(TAG, "stage=COMPRESS unexpected encode error: ${e.javaClass.simpleName}", e)
            Result.failure(
                ImageStageException("COMPRESS", "فشل ضغط الصورة المختارة (${e.javaClass.simpleName}).", e)
            )
        } finally {
            if (!decoded.isRecycled) decoded.recycle()
        }
    }

    suspend fun uploadProductImageBytes(
        jpegBytes: ByteArray,
        productId: String,
        proxyBaseUrl: String,
        idToken: String?,
        client: OkHttpClient = defaultClient,
        allowInsecureForTests: Boolean = false,
        mimeType: String = "image/jpeg",
        fileExtension: String = "jpg"
    ): Result<TelegramUploadResult> = withContext(Dispatchers.IO) {
        try {
            val base = normalizeProxyBaseUrl(proxyBaseUrl, allowInsecureForTests)
            if (base.isEmpty()) {
                return@withContext Result.failure(
                    ImageStageException(
                        "CONFIG",
                        "لم يتم ضبط رابط وسيط تيليجرام (Cloudflare Worker) بعد. أضف الرابط من تبويب واتساب ← إعدادات تخزين صور تيليجرام."
                    )
                )
            }
            val cleanToken = idToken?.trim().orEmpty()
            if (cleanToken.isEmpty()) {
                return@withContext Result.failure(
                    ImageStageException(
                        "AUTH",
                        "يجب تسجيل الدخول بحساب مدير معتمد قبل رفع صور المنتجات إلى تيليجرام."
                    )
                )
            }
            val cleanMime = normalizeMimeType(mimeType)?.takeIf { it in ALLOWED_UPLOAD_MIME_TYPES } ?: run {
                return@withContext Result.failure(
                    ImageStageException(
                        "FORMAT",
                        "نوع الصورة غير مدعوم للرفع ($mimeType). المسموح: JPEG أو PNG أو WEBP."
                    )
                )
            }
            val cleanExt = extensionForMime(cleanMime).ifBlank { fileExtension.lowercase().trimStart('.') }

            if (jpegBytes.isEmpty() || jpegBytes.size > MAX_UPLOAD_BYTES) {
                return@withContext Result.failure(
                    ImageStageException(
                        "COMPRESS",
                        "حجم الصورة غير صالح (${jpegBytes.size} بايت، الحد الأقصى 5 ميجابايت)."
                    )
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
                    filename = "${safeProductId}_${UUID.randomUUID().toString().take(8)}.$cleanExt",
                    body = jpegBytes.toRequestBody(cleanMime.toMediaType())
                )
                .build()

            Log.i(TAG, "stage=UPLOAD start url=$base/upload mime=$cleanMime ext=$cleanExt bytes=${jpegBytes.size}")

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
                    val serverStage = json.optString("stage").takeIf { it.isNotBlank() } ?: "SERVER"
                    Log.e(TAG, "stage=$serverStage http=${response.code} error=$serverError")
                    val friendly = when (response.code) {
                        401 -> serverError ?: "انتهت جلسة تسجيل الدخول. أعد تسجيل الدخول وحاول مجدداً."
                        403 -> serverError ?: "هذا الحساب غير مصرح له برفع صور المنتجات إلى تيليجرام."
                        404 -> "مسار الرفع (/upload) غير موجود على رابط الوسيط المحدد."
                        413 -> serverError ?: "حجم الصورة أكبر من الحد المسموح به (5 ميجابايت)."
                        415 -> serverError ?: "صيغة الصورة غير مدعومة على الخادم. جرّب JPG أو PNG أو WEBP."
                        502, 503, 504 -> serverError ?: "تعذر رفع الصورة إلى قناة تيليجرام (رمز ${response.code})."
                        else -> serverError ?: "فشل رفع الصورة إلى تيليجرام (رمز الخطأ ${response.code})."
                    }
                    return@withContext Result.failure(ImageStageException(serverStage, friendly))
                }

                if (!json.optBoolean("ok", false)) {
                    val err = json.optString("error").ifBlank { "لم يؤكد وسيط تيليجرام نجاح رفع الصورة." }
                    Log.e(TAG, "stage=TELEGRAM ok=false error=$err")
                    return@withContext Result.failure(ImageStageException("TELEGRAM", err))
                }

                val fileId = json.optString("file_id").trim()
                if (!isValidTelegramFileId(fileId)) {
                    Log.e(TAG, "stage=TELEGRAM invalid file_id returned")
                    return@withContext Result.failure(
                        ImageStageException("TELEGRAM", "لم يرجع تيليجرام معرّف صورة (file_id) صالحاً.")
                    )
                }

                val rawImageUrl = json.optString("image_url").trim()
                val normalizedReturnedUrl = normalizeProxyBaseUrl(rawImageUrl, allowInsecureForTests)
                    .takeIf { it.contains("/image/") }
                    ?: buildProxyImageUrl(base, fileId, allowInsecureForTests)

                if (normalizedReturnedUrl.isNullOrBlank()) {
                    return@withContext Result.failure(
                        ImageStageException("TELEGRAM", "تعذر إنشاء رابط عرض صالح لصورة تيليجرام.")
                    )
                }

                val messageId = if (json.has("message_id") && !json.isNull("message_id")) {
                    json.optLong("message_id").takeIf { it > 0L }
                } else {
                    null
                }

                Log.i(TAG, "stage=UPLOAD ok messageId=$messageId mime=$cleanMime")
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
            Log.e(TAG, "stage=NETWORK error uploading product image: ${e.javaClass.simpleName}: ${e.message}")
            Result.failure(
                ImageStageException(
                    "NETWORK",
                    "تعذر الاتصال بوسيط تيليجرام (Cloudflare Worker). تحقق من الإنترنت وأعد المحاولة.",
                    e
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "stage=UPLOAD unexpected error: ${e.javaClass.simpleName}", e)
            Result.failure(
                ImageStageException(
                    "UPLOAD",
                    "فشل رفع الصورة إلى تيليجرام: ${e.localizedMessage ?: "خطأ غير متوقع"}",
                    e
                )
            )
        }
    }

    /**
     * Checks whether a Telegram image is safe to clean up (not shared by any other product),
     * and optionally requests best-effort deletion on the Cloudflare Worker if a `messageId` is known.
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
            return@withContext Result.success(false)
        }

        if (messageId == null || messageId <= 0L) {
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

    internal fun sniffMimeFromHeader(header: ByteArray, length: Int): String? {
        if (length >= 3 &&
            header[0] == 0xFF.toByte() &&
            header[1] == 0xD8.toByte() &&
            header[2] == 0xFF.toByte()
        ) {
            return "image/jpeg"
        }
        if (length >= 8 &&
            header[0] == 0x89.toByte() &&
            header[1] == 0x50.toByte() &&
            header[2] == 0x4E.toByte() &&
            header[3] == 0x47.toByte() &&
            header[4] == 0x0D.toByte() &&
            header[5] == 0x0A.toByte() &&
            header[6] == 0x1A.toByte() &&
            header[7] == 0x0A.toByte()
        ) {
            return "image/png"
        }
        if (length >= 12 &&
            header[0] == 'R'.code.toByte() &&
            header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() &&
            header[3] == 'F'.code.toByte() &&
            header[8] == 'W'.code.toByte() &&
            header[9] == 'E'.code.toByte() &&
            header[10] == 'B'.code.toByte() &&
            header[11] == 'P'.code.toByte()
        ) {
            return "image/webp"
        }
        if (length >= 6 &&
            header[0] == 'G'.code.toByte() &&
            header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() &&
            header[3] == '8'.code.toByte() &&
            (header[4] == '7'.code.toByte() || header[4] == '9'.code.toByte()) &&
            header[5] == 'a'.code.toByte()
        ) {
            return "image/gif"
        }
        if (length >= 2 &&
            header[0] == 'B'.code.toByte() &&
            header[1] == 'M'.code.toByte()
        ) {
            return "image/bmp"
        }
        if (length >= 12 &&
            header[4] == 'f'.code.toByte() &&
            header[5] == 't'.code.toByte() &&
            header[6] == 'y'.code.toByte() &&
            header[7] == 'p'.code.toByte()
        ) {
            val brand = String(header, 8, 4, StandardCharsets.US_ASCII).lowercase()
            if (brand in setOf("heic", "heix", "hevc", "hevx", "heim", "heis", "mif1", "msf1")) {
                return "image/heic"
            }
            if (brand in setOf("avif", "avis")) {
                return "image/avif"
            }
        }
        return null
    }

    private fun detectImageFormat(file: File, resolverMimeHint: String?): DetectedImageFormat? {
        val header = ByteArray(16)
        val readLen = try {
            FileInputStream(file).use { it.read(header) }
        } catch (_: Exception) {
            -1
        }
        if (readLen <= 0) return null

        val sniffed = sniffMimeFromHeader(header, readLen)
        val mime = sniffed ?: normalizeMimeType(resolverMimeHint)?.takeIf { it.startsWith("image/") }
        if (mime == null) return null

        // Only allow known raster image formats (block SVG/HTML/XML masquerading as image)
        val ext = when (mime) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/gif" -> "gif"
            "image/bmp" -> "bmp"
            "image/heic", "image/heif" -> "heic"
            "image/avif" -> "avif"
            else -> return null
        }
        return DetectedImageFormat(mimeType = mime, extension = ext)
    }

    private fun normalizeMimeType(raw: String?): String? {
        val clean = raw?.substringBefore(';')?.trim()?.lowercase().orEmpty()
        if (clean.isEmpty()) return null
        return when (clean) {
            "image/jpg", "image/pjpeg" -> "image/jpeg"
            "image/x-png" -> "image/png"
            "image/x-webp" -> "image/webp"
            "image/heif-sequence" -> "image/heif"
            "image/heic-sequence" -> "image/heic"
            else -> clean
        }
    }

    private fun extensionForMime(mime: String): String = when (mime) {
        "image/png" -> "png"
        "image/webp" -> "webp"
        "image/jpeg" -> "jpg"
        else -> "jpg"
    }

    private fun decodeBitmapSafely(file: File, maxDimension: Int): Bitmap? {
        // 1. Primary on Android 9+ (API 28+): ImageDecoder handles JPEG, PNG, WEBP, GIF, HEIC, AVIF & EXIF rotation natively
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                val source = ImageDecoder.createSource(file)
                return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val rawW = info.size.width
                    val rawH = info.size.height
                    if (rawW > maxDimension || rawH > maxDimension) {
                        val scale = maxDimension.toFloat() / maxOf(rawW, rawH).toFloat()
                        val targetW = (rawW * scale).toInt().coerceAtLeast(1)
                        val targetH = (rawH * scale).toInt().coerceAtLeast(1)
                        decoder.setTargetSize(targetW, targetH)
                    }
                }
            } catch (oom: OutOfMemoryError) {
                throw oom
            } catch (e: Exception) {
                Log.w(TAG, "stage=COMPRESS ImageDecoder failed (${e.javaClass.simpleName}), falling back to BitmapFactory")
            }
        }

        // 2. Fallback / API 24-27 / JVM Robolectric: BitmapFactory on seekable local file
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        val decoded = if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension, maxDimension)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } else {
            // Some streams/providers fail bounds check; attempt a direct decode with safe config
            val opts = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } ?: return null

        val scaled = scaleDownIfNeeded(decoded, maxDimension)
        if (scaled !== decoded && !decoded.isRecycled) decoded.recycle()

        val rotated = applyExifOrientationIfNeeded(file, scaled)
        if (rotated !== scaled && !scaled.isRecycled) scaled.recycle()
        return rotated
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= maxDimension && h <= maxDimension) return bitmap
        val scale = maxDimension.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * scale).toInt().coerceAtLeast(1)
        val newH = (h * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun applyExifOrientationIfNeeded(file: File, bitmap: Bitmap): Bitmap {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return try {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (_: Exception) {
            bitmap
        }
    }

    private fun encodeBitmapRespectingFormat(
        initialBitmap: Bitmap,
        originalFile: File,
        sourceFormat: DetectedImageFormat
    ): PreparedProductImage? {
        // Keep original PNG bytes when already within size/dimension limits to preserve exact lossless quality & transparency
        if (sourceFormat.mimeType == "image/png" &&
            originalFile.length() in 1..MAX_UPLOAD_BYTES &&
            initialBitmap.width <= MAX_DIMENSION &&
            initialBitmap.height <= MAX_DIMENSION &&
            (initialBitmap.width + initialBitmap.height) <= 10000
        ) {
            val raw = originalFile.readBytes()
            if (raw.isNotEmpty() && raw.size <= MAX_UPLOAD_BYTES && sniffMimeFromHeader(raw, minOf(raw.size, 16)) == "image/png") {
                return PreparedProductImage(
                    bytes = raw,
                    mimeType = "image/png",
                    extension = "png",
                    width = initialBitmap.width,
                    height = initialBitmap.height
                )
            }
        }

        // Choose target format matching source image when Telegram & Worker support it directly
        val targetMime = when (sourceFormat.mimeType) {
            "image/png" -> "image/png"
            "image/webp" -> "image/webp"
            "image/jpeg" -> "image/jpeg"
            else -> "image/jpeg" // HEIC/HEIF/AVIF/GIF/BMP converted cleanly for Telegram sendPhoto
        }

        var working = initialBitmap
        var shouldRecycleWorking = false
        try {
            // Try PNG first when source is PNG
            if (targetMime == "image/png") {
                val pngBytes = compressToBytes(working, Bitmap.CompressFormat.PNG, 100)
                if (pngBytes != null && pngBytes.size <= MAX_UPLOAD_BYTES) {
                    return PreparedProductImage(
                        bytes = pngBytes,
                        mimeType = "image/png",
                        extension = "png",
                        width = working.width,
                        height = working.height
                    )
                }
                // Oversized PNG: try WebP next to keep transparency under 5 MB before falling back to JPEG
                val webpFormat = preferredWebpCompressFormat()
                var dimAttempt = working
                while (true) {
                    for (q in intArrayOf(86, 76, 66, 54)) {
                        val wb = compressToBytes(dimAttempt, webpFormat, q)
                        if (wb != null && wb.size <= MAX_UPLOAD_BYTES) {
                            val result = PreparedProductImage(wb, "image/webp", "webp", dimAttempt.width, dimAttempt.height)
                            if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                            return result
                        }
                    }
                    if (maxOf(dimAttempt.width, dimAttempt.height) <= 480) {
                        if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                        break
                    }
                    val next = scaleDownIfNeeded(dimAttempt, (maxOf(dimAttempt.width, dimAttempt.height) * 0.75f).toInt())
                    if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                    dimAttempt = next
                }
            }

            // Try WEBP when source is WEBP
            if (targetMime == "image/webp") {
                val webpFormat = preferredWebpCompressFormat()
                var dimAttempt = working
                while (true) {
                    for (q in intArrayOf(84, 76, 66, 54, 44)) {
                        val wb = compressToBytes(dimAttempt, webpFormat, q)
                        if (wb != null && wb.size <= MAX_UPLOAD_BYTES) {
                            val result = PreparedProductImage(wb, "image/webp", "webp", dimAttempt.width, dimAttempt.height)
                            if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                            return result
                        }
                    }
                    if (maxOf(dimAttempt.width, dimAttempt.height) <= 480) {
                        if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                        break
                    }
                    val next = scaleDownIfNeeded(dimAttempt, (maxOf(dimAttempt.width, dimAttempt.height) * 0.75f).toInt())
                    if (dimAttempt !== working && !dimAttempt.isRecycled) dimAttempt.recycle()
                    dimAttempt = next
                }
            }

            // JPEG path (also safe fallback if PNG/WEBP compression failed or exceeded limit)
            if (working.hasAlpha()) {
                val flattened = flattenAlphaToWhite(working)
                if (shouldRecycleWorking && !working.isRecycled) working.recycle()
                working = flattened
                shouldRecycleWorking = true
            }

            var dimAttempt = working
            var recycleDimAttempt = false
            while (true) {
                for (q in intArrayOf(85, 76, 66, 56, 45)) {
                    val jb = compressToBytes(dimAttempt, Bitmap.CompressFormat.JPEG, q)
                    if (jb != null && jb.size <= MAX_UPLOAD_BYTES) {
                        val result = PreparedProductImage(jb, "image/jpeg", "jpg", dimAttempt.width, dimAttempt.height)
                        if (recycleDimAttempt && !dimAttempt.isRecycled) dimAttempt.recycle()
                        return result
                    }
                }
                if (maxOf(dimAttempt.width, dimAttempt.height) <= 400) {
                    if (recycleDimAttempt && !dimAttempt.isRecycled) dimAttempt.recycle()
                    return null
                }
                val next = scaleDownIfNeeded(dimAttempt, (maxOf(dimAttempt.width, dimAttempt.height) * 0.75f).toInt())
                if (recycleDimAttempt && !dimAttempt.isRecycled) dimAttempt.recycle()
                dimAttempt = next
                recycleDimAttempt = true
            }
        } finally {
            if (shouldRecycleWorking && !working.isRecycled) working.recycle()
        }
    }

    private fun preferredWebpCompressFormat(): Bitmap.CompressFormat {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            @Suppress("DEPRECATION")
            Bitmap.CompressFormat.WEBP
        }
    }

    private fun flattenAlphaToWhite(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(source, 0f, 0f, null)
        return out
    }

    private fun compressToBytes(bitmap: Bitmap, format: Bitmap.CompressFormat, quality: Int): ByteArray? {
        return try {
            val baos = ByteArrayOutputStream()
            val ok = bitmap.compress(format, quality, baos)
            val bytes = baos.toByteArray()
            if (ok && bytes.isNotEmpty()) bytes else null
        } catch (e: Exception) {
            Log.w(TAG, "stage=COMPRESS compress($format, q=$quality) failed: ${e.javaClass.simpleName}")
            null
        }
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
