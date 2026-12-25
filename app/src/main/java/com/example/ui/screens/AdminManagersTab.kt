package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.CatalogData
import com.example.data.model.AdminRole
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.CloudSyncStatus
import com.example.ui.StoreUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.BadgeRed
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDeep
import com.example.ui.theme.SuccessGreen
import com.example.util.launchAdminGoogleSignIn
import com.example.util.signOutAdminGoogle
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.UUID

/**
 * Super Admin tab for managing per-category RBAC managers (hashed access codes,
 * NO plaintext passwords) and optional Google Sign-In strictly for Admin Cloud Sync.
 * Customers are never required to sign in with Google.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminManagersTab(
    uiState: StoreUiState,
    onSaveManager: (CategoryManager, String?) -> Unit,
    onDeleteManager: (String) -> Unit,
    onCloudAuthChanged: (Boolean) -> Unit,
    onTriggerCloudSync: () -> Unit,
    showEditorRequest: Boolean,
    onConsumeEditorRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var firebaseUserEmail by remember {
        mutableStateOf(runCatching { Firebase.auth.currentUser?.email }.getOrNull())
    }
    var authError by remember { mutableStateOf<String?>(null) }

    var editingManager by remember { mutableStateOf<CategoryManager?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryManager?>(null) }

    if (showEditorRequest && !showSheet) {
        editingManager = null
        showSheet = true
        onConsumeEditorRequest()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_managers_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Admin-only Google Sign-In & Firestore Cloud Sync card
        item(key = "cloud_sync_card") {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (firebaseUserEmail != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                            contentDescription = null,
                            tint = if (firebaseUserEmail != null) SuccessGreen else BrandOrange
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "المزامنة السحابية للإدارة (Firestore)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                "تسجيل دخول Google خاص بالمديرين فقط لمزامنة الكتالوج والصلاحيات. العملاء يتصفحون بدون تسجيل إجباري.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (firebaseUserEmail != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessGreen.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "حساب Google المتصل: $firebaseUserEmail",
                                style = MaterialTheme.typography.labelMedium,
                                color = SuccessGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onTriggerCloudSync,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_cloud_sync_now_button")
                            ) {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("مزامنة الآن")
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutAdminGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onSignOutComplete = {
                                            firebaseUserEmail = null
                                            onCloudAuthChanged(false)
                                        }
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("admin_google_signout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "تسجيل خروج Google", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("فصل")
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                authError = null
                                launchAdminGoogleSignIn(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = { _, email, _, _ ->
                                        firebaseUserEmail = email ?: "متصل"
                                        onCloudAuthChanged(true)
                                    },
                                    onAuthError = { msg -> authError = msg },
                                    onAuthCancelled = { /* user dismissed safely */ }
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandOrangeDeep),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_google_signin_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ربط حساب Google للمزامنة السحابية")
                        }
                    }

                    when (val st = uiState.cloudSyncStatus) {
                        is CloudSyncStatus.Synced -> Text(st.summary, style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        is CloudSyncStatus.Syncing -> Text(st.message, style = MaterialTheme.typography.bodySmall, color = BrandOrangeDeep)
                        is CloudSyncStatus.Error -> Text(st.message, style = MaterialTheme.typography.bodySmall, color = BadgeRed)
                        CloudSyncStatus.Offline -> Unit
                    }
                    authError?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = BadgeRed)
                    }
                }
            }
        }

        // Category Managers Section
        item(key = "managers_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "مديرو الأقسام (${uiState.categoryManagers.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
                TextButton(
                    onClick = {
                        editingManager = null
                        showSheet = true
                    },
                    modifier = Modifier.testTag("inline_add_manager_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("إضافة مدير")
                }
            }
        }

        if (uiState.categoryManagers.isEmpty()) {
            item(key = "empty_managers") {
                EmptyStateView(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "لا يوجد مديرو أقسام بعد",
                    subtitle = "أضف مديراً وحدد أقسامه المسموح بها ورمز دخوله المشفّر (SHA-256).",
                    actionText = "إضافة أول مدير",
                    onAction = {
                        editingManager = null
                        showSheet = true
                    }
                )
            }
        } else {
            items(uiState.categoryManagers, key = { it.id }) { manager ->
                ManagerCard(
                    manager = manager,
                    onEdit = {
                        editingManager = manager
                        showSheet = true
                    },
                    onToggleActive = { active ->
                        onSaveManager(manager.copy(isActive = active), null)
                    },
                    onDelete = { pendingDelete = manager }
                )
            }
        }
    }

    if (showSheet) {
        ManagerEditorSheet(
            initial = editingManager,
            onDismiss = { showSheet = false },
            onSave = { mgr, rawCode ->
                onSaveManager(mgr, rawCode)
                showSheet = false
            }
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف المدير", fontWeight = FontWeight.Bold) },
            text = { Text("هل تريد إزالة \"${target.displayName}\" وإلغاء صلاحياته نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteManager(target.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BadgeRed),
                    modifier = Modifier.testTag("confirm_delete_manager_button")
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManagerCard(
    manager: CategoryManager,
    onEdit: () -> Unit,
    onToggleActive: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (manager.isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            1.dp,
            if (manager.isActive) MaterialTheme.colorScheme.outline else BadgeRed.copy(alpha = 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("manager_card_${manager.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (manager.isActive) BrandOrange.copy(alpha = 0.14f) else BadgeRed.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = if (manager.isActive) BrandOrangeDeep else BadgeRed
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        manager.displayName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        buildString {
                            append(manager.role.labelAr)
                            if (manager.email.isNotBlank()) append(" • ${manager.email}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_manager_${manager.id}")) {
                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل المدير", tint = BrandOrange)
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_manager_${manager.id}")) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف المدير", tint = BadgeRed)
                }
            }

            if (manager.role == AdminRole.SUPER_ADMIN) {
                Text("صلاحية كاملة على جميع الأقسام", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    manager.assignedCategories.forEach { catId ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BrandOrange.copy(alpha = 0.12f)
                        ) {
                            Text(
                                CatalogData.categoryById(catId).title,
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandOrangeDeep,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (manager.canManageDiscounts) PermissionBadge("الخصومات")
                    if (manager.canManageSubcategories) PermissionBadge("الأقسام الفرعية")
                    if (manager.canManageOrders) PermissionBadge("الطلبات")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (manager.isActive) "الحساب مفعّل" else "الحساب موقوف",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (manager.isActive) SuccessGreen else BadgeRed
                )
                Switch(
                    checked = manager.isActive,
                    onCheckedChange = onToggleActive,
                    colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen),
                    modifier = Modifier.testTag("manager_active_switch_${manager.id}")
                )
            }
        }
    }
}

@Composable
private fun PermissionBadge(label: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SuccessGreen.copy(alpha = 0.12f)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = SuccessGreen,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ManagerEditorSheet(
    initial: CategoryManager?,
    onDismiss: () -> Unit,
    onSave: (CategoryManager, String?) -> Unit
) {
    var displayName by remember(initial) { mutableStateOf(initial?.displayName.orEmpty()) }
    var email by remember(initial) { mutableStateOf(initial?.email.orEmpty()) }
    var accessCode by remember(initial) { mutableStateOf("") }
    var selectedCategories by remember(initial) {
        mutableStateOf(initial?.assignedCategories ?: setOf(CategoryId.CLOTHES))
    }
    var canDiscounts by remember(initial) { mutableStateOf(initial?.canManageDiscounts ?: false) }
    var canSubcats by remember(initial) { mutableStateOf(initial?.canManageSubcategories ?: true) }
    var canOrders by remember(initial) { mutableStateOf(initial?.canManageOrders ?: false) }
    var isActive by remember(initial) { mutableStateOf(initial?.isActive ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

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
                if (initial == null) "إضافة مدير قسم جديد" else "تعديل صلاحيات المدير",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it; formError = null },
                label = { Text("اسم المدير *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manager_name_input")
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("البريد الإلكتروني (اختياري للمزامنة السحابية)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manager_email_input")
            )

            OutlinedTextField(
                value = accessCode,
                onValueChange = { accessCode = it; formError = null },
                label = {
                    Text(
                        if (initial == null) "رمز الدخول السري (يُحفظ مشفّراً) *"
                        else "رمز دخول جديد (اتركه فارغاً للإبقاء على الحالي)"
                    )
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manager_code_input")
            )

            Text("الأقسام المسموح بإدارتها", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CatalogData.categories.forEach { cat ->
                    val selected = cat.id in selectedCategories
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedCategories = if (selected) selectedCategories - cat.id else selectedCategories + cat.id
                        },
                        label = { Text(cat.title) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandOrange,
                            selectedLabelColor = com.example.ui.theme.BeigeOnAccent
                        ),
                        modifier = Modifier.testTag("mgr_cat_chip_${cat.id.key}")
                    )
                }
            }

            ToggleRow("السماح بإدارة الخصومات والبنر", canDiscounts) { canDiscounts = it }
            ToggleRow("السماح بإدارة الأقسام الفرعية", canSubcats) { canSubcats = it }
            ToggleRow("السماح بمتابعة الطلبات وتحديث حالتها", canOrders) { canOrders = it }
            ToggleRow("حساب مفعّل", isActive) { isActive = it }

            formError?.let {
                Text(it, color = BadgeRed, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val cleanName = displayName.trim()
                    val cleanCode = accessCode.trim()
                    if (cleanName.isEmpty()) {
                        formError = "يرجى إدخال اسم المدير"
                        return@Button
                    }
                    if (initial == null && cleanCode.length < 4) {
                        formError = "رمز الدخول يجب أن يكون 4 أحرف على الأقل"
                        return@Button
                    }
                    if (selectedCategories.isEmpty()) {
                        formError = "اختر قسماً واحداً على الأقل لهذا المدير"
                        return@Button
                    }
                    val manager = CategoryManager(
                        id = initial?.id ?: "mgr_${UUID.randomUUID().toString().take(8)}",
                        displayName = cleanName,
                        email = email.trim(),
                        role = AdminRole.CATEGORY_MANAGER,
                        assignedCategories = selectedCategories,
                        canManageDiscounts = canDiscounts,
                        canManageSubcategories = canSubcats,
                        canManageOrders = canOrders,
                        isActive = isActive,
                        accessCodeHash = initial?.accessCodeHash.orEmpty(),
                        cloudLinked = email.isNotBlank()
                    )
                    onSave(manager, cleanCode.takeIf { it.isNotEmpty() })
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandOrange),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("manager_save_button")
            ) {
                Text("حفظ صلاحيات المدير", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = SuccessGreen)
        )
    }
}
