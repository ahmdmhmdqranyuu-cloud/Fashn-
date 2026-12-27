package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CategoryId
import com.example.data.model.ProductArtType

@Composable
fun StoreBrandBagIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Handle arch behind bag top
        drawArc(
            color = Color(0xFFFF7D00),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.27f, h * 0.08f),
            size = Size(w * 0.46f, h * 0.36f),
            style = Stroke(width = w * 0.11f, cap = StrokeCap.Round)
        )

        // Main rounded shopping bag body
        val bagPath = Path().apply {
            moveTo(w * 0.16f, h * 0.31f)
            lineTo(w * 0.84f, h * 0.31f)
            lineTo(w * 0.90f, h * 0.80f)
            quadraticTo(w * 0.90f, h * 0.93f, w * 0.76f, h * 0.93f)
            lineTo(w * 0.24f, h * 0.93f)
            quadraticTo(w * 0.10f, h * 0.93f, w * 0.10f, h * 0.80f)
            close()
        }
        drawPath(
            path = bagPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF981A), Color(0xFFFF5E00))
            )
        )

        // Subtle gloss reflection on left edge
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.19f, h * 0.39f),
            size = Size(w * 0.11f, h * 0.38f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // Smiling curve handle/grin inside bag
        drawArc(
            color = Color.White,
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.30f, h * 0.36f),
            size = Size(w * 0.40f, h * 0.30f),
            style = Stroke(width = w * 0.085f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun CategoryArtwork(
    categoryId: CategoryId,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    when (categoryId) {
        CategoryId.PHARMACY -> Image(
            painter = painterResource(R.drawable.ic_grid_pharmacy),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.FOOD -> Image(
            painter = painterResource(R.drawable.ic_grid_food),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.CLOTHES -> Image(
            painter = painterResource(R.drawable.ic_grid_clothes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.PERFUMES -> Image(
            painter = painterResource(R.drawable.ic_grid_perfumes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.DETERGENTS -> Image(
            painter = painterResource(R.drawable.ic_grid_detergents),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.COSMETICS -> Image(
            painter = painterResource(R.drawable.img_cat_cosmetics_1798052563812),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.HERBS_SPICES -> Image(
            painter = painterResource(R.drawable.ic_grid_herbs),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.TRANSPORT -> Image(
            painter = painterResource(R.drawable.ic_grid_transport),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.MOBILE_ACCESSORIES -> Image(
            painter = painterResource(R.drawable.ic_grid_mobile),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.HOME_APPLIANCES -> Image(
            painter = painterResource(R.drawable.ic_grid_appliances),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.FRUITS_VEG -> Image(
            painter = painterResource(R.drawable.ic_grid_fruits),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.MEAT_POULTRY -> Image(
            painter = painterResource(R.drawable.ic_grid_meat),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.BAKERY_SWEETS -> Image(
            painter = painterResource(R.drawable.ic_grid_bakery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.TOYS_GIFTS -> Image(
            painter = painterResource(R.drawable.ic_grid_toys),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.STATIONERY -> Image(
            painter = painterResource(R.drawable.ic_grid_stationery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.BABY_SUPPLIES -> Image(
            painter = painterResource(R.drawable.ic_grid_baby),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.PLUMBING_ELECTRICAL -> Image(
            painter = painterResource(R.drawable.ic_grid_plumbing),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.AGRICULTURE -> Image(
            painter = painterResource(R.drawable.ic_grid_agriculture),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.DELIVERY_SHIPPING -> Image(
            painter = painterResource(R.drawable.ic_grid_delivery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.REAL_ESTATE -> Image(
            painter = painterResource(R.drawable.ic_grid_real_estate),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        CategoryId.MAINTENANCE -> Image(
            painter = painterResource(R.drawable.ic_grid_maintenance),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    }
}

@Composable
fun ProductArtwork(
    artType: ProductArtType,
    contentDescription: String,
    modifier: Modifier = Modifier,
    imagePath: String? = null,
    imageUrl: String? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val cleanUrl = imageUrl?.trim().takeIf { !it.isNullOrBlank() && it.startsWith("https://") }
    val localFile = androidx.compose.runtime.remember(imagePath) {
        val trimmed = imagePath?.trim()
        if (!trimmed.isNullOrBlank()) {
            java.io.File(trimmed).takeIf { it.exists() && it.canRead() }
        } else {
            null
        }
    }
    val modelData: Any? = cleanUrl ?: localFile
    if (modelData != null) {
        val request = androidx.compose.runtime.remember(modelData, context) {
            coil.request.ImageRequest.Builder(context)
                .data(modelData)
                .crossfade(false)
                .size(coil.size.Size(480, 480))
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        return
    }
    when (artType) {
        ProductArtType.PHARMACY_BOTTLE,
        ProductArtType.PHARMACY_VITAMINS,
        ProductArtType.PHARMACY_CREAM -> Image(
            painter = painterResource(R.drawable.img_cat_pharmacy_1798018128646),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.FOOD_BURGER,
        ProductArtType.FOOD_PIZZA,
        ProductArtType.FOOD_JUICE -> Image(
            painter = painterResource(R.drawable.img_cat_food_1798018130350),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.CLOTHES_TSHIRT,
        ProductArtType.CLOTHES_JEANS,
        ProductArtType.CLOTHES_SNEAKER -> Image(
            painter = painterResource(R.drawable.img_cat_clothes_1798018131208),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.PERFUME_AMBER,
        ProductArtType.PERFUME_JEWELRY,
        ProductArtType.PERFUME_WATCH -> Image(
            painter = painterResource(R.drawable.img_cat_perfumes_1798018132147),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.DETERGENT_LIQUID,
        ProductArtType.DETERGENT_POWDER,
        ProductArtType.DETERGENT_SPRAY -> Image(
            painter = painterResource(R.drawable.img_cat_detergents_1798052563795),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.COSMETICS_SKINCARE,
        ProductArtType.COSMETICS_MAKEUP,
        ProductArtType.COSMETICS_HAIRCARE -> Image(
            painter = painterResource(R.drawable.img_cat_cosmetics_1798052563812),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.MOBILE_EARBUDS -> EarbudsIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.MOBILE_CHARGER -> ChargerIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.MOBILE_PHONE_CASE -> MobileAccessoriesIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.APPLIANCE_FRIDGE -> FridgeIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.APPLIANCE_WASHER -> WasherIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.APPLIANCE_MICROWAVE -> HomeAppliancesIllustration(modifier = modifier.fillMaxSize())
        ProductArtType.HERBS_SPICES_JAR,
        ProductArtType.HERBS_TEA,
        ProductArtType.HERBS_OIL,
        ProductArtType.HERBS_BEANS -> Image(
            painter = painterResource(R.drawable.img_cat_herbs_1798085744344),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.TRANSPORT_TAXI,
        ProductArtType.TRANSPORT_MICROBUS,
        ProductArtType.TRANSPORT_DELIVERY -> Image(
            painter = painterResource(R.drawable.img_cat_transport_1798085744661),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.FRUITS_VEG_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_fruits),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.MEAT_POULTRY_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_meat),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.BAKERY_SWEETS_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_bakery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.TOYS_GIFTS_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_toys),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.STATIONERY_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_stationery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.BABY_SUPPLIES_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_baby),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.PLUMBING_ELECTRICAL_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_plumbing),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.AGRICULTURE_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_agriculture),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.DELIVERY_SHIPPING_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_delivery),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.REAL_ESTATE_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_real_estate),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
        ProductArtType.MAINTENANCE_ART -> Image(
            painter = painterResource(R.drawable.ic_grid_maintenance),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    }
}

@Composable
private fun MobileAccessoriesIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft circular backdrop glow
        drawCircle(
            color = Color.White.copy(alpha = 0.52f),
            radius = minOf(w, h) * 0.44f,
            center = Offset(w * 0.50f, h * 0.48f)
        )

        // Contact shadow
        drawOval(
            color = Color(0xFF4A3F9E).copy(alpha = 0.16f),
            topLeft = Offset(w * 0.18f, h * 0.80f),
            size = Size(w * 0.64f, h * 0.10f)
        )

        // Braided orange charging cable curve behind phone
        val cablePath = Path().apply {
            moveTo(w * 0.58f, h * 0.30f)
            cubicTo(w * 0.78f, h * 0.10f, w * 0.84f, h * 0.48f, w * 0.68f, h * 0.60f)
            cubicTo(w * 0.56f, h * 0.70f, w * 0.76f, h * 0.84f, w * 0.83f, h * 0.65f)
        }
        drawPath(
            path = cablePath,
            color = Color(0xFFFF7A1A),
            style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
        )
        drawPath(
            path = cablePath,
            color = Color(0xFFFFC18A),
            style = Stroke(width = w * 0.01f, cap = StrokeCap.Round)
        )

        // Modern Smartphone body
        val phoneX = w * 0.24f
        val phoneY = h * 0.13f
        val phoneW = w * 0.30f
        val phoneH = h * 0.69f
        drawRoundRect(
            color = Color(0xFF1F2235),
            topLeft = Offset(phoneX, phoneY),
            size = Size(phoneW, phoneH),
            cornerRadius = CornerRadius(w * 0.055f, w * 0.055f)
        )
        // Orange gradient glowing screen
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFB74D), Color(0xFFFF6B00), Color(0xFFE64A19)),
                start = Offset(phoneX, phoneY),
                end = Offset(phoneX + phoneW, phoneY + phoneH)
            ),
            topLeft = Offset(phoneX + w * 0.018f, phoneY + w * 0.018f),
            size = Size(phoneW - w * 0.036f, phoneH - w * 0.036f),
            cornerRadius = CornerRadius(w * 0.042f, w * 0.042f)
        )
        // Gloss highlight wave on screen
        drawCircle(
            color = Color.White.copy(alpha = 0.24f),
            radius = phoneW * 0.45f,
            center = Offset(phoneX + phoneW * 0.20f, phoneY + phoneH * 0.24f)
        )
        // Dynamic notch pill
        drawRoundRect(
            color = Color(0xFF1F2235),
            topLeft = Offset(phoneX + phoneW * 0.32f, phoneY + w * 0.036f),
            size = Size(phoneW * 0.36f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Matte dark charger adapter block
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF474C61), Color(0xFF282B3A))
            ),
            topLeft = Offset(w * 0.62f, h * 0.50f),
            size = Size(w * 0.20f, h * 0.31f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color(0xFFBFC6D9),
            topLeft = Offset(w * 0.675f, h * 0.44f),
            size = Size(w * 0.022f, h * 0.065f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFFBFC6D9),
            topLeft = Offset(w * 0.74f, h * 0.44f),
            size = Size(w * 0.022f, h * 0.065f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // White Wireless Earbuds Charging Case in foreground
        val caseX = w * 0.40f
        val caseY = h * 0.54f
        val caseW = w * 0.28f
        val caseH = h * 0.30f
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFEBEDF8))
            ),
            topLeft = Offset(caseX, caseY),
            size = Size(caseW, caseH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Open lid accent line
        drawLine(
            color = Color(0xFFD2D5E8),
            start = Offset(caseX + w * 0.02f, caseY + caseH * 0.36f),
            end = Offset(caseX + caseW - w * 0.02f, caseY + caseH * 0.36f),
            strokeWidth = 3f
        )
        // Tiny green LED dot
        drawCircle(
            color = Color(0xFF28C76F),
            radius = w * 0.011f,
            center = Offset(caseX + caseW * 0.50f, caseY + caseH * 0.52f)
        )
        // Two earbud tops peeking out
        drawOval(
            color = Color.White,
            topLeft = Offset(caseX + caseW * 0.16f, caseY - h * 0.04f),
            size = Size(caseW * 0.28f, caseH * 0.36f)
        )
        drawOval(
            color = Color.White,
            topLeft = Offset(caseX + caseW * 0.56f, caseY - h * 0.04f),
            size = Size(caseW * 0.28f, caseH * 0.36f)
        )
        drawCircle(
            color = Color(0xFF393E52),
            radius = w * 0.018f,
            center = Offset(caseX + caseW * 0.30f, caseY + h * 0.01f)
        )
        drawCircle(
            color = Color(0xFF393E52),
            radius = w * 0.018f,
            center = Offset(caseX + caseW * 0.70f, caseY + h * 0.01f)
        )
    }
}

@Composable
private fun EarbudsIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFECEAFF), Color(0xFFDAD6FF))
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.6f),
            radius = minOf(w, h) * 0.42f,
            center = Offset(w * 0.50f, h * 0.48f)
        )
        drawOval(
            color = Color(0xFF4A3F9E).copy(alpha = 0.14f),
            topLeft = Offset(w * 0.26f, h * 0.78f),
            size = Size(w * 0.48f, h * 0.09f)
        )
        // Open Lid
        drawRoundRect(
            color = Color(0xFFF6F7FF),
            topLeft = Offset(w * 0.30f, h * 0.18f),
            size = Size(w * 0.40f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        // Earbud stems
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.38f, h * 0.26f),
            size = Size(w * 0.07f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.55f, h * 0.26f),
            size = Size(w * 0.07f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawCircle(Color.White, radius = w * 0.065f, center = Offset(w * 0.38f, h * 0.32f))
        drawCircle(Color.White, radius = w * 0.065f, center = Offset(w * 0.62f, h * 0.32f))
        drawCircle(Color(0xFF282B3A), radius = w * 0.022f, center = Offset(w * 0.36f, h * 0.32f))
        drawCircle(Color(0xFF282B3A), radius = w * 0.022f, center = Offset(w * 0.64f, h * 0.32f))

        // Main case body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE7E9F7))),
            topLeft = Offset(w * 0.28f, h * 0.40f),
            size = Size(w * 0.44f, h * 0.40f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        drawCircle(
            color = Color(0xFF22C55E),
            radius = w * 0.016f,
            center = Offset(w * 0.50f, h * 0.58f)
        )
    }
}

@Composable
private fun ChargerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFECEAFF), Color(0xFFD6D2FF))
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = minOf(w, h) * 0.40f,
            center = Offset(w * 0.50f, h * 0.50f)
        )
        val path = Path().apply {
            moveTo(w * 0.55f, h * 0.72f)
            cubicTo(w * 0.85f, h * 0.76f, w * 0.85f, h * 0.25f, w * 0.60f, h * 0.26f)
        }
        drawPath(
            path = path,
            color = Color(0xFFFF6B00),
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round)
        )
        // Adapter cube
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF42475C), Color(0xFF242736))),
            topLeft = Offset(w * 0.26f, h * 0.34f),
            size = Size(w * 0.32f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        // Orange lightning bolt
        drawCircle(
            color = Color(0xFFFF7A1A),
            radius = w * 0.06f,
            center = Offset(w * 0.42f, h * 0.55f)
        )
        drawRoundRect(
            color = Color(0xFFD4D9E6),
            topLeft = Offset(w * 0.34f, h * 0.24f),
            size = Size(w * 0.036f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFFD4D9E6),
            topLeft = Offset(w * 0.46f, h * 0.24f),
            size = Size(w * 0.036f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
private fun HomeAppliancesIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft glowing arch
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = minOf(w, h) * 0.44f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        // Fresh decorative green leaves on left
        val leafPath1 = Path().apply {
            moveTo(w * 0.20f, h * 0.78f)
            quadraticTo(w * 0.09f, h * 0.64f, w * 0.18f, h * 0.54f)
            quadraticTo(w * 0.26f, h * 0.64f, w * 0.20f, h * 0.78f)
        }
        drawPath(leafPath1, color = Color(0xFF4CAF50))
        val leafPath2 = Path().apply {
            moveTo(w * 0.22f, h * 0.79f)
            quadraticTo(w * 0.10f, h * 0.74f, w * 0.10f, h * 0.66f)
            quadraticTo(w * 0.20f, h * 0.68f, w * 0.22f, h * 0.79f)
        }
        drawPath(leafPath2, color = Color(0xFF7BC84F))

        // Shadow base
        drawOval(
            color = Color(0xFF1967A8).copy(alpha = 0.14f),
            topLeft = Offset(w * 0.16f, h * 0.80f),
            size = Size(w * 0.68f, h * 0.09f)
        )

        // Brushed Steel Refrigerator (Left)
        val fridgeX = w * 0.21f
        val fridgeY = h * 0.13f
        val fridgeW = w * 0.22f
        val fridgeH = h * 0.69f
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFFB6C2CC), Color(0xFFE6ECF1), Color(0xFFA9B6C2))
            ),
            topLeft = Offset(fridgeX, fridgeY),
            size = Size(fridgeW, fridgeH),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )
        // Freezer divider line
        drawLine(
            color = Color(0xFF7C8B98),
            start = Offset(fridgeX, fridgeY + fridgeH * 0.34f),
            end = Offset(fridgeX + fridgeW, fridgeY + fridgeH * 0.34f),
            strokeWidth = 3f
        )
        // Handles
        drawRoundRect(
            color = Color(0xFF6B7987),
            topLeft = Offset(fridgeX + fridgeW * 0.78f, fridgeY + fridgeH * 0.12f),
            size = Size(w * 0.015f, fridgeH * 0.15f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF6B7987),
            topLeft = Offset(fridgeX + fridgeW * 0.78f, fridgeY + fridgeH * 0.42f),
            size = Size(w * 0.015f, fridgeH * 0.24f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Front-load Washing Machine (Center)
        val washX = w * 0.39f
        val washY = h * 0.31f
        val washW = w * 0.25f
        val washH = h * 0.52f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE9EEF3))),
            topLeft = Offset(washX, washY),
            size = Size(washW, washH),
            cornerRadius = CornerRadius(w * 0.028f, w * 0.028f)
        )
        // Control panel line & dial
        drawLine(
            color = Color(0xFFD5DCE3),
            start = Offset(washX, washY + washH * 0.22f),
            end = Offset(washX + washW, washY + washH * 0.22f),
            strokeWidth = 2.5f
        )
        drawCircle(
            color = Color(0xFF90A4AE),
            radius = w * 0.024f,
            center = Offset(washX + washW * 0.50f, washY + washH * 0.11f)
        )
        drawRoundRect(
            color = Color(0xFF263238),
            topLeft = Offset(washX + washW * 0.68f, washY + washH * 0.07f),
            size = Size(washW * 0.22f, washH * 0.08f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Glass drum door
        val drumCenter = Offset(washX + washW * 0.50f, washY + washH * 0.59f)
        drawCircle(Color(0xFF263238), radius = washW * 0.34f, center = drumCenter)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF81D4FA), Color(0xFF37474F)),
                center = Offset(drumCenter.x - 8f, drumCenter.y - 8f)
            ),
            radius = washW * 0.26f,
            center = drumCenter
        )
        drawArc(
            color = Color.White.copy(alpha = 0.55f),
            startAngle = 200f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = Offset(drumCenter.x - washW * 0.20f, drumCenter.y - washW * 0.20f),
            size = Size(washW * 0.40f, washW * 0.40f),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // Sleek Microwave (Right)
        val mwX = w * 0.60f
        val mwY = h * 0.50f
        val mwW = w * 0.26f
        val mwH = h * 0.33f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE6ECF2))),
            topLeft = Offset(mwX, mwY),
            size = Size(mwW, mwH),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )
        // Dark glass window
        drawRoundRect(
            color = Color(0xFF1F2730),
            topLeft = Offset(mwX + mwW * 0.08f, mwY + mwH * 0.14f),
            size = Size(mwW * 0.62f, mwH * 0.72f),
            cornerRadius = CornerRadius(w * 0.015f, w * 0.015f)
        )
        // Digital green clock display
        drawRoundRect(
            color = Color(0xFF263238),
            topLeft = Offset(mwX + mwW * 0.75f, mwY + mwH * 0.16f),
            size = Size(mwW * 0.18f, mwH * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(
            color = Color(0xFF78909C),
            radius = mwW * 0.06f,
            center = Offset(mwX + mwW * 0.84f, mwY + mwH * 0.58f)
        )
    }
}

@Composable
private fun FridgeIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FF), Color(0xFFBEE0FF)))
        )
        drawCircle(Color.White.copy(alpha = 0.55f), radius = minOf(w, h) * 0.42f, center = Offset(w * 0.5f, h * 0.5f))
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF9FB0BE), Color(0xFFE4EBF0), Color(0xFF96A7B5))),
            topLeft = Offset(w * 0.34f, h * 0.14f),
            size = Size(w * 0.32f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawLine(Color(0xFF6B7B89), Offset(w * 0.34f, h * 0.40f), Offset(w * 0.66f, h * 0.40f), 4f)
        drawRoundRect(Color(0xFF5A6976), Offset(w * 0.60f, h * 0.22f), Size(w * 0.022f, h * 0.13f), CornerRadius(6f, 6f))
        drawRoundRect(Color(0xFF5A6976), Offset(w * 0.60f, h * 0.48f), Size(w * 0.022f, h * 0.24f), CornerRadius(6f, 6f))
    }
}

@Composable
private fun WasherIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FF), Color(0xFFBEE0FF)))
        )
        drawCircle(Color.White.copy(alpha = 0.55f), radius = minOf(w, h) * 0.42f, center = Offset(w * 0.5f, h * 0.5f))
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE6ECF2))),
            topLeft = Offset(w * 0.28f, h * 0.18f),
            size = Size(w * 0.44f, h * 0.66f),
            cornerRadius = CornerRadius(w * 0.045f, w * 0.045f)
        )
        drawLine(Color(0xFFCFD8DC), Offset(w * 0.28f, h * 0.32f), Offset(w * 0.72f, h * 0.32f), 3f)
        drawCircle(Color(0xFF263238), w * 0.145f, Offset(w * 0.50f, h * 0.58f))
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF81D4FA), Color(0xFF2E404A))),
            radius = w * 0.11f,
            center = Offset(w * 0.50f, h * 0.58f)
        )
    }
}
