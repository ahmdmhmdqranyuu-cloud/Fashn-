package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductArtwork
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun CheckoutScreen(
    uiState: StoreUiState,
    onBack: () -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerPhoneChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onPaymentMethodChange: (String) -> Unit,
    onPromoChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onSubmitOrder: (onSuccess: (String) -> Unit) -> Unit,
    onGoToOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var confirmedOrderNo by remember { mutableStateOf<String?>(null) }
    val paymentMethods = listOf(
        "الدفع عند الاستلام",
        "فودافون كاش / انستاباي",
        "بطاقة بنكية"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("checkout_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
            }
            Column {
                Text(
                    text = "إتمام الشراء",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "مراجعة الطلب وبيانات التوصيل في الفشن",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (confirmedOrderNo != null) {
            EmptyStateView(
                icon = Icons.Rounded.CheckCircle,
                title = "تم تأكيد طلبك بنجاح!",
                subtitle = "رقم الطلب $confirmedOrderNo • تم حفظ طلبك في السحابة وجارٍ التجهيز والتوصيل داخل مدينة الفشن خلال 30 - 60 دقيقة.",
                actionText = "متابعة طلباتي",
                onAction = onGoToOrders,
                modifier = Modifier
                    .weight(1f)
                    .navigationBarsPadding()
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Items Review Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "مراجعة المنتجات (${uiState.cartItemCount})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        uiState.cartEntries.forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    ProductArtwork(entry.product.artType, entry.product.title)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.product.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val detail = listOfNotNull(
                                        entry.cloudItem.selectedVariant.takeIf { it.isNotBlank() },
                                        entry.cloudItem.selectedColor.takeIf { it.isNotBlank() }
                                    ).joinToString(" • ")
                                    Text(
                                        text = "$detail × ${entry.quantity}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = formatEgp(entry.lineTotal),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandOrangeDeep
                                )
                            }
                        }
                    }
                }

                // Customer & Shipping Info
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("بيانات التوصيل", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = uiState.customerName,
                            onValueChange = onCustomerNameChange,
                            label = { Text("الاسم الكامل") },
                            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = BrandOrange) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandOrange,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )

                        OutlinedTextField(
                            value = uiState.customerPhone,
                            onValueChange = onCustomerPhoneChange,
                            label = { Text("رقم الموبايل") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, null, tint = BrandOrange) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandOrange,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )

                        OutlinedTextField(
                            value = uiState.deliveryAddress,
                            onValueChange = onAddressChange,
                            label = { Text("عنوان التوصيل بالتفصيل") },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, null, tint = BrandOrange) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandOrange,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_address_input")
                        )

                        OutlinedTextField(
                            value = uiState.deliveryNotes,
                            onValueChange = onNotesChange,
                            label = { Text("ملاحظات للمندوب (اختياري)") },
                            leadingIcon = { Icon(Icons.Rounded.Notes, null, tint = BrandOrange) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandOrange,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Payment Methods
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Payments, null, tint = BrandOrange, modifier = Modifier.size(20.dp))
                            Text("طريقة الدفع", style = MaterialTheme.typography.titleMedium)
                        }

                        paymentMethods.forEach { method ->
                            val selected = uiState.paymentMethod == method
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) BrandOrange else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onPaymentMethodChange(method) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onPaymentMethodChange(method) },
                                        colors = RadioButtonDefaults.colors(selectedColor = BrandOrange)
                                    )
                                    Text(method, style = MaterialTheme.typography.titleSmall)
                                }
                            }
                        }
                    }
                }

                // Coupon Code Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.LocalOffer, null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                            Text("كود الخصم (جرّب FASHN10)", style = MaterialTheme.typography.titleSmall)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.promoCode,
                                onValueChange = onPromoChange,
                                singleLine = true,
                                placeholder = { Text("أدخل الكود") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            if (uiState.promoApplied) {
                                TextButton(onClick = onClearPromo) {
                                    Icon(Icons.Rounded.Close, null, tint = BadgeRed)
                                    Text("إلغاء", color = BadgeRed, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = onApplyPromo,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("تطبيق", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        if (uiState.promoApplied) {
                            Text("تم تفعيل خصم 10%", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        }
                        uiState.promoError?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = BadgeRed)
                        }
                    }
                }

                // Final Breakdown
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("ملخص الفاتورة", style = MaterialTheme.typography.titleMedium)
                        CheckoutSummaryRow("المجموع الفرعي", formatEgp(uiState.cartSubtotal))
                        if (uiState.discountAmount > 0.0) {
                            CheckoutSummaryRow("خصم الكوبون", "- ${formatEgp(uiState.discountAmount)}", SuccessGreen)
                        }
                        CheckoutSummaryRow(
                            "رسوم التوصيل",
                            if (uiState.deliveryFee == 0.0) "مجاني" else formatEgp(uiState.deliveryFee),
                            if (uiState.deliveryFee == 0.0) SuccessGreen else MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الإجمالي النهائي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                            Text(
                                formatEgp(uiState.cartTotal),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandOrangeDeep
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Sticky Confirm Button
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 14.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Button(
                    onClick = { onSubmitOrder { orderNo -> confirmedOrderNo = orderNo } },
                    enabled = !uiState.isSubmitting && uiState.cartEntries.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("checkout_confirm_button")
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(Modifier.size(22.dp), Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جارٍ تأكيد الطلب...", style = MaterialTheme.typography.labelLarge)
                    } else {
                        Text(
                            text = "تأكيد وإرسال الطلب • ${formatEgp(uiState.cartTotal)}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.5.sp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutSummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = valueColor)
    }
}
