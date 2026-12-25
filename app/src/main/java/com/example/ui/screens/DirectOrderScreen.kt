package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Product
import com.example.ui.components.ProductArtwork
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.STORE_WHATSAPP_DISPLAY
import com.example.util.buildDirectProductWhatsAppMessage

@Composable
fun DirectOrderScreen(
    product: Product,
    initialVariant: String,
    initialColor: String,
    initialQty: Int,
    initialName: String,
    initialAddress: String,
    initialPhone: String,
    onBack: () -> Unit,
    onCreatePendingOrderAndOpenWhatsApp: (
        customerName: String,
        customerAddress: String,
        customerPhone: String,
        productDetails: String,
        quantity: Int,
        totalPrice: Double,
        notes: String,
        whatsAppMessage: String,
        onSavedOrderId: (String) -> Unit
    ) -> Unit,
    onConfirmMessageSent: (orderId: String) -> Unit,
    onReopenWhatsApp: (String) -> Unit,
    modifier: Modifier = Modifier,
    targetWhatsAppDisplay: String = STORE_WHATSAPP_DISPLAY,
    categoryTitle: String = ""
) {
    BackHandler(onBack = onBack)

    var customerName by remember(initialName) { mutableStateOf(initialName) }
    var customerAddress by remember(initialAddress) { mutableStateOf(initialAddress) }
    var customerPhone by remember(initialPhone) { mutableStateOf(initialPhone) }
    var quantity by remember(product.id, initialQty) { mutableIntStateOf(initialQty.coerceIn(1, 50)) }
    var notes by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    var pendingOrderId by remember { mutableStateOf<String?>(null) }
    var lastMessage by remember { mutableStateOf("") }
    var markedSentByCustomer by remember { mutableStateOf(false) }

    val detailsText = remember(product, initialVariant, initialColor) {
        listOfNotNull(
            initialVariant.takeIf { it.isNotBlank() }?.let { "المقاس/الخيار: $it" },
            initialColor.takeIf { it.isNotBlank() }?.let { "اللون: $it" },
            product.subtitle.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { product.description.take(90) }
    }
    val totalPrice = product.price * quantity

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("direct_order_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("تأكيد الطلب عبر واتساب", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "راجع بياناتك واضغط لإرسال الطلب مع صورة المنتج إلى $targetWhatsAppDisplay",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (pendingOrderId != null) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = if (markedSentByCustomer) MaterialTheme.colorScheme.tertiaryContainer else BrandGoldSoft,
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (markedSentByCustomer) Icons.Rounded.CheckCircleOutline else Icons.Rounded.Info,
                            contentDescription = null,
                            tint = if (markedSentByCustomer) SuccessGreen else BrandOrangeDeep,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (markedSentByCustomer) {
                        "تم تسجيل تأكيد إرسال رسالتك"
                    } else {
                        "بانتظار إرسال الرسالة عبر واتساب"
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (markedSentByCustomer) {
                        "طلبك الآن بحالة «قيد المعالجة» ويمكنك متابعته من شاشة تتبع الطلبات."
                    } else {
                        "مهم: لا يُعد الطلب مؤكداً بمجرد فتح تطبيق واتساب. يتم تأكيد الطلب فعلياً فقط بعد أن تضغط إرسال داخل محادثة المتجر ($targetWhatsAppDisplay)."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { onReopenWhatsApp(lastMessage) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = com.example.ui.theme.BeigeOnAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("direct_order_reopen_whatsapp_button")
                ) {
                    Text("إعادة فتح محادثة واتساب", fontWeight = FontWeight.Bold)
                }
                if (!markedSentByCustomer) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            onConfirmMessageSent(pendingOrderId!!)
                            markedSentByCustomer = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.3.dp, SuccessGreen),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SuccessGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("direct_order_mark_sent_button")
                    ) {
                        Icon(Icons.Rounded.CheckCircleOutline, null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("نعم، أرسلت الرسالة في واتساب", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Product Summary Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                ProductArtwork(
                                    artType = product.artType,
                                    contentDescription = product.title,
                                    imagePath = product.imagePath,
                                    imageUrl = product.imageUrl
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = detailsText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "سعر القطعة: ${formatEgp(product.price)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = BrandOrangeDeep
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("الكمية المطلوبة", style = MaterialTheme.typography.titleSmall)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (quantity > 1) quantity-- },
                                        modifier = Modifier.testTag("direct_order_qty_minus")
                                    ) {
                                        Icon(Icons.Rounded.Remove, "تقليل الكمية")
                                    }
                                    Text(
                                        text = quantity.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (quantity < 50) quantity++ },
                                        modifier = Modifier.testTag("direct_order_qty_plus")
                                    ) {
                                        Icon(Icons.Rounded.Add, "زيادة الكمية", tint = BrandOrange)
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("الإجمالي", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold))
                            Text(
                                text = formatEgp(totalPrice),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandOrangeDeep
                            )
                        }
                    }
                }

                // Customer Form Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("بيانات العميل والتوصيل", style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; formError = null },
                            label = { Text("اسم العميل *") },
                            leadingIcon = { Icon(Icons.Rounded.Person, null, tint = BrandOrange) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("direct_order_name_input")
                        )

                        OutlinedTextField(
                            value = customerAddress,
                            onValueChange = { customerAddress = it; formError = null },
                            label = { Text("عنوان العميل بالتفصيل *") },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, null, tint = BrandOrange) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("direct_order_address_input")
                        )

                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it; formError = null },
                            label = { Text("رقم الهاتف للتواصل *") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, null, tint = BrandOrange) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("direct_order_phone_input")
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("ملاحظات إضافية (اختياري)") },
                            leadingIcon = { Icon(Icons.Rounded.Notes, null, tint = BrandOrange) },
                            minLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = BrandOrange),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("direct_order_notes_input")
                        )

                        formError?.let {
                            Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                // Important notice before WhatsApp launch
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BrandGoldSoft,
                    border = BorderStroke(1.dp, BrandGoldAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Rounded.Info, null, tint = BrandOrangeDeep, modifier = Modifier.size(18.dp))
                        Text(
                            text = "لا يُعتبر الطلب مؤكداً بمجرد فتح واتساب، بل يتم تأكيده بعد إرسال الرسالة فعلياً إلى متجر الفشن.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrandOrangeDeep
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Button(
                    onClick = {
                        when {
                            customerName.trim().length < 2 -> formError = "يرجى إدخال اسم العميل"
                            customerAddress.trim().length < 5 -> formError = "يرجى إدخال عنوان العميل بالتفصيل"
                            customerPhone.trim().length < 8 -> formError = "يرجى إدخال رقم هاتف صحيح للتواصل"
                            else -> {
                                val msg = buildDirectProductWhatsAppMessage(
                                    customerName = customerName,
                                    customerAddress = customerAddress,
                                    customerPhone = customerPhone,
                                    productName = product.title,
                                    productDetails = detailsText,
                                    quantity = quantity,
                                    totalPrice = totalPrice,
                                    customerNotes = notes,
                                    categoryName = categoryTitle,
                                    unitPrice = product.price,
                                    productDescription = product.description
                                )
                                lastMessage = msg
                                onCreatePendingOrderAndOpenWhatsApp(
                                    customerName.trim(),
                                    customerAddress.trim(),
                                    customerPhone.trim(),
                                    detailsText,
                                    quantity,
                                    totalPrice,
                                    notes.trim(),
                                    msg
                                ) { createdId ->
                                    pendingOrderId = createdId
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandOrange,
                        contentColor = com.example.ui.theme.BeigeOnAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(54.dp)
                        .testTag("direct_order_whatsapp_button")
                ) {
                    Text(
                        text = "تأكيد الطلب",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = com.example.ui.theme.BeigeOnAccent
                    )
                }
            }
        }
    }
}
