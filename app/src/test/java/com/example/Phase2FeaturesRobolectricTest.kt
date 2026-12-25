package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogData
import com.example.data.cloud.CloudOrder
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.AdminRole
import com.example.data.model.AdminSession
import com.example.data.model.AppTab
import com.example.data.model.CategoryId
import com.example.data.model.CategoryManager
import com.example.data.model.OverlayScreen
import com.example.ui.StoreUiState
import com.example.ui.StoreViewModel
import com.example.ui.computeCustomerSummaries
import com.example.ui.computeMerchantSummaries
import com.example.ui.screens.AdminDashboardTab
import com.example.ui.screens.AdminManagersTab
import com.example.ui.screens.ProductManagementScreen
import com.example.ui.screens.SimpleAuthScreen
import com.example.ui.theme.AlfashnStoreTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Phase2FeaturesRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: LocalStoreDatabase
    private lateinit var repo: LocalStoreRepository

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, LocalStoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LocalStoreRepository(db.dao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun categoryManagerCrud_hashesAccessCodeAndBlocksInactiveOrWrongCode() = runBlocking {
        val secret = "herbs9988"
        val mgr = CategoryManager(
            id = "mgr_herbs",
            displayName = "مدير العطارة",
            email = "herbs@example.com",
            role = AdminRole.CATEGORY_MANAGER,
            assignedCategories = setOf(CategoryId.HERBS_SPICES),
            canManageDiscounts = false,
            canManageSubcategories = true,
            canManageOrders = false,
            isActive = true
        )
        repo.upsertCategoryManager(mgr, rawAccessCode = secret)

        val saved = repo.observeCategoryManagers().first().firstOrNull { it.id == "mgr_herbs" }
        assertNotNull(saved)
        assertTrue(saved!!.accessCodeHash.length == 64)
        assertNotEquals(secret, saved.accessCodeHash)

        // Active + correct code succeeds
        val found = repo.findActiveManagerByAccessCode(secret)
        assertNotNull(found)
        assertEquals("mgr_herbs", found!!.id)

        // Wrong code fails
        assertNull(repo.findActiveManagerByAccessCode("wrong_code"))

        // Inactive manager cannot log in
        repo.upsertCategoryManager(saved.copy(isActive = false), rawAccessCode = null)
        assertNull(repo.findActiveManagerByAccessCode(secret))

        // Delete removes manager
        repo.deleteCategoryManager("mgr_herbs")
        assertTrue(repo.observeCategoryManagers().first().isEmpty())
    }

    @Test
    fun adminSessionRbac_scopesCategoryManagerStrictly() {
        val superSession = AdminSession.superAdmin()
        assertTrue(superSession.isSuperAdmin)
        assertTrue(superSession.canManageAdmins)
        assertTrue(superSession.canManageTransport())
        assertEquals(CategoryId.entries.size, superSession.allowedCategories().size)

        val herbsManager = CategoryManager(
            id = "mgr_1",
            displayName = "أحمد عطارة",
            role = AdminRole.CATEGORY_MANAGER,
            assignedCategories = setOf(CategoryId.HERBS_SPICES),
            canManageDiscounts = false,
            canManageSubcategories = true,
            canManageOrders = false
        )
        val scopedSession = AdminSession.fromManager(herbsManager)
        assertFalse(scopedSession.isSuperAdmin)
        assertFalse(scopedSession.canManageAdmins)
        assertFalse(scopedSession.canManageDiscounts)
        assertTrue(scopedSession.canManageSubcategories)
        assertFalse(scopedSession.canManageOrders)
        assertTrue(scopedSession.canAccessCategory(CategoryId.HERBS_SPICES))
        assertFalse(scopedSession.canAccessCategory(CategoryId.CLOTHES))
        assertFalse(scopedSession.canManageTransport())
    }

    @Test
    fun systemBackNavigation_followsFullDeterministicHierarchy() {
        val vm = StoreViewModel(repo)

        // Navigate deep: Categories -> Category -> Subcategory -> Overlay -> Filter sheet -> Admin dialog
        vm.openCategory(CategoryId.HERBS_SPICES)
        vm.selectSubcategoryFilter("sub_hs_spices")
        vm.openProductDetail(CatalogData.products.first().id)
        vm.toggleFilterSheet(true)
        vm.openAdminPasswordDialog()

        assertTrue(vm.currentBackState().showAdminPasswordDialog)

        // 1. Admin dialog closes first
        assertTrue(vm.handleSystemBack())
        assertFalse(vm.currentBackState().showAdminPasswordDialog)

        // 2. Filter sheet closes next
        assertTrue(vm.handleSystemBack())
        assertFalse(vm.currentBackState().showFilterSheet)

        // 3. Overlay pops next
        assertTrue(vm.handleSystemBack())
        assertNull(vm.currentBackState().currentOverlay)

        // 4. Subcategory clears next
        assertTrue(vm.handleSystemBack())
        val afterSub = vm.currentBackState()
        assertNull(afterSub.selectedSubcategoryId)
        assertEquals(CategoryId.HERBS_SPICES, afterSub.selectedCategory)

        // 5. Category clears next
        assertTrue(vm.handleSystemBack())
        val afterCat = vm.currentBackState()
        assertNull(afterCat.selectedCategory)
        assertEquals(AppTab.CATEGORIES, afterCat.selectedTab)

        // 6. Non-HOME tab returns to HOME
        assertTrue(vm.handleSystemBack())
        assertEquals(AppTab.HOME, vm.currentBackState().selectedTab)

        // 7. HOME search clears before exit
        vm.updateSearchQuery("زعتر")
        assertTrue(vm.handleSystemBack())
        assertEquals("", vm.currentBackState().searchQuery)

        // 8. Clean HOME lets system exit
        assertFalse(vm.handleSystemBack())
    }

    @Test
    fun merchantAndCustomerSummaries_aggregateAccurately() {
        val merchants = computeMerchantSummaries(CatalogData.products)
        assertTrue(merchants.isNotEmpty())
        assertEquals(CatalogData.products.size, merchants.sumOf { it.productCount })

        val orders = listOf(
            CloudOrder(
                id = "o1",
                orderNumber = "FSN-1001",
                customerName = "محمود علي",
                customerPhone = "01000000001",
                deliveryAddress = "الفشن",
                totalAmount = 250.0,
                status = "PENDING"
            ),
            CloudOrder(
                id = "o2",
                orderNumber = "FSN-1002",
                customerName = "محمود علي",
                customerPhone = "01000000001",
                deliveryAddress = "الفشن",
                totalAmount = 150.0,
                status = "DELIVERED"
            ),
            CloudOrder(
                id = "o3",
                orderNumber = "FSN-1003",
                customerName = "سارة حسن",
                customerPhone = "01000000002",
                deliveryAddress = "الفشن",
                totalAmount = 600.0,
                status = "ON_THE_WAY"
            )
        )
        val customers = computeCustomerSummaries(orders, loyaltyBalance = 120L)
        assertEquals(2, customers.size)
        // Highest spender first (سارة 600 > محمود 400)
        assertEquals("سارة حسن", customers[0].name)
        assertEquals(600.0, customers[0].totalSpent, 0.01)
        assertEquals("محمود علي", customers[1].name)
        assertEquals(2, customers[1].orderCount)
        assertEquals(400.0, customers[1].totalSpent, 0.01)
    }

    @Test
    fun adminDashboardTab_rendersKpisAndQuickModules() {
        val state = StoreUiState(
            adminSession = AdminSession.superAdmin(displayName = "المدير العام"),
            managedProducts = CatalogData.products
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    AdminDashboardTab(
                        uiState = state,
                        session = state.adminSession!!,
                        onNavigateTab = {},
                        onTriggerCloudSync = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("admin_dashboard_tab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kpi_products_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kpi_orders_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_dashboard_tab")
            .performScrollToNode(hasTestTag("quick_nav_managers"))
        composeTestRule.onNodeWithTag("quick_nav_managers").assertIsDisplayed()
    }

    @Test
    fun productManagementScreen_hidesManagersAndDiscountsForScopedManager() {
        val scoped = AdminSession.fromManager(
            CategoryManager(
                id = "mgr_herbs",
                displayName = "مسؤول العطارة",
                role = AdminRole.CATEGORY_MANAGER,
                assignedCategories = setOf(CategoryId.HERBS_SPICES),
                canManageDiscounts = false,
                canManageSubcategories = true,
                canManageOrders = false
            )
        )
        val state = StoreUiState(
            adminSession = scoped,
            managedProducts = CatalogData.products
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    ProductManagementScreen(
                        uiState = state,
                        onBack = {},
                        onSaveProduct = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onToggleVisibility = { _, _ -> },
                        onDeleteProduct = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("admin_tab_dashboard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_tab_products").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_tab_managers").assertDoesNotExist()
        composeTestRule.onNodeWithTag("admin_tab_discounts").assertDoesNotExist()
        composeTestRule.onNodeWithTag("admin_tab_orders").assertDoesNotExist()
    }

    @Test
    fun adminManagersTab_rendersGoogleSyncStrictlyInsideAdminPanel() {
        val state = StoreUiState(
            adminSession = AdminSession.superAdmin(),
            categoryManagers = listOf(
                CategoryManager(
                    id = "mgr_test",
                    displayName = "سعيد الملابس",
                    role = AdminRole.CATEGORY_MANAGER,
                    assignedCategories = setOf(CategoryId.CLOTHES),
                    isActive = true
                )
            )
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    AdminManagersTab(
                        uiState = state,
                        onSaveManager = { _, _ -> },
                        onDeleteManager = {},
                        onCloudAuthChanged = {},
                        onTriggerCloudSync = {},
                        showEditorRequest = false,
                        onConsumeEditorRequest = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("admin_managers_tab").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_google_signin_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("manager_card_mgr_test").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun simpleAuthScreen_stillDoesNotForceGoogleSignInOnCustomers() {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    SimpleAuthScreen(
                        onCreateAccount = { _, _, _, _ -> },
                        onOpenPrivacyPolicy = {},
                        onOpenTermsOfUse = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("Google", substring = true, ignoreCase = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("جوجل", substring = true).assertDoesNotExist()
    }
}
