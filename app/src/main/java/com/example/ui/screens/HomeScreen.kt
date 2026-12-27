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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.ActiveDiscountBanner
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.ui.StoreUiState
import com.example.ui.components.BrandHeader
import com.example.ui.components.DiscountBannerCarousel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.HomeCategoryTile
import com.example.ui.components.ProductCard
import com.example.ui.components.SearchAndFilterBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BeigeBorder
import com.example.ui.theme.BeigeLipTeal
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BeigeSurface
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.BrandTealBright
import com.example.ui.theme.BrandTealDeep

private data class MockupCategorySlot(
    val id: CategoryId,
    val shortLabel: String? = null
)

// Exact 4x5 (20 categories) RTL order from the user's reference Home screen image
private val ExactMockupGridSlots: List<MockupCategorySlot> = listOf(
    // Row 1 (Right -> Left in RTL)
    MockupCategorySlot(CategoryId.FOOD, "أكل وشرب"),
    MockupCategorySlot(CategoryId.PHARMACY, "أدوية"),
    MockupCategorySlot(CategoryId.MOBILE_ACCESSORIES, "إكسسوارات محمول"),
    MockupCategorySlot(CategoryId.CLOTHES, "ملابس"),
    // Row 2
    MockupCategorySlot(CategoryId.PERFUMES, "عطور وإكسسوار"),
    MockupCategorySlot(CategoryId.HOME_APPLIANCES, "أجهزة منزلية"),
    MockupCategorySlot(CategoryId.DETERGENTS, "منظفات"),
    MockupCategorySlot(CategoryId.HERBS_SPICES, "عطارة"),
    // Row 3
    MockupCategorySlot(CategoryId.FRUITS_VEG, "خضار وفاكهة"),
    MockupCategorySlot(CategoryId.MEAT_POULTRY, "لحوم ودواجن"),
    MockupCategorySlot(CategoryId.BAKERY_SWEETS, "مخبوزات وحلويات"),
    MockupCategorySlot(CategoryId.TOYS_GIFTS, "ألعاب وهدايا"),
    // Row 4
    MockupCategorySlot(CategoryId.STATIONERY, "مكتبة وأدوات مدرسية"),
    MockupCategorySlot(CategoryId.BABY_SUPPLIES, "مستحضرات أطفال"),
    MockupCategorySlot(CategoryId.PLUMBING_ELECTRICAL, "سباكة وكهرباء"),
    MockupCategorySlot(CategoryId.AGRICULTURE, "زراعة وأسمدة"),
    // Row 5
    MockupCategorySlot(CategoryId.TRANSPORT, "مواصلات"),
    MockupCategorySlot(CategoryId.DELIVERY_SHIPPING, "توصيل وشحن"),
    MockupCategorySlot(CategoryId.REAL_ESTATE, "عقارات"),
    MockupCategorySlot(CategoryId.MAINTENANCE, "خدمات وصيانة")
)

