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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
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
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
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
import com.example.data.model.CategoryId
import com.example.data.model.CloudSyncStatus
import com.example.ui.StoreUiState
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BeigeBorder
import com.example.ui.theme.BeigeLip
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BeigeSurface
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealDeep
import com.example.ui.theme.SuccessGreen

@Composable
fun AdminDashboardTab(
    uiState: StoreUiState,
    session: AdminSession,
    onNavigateTab: (String) -> Unit,
    onTriggerCloudSync: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenLowStockProducts: () -> Unit = { onNavigateTab("PRODUCTS") }
) {
    val allowedProducts = uiState.managedProducts.filter { session.canAccessCategory(it.categoryId) }
    val visibleCount = allowedProducts.count { it.isVisible }
    val hiddenCount = allowedProducts.count { !it.isVisible }
    val discountedCount = allowedProducts.count { it.discountPercent != null }
    val lowStockItems = allowedProducts.filter { it.stockQty <= 5 }.sortedBy { it.stockQty }
    val lowStockCount = lowStockItems.size
    val activeBannersCount = uiState.activeDiscountBanners.count { session.canAccessCategory(it.category.id) }
    val pendingOrdersCount = uiState.orders.count {
        it.status == "PENDING" || it.status == "PREPARING" || it.status == "AWAITING_WHATSAPP"
    }
    val totalSales = uiState.orders.sumOf { it.totalAmount }
    val avgOrderValue = if (uiState.orders.isNotEmpty()) totalSales / uiState.orders.size else 0.0
    val totalCategoriesCount = CategoryId.entries.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_dashboard_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 3D Raised Role & Cloud Sync Hero Banner
        item(key = "admin_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 3.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFB34100),
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 3.5.dp)
                ) {}
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(3.dp, BeigeBorder),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(BrandOrangeDeep, BrandOrange)))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = BeigeOnAccent.copy(alpha = 0.22f),
                                    border = BorderStroke(2.dp, BeigeBorder.copy(alpha = 0.65f)),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.AdminPanelSettings,
                                            contentDescription = "حساب المدير",
                                            tint = BeigeOnAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "أهلاً، ${session.displayName}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BeigeOnAccent
                                    )
                                    Text(
                                        text = if (session.isSuperAdmin) {
                                            "صلاحية كاملة: جميع الأقسام الـ $totalCategoriesCount وإدارة المديرين"
                                        } else {
                                            "مدير قسم: ${session.assignedCategories.size} قسم مخصّص"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BeigeOnAccent.copy(alpha = 0.92f)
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
        }

        // Quick Store Snapshot Strip
        item(key = "store_snapshot_strip") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatBadge(
                    label = "الأقسام",
                    value = totalCategoriesCount.toString(),
                    accent = BrandTealDeep,
                    modifier = Modifier.weight(1f)
                )
                MiniStatBadge(
                    label = "عليها خصم",
                    value = discountedCount.toString(),
                    accent = BrandOrangeDeep,
                    modifier = Modifier.weight(1f)
                )
                MiniStatBadge(
                    label = "التجار",
                    value = uiState.merchantSummaries.size.toString(),
                    accent = BrandTeal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // KPI Summary Grid (2x2) with 3D Beige frames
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
                        .clickable { onOpenLowStockProducts() }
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

        // Actionable Sales Summary Card
        if (session.canManageOrders && uiState.orders.isNotEmpty()) {
            item(key = "sales_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BeigeLip,
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                    ) {}
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BeigeSurface,
                        border = BorderStroke(2.5.dp, BeigeBorder),
                        shadowElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        "إجمالي قيمة الطلبات المسجّلة",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    formatEgp(totalSales),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = SuccessGreen
                                )
                                Text(
                                    "متوسط قيمة الطلب: ${formatEgp(avgOrderValue)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SuccessGreen.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, BeigeBorder)
                            ) {
                                Text(
                                    "${uiState.customerSummaries.size} عميل",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessGreen,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Low-stock urgent preview card (up to 3 items needing replenishment)
        if (lowStockItems.isNotEmpty()) {
            item(key = "low_stock_alert_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BeigeLip,
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                    ) {}
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BeigeSurface,
                        border = BorderStroke(2.5.dp, BeigeBorder),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLowStockProducts() }
                            .testTag("admin_low_stock_alert_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = BadgeRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "منتجات تحتاج إعادة تعبئة (${lowStockItems.size})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BadgeRed
                                    )
                                }
                                Text(
                                    text = "عرض الكل",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BrandOrangeDeep
                                )
                            }
                            lowStockItems.take(3).forEach { prod ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = prod.title,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = BadgeRed.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = if (prod.stockQty <= 0) "نفد المخزون" else "متبقي ${prod.stockQty}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = BadgeRed,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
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
                color = BrandTealDeep,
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
private fun MiniStatBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.padding(bottom = 2.dp)) {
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
            border = BorderStroke(2.dp, BeigeBorder),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
        is CloudSyncStatus.Offline -> Triple(Icons.Rounded.CloudOff, "وضع محلي (بدون مزامنة سحابية حالياً)", BeigeOnAccent.copy(alpha = 0.9f))
        is CloudSyncStatus.Syncing -> Triple(Icons.Rounded.CloudSync, status.message, BeigeOnAccent)
        is CloudSyncStatus.Synced -> Triple(Icons.Rounded.CloudDone, status.summary, Color(0xFFC8E6C9))
        is CloudSyncStatus.Error -> Triple(Icons.Rounded.ErrorOutline, status.message, Color(0xFFFFE0B2))
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Black.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, BeigeBorder.copy(alpha = 0.35f)),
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
                color = BeigeOnAccent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onSyncClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BeigeOnAccent,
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
    Box(modifier = modifier.padding(bottom = 3.dp)) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BeigeLip,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
        ) {}
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BeigeSurface,
            border = BorderStroke(2.5.dp, BeigeBorder),
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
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
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 3.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = BeigeLip,
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.5.dp)
        ) {}
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = BeigeSurface,
            border = BorderStroke(2.5.dp, BeigeBorder),
            shadowElevation = 5.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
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
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = tint.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, BeigeBorder),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                    }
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
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = tint.copy(alpha = 0.75f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
