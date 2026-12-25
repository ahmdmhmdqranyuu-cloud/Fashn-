package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CartEntry
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductArtwork
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun CartScreen(
    uiState: StoreUiState,
    onBrowseClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onQuantityChange: (key: String, newQty: Int) -> Unit,
    onRemoveItem: (key: String) -> Unit,
    onPromoChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onProceedToCheckout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text = "سلة التسوق",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = if (uiState.cartItemCount > 0) "${uiState.cartItemCount} منتج محفوظ في سلتك السحابية" else "ابدأ التسوق الآن",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (uiState.cartEntries.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.ShoppingCart,
                title = stringResource(R.string.empty_cart_title),
                subtitle = stringResource(R.string.empty_cart_subtitle),
                actionText = "تصفح المنتجات",
                onAction = onBrowseClick,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "free_delivery_banner") {
                    val threshold = 500.0
                    val progress = (uiState.cartSubtotal / threshold).toFloat().coerceIn(0f, 1f)
                    val remaining = (threshold - uiState.cartSubtotal).coerceAtLeast(0.0)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (remaining <= 0.0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = if (remaining <= 0.0) SuccessGreen else BrandOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (remaining <= 0.0) {
                                        "مبروك! حصلت على توصيل مجاني داخل الفشن"
                                    } else {
                                        "أضف ${formatEgp(remaining)} للحصول على توصيل مجاني"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (remaining <= 0.0) SuccessGreen else BrandOrangeDeep
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (remaining <= 0.0) SuccessGreen else BrandOrange,
                                trackColor = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                items(uiState.cartEntries, key = { it.key }) { entry ->
                    CartItemCard(
                        entry = entry,
                        onProductClick = { onProductClick(entry.product.id) },
                        onIncrease = { onQuantityChange(entry.key, entry.quantity + 1) },
                        onDecrease = { onQuantityChange(entry.key, entry.quantity - 1) },
                        onRemove = { onRemoveItem(entry.key) }
                    )
                }

                item(key = "promo_code_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "كود الخصم (جرّب FASHN10)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = uiState.promoCode,
                                    onValueChange = onPromoChange,
                                    singleLine = true,
                                    placeholder = { Text("أدخل كود الخصم") },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandOrange,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_code_input")
                                )
                                if (uiState.promoApplied) {
                                    TextButton(onClick = onClearPromo) {
                                        Icon(Icons.Rounded.Close, null, tint = BadgeRed)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("إلغاء", color = BadgeRed, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = onApplyPromo,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("apply_promo_button")
                                    ) {
                                        Text("تطبيق", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (uiState.promoApplied) {
                                Text(
                                    text = "تم تفعيل خصم 10% على إجمالي المنتجات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SuccessGreen
                                )
                            }
                            uiState.promoError?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BadgeRed
                                )
                            }
                        }
                    }
                }

                item(key = "order_summary") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ملخص السلة", style = MaterialTheme.typography.titleMedium)
                            SummaryRow("المجموع الفرعي", formatEgp(uiState.cartSubtotal))
                            if (uiState.discountAmount > 0.0) {
                                SummaryRow(
                                    "خصم الكوبون (10%)",
                                    "- ${formatEgp(uiState.discountAmount)}",
                                    valueColor = SuccessGreen
                                )
                            }
                            SummaryRow(
                                "رسوم التوصيل",
                                if (uiState.deliveryFee == 0.0) "مجاني" else formatEgp(uiState.deliveryFee),
                                valueColor = if (uiState.deliveryFee == 0.0) SuccessGreen else MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الإجمالي النهائي",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = formatEgp(uiState.cartTotal),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandOrangeDeep
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "المطلوب دفعه",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatEgp(uiState.cartTotal),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrandOrangeDeep
                        )
                    }
                    Button(
                        onClick = onProceedToCheckout,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("checkout_button")
                    ) {
                        Text(
                            text = "متابعة لإتمام الشراء",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    entry: CartEntry,
    onProductClick: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onProductClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ProductArtwork(
                    artType = entry.product.artType,
                    contentDescription = entry.product.title,
                    imagePath = entry.product.imagePath,
                    imageUrl = entry.product.imageUrl
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = entry.product.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_item),
                            tint = BadgeRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                val meta = listOfNotNull(
                    entry.cloudItem.selectedVariant.takeIf { it.isNotBlank() },
                    entry.cloudItem.selectedColor.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatEgp(entry.lineTotal),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandOrangeDeep
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrease) {
                                Icon(
                                    Icons.Rounded.Remove,
                                    stringResource(R.string.cd_decrease_qty),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = entry.quantity.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(onClick = onIncrease) {
                                Icon(
                                    Icons.Rounded.Add,
                                    stringResource(R.string.cd_increase_qty),
                                    tint = BrandOrange,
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

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
