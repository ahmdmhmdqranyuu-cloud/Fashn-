package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CatalogData
import com.example.data.model.CategoryId
import com.example.data.model.StoreSubcategory
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep

@Composable
fun AdminSubcategoriesTab(
    uiState: StoreUiState,
    onSaveSubcategory: (id: String?, categoryId: CategoryId, title: String, sortOrder: Int) -> Unit,
    onDeleteSubcategory: (String) -> Unit,
    showEditorRequest: Boolean,
    onConsumeEditorRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(CategoryId.CLOTHES) }
    var editingSub by remember { mutableStateOf<StoreSubcategory?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<StoreSubcategory?>(null) }

    if (showEditorRequest && !showDialog) {
        editingSub = null
        showDialog = true
        onConsumeEditorRequest()
    }

    val subcategories = remember(uiState.subcategories, selectedCategory) {
        uiState.subcategoriesFor(selectedCategory)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_subcategories_tab")
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CatalogData.categories, key = { it.id.key }) { cat ->
                FilterChip(
                    selected = selectedCategory == cat.id,
                    onClick = { selectedCategory = cat.id },
                    label = { Text(cat.title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                    ),
                    modifier = Modifier.testTag("admin_sub_cat_${cat.id.key}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedCategory == CategoryId.PHARMACY) {
                item(key = "pharma_note") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = com.example.ui.theme.BeigeSurfaceVariant,
                        border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.MedicalInformation, null, tint = Color(0xFF9E6B00))
                            Text(
                                text = "الأدوية التي تتطلب وصفة طبية تخضع لتفعيل خيار \"يتطلب وصفة طبية وترخيص صيدلية\" داخل محرر المنتج.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF6B4800)
                            )
                        }
                    }
                }
            }

            if (subcategories.isEmpty()) {
                item(key = "empty_subcats") {
                    EmptyStateView(
                        icon = Icons.Rounded.Category,
                        title = "لا توجد أقسام فرعية",
                        subtitle = "اضغط على زر الإضافة بالأسفل لإنشاء قسم فرعي داخل ${CatalogData.categoryById(selectedCategory).title}.",
                        actionText = "إضافة قسم فرعي",
                        onAction = {
                            editingSub = null
                            showDialog = true
                        }
                    )
                }
            } else {
                items(subcategories, key = { it.id }) { sub ->
                    val linkedCount = if (selectedCategory == CategoryId.TRANSPORT) {
                        uiState.transportServices.count { it.subcategoryId == sub.id }
                    } else {
                        uiState.managedProducts.count { it.subcategoryId == sub.id }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_subcat_row_${sub.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sub.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "الترتيب: ${sub.sortOrder} • العناصر المرتبطة: $linkedCount",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (linkedCount > 0) BrandOrangeDeep else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        editingSub = sub
                                        showDialog = true
                                    },
                                    modifier = Modifier.testTag("edit_subcat_${sub.id}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل القسم الفرعي", tint = BrandOrange)
                                }
                                IconButton(
                                    onClick = { pendingDelete = sub },
                                    modifier = Modifier.testTag("delete_subcat_${sub.id}")
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف القسم الفرعي", tint = BadgeRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val nextSort = (subcategories.maxOfOrNull { it.sortOrder } ?: -1) + 1
        SubcategoryEditorDialog(
            categoryTitle = CatalogData.categoryById(selectedCategory).title,
            initial = editingSub,
            defaultSortOrder = nextSort,
            onDismiss = { showDialog = false },
            onConfirm = { title, order ->
                onSaveSubcategory(editingSub?.id, selectedCategory, title, order)
                showDialog = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف القسم الفرعي", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف القسم الفرعي \"${target.title}\"؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSubcategory(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_subcat_button")
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun SubcategoryEditorDialog(
    categoryTitle: String,
    initial: StoreSubcategory?,
    defaultSortOrder: Int,
    onDismiss: () -> Unit,
    onConfirm: (title: String, sortOrder: Int) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var orderText by remember(initial) {
        mutableStateOf((initial?.sortOrder ?: defaultSortOrder).toString())
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "قسم فرعي جديد ($categoryTitle)" else "تعديل القسم الفرعي",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    label = { Text("اسم القسم الفرعي *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subcat_title_input")
                )
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it.filter(Char::isDigit) },
                    label = { Text("ترتيب العرض") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = title.trim()
                    if (trimmed.isEmpty()) {
                        error = "يرجى إدخال اسم القسم الفرعي"
                        return@Button
                    }
                    onConfirm(trimmed, orderText.toIntOrNull() ?: defaultSortOrder)
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier.testTag("subcat_save_button")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
