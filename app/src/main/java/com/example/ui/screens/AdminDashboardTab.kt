package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AdminSession
import com.example.data.model.CloudSyncStatus
import com.example.ui.StoreUiState
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminDashboardTab(
    uiState: StoreUiState,
    session: AdminSession,
    onNavigateTab: (String) -> Unit,
    onTriggerCloudSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allowedProducts = uiState.managedProducts.filter { session.canAccessCategory(it.categoryId) }
    val visibleCount = allowedProducts.count { it.isVisible }
    val hiddenCount = allowedProducts.count { !it.isVisible }
    val lowStockCount = allowedProducts.count { it.stockQty <= 5 }
    val activeBannersCount = uiState.activeDiscountBanners.count { session.canAccessCategory(it.category.id) }
    val pendingOrdersCount = uiState.orders.count {
        it.status == "PENDING" || it.status == "PREPARING" || it.status == "AWAITING_WHATSAPP"
    }
    val totalSales = uiState.orders.sumOf { it.totalAmount }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Role & Cloud Sync Hero Banner
        item(key = "admin_hero") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(BrandOrangeDeep, BrandOrange)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "حساب المدير",
                                    tint = com.example.ui.theme.BeigeOnAccent,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "أهلاً، ${session.displayName}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = com.example.ui.theme.BeigeOnAccent
                                )
                                Text(
                                    text = if (session.isSuperAdmin) {
                                        "صلاحية كاملة: جميع الأقسام الـ 10 وإدارة المديرين"
                                    } else {
                                        "مدير قسم: ${session.assignedCategories.size} قسم مخصّص"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.9f)
                                )
                            }
                        }

                        // Cloud Sync status row inside hero
                        SyncStatusStrip(
                            status = uiState.cloudSyncStatus,
                            onSyncClick = onTriggerCloudSync
                        )
                    }
                }
            }
        }

        // KPI Summary Grid (2x2)
        item(key = "kpi_row_1") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardKpiCard(
                    title = "إجمالي المنتجات",
                    value = allowedProducts.size.toString(),
                    subtitle = "$visibleCount ظاهر • $hiddenCount مخفي",
                    accent = BrandOrangeDeep,
                    icon = Icons.Rounded.Inventory2,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_products_card")
                        .clickable { onNavigateTab("PRODUCTS") }
                )
                DashboardKpiCard(
                    title = "تنبيهات المخزون",
                    value = lowStockCount.toString(),
                    subtitle = "أقل من أو يساوي 5 قطع",
                    accent = if (lowStockCount > 0) BadgeRed else SuccessGreen,
                    icon = Icons.Rounded.ErrorOutline,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateTab("PRODUCTS") }
                )
            }
        }

        item(key = "kpi_row_2") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardKpiCard(
                    title = "عروض البنر النشطة",
                    value = activeBannersCount.toString(),
                    subtitle = "مبنية على خصومات فعلية",
                    accent = BrandOrange,
                    icon = Icons.Rounded.LocalOffer,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            if (session.canManageDiscounts) onNavigateTab("DISCOUNTS")
                        }
                )
                DashboardKpiCard(
                    title = "طلبات العملاء",
                    value = uiState.orders.size.toString(),
                    subtitle = "$pendingOrdersCount قيد المتابعة",
                    accent = SuccessGreen,
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_orders_card")
                        .clickable {
                            if (session.canManageOrders) onNavigateTab("ORDERS")
                        }
                )
            }
        }

        if (session.canManageOrders && uiState.orders.isNotEmpty()) {
            item(key = "sales_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "إجمالي قيمة الطلبات المسجّلة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                formatEgp(totalSales),
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = SuccessGreen
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "${uiState.customerSummaries.size} عميل",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick-Jump Management Modules
        item(key = "quick_actions_title") {
            Text(
                text = "وصول سريع لأقسام الإدارة",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item(key = "quick_products") {
            QuickModuleRow(
                title = "إدارة المنتجات والأسعار والصور",
                subtitle = "${allowedProducts.size} منتج متاح ضمن صلاحيتك",
                icon = Icons.Rounded.Inventory2,
                tint = BrandOrange,
                tag = "quick_nav_products",
                onClick = { onNavigateTab("PRODUCTS") }
            )
        }
        if (session.canManageDiscounts) {
            item(key = "quick_discounts") {
                QuickModuleRow(
                    title = "بنر الخصومات المتحرك",
                    subtitle = "${uiState.discountBanners.size} بطاقة خصم مرتبطة بالأقسام",
                    icon = Icons.Rounded.LocalOffer,
                    tint = Color(0xFFD84315),
                    tag = "quick_nav_discounts",
                    onClick = { onNavigateTab("DISCOUNTS") }
                )
            }
        }
        if (session.canManageSubcategories) {
            item(key = "quick_subcategories") {
                QuickModuleRow(
                    title = "الأقسام الفرعية",
                    subtitle = "${uiState.subcategories.size} تصنيف فرعي عبر المتجر",
                    icon = Icons.Rounded.Category,
                    tint = Color(0xFF00796B),
                    tag = "quick_nav_subcategories",
                    onClick = { onNavigateTab("SUBCATEGORIES") }
                )
            }
        }
        if (session.canManageTransport()) {
            item(key = "quick_transport") {
                QuickModuleRow(
                    title = "خدمات المواصلات",
                    subtitle = "${uiState.transportServices.size} خدمة نقل متاحة للاتصال والحجز",
                    icon = Icons.Rounded.DirectionsBus,
                    tint = Color(0xFF1565C0),
                    tag = "quick_nav_transport",
                    onClick = { onNavigateTab("TRANSPORT") }
                )
            }
        }
        if (session.canManageOrders) {
            item(key = "quick_orders") {
                QuickModuleRow(
                    title = "متابعة الطلبات",
                    subtitle = "${uiState.orders.size} طلب • $pendingOrdersCount بانتظار الإجراء",
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    tint = SuccessGreen,
                    tag = "quick_nav_orders",
                    onClick = { onNavigateTab("ORDERS") }
                )
            }
            item(key = "quick_customers") {
                QuickModuleRow(
                    title = "دليل العملاء",
                    subtitle = "${uiState.customerSummaries.size} عميل نشط ومجموع المشتريات",
                    icon = Icons.Rounded.Group,
                    tint = Color(0xFF5E35B1),
                    tag = "quick_nav_customers",
                    onClick = { onNavigateTab("CUSTOMERS") }
                )
            }
        }
        item(key = "quick_merchants") {
            QuickModuleRow(
                title = "التجار والمتاجر",
                subtitle = "${uiState.merchantSummaries.size} تاجر / علامة داخل المتجر",
                icon = Icons.Rounded.Storefront,
                tint = Color(0xFFEF6C00),
                tag = "quick_nav_merchants",
                onClick = { onNavigateTab("MERCHANTS") }
            )
        }
        if (session.canManageAdmins) {
            item(key = "quick_managers") {
                QuickModuleRow(
                    title = "مديرو الأقسام والمزامنة السحابية",
                    subtitle = "${uiState.categoryManagers.size} مدير مضاف • صلاحيات RBAC وGoogle Sync",
                    icon = Icons.Rounded.AdminPanelSettings,
                    tint = BrandOrangeDeep,
                    tag = "quick_nav_managers",
                    onClick = { onNavigateTab("MANAGERS") }
                )
            }
        }
    }
}

@Composable
private fun SyncStatusStrip(
    status: CloudSyncStatus,
    onSyncClick: () -> Unit
) {
    val (icon, label, tint) = when (status) {
        is CloudSyncStatus.Offline -> Triple(Icons.Rounded.CloudOff, "وضع محلي (بدون مزامنة سحابية حالياً)", com.example.ui.theme.BeigeOnAccent.copy(alpha = 0.9f))
        is CloudSyncStatus.Syncing -> Triple(Icons.Rounded.CloudSync, status.message, com.example.ui.theme.BeigeOnAccent)
        is CloudSyncStatus.Synced -> Triple(Icons.Rounded.CloudDone, status.summary, Color(0xFFC8E6C9))
        is CloudSyncStatus.Error -> Triple(Icons.Rounded.ErrorOutline, status.message, Color(0xFFFFE0B2))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Black.copy(alpha = 0.16f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = com.example.ui.theme.BeigeOnAccent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onSyncClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = com.example.ui.theme.BeigeOnAccent,
                    contentColor = BrandOrangeDeep
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("dashboard_sync_button")
            ) {
                Text("مزامنة", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickModuleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
