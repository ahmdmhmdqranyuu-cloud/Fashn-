package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductArtwork
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen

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
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean,
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showEditor by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingProduct = null
                    showEditor = true
                },
                containerColor = BrandOrange,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_product_fab")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة منتج جديد")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة منتج", fontWeight = FontWeight.Bold)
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
                IconButton(onClick = onBack, modifier = Modifier.testTag("manage_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("إدارة المنتجات", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "أضف وعدّل منتجاتك السحابية في متجر الفشن",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(Icons.Rounded.CloudDone, null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Text(
                            "${uiState.managedProducts.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen
                        )
                    }
                }
            }

            // Summary KPI Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiPill("منتجاتك السحابية", uiState.managedProducts.size.toString(), Modifier.weight(1f))
                KpiPill("الكتالوج الأساسي", CatalogData.products.size.toString(), Modifier.weight(1f))
                KpiPill("بها خصومات", uiState.allProducts.count { it.discountPercent != null }.toString(), Modifier.weight(1f))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (uiState.managedProducts.isEmpty()) {
                    item(key = "empty_managed") {
                        EmptyStateView(
                            icon = Icons.Rounded.Inventory2,
                            title = "لا توجد منتجات مضافة بعد",
                            subtitle = "اضغط على زر \"إضافة منتج\" بالأسفل لإضافة منتجاتك بمقاساتها وألوانها ومزامنتها تلقائياً مع Firebase.",
                            actionText = "إضافة أول منتج",
                            onAction = {
                                editingProduct = null
                                showEditor = true
                            }
                        )
                    }
                } else {
                    items(uiState.managedProducts, key = { it.id }) { prod ->
                        ManagedProductRow(
                            product = prod,
                            onEdit = {
                                editingProduct = prod
                                showEditor = true
                            },
                            onDelete = { onDeleteProduct(prod.id) }
                        )
                    }
                }
            }
        }
    }

    if (showEditor) {
        ProductEditorSheet(
            initial = editingProduct,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showEditor = false },
            onSave = { cat, title, subtitle, desc, merchant, price, oldPrice, stock, art, variants, colors, featured, best ->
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
                    variants,
                    colors,
                    featured,
                    best
                ) {
                    showEditor = false
                }
            }
        )
    }
}

@Composable
private fun KpiPill(label: String, value: String, modifier: Modifier = Modifier) {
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
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = BrandOrangeDeep)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun ManagedProductRow(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cat = CatalogData.categoryById(product.categoryId)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(cat.gradientStart)
            ) {
                ProductArtwork(product.artType, product.title)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${cat.title} • مخزون: ${product.stockQty}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (product.colors.isNotEmpty() || product.variants.isNotEmpty()) {
                    Text(
                        listOf(
                            product.variants.take(3).joinToString("/"),
                            product.colors.take(3).joinToString("، ")
                        ).filter { it.isNotEmpty() }.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = cat.accentTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
    initial: Product?,
    isSubmitting: Boolean,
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
        variants: List<String>,
        colors: List<String>,
        featuredOffer: Boolean,
        bestSeller: Boolean
    ) -> Unit
) {
    var categoryId by remember(initial) { mutableStateOf(initial?.categoryId ?: CategoryId.CLOTHES) }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var subtitle by remember(initial) { mutableStateOf(initial?.subtitle ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var merchant by remember(initial) { mutableStateOf(initial?.merchant ?: "متجر الفشن") }
    var priceText by remember(initial) { mutableStateOf(initial?.price?.toInt()?.toString() ?: "") }
    var oldPriceText by remember(initial) { mutableStateOf(initial?.oldPrice?.toInt()?.toString() ?: "") }
    var stockText by remember(initial) { mutableStateOf(initial?.stockQty?.toString() ?: "15") }
    var selectedSizes by remember(initial) {
        mutableStateOf(initial?.variants?.toSet() ?: setOf("M", "L", "XL"))
    }
    var selectedColors by remember(initial) {
        mutableStateOf(initial?.colors?.toSet() ?: setOf("برتقالي", "أسود"))
    }
    var featuredOffer by remember(initial) { mutableStateOf(initial?.isFeaturedOffer ?: false) }
    var bestSeller by remember(initial) { mutableStateOf(initial?.isBestSeller ?: false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val defaultArtForCategory = when (categoryId) {
        CategoryId.PHARMACY -> ProductArtType.PHARMACY_VITAMINS
        CategoryId.FOOD -> ProductArtType.FOOD_BURGER
        CategoryId.CLOTHES -> ProductArtType.CLOTHES_TSHIRT
        CategoryId.MOBILE_ACCESSORIES -> ProductArtType.MOBILE_EARBUDS
        CategoryId.HOME_APPLIANCES -> ProductArtType.APPLIANCE_MICROWAVE
        CategoryId.PERFUMES -> ProductArtType.PERFUME_AMBER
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

            Text("القسم", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CatalogData.categories, key = { it.id.key }) { cat ->
                    FilterChip(
                        selected = categoryId == cat.id,
                        onClick = { categoryId = cat.id },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = Color.White
                        )
                    )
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
                label = { Text("تفاصيل المنتج") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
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
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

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

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = featuredOffer,
                    onCheckedChange = { featuredOffer = it },
                    colors = CheckboxDefaults.colors(checkedColor = BrandOrange)
                )
                Text("عرض في عروض اليوم", style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.width(8.dp))
                Checkbox(
                    checked = bestSeller,
                    onCheckedChange = { bestSeller = it },
                    colors = CheckboxDefaults.colors(checkedColor = BrandOrange)
                )
                Text("الأكثر مبيعاً", style = MaterialTheme.typography.bodyMedium)
            }

            formError?.let {
                Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    if (title.trim().isEmpty()) {
                        formError = "يرجى إدخال اسم المنتج"
                        return@Button
                    }
                    if (price == null || price <= 0.0) {
                        formError = "يرجى إدخال سعر صحيح أكبر من صفر"
                        return@Button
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
                        selectedSizes.toList(),
                        selectedColors.toList(),
                        featuredOffer,
                        bestSeller
                    )
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("editor_save_button")
            ) {
                Text(
                    text = if (initial == null) "حفظ ونشر المنتج" else "حفظ التعديلات",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