@Composable
fun HomeScreen(
    uiState: StoreUiState,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onDiscountBannerClick: (ActiveDiscountBanner) -> Unit,
    onCategoryClick: (CategoryId?) -> Unit,
    onOffersClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onAdminShieldDoubleTap: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    modifier: Modifier = Modifier,
    onLocationClick: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val featuredOffers = remember(uiState.allProducts) {
        uiState.allProducts.filter { it.isFeaturedOffer }
    }
    val bestSellerPairs = remember(uiState.allProducts) {
        uiState.allProducts.filter { it.isBestSeller }.chunked(2)
    }
    val searchResults = remember(
        uiState.allProducts,
        uiState.searchQuery,
        uiState.selectedCategory,
        uiState.selectedSubcategoryId,
        uiState.selectedSizes,
        uiState.selectedColors,
        uiState.minPrice,
        uiState.maxPrice,
        uiState.offersOnlyFilter,
        uiState.sortOption
    ) {
        if (uiState.searchQuery.isNotBlank()) uiState.filteredProducts else emptyList()
    }
    val searchResultPairs = remember(searchResults) {
        searchResults.chunked(2)
    }
    val categoriesById = remember { CatalogData.categories.associateBy { it.id } }
    val gridRows = remember { ExactMockupGridSlots.chunked(4) }

    val shortLocation = remember(uiState.deliveryAddress) {
        uiState.deliveryAddress
            .substringBefore("-")
            .substringBefore("،")
            .trim()
            .ifBlank { "الفشن" }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Exact orange wave hero header + overlapping cream search capsule
        item(key = "header_with_search") {
            Box(modifier = Modifier.fillMaxWidth()) {
                BrandHeader(
                    cartCount = uiState.cartItemCount,
                    hasUnreadNotifications = uiState.hasUnreadNotifications,
                    unreadNotificationsCount = uiState.unreadNotificationsCount,
                    deliveryLocationLabel = shortLocation,
                    onCartClick = onCartClick,
                    onNotificationsClick = onNotificationsClick,
                    onAdminShieldDoubleTap = onAdminShieldDoubleTap,
                    onLocationClick = onLocationClick,
                    modifier = Modifier.padding(bottom = 22.dp)
                )

                SearchAndFilterBar(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchChange,
                    onFilterClick = onFilterClick,
                    onSearchAction = {
                        if (uiState.searchQuery.isNotBlank()) onCategoryClick(null)
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        if (uiState.searchQuery.isNotBlank()) {
            item(key = "search_results_header", contentType = "section_header") {
                SectionHeader(
                    title = "نتائج البحث (${searchResults.size})",
                    actionLabel = "مسح",
                    onActionClick = { onSearchChange("") }
                )
            }
            if (searchResults.isEmpty()) {
                item(key = "search_empty", contentType = "empty_state") {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.empty_search_title),
                        subtitle = stringResource(R.string.empty_search_subtitle),
                        actionText = "عرض كل الأقسام",
                        onAction = {
                            onSearchChange("")
                            onCategoryClick(null)
                        }
                    )
                }
            } else {
                items(
                    items = searchResultPairs,
                    key = { row -> "sr_" + row.joinToString("_") { it.id } },
                    contentType = { "product_pair" }
                ) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { product ->
                            ProductCard(
                                product = product,
                                isFavorite = product.id in uiState.favoriteIds,
                                onProductClick = { onProductClick(product.id) },
                                onToggleFavorite = { onToggleFavorite(product.id) },
                                onQuickAdd = { onQuickAdd(product) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            if (uiState.activeDiscountBanners.isNotEmpty()) {
                item(key = "promo_carousel") {
                    DiscountBannerCarousel(
                        activeBanners = uiState.activeDiscountBanners,
                        onBannerClick = onDiscountBannerClick
                    )
                }
            }

            item(key = "categories_header") {
                SectionHeader(
                    title = stringResource(R.string.section_categories),
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = { onCategoryClick(null) }
                )
            }

            // Exact 4x5 (20 real categories) grid matching the uploaded reference screen
            items(
                items = gridRows,
                key = { row -> "grid_" + row.joinToString("_") { it.id.key } },
                contentType = { "category_row" }
            ) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    row.forEach { slot ->
                        val category = categoriesById[slot.id]
                        if (category != null) {
                            HomeCategoryTile(
                                category = category,
                                labelOverride = slot.shortLabel,
                                onClick = { onCategoryClick(category.id) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                    repeat(4 - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "offers_header") {
                SectionHeader(
                    title = stringResource(R.string.section_offers),
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = onOffersClick
                )
            }

            item(key = "offers_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = featuredOffers,
                        key = { it.id },
                        contentType = { "offer_product_card" }
                    ) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteIds,
                            onProductClick = { onProductClick(product.id) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.width(156.dp)
                        )
                    }
                }
            }

            item(key = "ai_assistant_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 3.dp)
                        .padding(bottom = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(y = 3.dp)
                            .background(BeigeLipTeal, RoundedCornerShape(20.dp))
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = BeigeSurface,
                        border = BorderStroke(2.5.dp, BeigeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAiAssistant)
                            .testTag("home_ai_assistant_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            BrandTeal.copy(alpha = 0.14f),
                                            BeigeSurface
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, BeigeBorder),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(listOf(BrandTealBright, BrandTeal))
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "المساعد الذكي",
                                        tint = BeigeOnAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "المساعد الذكي للتسوق",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandTealDeep,
                                    maxLines = 1
                                )
                                Text(
                                    text = "اقتراحات ذكية لأفضل العروض والمنتجات حسب ميزانيتك",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = BrandTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item(key = "best_sellers_header") {
                SectionHeader(
                    title = "الأكثر مبيعاً في الفشن",
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = { onCategoryClick(null) }
                )
            }

            items(
                items = bestSellerPairs,
                key = { row -> "bs_" + row.joinToString("_") { it.id } },
                contentType = { "product_pair" }
            ) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteIds,
                            onProductClick = { onProductClick(product.id) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item(key = "footer_note") {
                Text(
                    text = "الفشن ماركت • توصيل سريع داخل مدينة الفشن والقرى المجاورة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
