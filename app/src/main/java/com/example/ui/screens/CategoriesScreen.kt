package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductCard
import com.example.ui.components.SearchAndFilterBar
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrandOrange

@Composable
fun CategoriesScreen(
    uiState: StoreUiState,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSelectCategory: (CategoryId?) -> Unit,
    onToggleOffersOnly: (Boolean) -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val products = uiState.filteredProducts
    val activeTitle = uiState.selectedCategory?.let { CatalogData.categoryById(it).title } ?: "جميع المنتجات"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "cat_title") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "التصنيفات والأقسام",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "اختر القسم المناسب وتصفح المنتجات بسهولة",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item(key = "cat_search") {
            SearchAndFilterBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchChange,
                onFilterClick = onFilterClick
            )
        }

        item(key = "cat_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "all") {
                    FilterChip(
                        selected = uiState.selectedCategory == null && !uiState.offersOnlyFilter,
                        onClick = {
                            onSelectCategory(null)
                            onToggleOffersOnly(false)
                        },
                        label = {
                            Text(
                                text = "الكل",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.selectedCategory == null && !uiState.offersOnlyFilter,
                            borderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("chip_cat_all")
                    )
                }

                item(key = "offers_chip") {
                    FilterChip(
                        selected = uiState.offersOnlyFilter,
                        onClick = { onToggleOffersOnly(!uiState.offersOnlyFilter) },
                        label = {
                            Text(
                                text = "خصومات",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = if (uiState.offersOnlyFilter) Color.White else BrandOrange
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.offersOnlyFilter,
                            borderColor = BrandOrange.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.testTag("chip_offers_only")
                    )
                }

                items(CatalogData.categories, key = { it.id.key }) { cat ->
                    val selected = uiState.selectedCategory == cat.id
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(cat.id) },
                        label = {
                            Text(
                                text = cat.title,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.testTag("chip_cat_${cat.id.key}")
                    )
                }
            }
        }

        item(key = "results_header") {
            val actionLabel = if (uiState.activeFilterCount > 0) {
                "تصفية (${uiState.activeFilterCount})"
            } else {
                uiState.sortOption.label
            }
            SectionHeader(
                title = "$activeTitle (${products.size})",
                actionLabel = actionLabel,
                onActionClick = onFilterClick
            )
        }

        if (products.isEmpty()) {
            item(key = "empty_products") {
                EmptyStateView(
                    icon = Icons.Rounded.SearchOff,
                    title = stringResource(R.string.empty_search_title),
                    subtitle = stringResource(R.string.empty_search_subtitle),
                    actionText = "عرض جميع المنتجات",
                    onAction = {
                        onSearchChange("")
                        onSelectCategory(null)
                        onToggleOffersOnly(false)
                    }
                )
            }
        } else {
            items(products.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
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

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}
