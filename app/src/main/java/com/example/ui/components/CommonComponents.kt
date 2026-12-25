package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppTab
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.PromoBanner
import com.example.data.model.StoreCategory
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BeigeBorder
import com.example.ui.theme.BeigeLip
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BeigeSurface
import com.example.ui.theme.BeigeSurfaceVariant
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBright
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealBright
import com.example.ui.theme.BrandTealDeep
import com.example.ui.theme.BrandTealSoft
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

fun formatEgp(amount: Double): String {
    val nf = NumberFormat.getIntegerInstance(Locale.US)
    return "${nf.format(amount.toLong())} ج.م"
}

@Composable
fun BrandHeader(
    cartCount: Int,
    hasUnreadNotifications: Boolean,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onAdminShieldDoubleTap: () -> Unit = {},
    unreadNotificationsCount: Int = if (hasUnreadNotifications) 1 else 0,
    deliveryLocationLabel: String = "الفشن",
    onLocationClick: () -> Unit = {},
    showHeroWave: Boolean = true
) {
    val doubleTapDetector = androidx.compose.runtime.remember { com.example.util.DoubleTapDetector() }
    val bgCream = MaterialTheme.colorScheme.background

    if (!showHeroWave) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StoreBrandBagIcon(modifier = Modifier.size(34.dp))
                Text(
                    text = "الفشن ماركت",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrandTealDeep
                )
                IconButton(
                    onClick = { if (doubleTapDetector.onTap()) onAdminShieldDoubleTap() },
                    modifier = Modifier.testTag("admin_shield_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "حماية المتجر",
                        tint = BrandOrange,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("header_notifications_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(R.string.cd_notifications),
                    tint = BrandTealDeep
                )
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF6400),
                        Color(0xFFFF8A14),
                        Color(0xFFFFA529)
                    )
                )
            )
    ) {
        // Decorative orange/teal/cream wave arcs matching the mockup hero banner
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height

            // Subtle floating teal accent circles like the mockup
            drawCircle(
                color = BrandTeal.copy(alpha = 0.85f),
                radius = 10.dp.toPx(),
                center = Offset(w * 0.25f, h * 0.34f)
            )
            drawCircle(
                color = BrandTealBright.copy(alpha = 0.55f),
                radius = 5.dp.toPx(),
                center = Offset(w * 0.29f, h * 0.45f)
            )

            // Soft golden inner swoosh
            val goldenWave = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.22f, h * 0.56f, w * 0.52f, h * 0.94f, w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(goldenWave, color = Color(0xFFFFC14D).copy(alpha = 0.48f))

            // Smooth cream base wave rising seamlessly into the cream Home background
            val creamWave = Path().apply {
                moveTo(0f, h * 0.83f)
                cubicTo(w * 0.26f, h * 0.68f, w * 0.58f, h * 0.98f, w, h * 0.79f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(creamWave, color = bgCream)
        }

        // Right-side (Start in RTL) 3D Scooter Mascot blended softly into the orange hero
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 14.dp)
                .width(126.dp)
                .height(104.dp)
                .clip(RoundedCornerShape(topEnd = 36.dp, bottomEnd = 36.dp))
        ) {
            Image(
                painter = painterResource(R.drawable.img_fashn_mascot_hero),
                contentDescription = stringResource(R.string.cd_app_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft warm gradient veil on edges so the mascot blends naturally into the hero wave
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.62f to Color.Transparent,
                            1.0f to Color(0xBBFF7A0C)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 6.dp, bottom = 36.dp, start = 14.dp, end = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Start/Right spacer + Center Logo stack so mascot has breathing room
                Spacer(modifier = Modifier.width(66.dp))

                // Center: Exact 3D «الفشن ماركت» logo art + hidden double-tap shield + tagline
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_logo_fashn_exact),
                            contentDescription = "الفشن ماركت",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .height(54.dp)
                                .width(136.dp)
                        )
                        // Hidden admin shield (double-tap required; full 48dp accessible hit target)
                        IconButton(
                            onClick = {
                                if (doubleTapDetector.onTap()) {
                                    onAdminShieldDoubleTap()
                                }
                            },
                            modifier = Modifier
                                .offset(x = 6.dp)
                                .testTag("admin_shield_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "حماية المتجر",
                                tint = BeigeOnAccent.copy(alpha = 0.72f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.store_tagline),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = BeigeOnAccent,
                        maxLines = 1,
                        modifier = Modifier.offset(y = (-2).dp)
                    )
                }

                // End/Left side: 3D Notification Bell with white frame + 3D "توصيل إلى الفشن" pill
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        // 3D bottom bevel depth ring
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFD96408),
                            modifier = Modifier
                                .offset(y = 3.dp)
                                .size(46.dp)
                        ) {}
                        // Raised 3D pure-white framed bell disc
                        Surface(
                            shape = CircleShape,
                            color = BeigeSurface,
                            shadowElevation = 10.dp,
                            border = BorderStroke(3.dp, BeigeBorder),
                            modifier = Modifier.size(46.dp)
                        ) {}
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("header_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = BrandOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        if (hasUnreadNotifications || unreadNotificationsCount > 0) {
                            val badgeText = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.coerceAtLeast(1).toString()
                            Surface(
                                shape = CircleShape,
                                color = BrandOrange,
                                shadowElevation = 5.dp,
                                border = BorderStroke(2.dp, BeigeBorder),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-1).dp, y = 1.dp)
                                    .size(21.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            lineHeight = 9.5.sp
                                        ),
                                        color = BeigeOnAccent,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    // 3D Delivery location pill with crisp thick white border
                    Box(contentAlignment = Alignment.Center) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFD9B895),
                            modifier = Modifier
                                .matchParentSize()
                                .offset(y = 3.dp)
                        ) {}
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = BeigeSurface,
                            shadowElevation = 9.dp,
                            border = BorderStroke(2.5.dp, BeigeBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(onClick = onLocationClick)
                                .testTag("header_location_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = BrandTeal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = "توصيل إلى",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.5.sp,
                                            lineHeight = 10.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = deliveryLocationLabel.take(12),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                lineHeight = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = BrandTealDeep,
                                            maxLines = 1
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = BrandTealDeep,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchAndFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchAction: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // 3D bottom bevel depth lip
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = BeigeLip,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.5.dp)
        ) {}

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = BrandOrange.copy(alpha = 0.22f),
                    spotColor = Color(0xFF8C5320).copy(alpha = 0.28f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = BeigeSurface,
            border = BorderStroke(3.dp, BeigeBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                // Raised 3D teal search circle with white ring
                Surface(
                    shape = CircleShape,
                    color = BrandTealSoft,
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, BeigeBorder),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = BrandTealDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(BrandTeal),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input")
                    )
                }
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier.testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "مسح البحث",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                // Raised 3D orange filter button with white rim & bottom bevel
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onFilterClick)
                        .testTag("search_filter_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .offset(y = 2.dp)
                                .size(38.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color(0xFFC84900))
                        )
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = Color.Transparent,
                            shadowElevation = 6.dp,
                            border = BorderStroke(2.dp, BeigeBorder),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(BrandOrangeBright, BrandOrange)
                                        )
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = stringResource(R.string.cd_filter),
                                    tint = BeigeOnAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoBannerCarousel(
    banners: List<PromoBanner>,
    onBannerClick: (PromoBanner) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners.size) {
        while (true) {
            delay(5000)
            val next = (pagerState.currentPage + 1) % banners.size
            pagerState.animateScrollToPage(next)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(134.dp)
                .clip(RoundedCornerShape(18.dp))
        ) { page ->
            val banner = banners[page]
            PromoBannerCard(
                banner = banner,
                onClick = { onBannerClick(banner) }
            )
        }

        // Dot pagination indicators centered at bottom
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            repeat(banners.size) { index ->
                val isSelected = pagerState.currentPage == index
                val width by animateDpAsState(
                    targetValue = if (isSelected) 22.dp else 7.dp,
                    animationSpec = spring(),
                    label = "dot_width"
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

@Composable
private fun PromoBannerCard(
    banner: PromoBanner,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(banner.gradientStart, banner.gradientEnd)
                )
            )
            .clickable(onClick = onClick)
            .testTag("promo_banner_${banner.id}")
    ) {
        if (banner.useHeroPhoto) {
            Image(
                painter = painterResource(R.drawable.img_banner_deals_1798018127693),
                contentDescription = banner.headlineTop,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle warm gradient veil on right side for ultra-crisp Arabic text contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Transparent,
                            0.45f to Color(0x22FF6B00),
                            0.72f to Color(0xAAFF6A00),
                            1.0f to Color(0xCCFF5A00)
                        )
                    )
            )
        } else {
            // Decorative concentric arcs + dot pattern for secondary promo banners
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = BeigeOnAccent.copy(alpha = 0.14f),
                    radius = size.height * 0.78f,
                    center = Offset(size.width * 0.14f, size.height * 0.60f)
                )
                drawCircle(
                    color = BeigeOnAccent.copy(alpha = 0.10f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.90f, size.height * 0.10f)
                )
            }
            if (banner.targetCategory == CategoryId.CLOTHES) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    CategoryArtwork(
                        categoryId = CategoryId.CLOTHES,
                        contentDescription = banner.headlineTop
                    )
                }
            } else if (banner.targetCategory == CategoryId.PERFUMES) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .size(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    CategoryArtwork(
                        categoryId = CategoryId.PERFUMES,
                        contentDescription = banner.headlineTop
                    )
                }
            }
        }

        // Right-aligned Arabic headline stack (Start in RTL)
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 12.dp, bottom = 12.dp)
                .fillMaxWidth(if (banner.useHeroPhoto) 0.58f else 0.60f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = banner.headlineTop,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = BeigeOnAccent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = banner.highlightValue,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = BeigeOnAccent
            )
            Text(
                text = banner.headlineBottom,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BeigeOnAccent.copy(alpha = 0.95f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BeigeOnAccent,
                shadowElevation = 2.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = banner.ctaText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandOrangeDeep
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = BrandOrangeDeep,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = stringResource(R.string.view_all),
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Raised 3D white-framed section title pill
        Box {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BeigeLip,
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 2.dp)
            ) {}
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BeigeSurface,
                shadowElevation = 5.dp,
                border = BorderStroke(2.dp, BeigeBorder)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = BrandTealDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Box {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE6C8A5),
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 2.dp)
                ) {}
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BeigeSurfaceVariant,
                    shadowElevation = 5.dp,
                    border = BorderStroke(2.dp, BeigeBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onActionClick)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = BrandOrange
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeCategoryTile(
    category: StoreCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    labelOverride: String? = null
) {
    val displayTitle = labelOverride ?: category.title
    // 3D raised clay/enamel tile with crisp thick white border & bottom depth lip
    Box(
        modifier = modifier
            .padding(bottom = 3.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = BeigeLip,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
        ) {}
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = BeigeSurface,
            shadowElevation = 7.dp,
            border = BorderStroke(2.8.dp, BeigeBorder),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(onClick = onClick)
                .testTag("category_card_${category.id.key}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(13.dp))
                ) {
                    CategoryArtwork(
                        categoryId = category.id,
                        contentDescription = displayTitle
                    )
                    // Subtle glossy 3D highlight sheen on top edge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        BeigeBorder.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = if (displayTitle.length > 14) 8.5.sp else 9.8.sp,
                            lineHeight = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = BrandTealDeep,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun HomeShortcutTile(
    title: String,
    icon: ImageVector,
    gradientStart: Color,
    gradientEnd: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
    badgeLabel: String? = null
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BeigeOnAccent,
        shadowElevation = 2.dp,
        border = BorderStroke(0.8.dp, Color(0xFFF1E7DA)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTagName)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = BeigeOnAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = BrandTealDeep,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(26.dp)
                )
            }
            badgeLabel?.let { badge ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(BrandTeal)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.5.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = BeigeOnAccent
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: StoreCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(category.gradientStart, category.gradientEnd)
                )
            )
            .clickable(onClick = onClick)
            .testTag("category_card_${category.id.key}")
    ) {
        // Decorative translucent concentric corner circle
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = category.accentCircleColor,
                radius = size.width * 0.44f,
                center = Offset(size.width * 0.88f, size.height * 0.08f)
            )
            drawCircle(
                color = BeigeOnAccent.copy(alpha = 0.25f),
                radius = size.width * 0.25f,
                center = Offset(size.width * 0.12f, size.height * 0.90f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Centered visual frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                CategoryArtwork(
                    categoryId = category.id,
                    contentDescription = category.title
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Bottom row: Title + Subtitle (Start/Right) and circular white arrow (End/Left)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = category.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp
                        ),
                        color = category.accentTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    shape = CircleShape,
                    color = BeigeOnAccent.copy(alpha = 0.92f),
                    shadowElevation = 1.dp,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = category.accentTextColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    onProductClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier,
    onShareClick: (() -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Box(
        modifier = modifier.padding(bottom = 3.5.dp)
    ) {
        // 3D bottom depth bevel lip
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BeigeLip,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.5.dp)
        ) {}

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onProductClick)
                .testTag("product_card_${product.id}"),
            shape = RoundedCornerShape(20.dp),
            color = BeigeSurface,
            border = BorderStroke(3.dp, BeigeBorder),
            shadowElevation = 9.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .padding(5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    ProductArtwork(
                        artType = product.artType,
                        contentDescription = product.title,
                        imagePath = product.imagePath,
                        imageUrl = product.imageUrl
                    )

                    // Subtle glossy 3D top sheen
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        BeigeBorder.copy(alpha = 0.24f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Raised 3D orange Discount Badge Pill with white frame
                    product.discountPercent?.let { discount ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandOrange,
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.8.dp, BeigeBorder),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "-$discount%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BeigeOnAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }

                    // Raised 3D Share button with white ring
                    IconButton(
                        onClick = {
                            if (onShareClick != null) onShareClick()
                            else com.example.util.ProductShareHelper.shareProduct(context, product)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .testTag("share_product_${product.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BeigeOnAccent.copy(alpha = 0.96f),
                            shadowElevation = 4.dp,
                            border = BorderStroke(2.dp, BeigeBorder),
                            modifier = Modifier.size(29.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "مشاركة ${product.title}",
                                    tint = BrandTealDeep,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Raised 3D Teal-outlined favorite heart toggle with white ring
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .testTag("fav_toggle_${product.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BeigeOnAccent.copy(alpha = 0.98f),
                            shadowElevation = 5.dp,
                            border = BorderStroke(2.dp, BeigeBorder),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = if (isFavorite) {
                                        stringResource(R.string.cd_unfavorite)
                                    } else {
                                        stringResource(R.string.cd_favorite)
                                    },
                                    tint = if (isFavorite) BadgeRed else BrandTeal,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = BrandTealDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = BrandGoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${product.rating}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "(${product.reviewCount})",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = formatEgp(product.price),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = BrandOrangeDeep
                            )
                            product.oldPrice?.let { old ->
                                Text(
                                    text = formatEgp(old),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 10.sp,
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Raised 3D orange quick-add circle with thick white rim & bevel
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(onClick = onQuickAdd)
                                .testTag("quick_add_${product.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    modifier = Modifier
                                        .offset(y = 2.dp)
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFC84900))
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = BrandOrange,
                                    shadowElevation = 5.dp,
                                    border = BorderStroke(2.dp, BeigeBorder),
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = stringResource(R.string.cd_add_to_cart),
                                            tint = BeigeOnAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class BottomNavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun StoreBottomBar(
    selectedTab: AppTab,
    cartCount: Int,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
        BottomNavItem(AppTab.CATEGORIES, R.string.nav_categories, Icons.Rounded.GridView, Icons.Outlined.GridView),
        BottomNavItem(AppTab.CART, R.string.nav_cart, Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
        BottomNavItem(AppTab.FAVORITES, R.string.nav_favorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
        BottomNavItem(AppTab.ACCOUNT, R.string.nav_account, Icons.Rounded.Person, Icons.Outlined.Person)
    )

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        // White rounded 3D top bar anchored to bottom edge
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            color = BeigeSurface,
            shadowElevation = 18.dp,
            border = BorderStroke(2.5.dp, BeigeBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(68.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                items.forEach { item ->
                    if (item.tab == AppTab.CART) {
                        // Reserve clean center slot for raised teal circular Cart button
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val isSelected = selectedTab == item.tab
                        val textTint by animateColorAsState(
                            targetValue = if (isSelected) BrandOrange else BrandTealDeep,
                            label = "nav_text_tint"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(62.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onTabSelected(item.tab) }
                                .testTag("nav_tab_${item.tab.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .offset(y = 2.dp)
                                            .width(50.dp)
                                            .height(30.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(Color(0xFFC84900))
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (isSelected) BrandOrange else Color.Transparent,
                                    shadowElevation = if (isSelected) 6.dp else 0.dp,
                                    border = if (isSelected) BorderStroke(2.dp, BeigeBorder) else null,
                                    modifier = Modifier
                                        .width(if (isSelected) 50.dp else 32.dp)
                                        .height(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes),
                                            tint = if (isSelected) BeigeOnAccent else BrandTealDeep,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(item.labelRes),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                                ),
                                color = textTint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Super-raised 3D circular teal Cart FAB button with thick crisp white ring
        val isCartSelected = selectedTab == AppTab.CART
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-20).dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(y = 4.dp)
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(if (isCartSelected) Color(0xFFB54200) else Color(0xFF097570))
            )
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                shadowElevation = 14.dp,
                border = BorderStroke(4.5.dp, BeigeBorder),
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .clickable { onTabSelected(AppTab.CART) }
                    .testTag("nav_tab_cart")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                if (isCartSelected) listOf(BrandOrangeBright, BrandOrange)
                                else listOf(BrandTealBright, BrandTeal)
                            )
                        )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = stringResource(R.string.nav_cart),
                        tint = BeigeOnAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            if (cartCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = BrandOrange,
                    shadowElevation = 5.dp,
                    border = BorderStroke(2.dp, BeigeBorder),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-2).dp, y = 2.dp)
                        .size(21.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (cartCount > 9) "9+" else cartCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                lineHeight = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = BeigeOnAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(86.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = BrandOrange,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BrandOrange,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onAction)
            ) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelLarge,
                    color = BeigeOnAccent,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}
