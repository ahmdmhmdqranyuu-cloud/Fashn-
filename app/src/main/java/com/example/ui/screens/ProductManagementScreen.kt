package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.cloud.CloudOrder
import com.example.data.model.AdminProductSort
import com.example.data.model.AdminSession
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.DiscountBannerItem
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.TransportService
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductArtwork
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.ImageStorageHelper
import com.example.util.TelegramImageStorageHelper
import com.example.util.formatWhatsAppDisplay
import com.example.util.normalizeWhatsAppNumber
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private enum class AdminSectionTab(val label: String, val tag: String, val icon: ImageVector) {
    DASHBOARD("الرئيسية", "admin_tab_dashboard", Icons.Rounded.Dashboard),
    PRODUCTS("المنتجات", "admin_tab_products", Icons.Rounded.Inventory2),
    DISCOUNTS("الخصومات", "admin_tab_discounts", Icons.Rounded.LocalOffer),
    SUBCATEGORIES("الأقسام الفرعية", "admin_tab_subcategories", Icons.Rounded.Category),
    TRANSPORT("المواصلات", "admin_tab_transport", Icons.Rounded.DirectionsBus),
    ORDERS("الطلبات", "admin_tab_orders", Icons.AutoMirrored.Rounded.ReceiptLong),
    CUSTOMERS("العملاء", "admin_tab_customers", Icons.Rounded.Group),
    MERCHANTS("التجار", "admin_tab_merchants", Icons.Rounded.Storefront),
    WHATSAPP("واتساب", "admin_tab_whatsapp", Icons.Rounded.Phone),
    MANAGERS("المديرين", "admin_tab_managers", Icons.Rounded.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductManagementScreen(
    uiState: StoreUiState,
    onBack: () -> Unit,
    onSaveProduct: (
        productId: String?,
        categoryId: CategoryId,
        title: String,
        subtitle: String,
        description: String,
        merchant: String,
        price: Double,
        oldPrice: Double?,
        stockQty: Int,
        artType: ProductArtType,
        imagePath: String?,
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean,
        isVisible: Boolean,
        subcategoryId: String?,
        requiresPrescription: Boolean,
        imageUrl: String?,
        whatsappNumber: String?,
        clearImageUrl: Boolean,
        clearWhatsappNumber: Boolean,
        telegramFileId: String?,
        onSaved: () -> Unit
    ) -> Unit,
    onToggleVisibility: (Product, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveDiscountBanner: (DiscountBannerItem) -> Unit = {},
    onDeleteDiscountBanner: (String) -> Unit = {},
    onReorderDiscountBanners: (DiscountBannerItem, DiscountBannerItem) -> Unit = { _, _ -> },
    onSaveSubcategory: (id: String?, categoryId: CategoryId, title: String, sortOrder: Int) -> Unit = { _, _, _, _ -> },
    onDeleteSubcategory: (String) -> Unit = {},
    onSaveTransportService: (TransportService) -> Unit = {},
    onDeleteTransportService: (String) -> Unit = {},
    onSaveManager: (CategoryManager, String?) -> Unit = { _, _ -> },
    onDeleteManager: (String) -> Unit = {},
    onAdvanceOrderStatus: (CloudOrder) -> Unit = {},
    onOpenOrderWhatsApp: (CloudOrder) -> Unit = {},
    onSaveDefaultWhatsApp: (rawNumber: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, cb -> cb(true, "") },
    onSaveTelegramProxyUrl: (rawUrl: String, onResult: (Boolean, String) -> Unit) -> Unit = { _, cb -> cb(true, "") },
    getIdToken: suspend () -> String? = { null },
    onCloudAuthChanged: (Boolean) -> Unit = {},
    onTriggerCloudSync: () -> Unit = {},
    onLogoutAdmin: () -> Unit = onBack,
    modifier: Modifier = Modifier
) {
    // Defense-in-depth: never render admin data if no authenticated & synced session exists
    val session = uiState.adminSession
    if (session == null) {
        BackHandler(onBack = onBack)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .testTag("admin_locked_guard"),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                icon = Icons.Rounded.Shield,
                title = "لوحة الإدارة مغلقة",
                subtitle = "يرجى تسجيل دخول المدير المعتمد ومزامنة الحساب أولاً للوصول إلى بيانات الإدارة.",
                actionText = "العودة",
                onAction = onBack
            )
        }
        return
    }
    val allowedTabs = remember(session) {
        buildList {
            add(AdminSectionTab.DASHBOARD)
            add(AdminSectionTab.PRODUCTS)
            if (session.canManageDiscounts) add(AdminSectionTab.DISCOUNTS)
            if (session.canManageSubcategories) add(AdminSectionTab.SUBCATEGORIES)
            if (session.canManageTransport()) add(AdminSectionTab.TRANSPORT)
            if (session.canManageOrders) {
                add(AdminSectionTab.ORDERS)
                add(AdminSectionTab.CUSTOMERS)
            }
            add(AdminSectionTab.MERCHANTS)
            if (session.isSuperAdmin) add(AdminSectionTab.WHATSAPP)
            if (session.canManageAdmins) add(AdminSectionTab.MANAGERS)
        }
    }

    var selectedTab by remember { mutableStateOf(AdminSectionTab.DASHBOARD) }
    var showEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var pendingDeleteProduct by remember { mutableStateOf<Product?>(null) }
    var filterCategory by remember { mutableStateOf<CategoryId?>(null) }
    var filterMerchant by remember { mutableStateOf<String?>(null) }
    var filterQuery by remember { mutableStateOf("") }
    var productSort by remember { mutableStateOf(AdminProductSort.DEFAULT) }

    var requestAddDiscount by remember { mutableStateOf(false) }
    var requestAddSubcategory by remember { mutableStateOf(false) }
    var requestAddTransport by remember { mutableStateOf(false) }
    var requestAddManager by remember { mutableStateOf(false) }

    // Back from secondary admin tab returns to Dashboard first; from Dashboard exits Admin Panel
    BackHandler {
        when {
            showEditor -> showEditor = false
            pendingDeleteProduct != null -> pendingDeleteProduct = null
            selectedTab != AdminSectionTab.DASHBOARD -> selectedTab = AdminSectionTab.DASHBOARD
            else -> onBack()
        }
    }

    val allowedCategories = remember(session) {
        CatalogData.categories.filter { !it.id.isServiceCategory && session.canAccessCategory(it.id) }
    }

    val roleScopedProducts = remember(uiState.managedProducts, session) {
        uiState.managedProducts.filter { session.canAccessCategory(it.categoryId) }
    }

    val adminProducts = remember(roleScopedProducts, filterCategory, filterMerchant, filterQuery, productSort) {
        val q = filterQuery.trim()
        val filtered = roleScopedProducts.filter { p ->
            val catOk = filterCategory == null || p.categoryId == filterCategory
            val merchantOk = filterMerchant == null || p.merchant.equals(filterMerchant, ignoreCase = true)
            val qOk = q.isEmpty() ||
                p.title.contains(q, ignoreCase = true) ||
                p.subtitle.contains(q, ignoreCase = true) ||
                p.merchant.contains(q, ignoreCase = true)
            catOk && merchantOk && qOk
        }
        when (productSort) {
            AdminProductSort.DEFAULT -> filtered
            AdminProductSort.NAME -> filtered.sortedBy { it.title }
            AdminProductSort.PRICE_ASC -> filtered.sortedBy { it.price }
            AdminProductSort.PRICE_DESC -> filtered.sortedByDescending { it.price }
            AdminProductSort.STOCK_ASC -> filtered.sortedBy { it.stockQty }
            AdminProductSort.DISCOUNT_DESC -> filtered.sortedByDescending { it.discountPercent ?: 0 }
        }
    }

    val fabConfig: Pair<String, String>? = when (selectedTab) {
        AdminSectionTab.PRODUCTS -> "إضافة منتج" to "add_product_fab"
        AdminSectionTab.DISCOUNTS -> "إضافة خصم" to "add_discount_fab"
        AdminSectionTab.SUBCATEGORIES -> "إضافة فرعي" to "add_subcat_fab"
        AdminSectionTab.TRANSPORT -> "إضافة خدمة" to "add_transport_fab"
        AdminSectionTab.MANAGERS -> "إضافة مدير" to "add_manager_fab"
        else -> null
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("admin_panel_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            fabConfig?.let { (fabLabel, fabTag) ->
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            AdminSectionTab.PRODUCTS -> {
                                editingProduct = null
                                showEditor = true
                            }
                            AdminSectionTab.DISCOUNTS -> requestAddDiscount = true
                            AdminSectionTab.SUBCATEGORIES -> requestAddSubcategory = true
                            AdminSectionTab.TRANSPORT -> requestAddTransport = true
                            AdminSectionTab.MANAGERS -> requestAddManager = true
                            else -> Unit
                        }
                    },
                    containerColor = BrandOrange,
                    contentColor = com.example.ui.theme.BeigeOnAccent,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag(fabTag)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = fabLabel)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(fabLabel, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (selectedTab != AdminSectionTab.DASHBOARD) {
                            selectedTab = AdminSectionTab.DASHBOARD
                        } else {
                            onBack()
                        }
                    },
                    modifier = Modifier.testTag("manage_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (selectedTab == AdminSectionTab.DASHBOARD) "لوحة إدارة متجر الفشن" else selectedTab.label,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        session.role.labelAr + " • " + session.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.5.dp, com.example.ui.theme.BeigeBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, null, tint = BrandOrangeDeep, modifier = Modifier.size(16.dp))
                        Text(
                            if (session.isSuperAdmin) "عام" else "قسم",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandOrangeDeep
                        )
                    }
                }
                IconButton(
                    onClick = onLogoutAdmin,
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "تسجيل خروج الإدارة",
                        tint = BadgeRed
                    )
                }
            }

            // Admin Section Tabs Strip (role-scoped)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(allowedTabs, key = { it.name }) { tab ->
                    val isSelected = selectedTab == tab
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        leadingIcon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (isSelected) com.example.ui.theme.BeigeOnAccent else BrandOrangeDeep,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) com.example.ui.theme.BeigeBorder else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }

            when (selectedTab) {
                AdminSectionTab.DASHBOARD -> {
                    AdminDashboardTab(
                        uiState = uiState,
                        session = session,
                        onNavigateTab = { key ->
                            AdminSectionTab.entries.firstOrNull { it.name == key && it in allowedTabs }?.let {
                                selectedTab = it
                            }
                        },
                        onTriggerCloudSync = onTriggerCloudSync,
                        onOpenLowStockProducts = {
                            productSort = AdminProductSort.STOCK_ASC
                            selectedTab = AdminSectionTab.PRODUCTS
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.PRODUCTS -> {
                    val visibleCount = roleScopedProducts.count { it.isVisible }
                    val hiddenCount = roleScopedProducts.count { !it.isVisible }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiPill("الكل", roleScopedProducts.size.toString(), BrandOrangeDeep, Modifier.weight(1f))
                        KpiPill("ظاهر للعملاء", visibleCount.toString(), SuccessGreen, Modifier.weight(1f))
                        KpiPill("مخفي", hiddenCount.toString(), BadgeRed, Modifier.weight(1f))
                    }

                    OutlinedTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = { Text("ابحث باسم المنتج أو التاجر...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("admin_search_input")
                    )

                    if (filterMerchant != null) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = true,
                                onClick = { filterMerchant = null },
                                label = { Text("التاجر: $filterMerchant") },
                                trailingIcon = {
                                    Icon(Icons.Rounded.Close, contentDescription = "إزالة فلتر التاجر", modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandOrange.copy(alpha = 0.16f),
                                    selectedLabelColor = BrandOrangeDeep
                                )
                            )
                        }
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = filterCategory == null,
                                onClick = { filterCategory = null },
                                label = { Text("كل الأقسام") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandOrange,
                                    selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                                )
                            )
                        }
                        items(allowedCategories, key = { it.id.key }) { cat ->
                            FilterChip(
                                selected = filterCategory == cat.id,
                                onClick = { filterCategory = if (filterCategory == cat.id) null else cat.id },
                                label = { Text(cat.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandOrange,
                                    selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                                )
                            )
                        }
                    }

                    // Sort Strip
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(AdminProductSort.entries, key = { it.name }) { opt ->
                            val sel = productSort == opt
                            FilterChip(
                                selected = sel,
                                onClick = { productSort = opt },
                                label = { Text("ترتيب: ${opt.labelAr}", style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandOrangeDeep,
                                    selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                                ),
                                modifier = Modifier.testTag("admin_sort_${opt.name.lowercase()}")
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (adminProducts.isEmpty()) {
                            item(key = "empty_managed") {
                                EmptyStateView(
                                    icon = Icons.Rounded.Inventory2,
                                    title = "لا توجد منتجات مطابقة",
                                    subtitle = "اضغط على زر \"إضافة منتج\" بالأسفل لإضافة منتج جديد وتحديث المتجر فوراً.",
                                    actionText = "إضافة منتج",
                                    onAction = {
                                        editingProduct = null
                                        showEditor = true
                                    }
                                )
                            }
                        } else {
                            items(adminProducts, key = { it.id }) { prod ->
                                ManagedProductRow(
                                    product = prod,
                                    subcategoryTitle = uiState.subcategoryById(prod.subcategoryId)?.title,
                                    onEdit = {
                                        editingProduct = prod
                                        showEditor = true
                                    },
                                    onToggleVisible = { visible -> onToggleVisibility(prod, visible) },
                                    onDelete = { pendingDeleteProduct = prod }
                                )
                            }
                        }
                    }
                }

                AdminSectionTab.DISCOUNTS -> {
                    AdminDiscountsTab(
                        uiState = uiState,
                        onSaveBanner = onSaveDiscountBanner,
                        onDeleteBanner = onDeleteDiscountBanner,
                        onReorderBanners = onReorderDiscountBanners,
                        showEditorRequest = requestAddDiscount,
                        onConsumeEditorRequest = { requestAddDiscount = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.SUBCATEGORIES -> {
                    AdminSubcategoriesTab(
                        uiState = uiState,
                        onSaveSubcategory = onSaveSubcategory,
                        onDeleteSubcategory = onDeleteSubcategory,
                        showEditorRequest = requestAddSubcategory,
                        onConsumeEditorRequest = { requestAddSubcategory = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.TRANSPORT -> {
                    AdminTransportTab(
                        uiState = uiState,
                        onSaveService = onSaveTransportService,
                        onDeleteService = onDeleteTransportService,
                        showEditorRequest = requestAddTransport,
                        onConsumeEditorRequest = { requestAddTransport = false },
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.ORDERS -> {
                    AdminOrdersTab(
                        uiState = uiState,
                        onAdvanceOrderStatus = onAdvanceOrderStatus,
                        onOpenOrderWhatsApp = onOpenOrderWhatsApp,
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.CUSTOMERS -> {
                    AdminCustomersTab(
                        uiState = uiState,
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.MERCHANTS -> {
                    AdminMerchantsTab(
                        uiState = uiState,
                        onSelectMerchantProducts = { merchantName ->
                            filterMerchant = merchantName
                            filterCategory = null
                            selectedTab = AdminSectionTab.PRODUCTS
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.WHATSAPP -> {
                    AdminWhatsAppSettingsTab(
                        uiState = uiState,
                        onSaveDefaultWhatsApp = onSaveDefaultWhatsApp,
                        onSaveTelegramProxyUrl = onSaveTelegramProxyUrl,
                        modifier = Modifier.weight(1f)
                    )
                }

                AdminSectionTab.MANAGERS -> {
                    AdminManagersTab(
                        uiState = uiState,
                        onSaveManager = onSaveManager,
                        onDeleteManager = onDeleteManager,
                        onCloudAuthChanged = onCloudAuthChanged,
                        onTriggerCloudSync = onTriggerCloudSync,
                        showEditorRequest = requestAddManager,
                        onConsumeEditorRequest = { requestAddManager = false },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showEditor) {
        ProductEditorSheet(
            initial = editingProduct,
            uiState = uiState,
            allowedCategories = allowedCategories.map { it.id },
            isSubmitting = uiState.isSubmitting,
            getIdToken = getIdToken,
            onDismiss = { showEditor = false },
            onSave = { cat, title, subtitle, desc, merchant, price, oldPrice, stock, art, imagePath, imageUrl, telegramFileId, clearImageUrl, whatsappNumber, clearWhatsapp, variants, colors, featured, best, isVisible, subcategoryId, requiresPrescription ->
                onSaveProduct(
                    editingProduct?.id,
                    cat,
                    title,
                    subtitle,
                    desc,
                    merchant,
                    price,
                    oldPrice,
                    stock,
                    art,
                    imagePath,
                    variants,
                    colors,
                    featured,
                    best,
                    isVisible,
                    subcategoryId,
                    requiresPrescription,
                    imageUrl,
                    whatsappNumber,
                    clearImageUrl,
                    clearWhatsapp,
                    telegramFileId
                ) {
                    showEditor = false
                }
            }
        )
    }

    pendingDeleteProduct?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteProduct = null },
            title = { Text("تأكيد حذف المنتج", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف \"${target.title}\" نهائياً من متجر الفشن؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(target.id)
                        pendingDeleteProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_product_button")
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteProduct = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun KpiPill(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = valueColor)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ManagedProductRow(
    product: Product,
    subcategoryTitle: String?,
    onEdit: () -> Unit,
    onToggleVisible: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val cat = CatalogData.categoryById(product.categoryId)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (product.isVisible) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (product.isVisible) MaterialTheme.colorScheme.outline else BadgeRed.copy(alpha = 0.35f)
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_product_row_${product.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(cat.gradientStart)
                ) {
                    ProductArtwork(
                        artType = product.artType,
                        contentDescription = product.title,
                        imagePath = product.imagePath,
                        imageUrl = product.imageUrl
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            product.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!product.isVisible) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BadgeRed.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    "مخفي",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BadgeRed,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        buildString {
                            append(cat.title)
                            if (!subcategoryTitle.isNullOrBlank()) append(" / $subcategoryTitle")
                            append(" • مخزون: ${product.stockQty}")
                            if (product.requiresPrescription) append(" • بوصفة")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        formatEgp(product.price),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = BrandOrangeDeep
                    )
                }

                Column {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_prod_${product.id}")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل المنتج", tint = BrandOrange)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_prod_${product.id}")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المنتج", tint = BadgeRed)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (product.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = if (product.isVisible) SuccessGreen else BadgeRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (product.isVisible) "ظاهر للعملاء" else "مخفي عن العملاء",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (product.isVisible) SuccessGreen else BadgeRed
                    )
                }
                Switch(
                    checked = product.isVisible,
                    onCheckedChange = onToggleVisible,
                    colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen),
                    modifier = Modifier.testTag("visibility_switch_${product.id}")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
    initial: Product?,
    uiState: StoreUiState,
    allowedCategories: List<CategoryId>,
    isSubmitting: Boolean,
    getIdToken: suspend () -> String? = { null },
    onDismiss: () -> Unit,
    onSave: (
        categoryId: CategoryId,
        title: String,
        subtitle: String,
        description: String,
        merchant: String,
        price: Double,
        oldPrice: Double?,
        stockQty: Int,
        artType: ProductArtType,
        imagePath: String?,
        imageUrl: String?,
        telegramFileId: String?,
        clearImageUrl: Boolean,
        whatsappNumber: String?,
        clearWhatsappNumber: Boolean,
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean,
        isVisible: Boolean,
        subcategoryId: String?,
        requiresPrescription: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val productCategories = remember(allowedCategories) {
        CatalogData.categories.filter { !it.id.isServiceCategory && it.id in allowedCategories }
            .ifEmpty { CatalogData.categories.filter { !it.id.isServiceCategory } }
    }

    var categoryId by remember(initial, productCategories) {
        mutableStateOf(
            initial?.categoryId?.takeIf { it in productCategories.map { c -> c.id } }
                ?: productCategories.first().id
        )
    }
    var subcategoryId by remember(initial) { mutableStateOf(initial?.subcategoryId) }
    var requiresPrescription by remember(initial) { mutableStateOf(initial?.requiresPrescription ?: false) }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember(initial) { mutableStateOf(initial?.subtitle ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var merchant by remember(initial) { mutableStateOf(initial?.merchant ?: "متجر الفشن") }
    var priceText by remember(initial) { mutableStateOf(initial?.price?.toInt()?.toString() ?: "") }
    var oldPriceText by remember(initial) { mutableStateOf(initial?.oldPrice?.toInt()?.toString() ?: "") }
    var stockText by remember(initial) { mutableStateOf(initial?.stockQty?.toString() ?: "15") }
    var imagePath by remember(initial) { mutableStateOf(initial?.imagePath) }
    var imageUrl by remember(initial) { mutableStateOf(initial?.imageUrl) }
    var telegramFileId by remember(initial) { mutableStateOf(initial?.telegramFileId) }
    var clearImageUrl by remember(initial) { mutableStateOf(false) }
    var lastPickedUri by remember(initial) { mutableStateOf<Uri?>(null) }
    var lastPickedTempFile by remember(initial) { mutableStateOf<File?>(null) }
    var lastPickedMimeHint by remember(initial) { mutableStateOf<String?>(null) }
    var isUploadingImage by remember(initial) { mutableStateOf(false) }
    var imageUploadError by remember(initial) { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            lastPickedTempFile?.let { f -> if (f.exists()) f.delete() }
        }
    }
    var whatsappInput by remember(initial) { mutableStateOf(initial?.whatsappNumber.orEmpty()) }
    val draftProductKey = remember(initial) {
        initial?.id?.takeIf { it.isNotBlank() } ?: "custom_${UUID.randomUUID().toString().take(8)}"
    }
    var selectedSizes by remember(initial) {
        mutableStateOf(initial?.variants?.toSet() ?: setOf("M", "L", "XL"))
    }
    var selectedColors by remember(initial) {
        mutableStateOf(
            if (categoryId.supportsColorSelection) {
                initial?.colors?.toSet() ?: setOf("برتقالي", "أسود")
            } else {
                emptySet()
            }
        )
    }
    var featuredOffer by remember(initial) { mutableStateOf(initial?.isFeaturedOffer ?: false) }
    var bestSeller by remember(initial) { mutableStateOf(initial?.isBestSeller ?: false) }
    var isVisible by remember(initial) { mutableStateOf(initial?.isVisible ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    val availableSubcategories = remember(uiState.subcategories, categoryId) {
        uiState.subcategoriesFor(categoryId)
    }

    val defaultArtForCategory = initial?.artType ?: when (categoryId) {
        CategoryId.PHARMACY -> ProductArtType.PHARMACY_VITAMINS
        CategoryId.FOOD -> ProductArtType.FOOD_BURGER
        CategoryId.CLOTHES -> ProductArtType.CLOTHES_TSHIRT
        CategoryId.MOBILE_ACCESSORIES -> ProductArtType.MOBILE_EARBUDS
        CategoryId.HOME_APPLIANCES -> ProductArtType.APPLIANCE_MICROWAVE
        CategoryId.PERFUMES -> ProductArtType.PERFUME_AMBER
        CategoryId.DETERGENTS -> ProductArtType.DETERGENT_LIQUID
        CategoryId.COSMETICS -> ProductArtType.COSMETICS_SKINCARE
        CategoryId.HERBS_SPICES -> ProductArtType.HERBS_SPICES_JAR
        CategoryId.TRANSPORT -> ProductArtType.TRANSPORT_TAXI
        CategoryId.FRUITS_VEG -> ProductArtType.FRUITS_VEG_ART
        CategoryId.MEAT_POULTRY -> ProductArtType.MEAT_POULTRY_ART
        CategoryId.BAKERY_SWEETS -> ProductArtType.BAKERY_SWEETS_ART
        CategoryId.TOYS_GIFTS -> ProductArtType.TOYS_GIFTS_ART
        CategoryId.STATIONERY -> ProductArtType.STATIONERY_ART
        CategoryId.BABY_SUPPLIES -> ProductArtType.BABY_SUPPLIES_ART
        CategoryId.PLUMBING_ELECTRICAL -> ProductArtType.PLUMBING_ELECTRICAL_ART
        CategoryId.AGRICULTURE -> ProductArtType.AGRICULTURE_ART
        CategoryId.DELIVERY_SHIPPING -> ProductArtType.DELIVERY_SHIPPING_ART
        CategoryId.REAL_ESTATE -> ProductArtType.REAL_ESTATE_ART
        CategoryId.MAINTENANCE -> ProductArtType.MAINTENANCE_ART
    }

    fun uploadSelectedImage(uri: Uri, reuseCachedTemp: Boolean = false) {
        val isNewSelection = !reuseCachedTemp || lastPickedUri != uri
        if (isNewSelection) {
            lastPickedTempFile?.let { f -> if (f.exists()) f.delete() }
            lastPickedTempFile = null
            lastPickedMimeHint = try { context.contentResolver.getType(uri) } catch (_: Exception) { null }
        }
        lastPickedUri = uri
        isUploadingImage = true
        imageUploadError = null
        formError = null
        scope.launch {
            val token = getIdToken()
            val cached = lastPickedTempFile?.takeIf { it.exists() && it.length() > 0L }
            val sourceFile = cached ?: TelegramImageStorageHelper.copyUriToTempFile(context, uri).getOrElse { err ->
                isUploadingImage = false
                imageUploadError = err.localizedMessage ?: "تعذر قراءة الصورة المختارة من الجهاز."
                return@launch
            }.also { newTemp ->
                lastPickedTempFile = newTemp
            }

            val res = TelegramImageStorageHelper.uploadProductImageFile(
                sourceFile = sourceFile,
                resolverMimeHint = lastPickedMimeHint,
                productId = draftProductKey,
                proxyBaseUrl = uiState.telegramProxyUrl,
                idToken = token
            )
            isUploadingImage = false
            res.onSuccess { uploaded ->
                lastPickedTempFile?.let { f -> if (f.exists()) f.delete() }
                lastPickedTempFile = null
                imageUrl = uploaded.imageUrl
                telegramFileId = uploaded.fileId
                imagePath = null
                clearImageUrl = false
                imageUploadError = null
            }.onFailure { err ->
                imageUploadError = err.localizedMessage ?: "فشل رفع الصورة إلى تيليجرام"
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadSelectedImage(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (initial == null) "إضافة منتج جديد" else "تعديل المنتج",
                style = MaterialTheme.typography.headlineSmall
            )

            // Cloud Photo Picker & Upload Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    ProductArtwork(
                        artType = defaultArtForCategory,
                        contentDescription = title.ifBlank { "صورة المنتج" },
                        imagePath = if (clearImageUrl) null else imagePath,
                        imageUrl = if (clearImageUrl) null else imageUrl
                    )
                    if (isUploadingImage) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = com.example.ui.theme.BeigeOnAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier
                                    .size(28.dp)
                                    .testTag("editor_image_uploading_indicator")
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isUploadingImage,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_pick_image_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            when {
                                isUploadingImage -> "جارٍ رفع الصورة..."
                                imageUrl.isNullOrBlank() && imagePath.isNullOrBlank() -> "رفع صورة إلى تيليجرام"
                                else -> "تغيير صورة المنتج"
                            }
                        )
                    }
                    when {
                        isUploadingImage -> {
                            Text(
                                "جارٍ ضغط الصورة ورفعها إلى تيليجرام عبر الوسيط الآمن...",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandOrangeDeep
                            )
                        }
                        imageUploadError != null -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CloudOff, null, tint = BadgeRed, modifier = Modifier.size(14.dp))
                                Text(
                                    imageUploadError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BadgeRed,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            lastPickedUri?.let { uri ->
                                TextButton(
                                    onClick = { uploadSelectedImage(uri, reuseCachedTemp = true) },
                                    modifier = Modifier.testTag("editor_retry_image_upload_button")
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp), tint = BrandOrange)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("إعادة محاولة رفع الصورة", color = BrandOrange, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        !imageUrl.isNullOrBlank() && !clearImageUrl -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CloudDone, null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Text(
                                    if (!telegramFileId.isNullOrBlank()) {
                                        "الصورة محفوظة على تيليجرام ومتزامنة لجميع الأجهزة"
                                    } else {
                                        "الصورة مرفوعة ومتزامنة لجميع الأجهزة"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                    if ((!imageUrl.isNullOrBlank() || !telegramFileId.isNullOrBlank() || imagePath != null) && !clearImageUrl && !isUploadingImage) {
                        TextButton(onClick = {
                            imagePath = null
                            imageUrl = null
                            telegramFileId = null
                            clearImageUrl = true
                            lastPickedUri = null
                            imageUploadError = null
                        }) {
                            Text("استعادة الصورة الافتراضية", color = BadgeRed)
                        }
                    }
                }
            }

            Text("القسم والتصنيف", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(productCategories, key = { it.id.key }) { cat ->
                    FilterChip(
                        selected = categoryId == cat.id,
                        onClick = {
                            if (categoryId != cat.id) {
                                categoryId = cat.id
                                subcategoryId = null
                                if (cat.id != CategoryId.PHARMACY) requiresPrescription = false
                                if (!cat.id.supportsColorSelection) {
                                    selectedColors = emptySet()
                                } else if (selectedColors.isEmpty()) {
                                    selectedColors = setOf("برتقالي", "أسود")
                                }
                            }
                        },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
            }

            if (availableSubcategories.isNotEmpty()) {
                Text("القسم الفرعي", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableSubcategories, key = { it.id }) { sub ->
                        val selected = subcategoryId == sub.id
                        FilterChip(
                            selected = selected,
                            onClick = { subcategoryId = if (selected) null else sub.id },
                            label = { Text(sub.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange.copy(alpha = 0.2f),
                                selectedLabelColor = BrandOrangeDeep
                            )
                        )
                    }
                }
            }

            if (categoryId == CategoryId.PHARMACY) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = com.example.ui.theme.BeigeSurfaceVariant,
                    border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "يتطلب وصفة طبية وترخيص صيدلية",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "عند تفعيله يُمنع الشراء المباشر ويحوَّل العميل للاستفسار من الصيدلية.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B4800)
                            )
                        }
                        Switch(
                            checked = requiresPrescription,
                            onCheckedChange = { requiresPrescription = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFFF9800)),
                            modifier = Modifier.testTag("editor_prescription_switch")
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; formError = null },
                label = { Text("اسم المنتج *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("وصف مختصر (مثال: قطن مصري 100%)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; formError = null },
                    label = { Text("السعر (ج.م) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("editor_price_input")
                )
                OutlinedTextField(
                    value = oldPriceText,
                    onValueChange = { oldPriceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("السعر قبل الخصم") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("المخزون") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = merchant,
                    onValueChange = { merchant = it },
                    label = { Text("اسم المتجر") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("وصف المنتج بالتفصيل") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_description_input")
            )

            OutlinedTextField(
                value = whatsappInput,
                onValueChange = { whatsappInput = it; formError = null },
                label = { Text("رقم واتساب خاص بهذا المنتج (اختياري)") },
                placeholder = { Text("اتركه فارغاً لاستخدام رقم المتجر العام (${formatWhatsAppDisplay(uiState.defaultWhatsAppNumber)})") },
                leadingIcon = { Icon(Icons.Rounded.Phone, null, tint = BrandOrange) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_whatsapp_input")
            )

            Text("المقاسات / الخيارات", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CatalogData.availableSizes.take(9).forEach { size ->
                    val sel = size in selectedSizes
                    FilterChip(
                        selected = sel,
                        onClick = { selectedSizes = if (sel) selectedSizes - size else selectedSizes + size },
                        label = { Text(size) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
            }

            if (categoryId.supportsColorSelection) {
                Text("الألوان المتاحة", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CatalogData.availableColors.forEach { (name, color) ->
                        val sel = name in selectedColors
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (sel) BrandOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                            border = BorderStroke(1.dp, if (sel) BrandOrange else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedColors = if (sel) selectedColors - name else selectedColors + name
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(name, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = featuredOffer,
                    onCheckedChange = { featuredOffer = it },
                    colors = CheckboxDefaults.colors(checkedColor = BrandOrange)
                )
                Text("عرض اليوم", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(6.dp))
                Checkbox(
                    checked = bestSeller,
                    onCheckedChange = { bestSeller = it },
                    colors = CheckboxDefaults.colors(checkedColor = BrandOrange)
                )
                Text("الأكثر مبيعاً", style = MaterialTheme.typography.bodyMedium)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("إظهار المنتج للعملاء في المتجر", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = isVisible,
                    onCheckedChange = { isVisible = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen)
                )
            }

            formError?.let {
                Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    if (isUploadingImage) {
                        formError = "يرجى الانتظار حتى ينتهي رفع صورة المنتج إلى تيليجرام"
                        return@Button
                    }
                    if (imageUploadError != null) {
                        formError = "فشل رفع الصورة — أعد المحاولة أو استعد الصورة الافتراضية قبل الحفظ"
                        return@Button
                    }
                    if (title.trim().isEmpty()) {
                        formError = "يرجى إدخال اسم المنتج"
                        return@Button
                    }
                    if (price == null || price <= 0.0) {
                        formError = "يرجى إدخال سعر صحيح أكبر من صفر"
                        return@Button
                    }
                    val trimmedWa = whatsappInput.trim()
                    val normalizedWa = if (trimmedWa.isEmpty()) {
                        null
                    } else {
                        normalizeWhatsAppNumber(trimmedWa, fallback = "")
                            .also {
                                if (it.isEmpty()) {
                                    formError = "رقم واتساب المنتج غير صالح — أدخل 8 إلى 15 رقماً أو اتركه فارغاً"
                                    return@Button
                                }
                            }
                    }
                    onSave(
                        categoryId,
                        title.trim(),
                        subtitle.trim(),
                        description.trim(),
                        merchant.trim().ifEmpty { "متجر الفشن" },
                        price,
                        oldPriceText.toDoubleOrNull(),
                        stockText.toIntOrNull() ?: 10,
                        defaultArtForCategory,
                        if (!imageUrl.isNullOrBlank() || clearImageUrl) null else imagePath,
                        if (clearImageUrl) null else imageUrl,
                        if (clearImageUrl) null else telegramFileId,
                        clearImageUrl,
                        normalizedWa,
                        trimmedWa.isEmpty() && !initial?.whatsappNumber.isNullOrBlank(),
                        selectedSizes.toList(),
                        if (categoryId.supportsColorSelection) selectedColors.toList() else emptyList(),
                        featuredOffer,
                        bestSeller,
                        isVisible,
                        subcategoryId,
                        requiresPrescription
                    )
                },
                enabled = !isSubmitting && !isUploadingImage && imageUploadError == null,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("editor_save_button")
            ) {
                Text(
                    text = when {
                        isUploadingImage -> "جارٍ رفع الصورة..."
                        initial == null -> "حفظ ونشر المنتج"
                        else -> "حفظ التعديلات"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
