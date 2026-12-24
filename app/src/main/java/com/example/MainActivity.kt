package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cloud.CloudCatalogRepository
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.AppTab
import com.example.data.model.OverlayScreen
import com.example.ui.StoreViewModel
import com.example.ui.ai.AiAssistantViewModel
import com.example.ui.components.AdvancedFilterSheet
import com.example.ui.components.StoreBottomBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.DirectOrderScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LegalDocumentScreen
import com.example.ui.screens.LoyaltyScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OffersListScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.PolicyReconsentScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductManagementScreen
import com.example.ui.screens.SimpleAuthScreen
import com.example.ui.theme.AlfashnStoreTheme
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.util.LegalPolicies
import com.example.util.ProductShareHelper
import com.example.util.StoreNotificationHelper
import com.example.util.buildOrderWhatsAppMessage
import com.example.util.configureAppCheck
import com.example.util.openWhatsAppOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val deepLinkProductId = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check before any Compose UI or ViewModels.
        configureAppCheck(this, intent)

        StoreNotificationHelper.ensureChannels(this)
        handleIncomingDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    val pendingDeepLinkId by deepLinkProductId.collectAsStateWithLifecycle()
                    StoreRoot(
                        pendingDeepLinkProductId = pendingDeepLinkId,
                        onDeepLinkConsumed = { deepLinkProductId.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingDeepLink(intent)
    }

    private fun handleIncomingDeepLink(intent: Intent?) {
        val productId = ProductShareHelper.extractProductIdFromUri(intent?.data)
        if (!productId.isNullOrBlank()) {
            deepLinkProductId.value = productId
        }
    }
}

@Composable
private fun StoreRoot(
    pendingDeepLinkProductId: String?,
    onDeepLinkConsumed: () -> Unit
) {
    val storeViewModel: StoreViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = LocalStoreDatabase.getInstance(app)
                StoreViewModel(LocalStoreRepository(db.dao()))
            }
        }
    )
    val aiViewModel: AiAssistantViewModel = viewModel()
    val uiState by storeViewModel.uiState.collectAsStateWithLifecycle()
    var preAuthLegalPage by remember { mutableStateOf<Boolean?>(null) } // true=privacy, false=terms

    LaunchedEffect(pendingDeepLinkProductId, uiState.profileLoaded, uiState.profile) {
        val targetId = pendingDeepLinkProductId ?: return@LaunchedEffect
        if (uiState.profileLoaded && uiState.profile != null && LegalPolicies.hasAcceptedCurrentPolicy(uiState.profile)) {
            storeViewModel.openProductDetail(targetId)
            onDeepLinkConsumed()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            !uiState.profileLoaded -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandOrange)
                }
            }
            uiState.profile == null -> {
                SimpleAuthScreen(
                    onCreateAccount = { name, age, address, policyVersion ->
                        storeViewModel.createAccount(name, age, address, policyVersion)
                    },
                    onOpenPrivacyPolicy = { preAuthLegalPage = true },
                    onOpenTermsOfUse = { preAuthLegalPage = false }
                )
            }
            !LegalPolicies.hasAcceptedCurrentPolicy(uiState.profile) -> {
                PolicyReconsentScreen(
                    currentVersion = LegalPolicies.CURRENT_POLICY_VERSION,
                    onAcceptUpdatedPolicy = {
                        storeViewModel.acceptUpdatedPolicy(LegalPolicies.CURRENT_POLICY_VERSION)
                    },
                    onOpenPrivacyPolicy = { preAuthLegalPage = true },
                    onOpenTermsOfUse = { preAuthLegalPage = false },
                    onDeleteAccountAndExit = { storeViewModel.deleteAllAccountData() }
                )
            }
            else -> {
                AlfashnStoreApp(
                    viewModel = storeViewModel,
                    aiViewModel = aiViewModel
                )
            }
        }

        if (preAuthLegalPage != null) {
            BackHandler { preAuthLegalPage = null }
            LegalDocumentScreen(
                isPrivacyPolicy = preAuthLegalPage == true,
                onBack = { preAuthLegalPage = null }
            )
        }
    }
}

