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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.ActiveDiscountBanner
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.ui.StoreUiState
import com.example.ui.components.BrandHeader
import com.example.ui.components.CategoryCard
import com.example.ui.components.DiscountBannerCarousel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.SearchAndFilterBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeBright
import com.example.ui.theme.BrandOrangeDeep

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
    modifier: Modifier = Modifier
) {
    val featuredOffers = uiState.allProducts.filter { it.isFeaturedOffer }
    val bestSellers = uiState.allProducts.filter { it.isBestSeller }
    val categoryRows = CatalogData.categories.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item(key = "header") {
            BrandHeader(
                cartCount = uiState.cartItemCount,
                hasUnreadNotifications = uiState.hasUnreadNotifications,
                onCartClick = onCartClick,
                onNotificationsClick = onNotificationsClick,
                onAdminShieldDoubleTap = onAdminShieldDoubleTap
            )
        }

        item(key = "search_bar") {
            SearchAndFilterBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                onFilterClick = onFilterClick,
                onSearchAction = {
                    if (uiState.searchQuery.isNotBlank()) onCategoryClick(null)
                }
            )
        }

        if (uiState.searchQuery.isNotBlank()) {
            val results = uiState.filteredProducts
            item(key = "search_results_header") {
                SectionHeader(
                    title = "نتائج البحث (${results.size})",
                    actionLabel = "مسح",
                    onActionClick = { onSearchChange("") }
                )
            }
            if (results.isEmpty()) {
                item(key = "search_empty") {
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
                items(results.chunked(2)) { pair ->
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

            item(key = "ai_assistant_card") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenAiAssistant)
                        .testTag("home_ai_assistant_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        BrandOrange.copy(alpha = 0.12f),
                                        BrandOrangeBright.copy(alpha = 0.04f)
                                    )
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(listOf(BrandOrangeDeep, BrandOrangeBright))
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "المساعد الذكي",
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "المساعد الذكي للتسوق",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = BrandOrangeDeep,
                                maxLines = 1
                            )
                            Text(
                                text = "اقتراحات ذكية لأفضل المنتجات والعروض حسب ميزانيتك",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = BrandOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item(key = "categories_header") {
                SectionHeader(
                    title = stringResource(R.string.section_categories),
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = { onCategoryClick(null) }
                )
            }

            items(categoryRows, key = { row -> row.joinToString("_") { it.id.key } }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { category ->
                        CategoryCard(
                            category = category,
                            onClick = { onCategoryClick(category.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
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
                    items(featuredOffers, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteIds,
                            onProductClick = { onProductClick(product.id) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.width(154.dp)
                        )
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

            items(bestSellers.chunked(2), key = { row -> "bs_" + row.joinToString("_") { it.id } }) { pair ->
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
                    text = "متجر الفشن • توصيل سريع داخل مدينة الفشن والقرى المجاورة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
