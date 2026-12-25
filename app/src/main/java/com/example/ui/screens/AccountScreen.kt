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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudOrder
import com.example.ui.StoreUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandGoldAccent
import com.example.ui.theme.BrandGoldSoft
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBright
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen

@Composable
fun AccountScreen(
    userDisplayName: String,
    userAge: Int,
    userAddress: String,
    userPhone: String,
    uiState: StoreUiState,
    onToggleDarkTheme: (Boolean) -> Unit,
    onUpdateProfile: (name: String, age: Int, address: String, phone: String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenOrderTracking: () -> Unit,
    onOpenLoyalty: () -> Unit,
    onAdvanceOrderStatus: (CloudOrder) -> Unit,
    onSendOrderWhatsApp: (CloudOrder) -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    onOpenTermsOfUse: () -> Unit = {},
    onAdminShieldDoubleTap: () -> Unit = {},
    onDeleteAccountAndData: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val privacyShieldDoubleTap = remember { com.example.util.DoubleTapDetector() }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "profile_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(listOf(BrandOrangeDeep, BrandOrangeBright))
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.24f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "حساب العميل",
                            tint = com.example.ui.theme.BeigeOnAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName.ifBlank { "عميل متجر الفشن" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = com.example.ui.theme.BeigeOnAccent
                        )
                        val ageLine = if (userAge > 0) "السن: $userAge سنة" else "عضو متجر الفشن"
                        Text(
                            text = "$ageLine • ${userAddress.ifBlank { "مدينة الفشن" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.92f)
                        )
                        if (userPhone.isNotBlank()) {
                            Text(
                                text = "هاتف: $userPhone",
                                style = MaterialTheme.typography.bodySmall,
                                color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.9f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.22f))
                            .testTag("edit_profile_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "تعديل البيانات",
                            tint = com.example.ui.theme.BeigeOnAccent
                        )
                    }
                }
            }
        }

        // Order Tracking Entry Card (NOTE: Product Management card intentionally removed to keep Admin panel hidden!)
        item(key = "track_orders_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenOrderTracking)
                    .testTag("open_order_tracking_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SuccessGreen)
                    ) {
                        Icon(Icons.Rounded.LocalShipping, null, tint = com.example.ui.theme.BeigeOnAccent, modifier = Modifier.size(24.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "تتبع الطلبات السابقة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "قيد المعالجة • في الطريق • تم التوصيل (${uiState.orders.size} طلب)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = SuccessGreen)
                }
            }
        }

        // Loyalty Points & Rewards Entry Card
        item(key = "loyalty_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BrandGoldSoft,
                border = BorderStroke(1.dp, BrandGoldAccent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenLoyalty)
                    .testTag("open_loyalty_button")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BrandGoldAccent)
                    ) {
                        Icon(Icons.Rounded.Stars, null, tint = com.example.ui.theme.BeigeOnAccent, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "نقاط الولاء والمكافآت",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrandOrangeDeep
                        )
                        Text(
                            "رصيدك: ${uiState.loyaltySummary.balance} نقطة • فئة ${uiState.loyaltySummary.tierName()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = BrandOrangeDeep)
                }
            }
        }

        item(key = "stats_row") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Rounded.Inventory2,
                    value = uiState.orders.size.toString(),
                    label = "طلباتي",
                    onClick = onOpenOrderTracking,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Rounded.Stars,
                    value = uiState.loyaltySummary.balance.toString(),
                    label = "نقاطي",
                    onClick = onOpenLoyalty,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Rounded.Notifications,
                    value = uiState.unreadNotificationsCount.toString(),
                    label = "تنبيهات",
                    onClick = onOpenNotifications,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "orders_header") {
            SectionHeader(
                title = "طلباتي الأخيرة",
                actionLabel = if (uiState.orders.isNotEmpty()) "تتبع الكل" else null,
                onActionClick = if (uiState.orders.isNotEmpty()) onOpenOrderTracking else null
            )
        }

        if (uiState.orders.isEmpty()) {
            item(key = "no_orders") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "لم تقم بإرسال أي طلبات بعد. أضف منتجاتك إلى السلة أو اطلب مباشرة عبر واتساب ليظهر طلبك هنا.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(uiState.orders.take(3), key = { it.id }) { order ->
                OrderHistoryCard(
                    order = order,
                    onOpenTracking = onOpenOrderTracking,
                    onAdvanceStatus = { onAdvanceOrderStatus(order) },
                    onSendWhatsApp = { onSendOrderWhatsApp(order) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item(key = "settings_header") {
            SectionHeader(title = "الإعدادات وخدمة العملاء")
        }

        item(key = "settings_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.DarkMode, null, tint = BrandOrange)
                            Column {
                                Text("الوضع الداكن", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "مظهر ليلي مريح للعين",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = uiState.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme,
                            colors = SwitchDefaults.colors(checkedTrackColor = BrandOrange),
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }

                    InfoRow(
                        icon = Icons.Rounded.LocationOn,
                        title = "العنوان الافتراضي",
                        subtitle = uiState.deliveryAddress
                    )
                    InfoRow(
                        icon = Icons.Rounded.Schedule,
                        title = "مواعيد العمل والتوصيل",
                        subtitle = "يومياً من 9 صباحاً حتى 12 منتصف الليل"
                    )
                    InfoRow(
                        icon = Icons.Rounded.SupportAgent,
                        title = "خدمة عملاء الفشن",
                        subtitle = "استبدال مرن ودعم سريع لجميع الطلبات"
                    )
                    ClickableSettingsRow(
                        icon = Icons.Rounded.PrivacyTip,
                        title = "سياسة الخصوصية وحماية البيانات",
                        subtitle = "الإفصاح عن البيانات وطريقة حمايتها (Google Play Data Safety)",
                        onClick = onOpenPrivacyPolicy,
                        testTag = "settings_privacy_policy_button",
                        iconTestTag = "privacy_shield_admin_trigger",
                        onIconClick = {
                            if (privacyShieldDoubleTap.onTap()) {
                                onAdminShieldDoubleTap()
                            }
                        }
                    )
                    ClickableSettingsRow(
                        icon = Icons.Rounded.Description,
                        title = "شروط الاستخدام",
                        subtitle = "أحكام استخدام المتجر والطلبات والمحتوى",
                        onClick = onOpenTermsOfUse,
                        testTag = "settings_terms_button"
                    )
                }
            }
        }

        item(key = "sign_out_btn") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandOrangeDeep),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("تغيير بيانات الحساب", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BadgeRed.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BadgeRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_account_button")
                ) {
                    Icon(Icons.Rounded.DeleteForever, null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("حذف الحساب وجميع البيانات", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            initialName = userDisplayName,
            initialAge = userAge,
            initialAddress = userAddress,
            initialPhone = userPhone,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, age, address, phone ->
                onUpdateProfile(name, age, address, phone)
                showEditProfileDialog = false
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("حذف الحساب والبيانات؟", fontWeight = FontWeight.Bold) },
            text = {
                Text("سيتم حذف اسمك وعنوانك وهاتفك وسلة التسوق والمفضلة والطلبات والإشعارات والتقييمات وسجل الموافقة نهائياً من هذا الجهاز.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccountAndData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("تأكيد الحذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun ClickableSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    iconTestTag: String? = null,
    onIconClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = if (onIconClick != null) 4.dp else 16.dp,
                end = 16.dp,
                top = if (onIconClick != null) 4.dp else 12.dp,
                bottom = if (onIconClick != null) 4.dp else 12.dp
            )
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (onIconClick != null) 2.dp else 12.dp)
    ) {
        if (onIconClick != null) {
            IconButton(
                onClick = onIconClick,
                modifier = if (iconTestTag != null) Modifier.testTag(iconTestTag) else Modifier
            ) {
                Icon(icon, contentDescription = title, tint = BrandOrange, modifier = Modifier.size(22.dp))
            }
        } else {
            Icon(icon, null, tint = BrandOrange, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    initialName: String,
    initialAge: Int,
    initialAddress: String,
    initialPhone: String,
    onDismiss: () -> Unit,
    onSave: (name: String, age: Int, address: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var ageText by remember { mutableStateOf(if (initialAge > 0) initialAge.toString() else "") }
    var address by remember { mutableStateOf(initialAddress) }
    var phone by remember { mutableStateOf(initialPhone) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل الملف الشخصي", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("الاسم") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter(Char::isDigit).take(3); error = null },
                    label = { Text("السن") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; error = null },
                    label = { Text("العنوان") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف (اختياري)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val age = ageText.toIntOrNull()
                    when {
                        name.trim().length < 2 -> error = "يرجى إدخال الاسم"
                        age == null || age !in 10..120 -> error = "يرجى إدخال سن صحيح"
                        address.trim().length < 5 -> error = "يرجى إدخال العنوان"
                        else -> onSave(name.trim(), age, address.trim(), phone.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange)
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, tint = BrandOrange, modifier = Modifier.size(22.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: CloudOrder,
    onOpenTracking: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onSendWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stage = order.trackingStageIndex()
    val isTerminal = order.status == "DELIVERED" || order.status == "CANCELLED"
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenTracking)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "طلب #${order.orderNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        order.status == "AWAITING_WHATSAPP" -> BrandGoldSoft
                        stage == 2 -> MaterialTheme.colorScheme.tertiaryContainer
                        stage == 1 -> Color(0xFFE3F2FD)
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = order.statusArabic(),
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            order.status == "AWAITING_WHATSAPP" -> BrandOrangeDeep
                            stage == 2 -> SuccessGreen
                            stage == 1 -> Color(0xFF1565C0)
                            else -> BrandOrangeDeep
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = order.itemsSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${order.paymentMethod} • ${order.itemCount} منتج",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatEgp(order.totalAmount),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrandOrangeDeep
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onSendWhatsApp) {
                    Icon(Icons.Rounded.Share, null, tint = WhatsAppGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("إرسال واتساب", color = WhatsAppGreen, fontWeight = FontWeight.Bold)
                }
                if (!isTerminal) {
                    TextButton(onClick = onAdvanceStatus) {
                        Text(
                            text = when {
                                order.status == "AWAITING_WHATSAPP" -> "تم إرسال الرسالة"
                                stage == 0 -> "تحديث: في الطريق"
                                else -> "تأكيد التوصيل"
                            },
                            color = BrandOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = BrandOrange, modifier = Modifier.size(22.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
