package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.OutlinedButton
import androidx.credentials.CredentialManager
import com.example.data.CatalogData
import com.example.data.cloud.CloudCatalogRepository
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.AdminAuthState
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
import com.example.util.formatWhatsAppDisplay
import com.example.util.launchAdminGoogleSignIn
import com.example.util.openWhatsAppOrder
import com.example.util.resolveProductWhatsAppNumber
import com.example.util.signOutAdminGoogle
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

    LaunchedEffect(pendingDeepLinkProductId) {
        val targetId = pendingDeepLinkProductId ?: return@LaunchedEffect
        storeViewModel.openProductDetail(targetId)
        onDeepLinkConsumed()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AlfashnStoreApp(
            viewModel = storeViewModel,
            aiViewModel = aiViewModel
        )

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
    val cloudInitResult = remember(context) {
        CloudCatalogRepository.createSafely(context)
    }
    val cloudCatalogRepo = cloudInitResult.first
    val cloudInitError = cloudInitResult.second
    val homeListState = rememberLazyListState()
    val categoriesListState = rememberLazyListState()
    val saveableStateHolder = rememberSaveableStateHolder()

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

    LaunchedEffect(cloudCatalogRepo) {
        if (cloudCatalogRepo != null) {
            viewModel.syncPublicCatalogOnStartup(cloudCatalogRepo)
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
                    transitionSpec = {
                        fadeIn(animationSpec = tween(75)) togetherWith fadeOut(animationSpec = tween(55))
                    },
                    label = "screen_transition"
                ) { target ->
                    saveableStateHolder.SaveableStateProvider(key = target.toString()) {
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
                                    subcategoryTitle = uiState.subcategoryById(product.subcategoryId)?.title,
                                    defaultWhatsAppNumber = uiState.defaultWhatsAppNumber
                                )
                            } else {
                                LaunchedEffect(target.productId) {
                                    viewModel.popOverlay()
                                }
                            }
                        }

                        is OverlayScreen.DirectWhatsAppOrder -> {
                            val product = uiState.productById(target.productId)
                            if (product != null) {
                                val targetWaNumber = resolveProductWhatsAppNumber(product, uiState.defaultWhatsAppNumber)
                                val targetWaDisplay = formatWhatsAppDisplay(targetWaNumber)
                                val categoryTitle = CatalogData.categoryById(product.categoryId).title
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
                                                scope.launch {
                                                    val result = ProductShareHelper.sendOrderWithImageToWhatsApp(
                                                        context = context,
                                                        product = product,
                                                        message = message,
                                                        targetNumber = targetWaNumber
                                                    )
                                                    snackbarHostState.showSnackbar(result.userNotice)
                                                }
                                            }
                                        )
                                    },
                                    onConfirmMessageSent = viewModel::confirmDirectOrderSent,
                                    onReopenWhatsApp = { message ->
                                        scope.launch {
                                            val result = ProductShareHelper.sendOrderWithImageToWhatsApp(
                                                context = context,
                                                product = product,
                                                message = message,
                                                targetNumber = targetWaNumber
                                            )
                                            snackbarHostState.showSnackbar(result.userNotice)
                                        }
                                    },
                                    targetWhatsAppDisplay = targetWaDisplay,
                                    categoryTitle = categoryTitle
                                )
                            } else {
                                LaunchedEffect(target.productId) {
                                    viewModel.popOverlay()
                                }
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
                                        else -> viewModel.openOffersList()
                                    }
                                },
                                onSendDailyOfferAlert = viewModel::sendDailyOfferAlertNow,
                                onAdminTriggerDoubleTap = {}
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
                                onSubmitOrder = viewModel::submitOrder,
                                onSendWhatsAppMessage = { message, products ->
                                    scope.launch {
                                        val result = ProductShareHelper.sendCartOrderWithImagesToWhatsApp(
                                            context = context,
                                            products = products,
                                            message = message,
                                            targetNumber = uiState.defaultWhatsAppNumber
                                        )
                                        snackbarHostState.showSnackbar(result.userNotice)
                                    }
                                },
                                onGoToOrderTracking = {
                                    viewModel.selectTab(AppTab.ACCOUNT)
                                    viewModel.openOrderTracking()
                                }
                            )
                        }

                        OverlayScreen.ProductManagement -> {
                            val adminCredentialManager = remember(context) { CredentialManager.create(context) }
                            ProductManagementScreen(
                                uiState = uiState,
                                onBack = viewModel::popOverlay,
                                onSaveProduct = { productId, cat, title, subtitle, desc, merchant, price, oldPrice, stock, art, imagePath, variants, colors, featured, best, isVisible, subId, rx, imageUrl, whatsappNumber, clearImg, clearWa, telegramFileId, onSaved ->
                                    viewModel.saveProduct(
                                        productId = productId,
                                        categoryId = cat,
                                        title = title,
                                        subtitle = subtitle,
                                        description = desc,
                                        merchant = merchant,
                                        price = price,
                                        oldPrice = oldPrice,
                                        stockQty = stock,
                                        artType = art,
                                        imagePath = imagePath,
                                        variants = variants,
                                        colors = colors,
                                        featuredOffer = featured,
                                        bestSeller = best,
                                        isVisible = isVisible,
                                        subcategoryId = subId,
                                        requiresPrescription = rx,
                                        imageUrl = imageUrl,
                                        whatsappNumber = whatsappNumber,
                                        clearImageUrl = clearImg,
                                        clearWhatsappNumber = clearWa,
                                        cloudRepository = cloudCatalogRepo,
                                        telegramFileId = telegramFileId,
                                        onSaved = onSaved
                                    )
                                },
                                onToggleVisibility = { product, visible ->
                                    viewModel.toggleProductVisibility(product, visible, cloudCatalogRepo)
                                },
                                onDeleteProduct = { id -> viewModel.deleteProduct(id, cloudCatalogRepo) },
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
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order), uiState.defaultWhatsAppNumber)
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onSaveDefaultWhatsApp = { rawNumber, onResult ->
                                    viewModel.saveDefaultWhatsAppNumber(rawNumber, cloudCatalogRepo, onResult)
                                },
                                onSaveTelegramProxyUrl = { rawUrl, onResult ->
                                    viewModel.saveTelegramProxyUrl(rawUrl, cloudCatalogRepo, onResult)
                                },
                                getIdToken = { cloudCatalogRepo?.getFreshIdToken() },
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
                                onLogoutAdmin = {
                                    signOutAdminGoogle(
                                        credentialManager = adminCredentialManager,
                                        scope = scope,
                                        onSignOutComplete = { viewModel.logoutAdminSession() }
                                    )
                                }
                            )
                        }

                        OverlayScreen.OrderTracking -> {
                            OrderTrackingScreen(
                                orders = uiState.orders,
                                onBack = viewModel::popOverlay,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onSendWhatsApp = { order ->
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order), uiState.defaultWhatsAppNumber)
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onStartShopping = { viewModel.selectTab(AppTab.HOME) }
                            )
                        }

                        OverlayScreen.PrivacyPolicy -> {
                            LegalDocumentScreen(
                                isPrivacyPolicy = true,
                                onBack = viewModel::popOverlay,
                                onAdminShieldDoubleTap = viewModel::openAdminPasswordDialog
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
                                onAdminShieldDoubleTap = {},
                                onOpenAiAssistant = viewModel::openAiAssistant,
                                onLocationClick = { viewModel.selectTab(AppTab.ACCOUNT) },
                                listState = homeListState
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
                                onQuickAdd = { viewModel.addToCart(it) },
                                listState = categoriesListState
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
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onSendOrderWhatsApp = { order ->
                                    val opened = openWhatsAppOrder(context, buildOrderWhatsAppMessage(order), uiState.defaultWhatsAppNumber)
                                    if (!opened) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("تعذر فتح واتساب على هذا الجهاز")
                                        }
                                    }
                                },
                                onOpenPrivacyPolicy = viewModel::openPrivacyPolicy,
                                onOpenTermsOfUse = viewModel::openTermsOfUse,
                                onAdminShieldDoubleTap = viewModel::openAdminPasswordDialog,
                                onDeleteAccountAndData = viewModel::deleteAllAccountData,
                                onSignOut = viewModel::signOutLocal
                            )
                        }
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
            val adminCredentialManager = remember(context) { CredentialManager.create(context) }
            AdminLoginGateDialog(
                passcodeUnlocked = uiState.adminPasscodeUnlocked,
                passcodeError = uiState.adminPasswordError,
                authState = uiState.adminAuthState,
                hasExistingSession = !cloudCatalogRepo?.currentUserUid().isNullOrBlank(),
                isCloudAvailable = cloudCatalogRepo != null,
                cloudUnavailableReason = cloudInitError,
                onDismiss = viewModel::dismissAdminPasswordDialog,
                onSubmitPasscode = { passcode ->
                    viewModel.submitAdminGatePasscode(passcode)
                },
                onSignInWithGoogle = {
                    if (cloudCatalogRepo == null) {
                        viewModel.setAdminAuthError(
                            cloudInitError ?: "خدمات Firebase السحابية غير متاحة حالياً"
                        )
                    } else {
                        viewModel.setAdminAuthenticating()
                        launchAdminGoogleSignIn(
                            context = context,
                            credentialManager = adminCredentialManager,
                            scope = scope,
                            onAuthSuccess = { uid, email, emailVerified, displayName ->
                                viewModel.authenticateAndSyncAdmin(
                                    cloudRepository = cloudCatalogRepo,
                                    uid = uid,
                                    email = email,
                                    emailVerified = emailVerified,
                                    displayName = displayName,
                                    onUnauthorized = {
                                        signOutAdminGoogle(
                                            credentialManager = adminCredentialManager,
                                            scope = scope
                                        )
                                    }
                                )
                            },
                            onAuthError = { msg -> viewModel.setAdminAuthError(msg) },
                            onAuthCancelled = { viewModel.resetAdminAuthToLocked() }
                        )
                    }
                },
                onContinueExistingSession = {
                    val repo = cloudCatalogRepo ?: return@AdminLoginGateDialog
                    val uid = repo.currentUserUid() ?: return@AdminLoginGateDialog
                    viewModel.authenticateAndSyncAdmin(
                        cloudRepository = repo,
                        uid = uid,
                        email = repo.currentUserEmail(),
                        emailVerified = repo.isCurrentUserEmailVerified(),
                        displayName = null,
                        onUnauthorized = {
                            signOutAdminGoogle(
                                credentialManager = adminCredentialManager,
                                scope = scope
                            )
                        }
                    )
                },
                onRetrySync = {
                    val repo = cloudCatalogRepo ?: return@AdminLoginGateDialog
                    viewModel.retryAdminSync(
                        cloudRepository = repo,
                        onUnauthorized = {
                            signOutAdminGoogle(
                                credentialManager = adminCredentialManager,
                                scope = scope
                            )
                        }
                    )
                },
                onSignOut = {
                    signOutAdminGoogle(
                        credentialManager = adminCredentialManager,
                        scope = scope,
                        onSignOutComplete = { viewModel.resetAdminAuthToLocked() }
                    )
                }
            )
        }
    }
}

