package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CatalogData
import com.example.data.model.Product
import com.example.data.model.StoreNotification
import com.example.ui.components.ProductCard
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BeigeOnAccent
import com.example.ui.theme.BrandOrange
import com.example.util.DoubleTapDetector
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OffersListScreen(
    allProducts: List<Product>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val discounted = allProducts
        .filter { it.discountPercent != null }
        .sortedByDescending { it.discountPercent ?: 0 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("offers_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
            }
            Icon(
                imageVector = Icons.Rounded.LocalOffer,
                contentDescription = null,
                tint = BrandOrange,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "عروض اليوم (${discounted.size})",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(discounted.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        ProductCard(
                            product = product,
                            isFavorite = product.id in favoriteIds,
                            onProductClick = { onProductClick(product.id) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            onQuickAdd = { onQuickAdd(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun NotificationsScreen(
    cloudNotifications: List<com.example.data.cloud.CloudNotification>,
    fallbackNotifications: List<StoreNotification>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (com.example.data.cloud.CloudNotification) -> Unit,
    onSendDailyOfferAlert: () -> Unit,
    onAdminTriggerDoubleTap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val doubleTapDetector = androidx.compose.runtime.remember { DoubleTapDetector() }
    var pendingAlertJob by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<Job?>(null) }
    var hasPermission by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(
            com.example.util.StoreNotificationHelper.hasNotificationPermission(context)
        )
    }
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted || com.example.util.StoreNotificationHelper.hasNotificationPermission(context)
    }
    val sendAlertNow: () -> Unit = {
        if (!hasPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        onSendDailyOfferAlert()
    }

    var selectedType by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("ALL") }
    val filteredCloud = androidx.compose.runtime.remember(cloudNotifications, selectedType) {
        if (selectedType == "ALL") cloudNotifications
        else cloudNotifications.filter { it.type == selectedType }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.cd_back))
                }
                Text(
                    text = "الإشعارات الفورية",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            TextButton(onClick = onMarkAllRead, modifier = Modifier.testTag("notifications_mark_all_read")) {
                Icon(Icons.Rounded.DoneAll, null, tint = BrandOrange, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("قراءة الكل", color = BrandOrange, fontWeight = FontWeight.Bold)
            }
        }

        // Permission & Daily Offer Alert Banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!hasPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = com.example.ui.theme.BrandGoldSoft,
                    border = BorderStroke(1.dp, com.example.ui.theme.BrandGoldAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = com.example.ui.theme.BrandOrangeDeep,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "فعّل الإشعارات الفورية",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "لتصلك تنبيهات العروض اليومية وحالة طلباتك مباشرة",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        androidx.compose.material3.Button(
                            onClick = {
                                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = BrandOrange),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("enable_notifications_button")
                        ) {
                            Text("تفعيل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            androidx.compose.material3.OutlinedButton(
                onClick = sendAlertNow,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.5f)),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    contentColor = com.example.ui.theme.BrandOrangeDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("trigger_daily_offer_alert_button")
            ) {
                Icon(Icons.Rounded.LocalOffer, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                val textInteractionSource = androidx.compose.runtime.remember { MutableInteractionSource() }
                Text(
                    text = "إرسال تنبيه العرض اليومي الآن",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(
                            interactionSource = textInteractionSource,
                            indication = null
                        ) {
                            if (doubleTapDetector.onTap()) {
                                pendingAlertJob?.cancel()
                                pendingAlertJob = null
                                onAdminTriggerDoubleTap()
                            } else {
                                pendingAlertJob?.cancel()
                                pendingAlertJob = scope.launch {
                                    delay(560L)
                                    sendAlertNow()
                                }
                            }
                        }
                        .testTag("daily_offer_alert_text")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter chips
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                "ALL" to "الكل",
                "ORDER" to "تحديثات الطلبات",
                "OFFER" to "العروض اليومية",
                "LOYALTY" to "نقاط الولاء"
            )
            items(filters) { (key, label) ->
                val isSelected = selectedType == key
                androidx.compose.material3.FilterChip(
                    selected = isSelected,
                    onClick = { selectedType = key },
                    label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BrandOrange,
                        selectedLabelColor = BeigeOnAccent
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredCloud.isNotEmpty()) {
                items(filteredCloud, key = { it.id }) { item ->
                    val (bgTint, iconTint) = when (item.type) {
                        "ORDER" -> com.example.ui.theme.InfoBlueSoft to com.example.ui.theme.InfoBlue
                        "LOYALTY" -> com.example.ui.theme.BrandGoldSoft to com.example.ui.theme.BrandOrangeDeep
                        else -> MaterialTheme.colorScheme.primaryContainer to BrandOrange
                    }
                    val typeLabel = when (item.type) {
                        "ORDER" -> "تحديث طلب"
                        "LOYALTY" -> "مكافأة ولاء"
                        else -> "عرض يومي"
                    }
                    val dateText = androidx.compose.runtime.remember(item.createdAt) {
                        item.createdAt?.toDate()?.let { date ->
                            java.text.SimpleDateFormat("d MMM • hh:mm a", java.util.Locale("ar")).format(date)
                        } ?: "الآن"
                    }

                    Surface(
                        onClick = { onNotificationClick(item) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (!item.read) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(bgTint)
                            ) {
                                Icon(
                                    imageVector = if (item.type == "OFFER") Icons.Rounded.LocalOffer else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!item.read) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(BadgeRed)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = typeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = iconTint
                                    )
                                    Text(
                                        text = dateText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedType == "ALL" || (selectedType == "OFFER" && filteredCloud.isEmpty())) {
                items(fallbackNotifications, key = { "default_${it.id}" }) { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = BrandOrange,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.timeAgo,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BrandOrange
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

