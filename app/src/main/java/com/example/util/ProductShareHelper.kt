package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.ui.components.formatEgp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class OrderShareStatus {
    OPENED_WHATSAPP,
    OPENED_WHATSAPP_BUSINESS,
    OPENED_CHOOSER,
    TEXT_ONLY_FALLBACK,
    FAILED
}

data class OrderShareResult(
    val status: OrderShareStatus,
    val targetNumber: String,
    val attachedImage: Boolean,
    val usedFallback: Boolean,
    val userNotice: String
)

object ProductShareHelper {

    const val DEEP_LINK_SCHEME = "alfashnstore"
    const val DEEP_LINK_HOST = "product"
    private const val WHATSAPP_PACKAGE = "com.whatsapp"
    private const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
    private const val MAX_DOWNLOAD_BYTES = 8 * 1024 * 1024

    fun buildProductDeepLink(productId: String): String {
        val cleanId = Uri.encode(productId.trim())
        return "$DEEP_LINK_SCHEME://$DEEP_LINK_HOST/$cleanId"
    }

    fun extractProductIdFromUri(uri: Uri?): String? {
        if (uri == null) return null
        if (uri.scheme != DEEP_LINK_SCHEME || uri.host != DEEP_LINK_HOST) return null
        val id = uri.pathSegments.firstOrNull()?.trim().orEmpty()
        return id.ifEmpty { null }
    }

    fun buildProductShareText(product: Product): String = buildString {
        val categoryTitle = CatalogData.categoryById(product.categoryId).title
        val priceLine = if (product.oldPrice != null && product.oldPrice > product.price) {
            "السعر: ${formatEgp(product.price)} (بدلاً من ${formatEgp(product.oldPrice)})"
        } else {
            "السعر: ${formatEgp(product.price)}"
        }
        val cleanDescription = product.description.trim().take(220)
        val link = buildProductDeepLink(product.id)

        appendLine("🛍️ ${product.title}")
        appendLine("القسم: $categoryTitle")
        appendLine(priceLine)
        if (cleanDescription.isNotBlank()) {
            appendLine()
            appendLine(cleanDescription)
        }
        appendLine()
        appendLine("افتح المنتج مباشرة داخل متجر الفشن:")
        append(link)
    }

