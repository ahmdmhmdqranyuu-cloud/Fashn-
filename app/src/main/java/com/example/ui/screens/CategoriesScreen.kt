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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.ui.components.TransportServiceCard
import com.example.ui.theme.BrandOrange

@Composable
fun CategoriesScreen(
    uiState: StoreUiState,
    onSearchChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSelectCategory: (CategoryId?) -> Unit,
    onSelectSubcategory: (String?) -> Unit,
    onToggleOffersOnly: (Boolean) -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState()
) {
    val products = remember(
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
    ) { uiState.filteredProducts }
    val productPairs = remember(products) { products.chunked(2) }
    val activeTitle = remember(uiState.selectedCategory) {
        uiState.selectedCategory?.let { CatalogData.categoryById(it).title } ?: "جميع المنتجات"
    }

    LazyColumn(
        state = listState,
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
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent,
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
                                tint = if (uiState.offersOnlyFilter) com.example.ui.theme.BeigeOnAccent else BrandOrange
                            )
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent,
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
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent,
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

        val selectedCat = uiState.selectedCategory
        val categorySubcategories = selectedCat?.let { uiState.subcategoriesFor(it) }.orEmpty()
        if (selectedCat != null && categorySubcategories.isNotEmpty()) {
            item(key = "subcat_chips") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("subcategory_chips_row")
                ) {
                    item(key = "sub_all") {
                        val isAll = uiState.selectedSubcategoryId == null
                        FilterChip(
                            selected = isAll,
                            onClick = { onSelectSubcategory(null) },
                            label = { Text("الكل في ${CatalogData.categoryById(selectedCat).title}", fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(18.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange.copy(alpha = 0.16f),
                                selectedLabelColor = BrandOrange,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isAll,
                                borderColor = if (isAll) BrandOrange else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("chip_subcat_all")
                        )
                    }
                    items(categorySubcategories, key = { it.id }) { sub ->
                        val isSelected = uiState.selectedSubcategoryId == sub.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectSubcategory(if (isSelected) null else sub.id) },
                            label = { Text(sub.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(18.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange.copy(alpha = 0.16f),
                                selectedLabelColor = BrandOrange,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) BrandOrange else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("chip_subcat_${sub.id}")
                        )
                    }
                }
            }
        }

        if (selectedCat == CategoryId.PHARMACY) {
            item(key = "pharmacy_compliance_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = com.example.ui.theme.BeigeSurfaceVariant,
                    border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("pharmacy_compliance_notice")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MedicalInformation,
                            contentDescription = null,
                            tint = Color(0xFF9E6B00)
                        )
                        Text(
                            text = "تنبيه تنظيمي: الأدوية التي تتطلب وصفة طبية تخضع للتحقق من الترخيص والوصفة المعتمدة ولا تُباع مباشرة دون مراجعة الصيدلية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF6B4800)
                        )
                    }
                }
            }
        }

        if (selectedCat == CategoryId.TRANSPORT) {
            val q = uiState.searchQuery.trim()
            val services = uiState.transportServices.filter { srv ->
                val subOk = uiState.selectedSubcategoryId == null || srv.subcategoryId == uiState.selectedSubcategoryId
                val qOk = q.isEmpty() ||
                    srv.providerName.contains(q, ignoreCase = true) ||
                    srv.route.contains(q, ignoreCase = true) ||
                    srv.vehicleType.contains(q, ignoreCase = true)
                subOk && qOk
            }
            item(key = "transport_header") {
                SectionHeader(
                    title = "خدمات وخطوط المواصلات (${services.size})",
                    actionLabel = null
                )
            }
            if (services.isEmpty()) {
                item(key = "empty_transport") {
                    EmptyStateView(
                        icon = Icons.Rounded.DirectionsBus,
                        title = "لا توجد خطوط مطابقة",
                        subtitle = "جرّب اختيار تصنيف فرعي آخر أو تواصل مع منسّق المواصلات من لوحة الإدارة.",
                        actionText = "عرض كل الخطوط",
                        onAction = {
                            onSelectSubcategory(null)
                            onSearchChange("")
                        }
                    )
                }
            } else {
                items(services, key = { it.id }) { srv ->
                    TransportServiceCard(
                        service = srv,
                        subcategoryTitle = uiState.subcategoryById(srv.subcategoryId)?.title,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            item(key = "results_header") {
                val subLabel = uiState.subcategoryById(uiState.selectedSubcategoryId)?.title
                val headerTitle = if (subLabel != null) "$activeTitle • $subLabel (${products.size})" else "$activeTitle (${products.size})"
                val actionLabel = if (uiState.activeFilterCount > 0) {
                    "تصفية (${uiState.activeFilterCount})"
                } else {
                    uiState.sortOption.label
                }
                SectionHeader(
                    title = headerTitle,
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
                items(
                    items = productPairs,
                    key = { row -> row.joinToString("_") { it.id } },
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
        }

        item { Spacer(modifier = Modifier.height(6.dp)) }
    }
}
