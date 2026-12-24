package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CategoryId
import com.example.data.model.StoreSubcategory
import com.example.data.model.TransportService
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.formatEgp
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.STORE_WHATSAPP_NUMBER
import java.util.UUID

@Composable
fun AdminTransportTab(
    uiState: StoreUiState,
    onSaveService: (TransportService) -> Unit,
    onDeleteService: (String) -> Unit,
    showEditorRequest: Boolean,
    onConsumeEditorRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val transportSubs = remember(uiState.subcategories) {
        uiState.subcategoriesFor(CategoryId.TRANSPORT)
    }
    var selectedSubFilter by remember { mutableStateOf<String?>(null) }
    var editingService by remember { mutableStateOf<TransportService?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<TransportService?>(null) }

    if (showEditorRequest && !showSheet) {
        editingService = null
        showSheet = true
        onConsumeEditorRequest()
    }

    val filteredServices = remember(uiState.transportServices, selectedSubFilter) {
        uiState.transportServices.filter { selectedSubFilter == null || it.subcategoryId == selectedSubFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_transport_tab")
    ) {
        if (transportSubs.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "tr_all") {
                    FilterChip(
                        selected = selectedSubFilter == null,
                        onClick = { selectedSubFilter = null },
                        label = { Text("الكل") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
                items(transportSubs, key = { it.id }) { sub ->
                    FilterChip(
                        selected = selectedSubFilter == sub.id,
                        onClick = { selectedSubFilter = if (selectedSubFilter == sub.id) null else sub.id },
                        label = { Text(sub.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "service_notice") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFE0F2FE),
                    border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, null, tint = Color(0xFF0369A1))
                        Text(
                            text = "قسم المواصلات يعمل بنظام الخدمات (خط سير وسعر رحلة وحجز واتساب واتصال) وليس كمنتجات سلة تقليدية.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0C4A6E)
                        )
                    }
                }
            }

            if (filteredServices.isEmpty()) {
                item(key = "empty_transport_admin") {
                    EmptyStateView(
                        icon = Icons.Rounded.DirectionsBus,
                        title = "لا توجد خدمات مواصلات",
                        subtitle = "أضف خط سير أو سائق أو خدمة توصيل جديدة لتظهر فوراً في قسم المواصلات.",
                        actionText = "إضافة خدمة",
                        onAction = {
                            editingService = null
                            showSheet = true
                        }
                    )
                }
            } else {
                items(filteredServices, key = { it.id }) { srv ->
                    val subTitle = uiState.subcategoryById(srv.subcategoryId)?.title
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (srv.isAvailable) MaterialTheme.colorScheme.outline else BadgeRed.copy(alpha = 0.35f)
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_transport_row_${srv.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = srv.providerName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(srv.vehicleType)
                                            if (!subTitle.isNullOrBlank()) append(" • $subTitle")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingService = srv
                                            showSheet = true
                                        },
                                        modifier = Modifier.testTag("edit_transport_${srv.id}")
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل الخدمة", tint = BrandOrange)
                                    }
                                    IconButton(
                                        onClick = { pendingDelete = srv },
                                        modifier = Modifier.testTag("delete_transport_${srv.id}")
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الخدمة", tint = BadgeRed)
                                    }
                                }
                            }
                            Text(srv.route, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "سعر الرحلة: ${formatEgp(srv.tripPrice)}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = BrandOrangeDeep
                                    )
                                    Text(
                                        srv.phone,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        if (srv.isAvailable) "متاح" else "غير متاح",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (srv.isAvailable) SuccessGreen else BadgeRed
                                    )
                                    Switch(
                                        checked = srv.isAvailable,
                                        onCheckedChange = { avail -> onSaveService(srv.copy(isAvailable = avail)) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen),
                                        modifier = Modifier.testTag("transport_avail_switch_${srv.id}")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        TransportServiceEditorSheet(
            initial = editingService,
            subcategories = transportSubs,
            onDismiss = { showSheet = false },
            onSave = { updated ->
                onSaveService(updated)
                showSheet = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف خدمة المواصلات", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف خدمة \"${target.providerName}\"؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteService(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_transport_button")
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun TransportServiceEditorSheet(
    initial: TransportService?,
    subcategories: List<StoreSubcategory>,
    onDismiss: () -> Unit,
    onSave: (TransportService) -> Unit
) {
    var subcategoryId by remember(initial, subcategories) {
        mutableStateOf(initial?.subcategoryId ?: subcategories.firstOrNull()?.id ?: "sub_tr_local")
    }
    var providerName by remember(initial) { mutableStateOf(initial?.providerName ?: "") }
    var vehicleType by remember(initial) { mutableStateOf(initial?.vehicleType ?: "تاكسي / سيارة خاصة") }
    var route by remember(initial) { mutableStateOf(initial?.route ?: "") }
    var phone by remember(initial) { mutableStateOf(initial?.phone ?: "+$STORE_WHATSAPP_NUMBER") }
    var priceText by remember(initial) { mutableStateOf(initial?.tripPrice?.toInt()?.toString() ?: "") }
    var scheduleNote by remember(initial) { mutableStateOf(initial?.scheduleNote ?: "") }
    var isAvailable by remember(initial) { mutableStateOf(initial?.isAvailable ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    val quickVehicleTypes = listOf("تاكسي / سيارة خاصة", "ميكروباص", "دليفري وتوصيل", "نقل بضائع")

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
                text = if (initial == null) "إضافة خدمة مواصلات جديدة" else "تعديل خدمة المواصلات",
                style = MaterialTheme.typography.headlineSmall
            )

            if (subcategories.isNotEmpty()) {
                Text("التصنيف الفرعي للخط", style = MaterialTheme.typography.titleSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subcategories, key = { it.id }) { sub ->
                        FilterChip(
                            selected = subcategoryId == sub.id,
                            onClick = { subcategoryId = sub.id },
                            label = { Text(sub.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandOrange,
                                selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                            )
                        )
                    }
                }
            }

            OutlinedTextField(
                value = providerName,
                onValueChange = { providerName = it; formError = null },
                label = { Text("اسم السائق أو المكتب *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_provider_input")
            )

            Text("نوع المركبة", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                quickVehicleTypes.forEach { type ->
                    FilterChip(
                        selected = vehicleType == type,
                        onClick = { vehicleType = type },
                        label = { Text(type) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
            }
            OutlinedTextField(
                value = vehicleType,
                onValueChange = { vehicleType = it },
                label = { Text("تخصيص نوع المركبة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = route,
                onValueChange = { route = it; formError = null },
                label = { Text("خط السير (من - إلى) *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transport_route_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' }; formError = null },
                    label = { Text("سعر الرحلة (ج.م) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("transport_price_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف / واتساب") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = scheduleNote,
                onValueChange = { scheduleNote = it },
                label = { Text("المواعيد أو ملاحظات إضافية") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الخدمة متاحة الآن للحجز", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = isAvailable,
                    onCheckedChange = { isAvailable = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen)
                )
            }

            formError?.let {
                Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    if (providerName.trim().isEmpty()) {
                        formError = "يرجى إدخال اسم مقدم الخدمة"
                        return@Button
                    }
                    if (route.trim().isEmpty()) {
                        formError = "يرجى إدخال خط السير"
                        return@Button
                    }
                    if (price == null || price <= 0.0) {
                        formError = "يرجى إدخال سعر رحلة صحيح"
                        return@Button
                    }
                    onSave(
                        TransportService(
                            id = initial?.id ?: "tr_${UUID.randomUUID().toString().take(8)}",
                            subcategoryId = subcategoryId,
                            providerName = providerName.trim(),
                            vehicleType = vehicleType.trim().ifBlank { "مواصلات" },
                            route = route.trim(),
                            phone = phone.trim().ifBlank { "+$STORE_WHATSAPP_NUMBER" },
                            tripPrice = price,
                            scheduleNote = scheduleNote.trim(),
                            isAvailable = isAvailable
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("transport_save_button")
            ) {
                Text(if (initial == null) "حفظ الخدمة" else "حفظ التعديلات")
            }
        }
    }
}
