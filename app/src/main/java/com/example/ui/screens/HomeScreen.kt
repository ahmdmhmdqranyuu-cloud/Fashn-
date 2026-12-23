package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.PromoBanner
import com.example.ui.StoreUiState
import com.example.ui.components.BrandHeader
import com.example.ui.components.CategoryCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.PromoBannerCarousel
import com.example.ui.components.SearchAndFilterBar
import com.example.ui.components.SectionHeader

@Composable
fun HomeScreen(
    uiState: StoreUiState,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onCartClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onBannerClick: (PromoBanner) -> Unit,
    onCategoryClick: (CategoryId?) -> Unit,
    onOffersClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredOffers = uiState.allProducts.filter { it.isFeaturedOffer }
    val bestSellers = uiState.allProducts.filter { it.isBestSeller }
    val categoryRows = CatalogData.categories.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            BrandHeader(
                cartCount = uiState.cartItemCount,
                hasUnreadNotifications = uiState.hasUnreadNotifications,
                onCartClick = onCartClick,
                onNotificationsClick = onNotificationsClick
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
            item(key = "promo_carousel") {
                Spacer(modifier = Modifier.height(2.dp))
                PromoBannerCarousel(
                    banners = CatalogData.banners,
                    onBannerClick = onBannerClick
                )
            }

            item(key = "categories_header") {
                Spacer(modifier = Modifier.height(2.dp))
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { category ->
                        CategoryCard(
                            category = category,
                            onClick = { onCategoryClick(category.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item(key = "offers_header") {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(
                    title = stringResource(R.string.section_offers),
                    actionLabel = stringResource(R.string.view_all),
                    onActionClick = onOffersClick
                )
            }

            item(key = "offers_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredOffers, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in uiState.favoriteIds,
                            onProductClick = { onProductClick(product.id) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.width(166.dp)
                        )
                    }
                }
            }

            item(key = "best_sellers_header") {
                Spacer(modifier = Modifier.height(4.dp))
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
