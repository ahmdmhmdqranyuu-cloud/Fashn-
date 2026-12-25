package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.SortOption
import com.example.ui.StoreUiState
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdvancedFilterSheet(
    uiState: StoreUiState,
    onDismiss: () -> Unit,
    onSelectCategory: (CategoryId?) -> Unit,
    onToggleSize: (String) -> Unit,
    onToggleColor: (String) -> Unit,
    onPriceRangeChange: (Float, Float) -> Unit,
    onToggleOffersOnly: (Boolean) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onResetAll: () -> Unit,
    onApply: () -> Unit
) {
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
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + Reset button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "تصفية وبحث متقدم",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(
                    onClick = onResetAll,
                    modifier = Modifier.testTag("filter_reset_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                    Text("إعادة ضبط", color = BrandOrange, fontWeight = FontWeight.Bold)
                }
            }

            // 1. Category Filter
            Text("القسم / الفئة", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedCategory == null,
                    onClick = { onSelectCategory(null) },
                    label = { Text("الكل", fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                    )
                )
                CatalogData.categories.forEach { cat ->
                    val sel = uiState.selectedCategory == cat.id
                    FilterChip(
                        selected = sel,
                        onClick = { onSelectCategory(cat.id) },
                        label = { Text(cat.title, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        ),
                        modifier = Modifier.testTag("filter_cat_${cat.id.key}")
                    )
                }
            }

            // 2. Clothing Size Filter
            Text("المقاس (ملابس وأحذية)", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogData.availableSizes.forEach { size ->
                    val sel = size in uiState.selectedSizes
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) BrandOrange else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.dp,
                            if (sel) BrandOrange else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleSize(size) }
                            .testTag("filter_size_$size")
                    ) {
                        Text(
                            text = size,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) com.example.ui.theme.BeigeOnAccent else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // 3. Color Swatch Filter (only when viewing all categories or a category that supports colors)
            if (uiState.selectedCategory == null || uiState.selectedCategory.supportsColorSelection) {
            Text("اللون", style = MaterialTheme.typography.titleMedium)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogData.availableColors.forEach { (name, color) ->
                    val sel = name in uiState.selectedColors
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (sel) BrandOrange.copy(alpha = 0.14f) else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            1.2.dp,
                            if (sel) BrandOrange else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onToggleColor(name) }
                            .testTag("filter_color_$name")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        1.dp,
                                        Color.Black.copy(alpha = 0.16f),
                                        CircleShape
                                    )
                            ) {
                                if (sel) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        null,
                                        tint = if (name == "أبيض" || name == "بيج" || name == "فضي") Color.Black else com.example.ui.theme.BeigeOnAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            }

            // 4. Price Range Slider + Quick Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("نطاق السعر", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${formatEgp(uiState.minPrice.toDouble())} — ${formatEgp(uiState.maxPrice.toDouble())}",
                    style = MaterialTheme.typography.labelLarge,
                    color = BrandOrangeDeep
                )
            }
            RangeSlider(
                value = uiState.minPrice..uiState.maxPrice,
                onValueChange = { range -> onPriceRangeChange(range.start, range.endInclusive) },
                valueRange = 0f..25000f,
                colors = SliderDefaults.colors(
                    thumbColor = BrandOrange,
                    activeTrackColor = BrandOrange,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.testTag("filter_price_slider")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PricePresetChip("أقل من 300 ج.م", uiState.minPrice == 0f && uiState.maxPrice == 300f) {
                    onPriceRangeChange(0f, 300f)
                }
                PricePresetChip("300 - 700 ج.م", uiState.minPrice == 300f && uiState.maxPrice == 700f) {
                    onPriceRangeChange(300f, 700f)
                }
                PricePresetChip("700 - 2000 ج.م", uiState.minPrice == 700f && uiState.maxPrice == 2000f) {
                    onPriceRangeChange(700f, 2000f)
                }
                PricePresetChip("أكثر من 1000 ج.م", uiState.minPrice == 1000f && uiState.maxPrice == 25000f) {
                    onPriceRangeChange(1000f, 25000f)
                }
            }

            // 5. Offers Only Toggle
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onToggleOffersOnly(!uiState.offersOnlyFilter) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = uiState.offersOnlyFilter,
                        onCheckedChange = onToggleOffersOnly,
                        colors = CheckboxDefaults.colors(checkedColor = BrandOrange)
                    )
                    Text(
                        text = "عرض المنتجات التي عليها خصم فقط",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 6. Sort Order
            Text("الترتيب حسب", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SortOption.entries.forEach { option ->
                    val sel = uiState.sortOption == option
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (sel) BrandOrange else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectSort(option) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            RadioButton(
                                selected = sel,
                                onClick = { onSelectSort(option) },
                                colors = RadioButtonDefaults.colors(selectedColor = BrandOrange)
                            )
                            Text(option.label, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Apply CTA showing live match count
            Button(
                onClick = onApply,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("filter_apply_button")
            ) {
                Text(
                    text = "عرض ${uiState.filteredProducts.size} منتج",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.5.sp)
                )
            }
        }
    }
}

@Composable
private fun PricePresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BrandOrange else MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, if (selected) BrandOrange else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) com.example.ui.theme.BeigeOnAccent else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