@Composable
private fun AdminLoginGateDialog(
    passcodeUnlocked: Boolean,
    passcodeError: String?,
    authState: AdminAuthState,
    hasExistingSession: Boolean,
    isCloudAvailable: Boolean,
    cloudUnavailableReason: String?,
    onDismiss: () -> Unit,
    onSubmitPasscode: (String) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onContinueExistingSession: () -> Unit,
    onRetrySync: () -> Unit,
    onSignOut: () -> Unit
) {
    val isBusy = authState is AdminAuthState.Authenticating || authState is AdminAuthState.Syncing
    var passcodeInput by remember(passcodeUnlocked) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = BrandOrange
            )
        },
        title = {
            Text(
                text = if (!passcodeUnlocked) "التحقق من كلمة المرور" else "تسجيل الدخول",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!passcodeUnlocked) {
                    Text(
                        text = "أدخل كلمة المرور للمتابعة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = passcodeInput,
                        onValueChange = { passcodeInput = it },
                        label = { Text("كلمة المرور") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = !passcodeError.isNullOrBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )
                    if (!passcodeError.isNullOrBlank()) {
                        Text(
                            text = passcodeError,
                            color = BadgeRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("admin_password_error_text")
                        )
                    }
                } else {
                    Text(
                        text = "سجّل الدخول بحساب Google المعتمد للمتابعة وإتمام المزامنة السحابية.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    when (authState) {
                        AdminAuthState.Locked -> {
                            if (hasExistingSession) {
                                Text(
                                    text = "يوجد حساب مسجّل مسبقاً على هذا الجهاز.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandOrange
                                )
                            }
                        }
                        AdminAuthState.Authenticating -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = BrandOrange, modifier = Modifier.size(30.dp))
                                Text("جارٍ التحقق من صلاحيات الحساب...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        is AdminAuthState.Syncing -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(color = BrandOrange, modifier = Modifier.size(30.dp))
                                Text(
                                    authState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("admin_syncing_message")
                                )
                            }
                        }
                        is AdminAuthState.AuthError -> {
                            Text(
                                text = authState.message,
                                color = BadgeRed,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("admin_auth_error_text")
                            )
                        }
                        is AdminAuthState.SyncFailed -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Warning, contentDescription = null, tint = BadgeRed, modifier = Modifier.size(20.dp))
                                Text(
                                    text = authState.message,
                                    color = BadgeRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("admin_sync_failed_text")
                                )
                                Text(
                                    text = "لن تُفتح اللوحة قبل نجاح المزامنة.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        is AdminAuthState.Unlocked -> Unit
                    }

                    if (!isCloudAvailable) {
                        Text(
                            text = cloudUnavailableReason ?: "تعذر تهيئة Firebase في هذا الإصدار.",
                            color = BadgeRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("admin_firebase_unavailable_text")
                        )
                    }
                }
            }
        },
        confirmButton = {
            when {
                isBusy -> Unit
                !passcodeUnlocked -> {
                    Button(
                        onClick = { onSubmitPasscode(passcodeInput) },
                        enabled = passcodeInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.testTag("admin_password_submit_button")
                    ) {
                        Text("متابعة")
                    }
                }
                authState is AdminAuthState.SyncFailed -> {
                    Button(
                        onClick = onRetrySync,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.testTag("admin_sync_retry_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("إعادة المحاولة")
                    }
                }
                hasExistingSession && authState is AdminAuthState.Locked -> {
                    Button(
                        onClick = onContinueExistingSession,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.testTag("admin_continue_sync_button")
                    ) {
                        Text("مزامنة وفتح اللوحة")
                    }
                }
                else -> {
                    Button(
                        onClick = onSignInWithGoogle,
                        enabled = isCloudAvailable,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                        modifier = Modifier.testTag("admin_google_gate_signin_button")
                    ) {
                        Text("تسجيل الدخول بـ Google")
                    }
                }
            }
        },
        dismissButton = {
            if (!isBusy) {
                Column(horizontalAlignment = Alignment.End) {
                    if (passcodeUnlocked && hasExistingSession) {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_gate_signout_button")
                        ) {
                            Text("تغيير الحساب / خروج")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    TextButton(onClick = onDismiss) {
                        Text("إلغاء")
                    }
                }
            }
        },
        modifier = Modifier.testTag("admin_password_dialog")
    )
}
