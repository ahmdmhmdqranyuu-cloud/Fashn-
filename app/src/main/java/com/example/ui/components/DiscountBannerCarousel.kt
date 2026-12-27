package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveDiscountBanner
import com.example.data.model.BannerColorPreset
import com.example.ui.theme.BeigeBorder
import com.example.ui.theme.BeigeLip
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BeigeSurface
import kotlinx.coroutines.delay

@Composable
fun DiscountBannerCarousel(
    activeBanners: List<ActiveDiscountBanner>,
    onBannerClick: (ActiveDiscountBanner) -> Unit,
    modifier: Modifier = Modifier
) {
    if (activeBanners.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { activeBanners.size })
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    LaunchedEffect(activeBanners.size, isDragged) {
        if (activeBanners.size <= 1 || isDragged) return@LaunchedEffect
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % activeBanners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp)
            .padding(bottom = 4.dp)
            .testTag("discount_banner_carousel")
    ) {
        // 3D bottom bevel depth lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .background(BeigeLip, RoundedCornerShape(24.dp))
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = BeigeSurface,
            shadowElevation = 3.dp,
            border = androidx.compose.foundation.BorderStroke(3.dp, BeigeBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(20.dp))
            ) { page ->
                val safeIndex = page.coerceIn(0, activeBanners.lastIndex)
                val entry = activeBanners[safeIndex]
                ActiveDiscountBannerCard(
                    entry = entry,
                    onClick = { onBannerClick(entry) }
                )
            }
        }

        if (activeBanners.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 9.dp)
            ) {
                repeat(activeBanners.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val width by animateDpAsState(
                        targetValue = if (isSelected) 18.dp else 6.dp,
                        animationSpec = spring(),
                        label = "discount_dot_width"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(width)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) BeigeOnAccent else BeigeOnAccent.copy(alpha = 0.5f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveDiscountBannerCard(
    entry: ActiveDiscountBanner,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val preset = BannerColorPreset.fromKey(entry.item.colorPreset)
    val customImageFile = remember(entry.item.imagePath) {
        entry.item.imagePath?.trim()?.takeIf { it.isNotBlank() }?.let { path ->
            File(path).takeIf { it.exists() && it.canRead() }
        }
    }

    val isOrangePreset = preset == BannerColorPreset.ORANGE
    val gradientColors = remember(preset) {
        if (isOrangePreset) {
            listOf(
                Color(0xFFFF6800),
                Color(0xFFFF9624),
                Color(0xFF0E9F9A)
            )
        } else {
            listOf(preset.start, preset.end)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(gradientColors))
            .clickable(onClick = onClick)
            .testTag("discount_banner_${entry.item.id}")
    ) {
        if (customImageFile != null) {
            val request = remember(customImageFile, context) {
                ImageRequest.Builder(context)
                    .data(customImageFile)
                    .crossfade(false)
                    .size(coil.size.Size(360, 360))
                    .build()
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp, bottom = 10.dp)
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(BeigeOnAccent.copy(alpha = 0.26f))
                    .padding(3.dp)
                    .clip(RoundedCornerShape(13.dp))
            ) {
                AsyncImage(
                    model = request,
                    contentDescription = entry.item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            // Exact 3D gift box & teal/orange shopping bags art blended seamlessly onto End (Left in RTL)
            Image(
                painter = painterResource(com.example.R.drawable.img_banner_bags_exact),
                contentDescription = entry.category.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxWidth(0.56f)
                    .fillMaxSize()
            )
            // Soft gradient veil blending the orange left edge into the 3D illustration seamlessly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to (if (isOrangePreset) Color(0xFFFF7A0C) else preset.start),
                            0.42f to (if (isOrangePreset) Color(0xF2FF8E18) else preset.start.copy(alpha = 0.94f)),
                            0.60f to (if (isOrangePreset) Color(0x44FF9A28) else preset.end.copy(alpha = 0.30f)),
                            0.74f to Color.Transparent,
                            1.0f to Color.Transparent
                        )
                    )
            )
        }

        // Right-aligned (Start in RTL) Arabic discount copy & big real percentage matching mockup
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 8.dp, bottom = 8.dp)
                .fillMaxWidth(0.56f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            Text(
                text = "خصومات",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 21.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = BeigeOnAccent,
                maxLines = 1
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "حتى",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = BeigeOnAccent,
                    maxLines = 1
                )
                Text(
                    text = "${entry.effectiveDiscountPercent}%",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 35.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = BeigeOnAccent
                )
            }

            Text(
                text = entry.item.description.ifBlank { entry.category.title },
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BeigeOnAccent.copy(alpha = 0.96f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BeigeSurface,
                shadowElevation = 3.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "تسوق الآن",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = if (isOrangePreset) Color(0xFF8C3B00) else preset.start
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = if (isOrangePreset) Color(0xFF8C3B00) else preset.start,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
