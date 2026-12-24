package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudOrder
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.formatEgp
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

private enum class OrderFilterOption(val label: String, val matcher: (String) -> Boolean) {
    ALL("الكل", { true }),
    AWAITING("بانتظار واتساب", { it == "AWAITING_WHATSAPP" }),
    PENDING("قيد المعالجة", { it == "PENDING" || it == "PREPARING" }),
    ON_WAY("في الطريق", { it == "ON_THE_WAY" }),
    DELIVERED("تم التوصيل", { it == "DELIVERED" })
}

@Composable
fun AdminOrdersTab(
    uiState: StoreUiState,
    onAdvanceOrderStatus: (CloudOrder) -> Unit,
    onOpenOrderWhatsApp: (CloudOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(OrderFilterOption.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredOrders = remember(uiState.orders, selectedFilter, searchQuery) {
        val q = searchQuery.trim()
        uiState.orders.filter { order ->
            val statusOk = selectedFilter.matcher(order.status)
            val qOk = q.isEmpty() ||
                order.orderNumber.contains(q, ignoreCase = true) ||
                order.customerName.contains(q, ignoreCase = true) ||
                order.customerPhone.contains(q, ignoreCase = true)
            statusOk && qOk
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_orders_tab")
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث برقم الطلب أو اسم العميل أو الهاتف...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("admin_orders_search")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(OrderFilterOption.entries, key = { it.name }) { opt ->
                val count = uiState.orders.count { opt.matcher(it.status) }
                FilterChip(
                    selected = selectedFilter == opt,
                    onClick = { selectedFilter = opt },
                    label = { Text("${opt.label} ($count)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredOrders.isEmpty()) {
                item(key = "empty_orders") {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        title = "لا توجد طلبات مطابقة",
                        subtitle = "ستظهر هنا جميع طلبات العملاء المباشرة عبر واتساب أو السلة."
                    )
                }
            } else {
                items(filteredOrders, key = { it.id }) { order ->
                    AdminOrderCard(
                        order = order,
                        onAdvance = { onAdvanceOrderStatus(order) },
                        onWhatsApp = { onOpenOrderWhatsApp(order) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: CloudOrder,
    onAdvance: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val badgeColor = when (order.status) {
        "DELIVERED" -> SuccessGreen
        "ON_THE_WAY" -> Color(0xFF1565C0)
        "AWAITING_WHATSAPP" -> BrandOrangeDeep
        else -> BrandOrange
    }
    val nextActionLabel = when (order.status) {
        "AWAITING_WHATSAPP" -> "تحويل لقيد المعالجة"
        "PENDING", "PREPARING" -> "تحويل لـ في الطريق"
        "ON_THE_WAY" -> "تأكيد التوصيل"
        else -> null
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "طلب #${order.orderNumber}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        order.statusArabic(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                "${order.customerName} • ${order.customerPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                order.deliveryAddress,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (order.itemsSummary.isNotBlank()) {
                Text(
                    order.itemsSummary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                "الإجمالي: ${formatEgp(order.totalAmount)} (${order.itemCount} قطعة)",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = BrandOrangeDeep
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (nextActionLabel != null) {
                    Button(
                        onClick = onAdvance,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(nextActionLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = onWhatsApp,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "فتح واتساب للطلب", tint = SuccessGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("واتساب", color = SuccessGreen)
                }
            }
        }
    }
}