    fun buildTextShareIntent(product: Product): Intent {
        val text = buildProductShareText(product)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, product.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    fun buildImageAndTextShareIntent(context: Context, product: Product, imageUri: Uri): Intent {
        val text = buildProductShareText(product)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_SUBJECT, product.title)
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = ClipData.newUri(context.contentResolver, product.title, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun shareProduct(context: Context, product: Product): Boolean {
        val shareIntent = runCatching {
            val imageUri = resolveShareableImageUri(context, product)
            if (imageUri != null) {
                buildImageAndTextShareIntent(context, product, imageUri)
            } else {
                buildTextShareIntent(product)
            }
        }.getOrElse {
            buildTextShareIntent(product)
        }

        val chooser = Intent.createChooser(shareIntent, "مشاركة ${product.title}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (shareIntent.hasExtra(Intent.EXTRA_STREAM)) {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        return try {
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            // Fallback to text-only share if target app rejects image stream
            runCatching {
                val fallback = Intent.createChooser(buildTextShareIntent(product), "مشاركة ${product.title}").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    fun resolveShareableImageUri(context: Context, product: Product): Uri? {
        return runCatching {
            val shareDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val safeName = product.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val targetFile = File(shareDir, "share_${safeName}.jpg")

            val customFile = product.imagePath?.takeIf { it.isNotBlank() }?.let { File(it) }
            if (customFile != null && customFile.exists() && customFile.canRead()) {
                customFile.inputStream().use { input ->
                    FileOutputStream(targetFile).use { output -> input.copyTo(output) }
                }
            } else {
                val bitmap = loadDrawableForShare(context, product)
                    ?: renderFallbackProductCardBitmap(product)
                FileOutputStream(targetFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                if (!bitmap.isRecycled) bitmap.recycle()
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile
            )
        }.getOrNull()
    }

    suspend fun prepareOrderImageUri(context: Context, product: Product): Uri? =
        withContext(Dispatchers.IO) {
            val cloudUrl = product.imageUrl?.trim().orEmpty()
            if (cloudUrl.startsWith("https://")) {
                val downloaded = downloadCloudImageToCache(context, product.id, cloudUrl)
                if (downloaded != null) return@withContext downloaded
            }
            resolveShareableImageUri(context, product)
        }

    private fun downloadCloudImageToCache(
        context: Context,
        productId: String,
        imageUrl: String
    ): Uri? = runCatching {
        val shareDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val safeName = productId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val targetFile = File(shareDir, "order_${safeName}_${imageUrl.hashCode().toUInt()}.jpg")

        val conn = (URL(imageUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            requestMethod = "GET"
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) return@runCatching null
            val contentLength = conn.contentLengthLong
            if (contentLength > MAX_DOWNLOAD_BYTES) return@runCatching null

            conn.inputStream.use { input ->
                FileOutputStream(targetFile).use { output ->
                    val buffer = ByteArray(8 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        total += read
                        if (total > MAX_DOWNLOAD_BYTES) {
                            output.flush()
                            runCatching { targetFile.delete() }
                            return@runCatching null
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (targetFile.length() == 0L) {
                runCatching { targetFile.delete() }
                return@runCatching null
            }
        } catch (t: Throwable) {
            runCatching { targetFile.delete() }
            throw t
        } finally {
            conn.disconnect()
        }

        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
    }.getOrNull()

    fun buildWhatsAppOrderImageIntent(
        context: Context,
        imageUri: Uri,
        message: String,
        targetNumber: String,
        targetPackage: String? = WHATSAPP_PACKAGE
    ): Intent {
        val cleanNumber = normalizeWhatsAppNumber(targetNumber, fallback = STORE_WHATSAPP_NUMBER)
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra("jid", "$cleanNumber@s.whatsapp.net")
            clipData = ClipData.newUri(context.contentResolver, "صورة المنتج", imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
    }

    fun buildWhatsAppMultiImageIntent(
        context: Context,
        imageUris: List<Uri>,
        message: String,
        targetNumber: String,
        targetPackage: String? = WHATSAPP_PACKAGE
    ): Intent {
        val cleanNumber = normalizeWhatsAppNumber(targetNumber, fallback = STORE_WHATSAPP_NUMBER)
        if (imageUris.size == 1) {
            return buildWhatsAppOrderImageIntent(
                context = context,
                imageUri = imageUris.first(),
                message = message,
                targetNumber = cleanNumber,
                targetPackage = targetPackage
            )
        }
        val uriList = ArrayList(imageUris)
        return Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/jpeg"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uriList)
            putExtra(Intent.EXTRA_TEXT, message)
            putExtra("jid", "$cleanNumber@s.whatsapp.net")
            if (uriList.isNotEmpty()) {
                val clip = ClipData.newUri(context.contentResolver, "صور المنتجات", uriList.first())
                for (i in 1 until uriList.size) {
                    clip.addItem(ClipData.Item(uriList[i]))
                }
                clipData = clip
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (!targetPackage.isNullOrBlank()) {
                setPackage(targetPackage)
            }
        }
    }

    fun resolveCartWhatsAppNumber(
        products: List<Product>,
        defaultStoreNumber: String = STORE_WHATSAPP_NUMBER
    ): String {
        val globalClean = normalizeWhatsAppNumber(defaultStoreNumber, fallback = STORE_WHATSAPP_NUMBER)
        if (products.isEmpty()) return globalClean
        val resolved = products.map { resolveProductWhatsAppNumber(it, globalClean) }.distinct()
        return if (resolved.size == 1) resolved.first() else globalClean
    }

    suspend fun sendOrderWithImageToWhatsApp(
        context: Context,
        product: Product,
        message: String,
        targetNumber: String
    ): OrderShareResult = sendCartOrderWithImagesToWhatsApp(
        context = context,
        products = listOf(product),
        message = message,
        targetNumber = targetNumber
    )

    suspend fun sendCartOrderWithImagesToWhatsApp(
        context: Context,
        products: List<Product>,
        message: String,
        targetNumber: String
    ): OrderShareResult {
        val distinctProducts = products.distinctBy { it.id }.take(10)
        val cleanNumber = normalizeWhatsAppNumber(
            if (distinctProducts.isNotEmpty()) resolveCartWhatsAppNumber(distinctProducts, targetNumber) else targetNumber,
            fallback = STORE_WHATSAPP_NUMBER
        )
        val imageUris = distinctProducts.mapNotNull { prepareOrderImageUri(context, it) }

        if (imageUris.isNotEmpty()) {
            val attempts = listOf(
                WHATSAPP_PACKAGE to OrderShareStatus.OPENED_WHATSAPP,
                WHATSAPP_BUSINESS_PACKAGE to OrderShareStatus.OPENED_WHATSAPP_BUSINESS
            )
            for ((pkg, status) in attempts) {
                val intent = buildWhatsAppMultiImageIntent(
                    context = context,
                    imageUris = imageUris,
                    message = message,
                    targetNumber = cleanNumber,
                    targetPackage = pkg
                )
                val opened = try {
                    context.startActivity(intent)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                } catch (_: Exception) {
                    false
                }
                if (opened) {
                    val notice = if (imageUris.size == 1) {
                        "تم تجهيز صورة المنتج والتفاصيل وفتح واتساب — اضغط إرسال داخل واتساب لإتمام تأكيد الطلب."
                    } else {
                        "تم تجهيز صور المنتجات (${imageUris.size}) وتفاصيل الطلب وفتح واتساب — اضغط إرسال لإتمام تأكيد الطلب."
                    }
                    return OrderShareResult(
                        status = status,
                        targetNumber = cleanNumber,
                        attachedImage = true,
                        usedFallback = false,
                        userNotice = notice
                    )
                }
            }

            // Fallback: system Sharesheet with all actual product images + full order text
            val chooserTitle = if (imageUris.size == 1) {
                "إرسال الطلب مع صورة المنتج إلى واتساب (+$cleanNumber)"
            } else {
                "إرسال الطلب مع صور المنتجات (${imageUris.size}) إلى واتساب (+$cleanNumber)"
            }
            val chooserIntent = Intent.createChooser(
                buildWhatsAppMultiImageIntent(
                    context = context,
                    imageUris = imageUris,
                    message = message,
                    targetNumber = cleanNumber,
                    targetPackage = null
                ),
                chooserTitle
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserOpened = try {
                context.startActivity(chooserIntent)
                true
            } catch (_: Exception) {
                false
            }
            if (chooserOpened) {
                return OrderShareResult(
                    status = OrderShareStatus.OPENED_CHOOSER,
                    targetNumber = cleanNumber,
                    attachedImage = true,
                    usedFallback = true,
                    userNotice = "اختر واتساب من قائمة المشاركة لإرسال صور المنتجات وتفاصيل الطلب إلى +$cleanNumber."
                )
            }
        }

        // Last-resort fallback: text-only wa.me link (clearly informs user images could not be attached)
        val openedText = openWhatsAppOrder(context, message, cleanNumber)
        return if (openedText) {
            OrderShareResult(
                status = OrderShareStatus.TEXT_ONLY_FALLBACK,
                targetNumber = cleanNumber,
                attachedImage = false,
                usedFallback = true,
                userNotice = "تم فتح واتساب بالنص فقط لأن إرفاق الصور تعذر على هذا الجهاز — يرجى إرفاق الصور يدوياً ثم الضغط إرسال."
            )
        } else {
            OrderShareResult(
                status = OrderShareStatus.FAILED,
                targetNumber = cleanNumber,
                attachedImage = false,
                usedFallback = true,
                userNotice = "تعذر فتح واتساب. تأكد من تثبيت التطبيق أو اضغط إعادة الفتح."
            )
        }
    }

    private fun loadDrawableForShare(context: Context, product: Product): Bitmap? {
        val resId = when (product.artType) {
            ProductArtType.PHARMACY_BOTTLE,
            ProductArtType.PHARMACY_VITAMINS,
            ProductArtType.PHARMACY_CREAM -> R.drawable.img_cat_pharmacy_1798018128646
            ProductArtType.FOOD_BURGER,
            ProductArtType.FOOD_PIZZA,
            ProductArtType.FOOD_JUICE -> R.drawable.img_cat_food_1798018130350
            ProductArtType.CLOTHES_TSHIRT,
            ProductArtType.CLOTHES_JEANS,
            ProductArtType.CLOTHES_SNEAKER -> R.drawable.img_cat_clothes_1798018131208
            ProductArtType.PERFUME_AMBER,
            ProductArtType.PERFUME_JEWELRY,
            ProductArtType.PERFUME_WATCH -> R.drawable.img_cat_perfumes_1798018132147
            ProductArtType.DETERGENT_LIQUID,
            ProductArtType.DETERGENT_POWDER,
            ProductArtType.DETERGENT_SPRAY -> R.drawable.img_cat_detergents_1798052563795
            ProductArtType.COSMETICS_SKINCARE,
            ProductArtType.COSMETICS_MAKEUP,
            ProductArtType.COSMETICS_HAIRCARE -> R.drawable.img_cat_cosmetics_1798052563812
            ProductArtType.HERBS_SPICES_JAR,
            ProductArtType.HERBS_TEA,
            ProductArtType.HERBS_OIL,
            ProductArtType.HERBS_BEANS -> R.drawable.img_cat_herbs_1798085744344
            ProductArtType.TRANSPORT_TAXI,
            ProductArtType.TRANSPORT_MICROBUS,
            ProductArtType.TRANSPORT_DELIVERY -> R.drawable.img_cat_transport_1798085744661
            ProductArtType.FRUITS_VEG_ART -> R.drawable.ic_grid_fruits
            ProductArtType.MEAT_POULTRY_ART -> R.drawable.ic_grid_meat
            ProductArtType.BAKERY_SWEETS_ART -> R.drawable.ic_grid_bakery
            ProductArtType.TOYS_GIFTS_ART -> R.drawable.ic_grid_toys
            ProductArtType.STATIONERY_ART -> R.drawable.ic_grid_stationery
            ProductArtType.BABY_SUPPLIES_ART -> R.drawable.ic_grid_baby
            ProductArtType.PLUMBING_ELECTRICAL_ART -> R.drawable.ic_grid_plumbing
            ProductArtType.AGRICULTURE_ART -> R.drawable.ic_grid_agriculture
            ProductArtType.DELIVERY_SHIPPING_ART -> R.drawable.ic_grid_delivery
            ProductArtType.REAL_ESTATE_ART -> R.drawable.ic_grid_real_estate
            ProductArtType.MAINTENANCE_ART -> R.drawable.ic_grid_maintenance
            ProductArtType.MOBILE_EARBUDS,
            ProductArtType.MOBILE_CHARGER,
            ProductArtType.MOBILE_PHONE_CASE,
            ProductArtType.APPLIANCE_FRIDGE,
            ProductArtType.APPLIANCE_WASHER,
            ProductArtType.APPLIANCE_MICROWAVE -> return null
        }
        return BitmapFactory.decodeResource(context.resources, resId)
    }

    private fun renderFallbackProductCardBitmap(product: Product): Bitmap {
        val width = 800
        val height = 600
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                if (product.categoryId == CategoryId.MOBILE_ACCESSORIES) Color.parseColor("#E8E6FF") else Color.parseColor("#DCF0FF"),
                if (product.categoryId == CategoryId.MOBILE_ACCESSORIES) Color.parseColor("#C7C2FF") else Color.parseColor("#B2DBFF"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FF6B00") }
        canvas.drawRoundRect(60f, 60f, 320f, 130f, 35f, 35f, badgePaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("متجر الفشن", 190f, 108f, badgeTextPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E1E24")
            textSize = 44f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(product.title.take(32), width / 2f, height * 0.52f, titlePaint)

        val pricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E65100")
            textSize = 52f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(formatEgp(product.price), width / 2f, height * 0.68f, pricePaint)
        return bmp
    }
}