@Composable
fun AlfashnStoreApp(
    viewModel: StoreViewModel,
    aiViewModel: AiAssistantViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profile = uiState.profile
    val cloudCatalogRepo = remember(context) {
        runCatching { CloudCatalogRepository(context) }.getOrNull()
    }

    val shouldInterceptBack = uiState.showAdminPasswordDialog ||
        uiState.showFilterSheet ||
        uiState.overlayStack.isNotEmpty() ||
        uiState.selectedTab != AppTab.HOME ||
        uiState.selectedSubcategoryId != null ||
        uiState.selectedCategory != null ||
        uiState.offersOnlyFilter ||
        uiState.searchQuery.isNotBlank()

    BackHandler(enabled = shouldInterceptBack) {
        viewModel.handleSystemBack()
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.instantAlert.collectLatest { alert ->
            StoreNotificationHelper.postInstantNotification(
                context = context,
                channelId = alert.channelId,
                title = alert.title,
                body = alert.body
            )
        }
    }

    AlfashnStoreTheme(darkTheme = uiState.darkThemeEnabled) {
        val currentOverlay = uiState.currentOverlay

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            },
            bottomBar = {
                if (currentOverlay == null) {
                    StoreBottomBar(
                        selectedTab = uiState.selectedTab,
                        cartCount = uiState.cartItemCount,
                        onTabSelected = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            val isEdgeToEdgeHomeHero = currentOverlay == null && uiState.selectedTab == AppTab.HOME
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (isEdgeToEdgeHomeHero) Modifier else Modifier.statusBarsPadding())
            ) {
                AnimatedContent(
                    targetState = currentOverlay ?: uiState.selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition"
                ) { target ->
                    when (target) {
                        is OverlayScreen.ProductDetail -> {
                            val product = uiState.productById(target.productId)
                            if (product != null) {
                                ProductDetailScreen(
                                    product = product,
                                    isFavorite = product.id in uiState.favoriteIds,
                                    reviews = uiState.reviewsForProduct(product.id),
                                    currentUserId = uiState.currentUserId,
                                    isSubmittingReview = uiState.isSubmitting,
                                    onBack = viewModel::popOverlay,
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                                    onAddToCart = { variant, color, qty ->
                                        viewModel.addToCart(product, variant, color, qty)
                                    },
                                    onOrderNowWhatsApp = { variant, color, qty ->
                                        viewModel.openDirectWhatsAppOrder(product.id, variant, color, qty)
                                    },
                                    onSubmitReview = { rating, comment, onDone ->
                                        viewModel.submitProductReview(
                                            productId = product.id,
                                            rating = rating,
                                            comment = comment,
                                            authorNameFallback = profile?.name.orEmpty(),
                                            onDone = onDone
                                        )
                                    },
                                    onDeleteReview = viewModel::deleteProductReview,
                                    subcategoryTitle = uiState.subcategoryById(product.subcategoryId)?.title
                                )
                            } else {
                                viewModel.popOverlay()
                            }
                        }

                        is OverlayScreen.DirectWhatsAppOrder -> {
                            val product = uiState.productById(target.productId)
                            if (product != null) {
                                DirectOrderScreen(
                                    product = product,
                                    initialVariant = target.variant,
                                    initialColor = target.color,
                                    initialQty = target.qty,
                                    initialName = uiState.customerName,
                                    initialAddress = uiState.deliveryAddress,
                                    initialPhone = uiState.customerPhone,
                                    onBack = viewModel::popOverlay,
                                    onCreatePendingOrderAndOpenWhatsApp = { name, address, phone, details, qty, total, notes, message, onSavedOrderId ->
                                        viewModel.createPendingDirectWhatsAppOrder(
                                            productTitle = product.title,
                                            productDetails = details,
                                            customerName = name,
                                            customerAddress = address,
                                            customerPhone = phone,
                                            quantity = qty,
                                            totalPrice = total,
                                            notes = notes,
                                            onCreated = { createdId ->
                                                onSavedOrderId(createdId)
                                                val opened = openWhatsAppOrder(context, message)
                                                if (!opened) {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                                    }
                                                }
                                            }
                                        )
                                    },
                                    onConfirmMessageSent = viewModel::confirmDirectOrderSent,
                                    onReopenWhatsApp = { message ->
                                        val opened = openWhatsAppOrder(context, message)
                                        if (!opened) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                            }
                                        }
                                    }
                                )
                            } else {
                                viewModel.popOverlay()
                            }
                        }

                        OverlayScreen.AiAssistant -> {
                            AiAssistantScreen(
                                aiViewModel = aiViewModel,
                                visibleProducts = uiState.allProducts,
                                customerName = uiState.customerName,
                                onBack = viewModel::popOverlay
                            )
                        }

                        OverlayScreen.OffersList -> {
                            OffersListScreen(
                                allProducts = uiState.allProducts,
                                favoriteIds = uiState.favoriteIds,
                                onBack = viewModel::popOverlay,
                                onProductClick = viewModel::openProductDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAdd = { viewModel.addToCart(it) }
                            )
                        }

                        OverlayScreen.Notifications -> {
                            NotificationsScreen(
                                cloudNotifications = uiState.cloudNotifications,
                                fallbackNotifications = uiState.notifications,
                                onBack = viewModel::popOverlay,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onNotificationClick = { notif ->
                                    if (!notif.read) viewModel.markNotificationRead(notif.id)
                                    when (notif.type) {
                                        "ORDER" -> viewModel.openOrderTracking()
                                        "LOYALTY" -> viewModel.openLoyalty()
                                        else -> viewModel.openOffersList()
                                    }
                                },
                                onSendDailyOfferAlert = viewModel::sendDailyOfferAlertNow
                            )
                        }

                        OverlayScreen.Checkout -> {
                            CheckoutScreen(
                                uiState = uiState,
                                onBack = viewModel::popOverlay,
                                onCustomerNameChange = viewModel::updateCustomerName,
                                onCustomerPhoneChange = viewModel::updateCustomerPhone,
                                onAddressChange = viewModel::updateDeliveryAddress,
                                onNotesChange = viewModel::updateDeliveryNotes,
                                onPaymentMethodChange = viewModel::updatePaymentMethod,
                                onPromoChange = viewModel::updatePromoCode,
                                onApplyPromo = viewModel::applyPromoCode,
                                onClearPromo = viewModel::clearPromoCode,
                                onSelectLoyaltyPoints = viewModel::selectLoyaltyRedemption,
                                onOpenLoyalty = viewModel::openLoyalty,
                                onSubmitOrder = viewModel::submitOrder,
                                onSendWhatsAppMessage = { message ->
                                    val opened = openWhatsAppOrder(context, message)
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onGoToOrderTracking = {
                                    viewModel.selectTab(AppTab.ACCOUNT)
                                    viewModel.openOrderTracking()
                                }
                            )
                        }

                        OverlayScreen.ProductManagement -> {
                            ProductManagementScreen(
                                uiState = uiState,
                                onBack = viewModel::popOverlay,
                                onSaveProduct = viewModel::saveProduct,
                                onToggleVisibility = viewModel::toggleProductVisibility,
                                onDeleteProduct = viewModel::deleteProduct,
                                onSaveDiscountBanner = viewModel::saveDiscountBanner,
                                onDeleteDiscountBanner = viewModel::deleteDiscountBanner,
                                onReorderDiscountBanners = viewModel::reorderDiscountBanners,
                                onSaveSubcategory = viewModel::saveSubcategory,
                                onDeleteSubcategory = viewModel::deleteSubcategory,
                                onSaveTransportService = viewModel::saveTransportService,
                                onDeleteTransportService = viewModel::deleteTransportService,
                                onSaveManager = { manager, rawCode ->
                                    viewModel.saveCategoryManager(manager, rawCode)
                                },
                                onDeleteManager = viewModel::deleteCategoryManager,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onOpenOrderWhatsApp = { order ->
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order))
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onCloudAuthChanged = viewModel::markCloudAdminAuthenticated,
                                onTriggerCloudSync = {
                                    if (cloudCatalogRepo != null) {
                                        viewModel.syncWithCloud(cloudCatalogRepo)
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("خدمة المزامنة السحابية غير متوفرة حالياً")
                                        }
                                    }
                                },
                                onLogoutAdmin = viewModel::logoutAdminSession
                            )
                        }

                        OverlayScreen.OrderTracking -> {
                            OrderTrackingScreen(
                                orders = uiState.orders,
                                onBack = viewModel::popOverlay,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onSendWhatsApp = { order ->
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order))
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onStartShopping = { viewModel.selectTab(AppTab.HOME) }
                            )
                        }

                        OverlayScreen.Loyalty -> {
                            LoyaltyScreen(
                                summary = uiState.loyaltySummary,
                                transactions = uiState.loyaltyTransactions,
                                selectedRedeemPoints = uiState.effectiveLoyaltyPoints,
                                onSelectReward = viewModel::selectLoyaltyRedemption,
                                onGoToCart = { viewModel.selectTab(AppTab.CART) },
                                onBack = viewModel::popOverlay
                            )
                        }

                        OverlayScreen.PrivacyPolicy -> {
                            LegalDocumentScreen(
                                isPrivacyPolicy = true,
                                onBack = viewModel::popOverlay
                            )
                        }

                        OverlayScreen.TermsOfUse -> {
                            LegalDocumentScreen(
                                isPrivacyPolicy = false,
                                onBack = viewModel::popOverlay
                            )
                        }

                        AppTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterClick = { viewModel.toggleFilterSheet(true) },
                                onCartClick = { viewModel.selectTab(AppTab.CART) },
                                onNotificationsClick = viewModel::openNotifications,
                                onDiscountBannerClick = { active ->
                                    viewModel.openCategory(active.category.id)
                                },
                                onCategoryClick = viewModel::openCategory,
                                onOffersClick = viewModel::openOffersList,
                                onProductClick = viewModel::openProductDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAdd = { viewModel.addToCart(it) },
                                onAdminShieldDoubleTap = viewModel::openAdminPasswordDialog,
                                onOpenAiAssistant = viewModel::openAiAssistant,
                                onLocationClick = { viewModel.selectTab(AppTab.ACCOUNT) }
                            )
                        }

                        AppTab.CATEGORIES -> {
                            CategoriesScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterClick = { viewModel.toggleFilterSheet(true) },
                                onSelectCategory = { viewModel.openCategory(it) },
                                onSelectSubcategory = viewModel::selectSubcategoryFilter,
                                onToggleOffersOnly = viewModel::setOffersOnlyFilter,
                                onProductClick = viewModel::openProductDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAdd = { viewModel.addToCart(it) }
                            )
                        }

                        AppTab.CART -> {
                            CartScreen(
                                uiState = uiState,
                                onBrowseClick = { viewModel.selectTab(AppTab.HOME) },
                                onProductClick = viewModel::openProductDetail,
                                onQuantityChange = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeFromCart,
                                onPromoChange = viewModel::updatePromoCode,
                                onApplyPromo = viewModel::applyPromoCode,
                                onClearPromo = viewModel::clearPromoCode,
                                onProceedToCheckout = viewModel::openCheckout
                            )
                        }

                        AppTab.FAVORITES -> {
                            FavoritesScreen(
                                favorites = uiState.favoriteProducts,
                                onBrowseClick = { viewModel.selectTab(AppTab.HOME) },
                                onProductClick = viewModel::openProductDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAdd = { viewModel.addToCart(it) }
                            )
                        }

                        AppTab.ACCOUNT -> {
                            AccountScreen(
                                userDisplayName = profile?.name.orEmpty(),
                                userAge = profile?.age ?: 0,
                                userAddress = profile?.address.orEmpty(),
                                userPhone = profile?.phone.orEmpty(),
                                uiState = uiState,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onUpdateProfile = viewModel::updateProfile,
                                onOpenNotifications = viewModel::openNotifications,
                                onOpenFavorites = { viewModel.selectTab(AppTab.FAVORITES) },
                                onOpenOrderTracking = viewModel::openOrderTracking,
                                onOpenLoyalty = viewModel::openLoyalty,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onSendOrderWhatsApp = { order ->
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order))
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onOpenPrivacyPolicy = viewModel::openPrivacyPolicy,
                                onOpenTermsOfUse = viewModel::openTermsOfUse,
                                onDeleteAccountAndData = viewModel::deleteAllAccountData,
                                onSignOut = viewModel::signOutLocal
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showFilterSheet) {
            AdvancedFilterSheet(
                uiState = uiState,
                onDismiss = { viewModel.toggleFilterSheet(false) },
                onSelectCategory = viewModel::selectCategoryFilter,
                onToggleSize = viewModel::toggleSizeFilter,
                onToggleColor = viewModel::toggleColorFilter,
                onPriceRangeChange = viewModel::updatePriceRange,
                onToggleOffersOnly = viewModel::setOffersOnlyFilter,
                onSelectSort = viewModel::setSortOption,
                onResetAll = viewModel::resetAllFilters,
                onApply = {
                    viewModel.toggleFilterSheet(false)
                    if (uiState.selectedTab == AppTab.HOME) {
                        viewModel.selectTab(AppTab.CATEGORIES)
                    }
                }
            )
        }

        if (uiState.showAdminPasswordDialog) {
            AdminPasswordDialog(
                errorMessage = uiState.adminPasswordError,
                onDismiss = viewModel::dismissAdminPasswordDialog,
                onSubmit = { password -> viewModel.submitAdminOrManagerPassword(password) }
            )
        }
    }
}

@Composable
private fun AdminPasswordDialog(
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = BrandOrange
            )
        },
        title = {
            Text(
                text = "دخول لوحة الإدارة",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "أدخل كلمة المرور للمتابعة إلى إدارة المنتجات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("كلمة المرور") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    isError = errorMessage != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )
                errorMessage?.let {
                    Text(
                        text = it,
                        color = BadgeRed,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("admin_password_error")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(password) },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier.testTag("admin_password_submit_button")
            ) {
                Text("دخول")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        },
        modifier = Modifier.testTag("admin_password_dialog")
    )
}
