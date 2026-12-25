package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CatalogData
import com.example.data.cloud.CloudProductReview
import com.example.data.model.Product
import com.example.ui.components.ProductArtwork
import com.example.ui.components.ProductReviewsSection
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    isFavorite: Boolean,
    reviews: List<CloudProductReview>,
    currentUserId: String,
    isSubmittingReview: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (variant: String, color: String, qty: Int) -> Unit,
    onOrderNowWhatsApp: (variant: String, color: String, qty: Int) -> Unit,
    onSubmitReview: (rating: Int, comment: String, onDone: () -> Unit) -> Unit,
    onDeleteReview: (reviewId: String) -> Unit,
    modifier: Modifier = Modifier,
    subcategoryTitle: String? = null,
    defaultWhatsAppNumber: String = com.example.util.STORE_WHATSAPP_NUMBER
) {
    BackHandler(onBack = onBack)

    val category = CatalogData.categoryById(product.categoryId)
    var selectedVariant by remember(product.id) {
        mutableStateOf(product.variants.firstOrNull() ?: "قياسي")
    }
    val supportsColors = product.categoryId.supportsColorSelection && product.colors.isNotEmpty()
    var selectedColor by remember(product.id) {
        mutableStateOf(if (supportsColors) product.colors.firstOrNull().orEmpty() else "")
    }
    var quantity by remember(product.id) { mutableIntStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(category.gradientStart, category.gradientEnd)
                        )
                    )
            ) {
                ProductArtwork(
                    artType = product.artType,
                    contentDescription = product.title,
                    imagePath = product.imagePath,
                    imageUrl = product.imageUrl
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = com.example.ui.theme.BeigeSurface.copy(alpha = 0.92f),
                        shadowElevation = 4.dp
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    val shareContext = androidx.compose.ui.platform.LocalContext.current
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = com.example.ui.theme.BeigeSurface.copy(alpha = 0.92f),
                            shadowElevation = 4.dp
                        ) {
                            IconButton(
                                onClick = {
                                    com.example.util.ProductShareHelper.shareProduct(shareContext, product)
                                },
                                modifier = Modifier.testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "مشاركة ${product.title}",
                                    tint = BrandOrangeDeep
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = com.example.ui.theme.BeigeSurface.copy(alpha = 0.92f),
                            shadowElevation = 4.dp
                        ) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.testTag("detail_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = stringResource(
                                        if (isFavorite) R.string.cd_unfavorite else R.string.cd_favorite
                                    ),
                                    tint = if (isFavorite) BadgeRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                product.discountPercent?.let { discount ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandOrange)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "خصم $discount%",
                            style = MaterialTheme.typography.labelLarge,
                            color = com.example.ui.theme.BeigeOnAccent
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = category.gradientStart
                            ) {
                                Text(
                                    text = category.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = category.accentTextColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (!subcategoryTitle.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = subcategoryTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Star, null, tint = BrandGoldAccent, modifier = Modifier.size(18.dp))
                            Text("${product.rating}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "(${product.reviewCount} تقييم)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(product.title, style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp))
                    Text(product.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            formatEgp(product.price),
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold),
                            color = BrandOrangeDeep
                        )
                        product.oldPrice?.let { old ->
                            Text(
                                formatEgp(old),
                                style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Storefront, null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                                Text(product.merchant, style = MaterialTheme.typography.titleSmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.LocalShipping, null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text("توصيل سريع داخل الفشن خلال 30 - 60 دقيقة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.VerifiedUser, null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                Text("متوفر في المخزون (${product.stockQty} قطعة)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    if (product.variants.isNotEmpty()) {
                        Text("اختر المقاس / الخيار", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            product.variants.forEach { variant ->
                                val selected = variant == selectedVariant
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) BrandOrange else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedVariant = variant }
                                ) {
                                    Text(
                                        text = variant,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) com.example.ui.theme.BeigeOnAccent else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (supportsColors) {
                        Text("اختر اللون", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            product.colors.forEach { colorName ->
                                val selected = colorName == selectedColor
                                val swatchColor = CatalogData.availableColors.firstOrNull { it.first == colorName }?.second ?: BrandOrange
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (selected) BrandOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                                    border = BorderStroke(1.3.dp, if (selected) BrandOrange else MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable { selectedColor = colorName }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                                        )
                                        Text(
                                            text = colorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("الكمية المطلوبة", style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { if (quantity > 1) quantity-- }, modifier = Modifier.testTag("detail_qty_minus")) {
                                    Icon(Icons.Rounded.Remove, stringResource(R.string.cd_decrease_qty))
                                }
                                Text(quantity.toString(), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), modifier = Modifier.padding(horizontal = 10.dp))
                                IconButton(onClick = { if (quantity < 20) quantity++ }, modifier = Modifier.testTag("detail_qty_plus")) {
                                    Icon(Icons.Rounded.Add, stringResource(R.string.cd_increase_qty), tint = BrandOrange)
                                }
                            }
                        }
                    }

                    Text("وصف المنتج", style = MaterialTheme.typography.titleMedium)
                    Text(product.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    ProductReviewsSection(
                        productTitle = product.title,
                        reviews = reviews,
                        currentUserId = currentUserId,
                        fallbackRating = product.rating,
                        isSubmitting = isSubmittingReview,
                        onSubmitReview = onSubmitReview,
                        onDeleteReview = onDeleteReview,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 14.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الإجمالي للكمية ($quantity)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatEgp(product.price * quantity), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = BrandOrangeDeep)
                }
                    if (product.requiresPrescription) {
                        val ctx = androidx.compose.ui.platform.LocalContext.current
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFF3E0),
                            border = BorderStroke(1.dp, Color(0xFFFF9800))
                        ) {
                            Text(
                                text = "هذا المنتج يتطلب وصفة طبية وترخيص صيدلية معتمد قبل الصرف.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF9A3412),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            )
                        }
                        Button(
                            onClick = {
                                val target = com.example.util.resolveProductWhatsAppNumber(product, defaultWhatsAppNumber)
                                val msg = "استفسار صيدلية حول منتج يتطلب وصفة طبية: ${product.title} (${product.merchant})"
                                com.example.util.openWhatsAppOrder(ctx, msg, target)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandOrange,
                                contentColor = com.example.ui.theme.BeigeOnAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("detail_prescription_inquiry_button")
                        ) {
                            Text("التحقق مع الصيدلية عبر واتساب", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onOrderNowWhatsApp(selectedVariant, if (supportsColors) selectedColor else "", quantity) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandOrange,
                                    contentColor = com.example.ui.theme.BeigeOnAccent
                                ),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(50.dp)
                                    .testTag("detail_order_now_button")
                            ) {
                                Text("اطلب الآن", style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.5.sp), maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onAddToCart(selectedVariant, if (supportsColors) selectedColor else "", quantity) },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.3.dp, BrandOrange),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandOrange),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("detail_add_to_cart_button")
                            ) {
                                Icon(Icons.Rounded.ShoppingCart, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("أضف للسلة", style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp), maxLines = 1)
                            }
                        }
                }
            }
        }
    }
}
