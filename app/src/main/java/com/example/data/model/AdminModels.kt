package com.example.data.model

enum class AdminRole(val labelAr: String) {
    SUPER_ADMIN("مدير عام"),
    CATEGORY_MANAGER("مدير قسم");

    companion object {
        fun fromKey(raw: String): AdminRole =
            entries.firstOrNull { it.name == raw } ?: CATEGORY_MANAGER
    }
}

data class CategoryManager(
    val id: String,
    val displayName: String,
    val email: String = "",
    val role: AdminRole = AdminRole.CATEGORY_MANAGER,
    val assignedCategories: Set<CategoryId> = emptySet(),
    val canManageDiscounts: Boolean = false,
    val canManageSubcategories: Boolean = true,
    val canManageOrders: Boolean = false,
    val isActive: Boolean = true,
    val accessCodeHash: String = "",
    val cloudLinked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun canAccessCategory(categoryId: CategoryId): Boolean =
        isActive && (role == AdminRole.SUPER_ADMIN || categoryId in assignedCategories)

    fun effectiveCategories(): Set<CategoryId> =
        if (role == AdminRole.SUPER_ADMIN) CategoryId.entries.toSet() else assignedCategories
}

data class AdminSession(
    val role: AdminRole,
    val managerId: String,
    val displayName: String,
    val assignedCategories: Set<CategoryId>,
    val canManageDiscounts: Boolean,
    val canManageSubcategories: Boolean,
    val canManageOrders: Boolean,
    val canManageAdmins: Boolean,
    val canManageSystemData: Boolean,
    val isCloudAuthenticated: Boolean = false
) {
    val isSuperAdmin: Boolean get() = role == AdminRole.SUPER_ADMIN

    fun canAccessCategory(categoryId: CategoryId): Boolean =
        isSuperAdmin || categoryId in assignedCategories

    fun allowedCategories(): List<CategoryId> =
        if (isSuperAdmin) CategoryId.entries.toList() else CategoryId.entries.filter { it in assignedCategories }

    fun canManageTransport(): Boolean =
        isSuperAdmin || CategoryId.TRANSPORT in assignedCategories

    companion object {
        fun superAdmin(displayName: String = "المدير العام", cloudAuthenticated: Boolean = false): AdminSession =
            AdminSession(
                role = AdminRole.SUPER_ADMIN,
                managerId = "super_admin",
                displayName = displayName,
                assignedCategories = CategoryId.entries.toSet(),
                canManageDiscounts = true,
                canManageSubcategories = true,
                canManageOrders = true,
                canManageAdmins = true,
                canManageSystemData = true,
                isCloudAuthenticated = cloudAuthenticated
            )

        fun fromManager(manager: CategoryManager, cloudAuthenticated: Boolean = false): AdminSession =
            AdminSession(
                role = manager.role,
                managerId = manager.id,
                displayName = manager.displayName,
                assignedCategories = manager.effectiveCategories(),
                canManageDiscounts = manager.role == AdminRole.SUPER_ADMIN || manager.canManageDiscounts,
                canManageSubcategories = manager.role == AdminRole.SUPER_ADMIN || manager.canManageSubcategories,
                canManageOrders = manager.role == AdminRole.SUPER_ADMIN || manager.canManageOrders,
                canManageAdmins = manager.role == AdminRole.SUPER_ADMIN,
                canManageSystemData = manager.role == AdminRole.SUPER_ADMIN,
                isCloudAuthenticated = cloudAuthenticated
            )
    }
}

enum class AdminProductSort(val labelAr: String) {
    DEFAULT("الأحدث"),
    NAME("الاسم (أ - ي)"),
    PRICE_ASC("الأقل سعراً"),
    PRICE_DESC("الأعلى سعراً"),
    STOCK_ASC("الأقل مخزوناً"),
    DISCOUNT_DESC("أعلى خصم")
}

data class MerchantSummary(
    val name: String,
    val productCount: Int,
    val visibleCount: Int,
    val hiddenCount: Int,
    val categories: List<CategoryId>,
    val avgRating: Double,
    val totalStock: Int
)

data class CustomerSummary(
    val name: String,
    val phone: String,
    val address: String,
    val orderCount: Int,
    val totalSpent: Double,
    val lastOrderAtMillis: Long,
    val loyaltyPoints: Long
)

const val APPROVED_SUPER_ADMIN_EMAIL = "ahmdmhmdqranyu@gmail.com"

fun isApprovedSuperAdminEmail(email: String?, emailVerified: Boolean = true): Boolean {
    if (!emailVerified) return false
    return email?.trim()?.lowercase() == APPROVED_SUPER_ADMIN_EMAIL
}

sealed interface AdminAuthState {
    data object Locked : AdminAuthState
    data object Authenticating : AdminAuthState
    data class AuthError(val message: String) : AdminAuthState
    data class Syncing(val message: String) : AdminAuthState
    data class SyncFailed(val message: String, val canRetry: Boolean = true) : AdminAuthState
    data class Unlocked(val session: AdminSession, val lastSyncedAtMillis: Long) : AdminAuthState
}

sealed interface CloudSyncStatus {
    data object Offline : CloudSyncStatus
    data class Syncing(val message: String) : CloudSyncStatus
    data class Synced(val lastSyncedAtMillis: Long, val summary: String) : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}
