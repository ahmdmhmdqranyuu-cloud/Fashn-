package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.cloud.CloudOrder
import com.example.ui.components.EmptyStateView
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenSoft
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenSoft
import java.text.SimpleDateFormat
import java.util.Locale

private enum class TrackingFilter(val label: String) {
    ALL("الكل"),
    PROCESSING("قيد المعالجة"),
    ON_THE_WAY("في الطريق"),
    DELIVERED("تم التوصيل")
}

@Composable
fun OrderTrackingScreen(
    orders: List<CloudOrder>,
    onBack: () -> Unit,
    onAdvanceOrderStatus: (CloudOrder) -> Unit,
    onSendWhatsApp: (CloudOrder) -> Unit,
    onStartShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedFilter by remember { mutableStateOf(TrackingFilter.ALL) }

    val processingCount = orders.count { it.trackingStageIndex() == 0 }
    val onTheWayCount = orders.count { it.trackingStageIndex() == 1 }
    val deliveredCount = orders.count { it.trackingStageIndex() == 2 }

    val filteredOrders = remember(orders, selectedFilter) {
        when (selectedFilter) {
            TrackingFilter.ALL -> orders
            TrackingFilter.PROCESSING -> orders.filter { it.trackingStageIndex() == 0 }
            TrackingFilter.ON_THE_WAY -> orders.filter { it.trackingStageIndex() == 1 }
            TrackingFilter.DELIVERED -> orders.filter { it.trackingStageIndex() == 2 }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("order_tracking_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تتبع الطلبات",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "متابعة حالة طلباتك خطوة بخطوة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // KPI Summary Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TrackingKpiCard(
                count = processingCount,
                label = "قيد المعالجة",
                accent = BrandOrange,
                selected = selectedFilter == TrackingFilter.PROCESSING,
                onClick = {
                    selectedFilter = if (selectedFilter == TrackingFilter.PROCESSING) TrackingFilter.ALL else TrackingFilter.PROCESSING
                },
                modifier = Modifier.weight(1f)
            )
            TrackingKpiCard(
                count = onTheWayCount,
                label = "في الطريق",
                accent = Color(0xFF1976D2),
                selected = selectedFilter == TrackingFilter.ON_THE_WAY,
                onClick = {
                    selectedFilter = if (selectedFilter == TrackingFilter.ON_THE_WAY) TrackingFilter.ALL else TrackingFilter.ON_THE_WAY
                },
                modifier = Modifier.weight(1f)
            )
            TrackingKpiCard(
                count = deliveredCount,
                label = "تم التوصيل",
                accent = SuccessGreen,
                selected = selectedFilter == TrackingFilter.DELIVERED,
                onClick = {
                    selectedFilter = if (selectedFilter == TrackingFilter.DELIVERED) TrackingFilter.ALL else TrackingFilter.DELIVERED
                },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TrackingFilter.entries) { filter ->
                val count = when (filter) {
                    TrackingFilter.ALL -> orders.size
                    TrackingFilter.PROCESSING -> processingCount
                    TrackingFilter.ON_THE_WAY -> onTheWayCount
                    TrackingFilter.DELIVERED -> deliveredCount
                }
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = "${filter.label} ($count)",
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                    ),
                    modifier = Modifier.testTag("tracking_filter_${filter.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (filteredOrders.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.ReceiptLong,
                title = if (orders.isEmpty()) "لا توجد طلبات سابقة بعد" else "لا توجد طلبات في هذه الحالة",
                subtitle = if (orders.isEmpty()) {
                    "ابدأ التسوق وأرسل طلبك الأول لتتابعه هنا لحظة بلحظة."
                } else {
                    "جرّب اختيار حالة أخرى أو عرض جميع الطلبات."
                },
                actionText = if (orders.isEmpty()) "ابدأ التسوق" else "عرض الكل",
                onAction = {
                    if (orders.isEmpty()) onStartShopping() else selectedFilter = TrackingFilter.ALL
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredOrders, key = { it.id }) { order ->
                    OrderTrackingCard(
                        order = order,
                        onAdvanceStatus = { onAdvanceOrderStatus(order) },
                        onSendWhatsApp = { onSendWhatsApp(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TrackingKpiCard(
    count: Int,
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun OrderTrackingCard(
    order: CloudOrder,
    onAdvanceStatus: () -> Unit,
    onSendWhatsApp: () -> Unit
) {
    val stage = order.trackingStageIndex()
    val isCancelled = order.status == "CANCELLED"
    val isDelivered = stage == 2
    val dateText = remember(order.createdAt) {
        order.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("d MMM yyyy • hh:mm a", Locale("ar")).format(date)
        } ?: "الآن"
    }

    val badgeColor = when (stage) {
        0 -> BrandOrangeDeep
        1 -> Color(0xFF1565C0)
        2 -> SuccessGreen
        else -> BadgeRed
    }
    val badgeBg = when (stage) {
        0 -> MaterialTheme.colorScheme.primaryContainer
        1 -> Color(0xFFE3F2FD)
        2 -> SuccessGreenSoft
        else -> BadgeRed.copy(alpha = 0.14f)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracking_order_card_${order.orderNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "طلب #${order.orderNumber}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = order.statusArabic(),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // 3-Stage Visual Stepper
            if (isCancelled) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BadgeRed.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Cancel, null, tint = BadgeRed, modifier = Modifier.size(20.dp))
                        Text(
                            text = "تم إلغاء هذا الطلب",
                            style = MaterialTheme.typography.titleSmall,
                            color = BadgeRed
                        )
                    }
                }
            } else {
                OrderStageStepper(currentStage = stage)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

            // Items & Delivery info
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = order.itemsSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.LocationOn, null, tint = BrandOrange, modifier = Modifier.size(16.dp))
                    Text(
                        text = order.deliveryAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Phone, null, tint = BrandOrange, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${order.customerName} • ${order.customerPhone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Total & Payment breakdown
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${order.paymentMethod} • ${order.itemCount} منتج",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (order.promoCode.isNotBlank()) {
                            Text(
                                text = "كوبون مطبق: ${order.promoCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen
                            )
                        }
                    }
                    Text(
                        text = formatEgp(order.totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandOrangeDeep
                    )
                }
            }

            // Action Buttons: WhatsApp & Stage Progression
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSendWhatsApp,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, WhatsAppGreen),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = WhatsAppGreenSoft.copy(alpha = 0.55f),
                        contentColor = WhatsAppGreen
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("order_whatsapp_button_${order.orderNumber}")
                ) {
                    Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "واتساب",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                        maxLines = 1
                    )
                }

                if (!isDelivered && !isCancelled) {
                    Button(
                        onClick = onAdvanceStatus,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier
                            .weight(1.35f)
                            .height(48.dp)
                            .testTag("order_advance_button_${order.orderNumber}")
                    ) {
                        Text(
                            text = when {
                                order.status == "AWAITING_WHATSAPP" -> "تم إرسال الرسالة"
                                stage == 0 -> "تحويل: في الطريق"
                                else -> "تأكيد التوصيل"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderStageStepper(currentStage: Int) {
    val steps = listOf(
        Triple("قيد المعالجة", Icons.Rounded.HourglassTop, 0),
        Triple("في الطريق", Icons.Rounded.LocalShipping, 1),
        Triple("تم التوصيل", Icons.Rounded.CheckCircle, 2)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, (_, icon, stepStage) ->
                val isCompleted = currentStage > stepStage
                val isActive = currentStage == stepStage
                val circleColor = when {
                    isCompleted -> SuccessGreen
                    isActive -> BrandOrange
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val contentTint = when {
                    isCompleted || isActive -> com.example.ui.theme.BeigeOnAccent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(circleColor)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.Check else icon,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (index < steps.lastIndex) {
                    val lineCompleted = currentStage > stepStage
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (lineCompleted) SuccessGreen
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEach { (label, _, stepStage) ->
                val isReached = currentStage >= stepStage
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (currentStage == stepStage) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = when {
                        currentStage > stepStage -> SuccessGreen
                        currentStage == stepStage -> BrandOrangeDeep
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(84.dp)
                )
            }
        }
    }
}
