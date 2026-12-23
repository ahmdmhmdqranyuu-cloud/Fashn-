package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.cloud.FirestoreRepository
import com.example.data.model.AppTab
import com.example.data.model.OverlayScreen
import com.example.ui.StoreViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutFromFirebase
import com.example.ui.components.AdvancedFilterSheet
import com.example.ui.components.StoreBottomBar
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OffersListScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductManagementScreen
import com.example.ui.theme.AlfashnStoreTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    AuthGatedRoot()
                }
            }
        }
    }
}

@Composable
private fun AuthGatedRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val viewModel: StoreViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        StoreViewModel(
                            firestoreRepository = FirestoreRepository(db, auth),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: ""
                        )
                    }
                }
            )
            AlfashnStoreApp(
                viewModel = viewModel,
                userDisplayName = user.displayName ?: "",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
fun AlfashnStoreApp(
    viewModel: StoreViewModel,
    userDisplayName: String,
    userEmail: String
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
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
                                    onBack = viewModel::popOverlay,
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                                    onAddToCart = { variant, color, qty ->
                                        viewModel.addToCart(product, variant, color, qty)
                                    }
                                )
                            } else {
                                viewModel.popOverlay()
                            }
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
                                notifications = uiState.notifications,
                                onBack = viewModel::popOverlay,
                                onMarkAllRead = viewModel::markAllNotificationsRead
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
                                onGoToOrders = { viewModel.selectTab(AppTab.ACCOUNT) }
                            )
                        }

                        OverlayScreen.ProductManagement -> {
                            ProductManagementScreen(
                                uiState = uiState,
                                onBack = viewModel::popOverlay,
                                onSaveProduct = viewModel::saveProduct,
                                onDeleteProduct = viewModel::deleteProduct
                            )
                        }

                        AppTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterClick = { viewModel.toggleFilterSheet(true) },
                                onCartClick = { viewModel.selectTab(AppTab.CART) },
                                onNotificationsClick = viewModel::openNotifications,
                                onBannerClick = { banner ->
                                    if (banner.targetCategory != null) {
                                        viewModel.openCategory(banner.targetCategory)
                                    } else {
                                        viewModel.openOffersList()
                                    }
                                },
                                onCategoryClick = viewModel::openCategory,
                                onOffersClick = viewModel::openOffersList,
                                onProductClick = viewModel::openProductDetail,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onQuickAdd = { viewModel.addToCart(it) }
                            )
                        }

                        AppTab.CATEGORIES -> {
                            CategoriesScreen(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterClick = { viewModel.toggleFilterSheet(true) },
                                onSelectCategory = { viewModel.openCategory(it) },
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
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                uiState = uiState,
                                onToggleDarkTheme = viewModel::toggleDarkTheme,
                                onOpenNotifications = viewModel::openNotifications,
                                onOpenFavorites = { viewModel.selectTab(AppTab.FAVORITES) },
                                onOpenProductManagement = viewModel::openProductManagement,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onSignOut = {
                                    signOutFromFirebase(credentialManager, scope)
                                }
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
    }
}
