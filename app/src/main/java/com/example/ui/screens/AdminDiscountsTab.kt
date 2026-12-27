package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalOffer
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.example.data.CatalogData
import com.example.data.model.BannerColorPreset
import com.example.data.model.DiscountBannerItem
import com.example.ui.StoreUiState
import com.example.ui.components.CategoryArtwork
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val ONE_DAY_MS = 86_400_000L

@Composable
fun AdminDiscountsTab(
    uiState: StoreUiState,
    onSaveBanner: (DiscountBannerItem) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onReorderBanners: (DiscountBannerItem, DiscountBannerItem) -> Unit,
    showEditorRequest: Boolean,
    onConsumeEditorRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sortedBanners = remember(uiState.discountBanners) {
        uiState.discountBanners.sortedBy { it.sortOrder }
    }
    var editingBanner by remember { mutableStateOf<DiscountBannerItem?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<DiscountBannerItem?>(null) }

    if (showEditorRequest && !showSheet) {
        editingBanner = null
        showSheet = true
        onConsumeEditorRequest()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_discounts_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "real_discount_notice") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = BrandOrangeDeep)
                    Text(
                        text = "النسبة المعروضة في البنر الرئيسي تُحسب تلقائياً من الخصومات الفعلية داخل القسم ولا تتجاوز أعلى خصم حقيقي متاح، وتختفي البطاقة إذا انتهت صلاحيتها أو خلا القسم من الخصومات.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (sortedBanners.isEmpty()) {
            item(key = "empty_banners") {
                EmptyStateView(
                    icon = Icons.Rounded.LocalOffer,
                    title = "لا توجد بطاقات خصومات",
                    subtitle = "أضف بطاقة خصم مرتبطة بأحد أقسام المتجر لتظهر تلقائياً في البنر المتحرك.",
                    actionText = "إضافة بطاقة خصم",
                    onAction = {
                        editingBanner = null
                        showSheet = true
                    }
                )
            }
        } else {
            itemsIndexed(sortedBanners, key = { _, item -> item.id }) { index, banner ->
                val maxReal = uiState.maxActualDiscountFor(banner.categoryId)
                DiscountBannerAdminCard(
                    banner = banner,
                    maxRealDiscount = maxReal,
                    canMoveUp = index > 0,
                    canMoveDown = index < sortedBanners.lastIndex,
                    onMoveUp = {
                        if (index > 0) onReorderBanners(banner, sortedBanners[index - 1])
                    },
                    onMoveDown = {
                        if (index < sortedBanners.lastIndex) onReorderBanners(banner, sortedBanners[index + 1])
                    },
                    onToggleEnabled = { enabled ->
                        onSaveBanner(banner.copy(isEnabled = enabled))
                    },
                    onToggleShowInMain = { showInMain ->
                        onSaveBanner(banner.copy(showInMainBanner = showInMain))
                    },
                    onEdit = {
                        editingBanner = banner
                        showSheet = true
                    },
                    onDelete = { pendingDelete = banner }
                )
            }
        }
    }

    if (showSheet) {
        val nextSortOrder = (sortedBanners.maxOfOrNull { it.sortOrder } ?: -1) + 1
        DiscountBannerEditorSheet(
            initial = editingBanner,
            defaultSortOrder = nextSortOrder,
            uiState = uiState,
            onDismiss = { showSheet = false },
            onSave = { updated ->
                onSaveBanner(updated)
                showSheet = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف بطاقة الخصم", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد حذف بطاقة \"${target.title}\"؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBanner(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_banner_button")
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun DiscountBannerAdminCard(
    banner: DiscountBannerItem,
    maxRealDiscount: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit,
    onToggleShowInMain: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val category = CatalogData.categoryById(banner.categoryId)
    val preset = BannerColorPreset.fromKey(banner.colorPreset)
    val now = System.currentTimeMillis()
    val effectivePercent = if (maxRealDiscount <= 0) 0 else if (banner.configuredDiscountPercent > 0) {
        minOf(banner.configuredDiscountPercent, maxRealDiscount)
    } else maxRealDiscount

    val (statusLabel, statusColor) = when {
        !banner.isEnabled -> "معطّلة" to BadgeRed
        !banner.showInMainBanner -> "مخفية عن الرئيسي" to Color(0xFF6B7280)
        now < banner.startDateMillis -> "مجدولة لاحقاً" to Color(0xFF0369A1)
        now > banner.endDateMillis -> "منتهية الصلاحية" to BadgeRed
        maxRealDiscount <= 0 -> "بلا خصم فعلي" to Color(0xFFB45309)
        else -> "نشطة الآن" to SuccessGreen
    }

    val context = LocalContext.current
    val customImageModel = remember(banner.imagePath, context) {
        banner.imagePath?.takeIf { it.isNotBlank() }?.let { path ->
            val data: Any = if (path.startsWith("http://") || path.startsWith("https://")) {
                path
            } else {
                File(path)
            }
            ImageRequest.Builder(context)
                .data(data)
                .size(Size(240, 240))
                .crossfade(false)
                .build()
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_banner_card_${banner.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(preset.start, preset.end)))
                ) {
                    if (customImageModel != null) {
                        AsyncImage(
                            model = customImageModel,
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CategoryArtwork(categoryId = banner.categoryId, contentDescription = category.title)
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandOrangeDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "المستهدف: ${banner.configuredDiscountPercent}% • الفعلي: ${maxRealDiscount}% • المعروض: ${effectivePercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${formatShortDate(banner.startDateMillis)} — ${formatShortDate(banner.endDateMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        modifier = Modifier.testTag("banner_move_up_${banner.id}")
                    ) {
                        Icon(
                            Icons.Rounded.ArrowUpward,
                            contentDescription = "تحريك لأعلى",
                            tint = if (canMoveUp) BrandOrange else MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        modifier = Modifier.testTag("banner_move_down_${banner.id}")
                    ) {
                        Icon(
                            Icons.Rounded.ArrowDownward,
                            contentDescription = "تحريك لأسفل",
                            tint = if (canMoveDown) BrandOrange else MaterialTheme.colorScheme.outline
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_banner_${banner.id}")) {
                        Icon(Icons.Rounded.Edit, contentDescription = "تعديل البطاقة", tint = BrandOrange)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_banner_${banner.id}")) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف البطاقة", tint = BadgeRed)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("مفعّلة", style = MaterialTheme.typography.labelMedium)
                    Switch(
                        checked = banner.isEnabled,
                        onCheckedChange = onToggleEnabled,
                        colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen),
                        modifier = Modifier.testTag("banner_enabled_switch_${banner.id}")
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("في البنر الرئيسي", style = MaterialTheme.typography.labelMedium)
                    Switch(
                        checked = banner.showInMainBanner,
                        onCheckedChange = onToggleShowInMain,
                        colors = SwitchDefaults.colors(checkedTrackColor = BrandOrange),
                        modifier = Modifier.testTag("banner_main_switch_${banner.id}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DiscountBannerEditorSheet(
    initial: DiscountBannerItem?,
    defaultSortOrder: Int,
    uiState: StoreUiState,
    onDismiss: () -> Unit,
    onSave: (DiscountBannerItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val productCategories = remember { CatalogData.categories.filter { !it.id.isServiceCategory } }

    var categoryId by remember(initial) { mutableStateOf(initial?.categoryId ?: productCategories.first().id) }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var description by remember(initial) { mutableStateOf(initial?.description ?: "") }
    var discountText by remember(initial) {
        mutableStateOf(initial?.configuredDiscountPercent?.toString() ?: "20")
    }
    var imagePath by remember(initial) { mutableStateOf(initial?.imagePath) }
    var colorPreset by remember(initial) {
        mutableStateOf(initial?.colorPreset ?: BannerColorPreset.ORANGE.key)
    }
    var startDateMillis by remember(initial) {
        mutableLongStateOf(initial?.startDateMillis ?: System.currentTimeMillis())
    }
    var endDateMillis by remember(initial) {
        mutableLongStateOf(initial?.endDateMillis ?: (System.currentTimeMillis() + 30 * ONE_DAY_MS))
    }
    var isEnabled by remember(initial) { mutableStateOf(initial?.isEnabled ?: true) }
    var showInMainBanner by remember(initial) { mutableStateOf(initial?.showInMainBanner ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    val maxRealDiscount = uiState.maxActualDiscountFor(categoryId)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = ImageStorageHelper.copyUriToInternalStorage(context, uri)
                if (savedPath != null) imagePath = savedPath
                else formError = "تعذر حفظ الصورة المختارة"
            }
        }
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
                text = if (initial == null) "إضافة بطاقة خصم جديدة" else "تعديل بطاقة الخصم",
                style = MaterialTheme.typography.headlineSmall
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val presetObj = BannerColorPreset.fromKey(colorPreset)
                val previewImageModel = remember(imagePath, context) {
                    imagePath?.takeIf { it.isNotBlank() }?.let { path ->
                        val data: Any = if (path.startsWith("http://") || path.startsWith("https://")) {
                            path
                        } else {
                            File(path)
                        }
                        ImageRequest.Builder(context)
                            .data(data)
                            .size(Size(240, 240))
                            .crossfade(false)
                            .build()
                    }
                }
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(presetObj.start, presetObj.end)))
                ) {
                    if (previewImageModel != null) {
                        AsyncImage(
                            model = previewImageModel,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CategoryArtwork(
                            categoryId = categoryId,
                            contentDescription = title.ifBlank { CatalogData.categoryById(categoryId).title }
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("banner_pick_image_button")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imagePath == null) "اختيار صورة للبطاقة" else "تغيير الصورة")
                    }
                    if (imagePath != null) {
                        TextButton(onClick = { imagePath = null }) {
                            Text("استخدام صورة القسم الافتراضية", color = BadgeRed)
                        }
                    }
                }
            }

            Text("القسم المرتبط", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(productCategories, key = { it.id.key }) { cat ->
                    FilterChip(
                        selected = categoryId == cat.id,
                        onClick = { categoryId = cat.id },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        )
                    )
                }
            }
            Text(
                text = if (maxRealDiscount > 0) {
                    "أعلى خصم فعلي حالياً داخل هذا القسم: $maxRealDiscount%"
                } else {
                    "تنبيه: لا توجد منتجات بخصم فعلي حالياً في هذا القسم، لذا لن تظهر البطاقة بالرئيسية حتى تضيف خصماً لمنتج داخله."
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (maxRealDiscount > 0) SuccessGreen else Color(0xFFB45309)
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; formError = null },
                label = { Text("عنوان البطاقة *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("banner_title_input")
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("وصف مختصر يظهر بالبطاقة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = discountText,
                onValueChange = { discountText = it.filter(Char::isDigit); formError = null },
                label = { Text("نسبة الخصم المستهدفة (%) *") },
                supportingText = { Text("تُقيّد تلقائياً بحد أقصى $maxRealDiscount% حسب الخصومات الحقيقية.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("banner_discount_input")
            )

            Text("لون البطاقة والخلفية", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerColorPreset.entries.forEach { preset ->
                    val selected = colorPreset == preset.key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) BrandOrangeDeep else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { colorPreset = preset.key }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(preset.start, preset.end)))
                            )
                            Text(preset.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            Text("مدة صلاحية العرض", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        pickDate(context, startDateMillis) { chosen ->
                            startDateMillis = chosen
                            if (endDateMillis < startDateMillis) {
                                endDateMillis = startDateMillis + 7 * ONE_DAY_MS
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("من: ${formatShortDate(startDateMillis)}", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(
                    onClick = {
                        pickDate(context, endDateMillis) { chosen ->
                            endDateMillis = chosen + (ONE_DAY_MS - 1000L)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.CalendarMonth, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إلى: ${formatShortDate(endDateMillis)}", style = MaterialTheme.typography.labelSmall)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val quickDurations = listOf(7 to "+7 أيام", 30 to "+30 يوم", 90 to "+3 شهور", 365 to "+سنة")
                items(quickDurations) { (days, label) ->
                    FilterChip(
                        selected = false,
                        onClick = { endDateMillis = startDateMillis + days * ONE_DAY_MS },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("تفعيل البطاقة", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = isEnabled,
                    onCheckedChange = { isEnabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("عرض في البنر الرئيسي", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = showInMainBanner,
                    onCheckedChange = { showInMainBanner = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = BrandOrange)
                )
            }

            formError?.let {
                Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val pct = discountText.toIntOrNull() ?: 0
                    if (trimmedTitle.isEmpty()) {
                        formError = "يرجى إدخال عنوان للبطاقة"
                        return@Button
                    }
                    if (pct !in 1..95) {
                        formError = "أدخل نسبة خصم بين 1% و 95%"
                        return@Button
                    }
                    if (endDateMillis < startDateMillis) {
                        formError = "تاريخ النهاية يجب أن يكون بعد تاريخ البداية"
                        return@Button
                    }
                    onSave(
                        DiscountBannerItem(
                            id = initial?.id ?: "bn_${UUID.randomUUID().toString().take(8)}",
                            categoryId = categoryId,
                            title = trimmedTitle,
                            description = description.trim(),
                            configuredDiscountPercent = pct,
                            imagePath = imagePath,
                            colorPreset = colorPreset,
                            startDateMillis = startDateMillis,
                            endDateMillis = endDateMillis,
                            isEnabled = isEnabled,
                            showInMainBanner = showInMainBanner,
                            sortOrder = initial?.sortOrder ?: defaultSortOrder
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("banner_save_button")
            ) {
                Text(if (initial == null) "إضافة البطاقة" else "حفظ التعديلات")
            }
        }
    }
}

private fun formatShortDate(millis: Long): String {
    val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
    return formatter.format(Date(millis))
}

private fun pickDate(context: android.content.Context, initialMillis: Long, onPicked: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
    DatePickerDialog(
        context,
        { _, year, month, day ->
            val picked = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            onPicked(picked.timeInMillis)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}
