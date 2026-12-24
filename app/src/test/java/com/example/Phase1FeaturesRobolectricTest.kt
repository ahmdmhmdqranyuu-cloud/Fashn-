package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogData
import com.example.data.Phase1SeedData
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.BannerColorPreset
import com.example.data.model.CategoryId
import com.example.data.model.DiscountBannerItem
import com.example.data.model.ProductArtType
import com.example.data.model.TransportService
import com.example.data.model.computeActiveDiscountBanners
import com.example.ui.StoreUiState
import com.example.ui.components.DiscountBannerCarousel
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.theme.AlfashnStoreTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
// Pinned to API 35 because Robolectric 4.16.1 requires Java 21 for API 36, while CI runs JDK 17.
@Config(sdk = [35])
class Phase1FeaturesRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: LocalStoreDatabase
    private lateinit var repository: LocalStoreRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LocalStoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocalStoreRepository(database.dao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `computeActiveDiscountBanners caps at real max discount and hides expired disabled or undiscounted`() {
        val now = 1_700_000_000_000L
        val dayMs = 86_400_000L

        val herbsProducts = CatalogData.products.filter { it.categoryId == CategoryId.HERBS_SPICES }
        val realHerbsMax = herbsProducts.mapNotNull { it.discountPercent }.maxOrNull() ?: 0
        assertTrue("Herbs seed products must include real discounts", realHerbsMax > 0)

        // Category with zero discounted products
        val undiscountedProducts = CatalogData.products.filter { it.categoryId == CategoryId.HERBS_SPICES }
            .map { it.copy(oldPrice = null) }

        val banners = listOf(
            // Over-configured (90%) -> MUST be capped to realHerbsMax
            DiscountBannerItem(
                id = "b_active_capped",
                categoryId = CategoryId.HERBS_SPICES,
                title = "عرض العطارة",
                description = "بهارات طازجة",
                configuredDiscountPercent = 90,
                startDateMillis = now - dayMs,
                endDateMillis = now + dayMs,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 2
            ),
            // Configured lower than real max (10%) -> shows 10%
            DiscountBannerItem(
                id = "b_active_lower",
                categoryId = CategoryId.HERBS_SPICES,
                title = "خصم سريع",
                description = "أعشاب مختارة",
                configuredDiscountPercent = 10,
                startDateMillis = now - dayMs,
                endDateMillis = now + dayMs,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 1
            ),
            // Disabled -> hidden
            DiscountBannerItem(
                id = "b_disabled",
                categoryId = CategoryId.HERBS_SPICES,
                title = "معطل",
                description = "",
                configuredDiscountPercent = 20,
                startDateMillis = now - dayMs,
                endDateMillis = now + dayMs,
                isEnabled = false,
                showInMainBanner = true,
                sortOrder = 0
            ),
            // Expired -> hidden
            DiscountBannerItem(
                id = "b_expired",
                categoryId = CategoryId.HERBS_SPICES,
                title = "منتهي",
                description = "",
                configuredDiscountPercent = 20,
                startDateMillis = now - 10 * dayMs,
                endDateMillis = now - dayMs,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 3
            ),
            // Not shown in main banner -> hidden
            DiscountBannerItem(
                id = "b_hidden_main",
                categoryId = CategoryId.HERBS_SPICES,
                title = "داخلي فقط",
                description = "",
                configuredDiscountPercent = 15,
                startDateMillis = now - dayMs,
                endDateMillis = now + dayMs,
                isEnabled = true,
                showInMainBanner = false,
                sortOrder = 4
            )
        )

        val active = computeActiveDiscountBanners(
            banners = banners,
            categories = CatalogData.categories,
            visibleProducts = herbsProducts,
            nowMillis = now
        )
        assertEquals(2, active.size)
        assertEquals("b_active_lower", active[0].item.id)
        assertEquals(10, active[0].effectiveDiscountPercent)
        assertEquals("b_active_capped", active[1].item.id)
        assertEquals(realHerbsMax, active[1].effectiveDiscountPercent)

        // When category has NO real discounts -> banner hides automatically
        val emptyActive = computeActiveDiscountBanners(
            banners = banners,
            categories = CatalogData.categories,
            visibleProducts = undiscountedProducts,
            nowMillis = now
        )
        assertTrue("No fake discounts should ever appear", emptyActive.isEmpty())
    }

    @Test
    fun `discount banners CRUD and reordering persist in Room`() = runBlocking {
        val now = System.currentTimeMillis()
        val initial = repository.observeDiscountBanners().first()
        assertTrue("Seed discount banners should load by default", initial.isNotEmpty())

        val newBanner = DiscountBannerItem(
            id = "bn_test_custom",
            categoryId = CategoryId.CLOTHES,
            title = "عرض شتوي خاص",
            description = "خصم حقيقي على الملابس",
            configuredDiscountPercent = 25,
            colorPreset = BannerColorPreset.CRIMSON.key,
            startDateMillis = now - 10_000L,
            endDateMillis = now + 86_400_000L,
            isEnabled = true,
            showInMainBanner = true,
            sortOrder = 0
        )
        repository.upsertDiscountBanner(newBanner)

        var list = repository.observeDiscountBanners().first()
        assertNotNull(list.find { it.id == "bn_test_custom" })

        val updated = newBanner.copy(title = "عرض شتوي محدث", isEnabled = false)
        repository.upsertDiscountBanner(updated)
        list = repository.observeDiscountBanners().first()
        val match = list.find { it.id == "bn_test_custom" }
        assertEquals("عرض شتوي محدث", match?.title)
        assertFalse(match?.isEnabled ?: true)

        if (list.size >= 2) {
            val first = list[0]
            val second = list[1]
            repository.swapDiscountBannerOrders(first, second)
            val reordered = repository.observeDiscountBanners().first()
            assertEquals(second.sortOrder, reordered.find { it.id == first.id }?.sortOrder)
            assertEquals(first.sortOrder, reordered.find { it.id == second.id }?.sortOrder)
        }

        repository.deleteDiscountBanner("bn_test_custom")
        assertNull(repository.observeDiscountBanners().first().find { it.id == "bn_test_custom" })
    }

    @Test
    fun `subcategories cover all 10 categories and support dynamic add edit delete`() = runBlocking {
        val seeded = repository.observeSubcategories().first()
        CategoryId.entries.forEach { catId ->
            assertTrue(
                "Category ${catId.name} must have seeded subcategories",
                seeded.any { it.categoryId == catId }
            )
        }

        val addedId = repository.upsertSubcategory(
            id = null,
            categoryId = CategoryId.HERBS_SPICES,
            title = "بهارات مشاوي فاخرة",
            sortOrder = 99
        )
        var afterAdd = repository.observeSubcategories().first()
        assertEquals("بهارات مشاوي فاخرة", afterAdd.find { it.id == addedId }?.title)

        repository.upsertSubcategory(
            id = addedId,
            categoryId = CategoryId.HERBS_SPICES,
            title = "خلطات مشاوي بلدي",
            sortOrder = 50
        )
        assertEquals("خلطات مشاوي بلدي", repository.observeSubcategories().first().find { it.id == addedId }?.title)

        repository.deleteSubcategory(addedId)
        assertNull(repository.observeSubcategories().first().find { it.id == addedId })
    }

    @Test
    fun `transport services CRUD works and renders as services instead of cart products`() {
        val initial = runBlocking {
            val seeded = repository.observeTransportServices().first()
            assertTrue("Transport services should be seeded", seeded.isNotEmpty())

            val newService = TransportService(
                id = "tr_test_1",
                subcategoryId = "sub_tr_local",
                providerName = "رحلة الفشن السريعة",
                vehicleType = "تاكسي / سيارة خاصة",
                route = "ميدان المحطة - الكورنيش",
                phone = "+201554867720",
                tripPrice = 35.0,
                scheduleNote = "طوال اليوم",
                isAvailable = true
            )
            repository.upsertTransportService(newService)
            assertNotNull(repository.observeTransportServices().first().find { it.id == "tr_test_1" })

            repository.upsertTransportService(newService.copy(tripPrice = 40.0, isAvailable = false))
            val updated = repository.observeTransportServices().first().find { it.id == "tr_test_1" }
            assertEquals(40.0, updated?.tripPrice ?: 0.0, 0.01)
            assertFalse(updated?.isAvailable ?: true)

            repository.deleteTransportService("tr_test_1")
            assertNull(repository.observeTransportServices().first().find { it.id == "tr_test_1" })
            seeded
        }

        val uiState = StoreUiState(
            selectedCategory = CategoryId.TRANSPORT,
            subcategories = Phase1SeedData.defaultSubcategories,
            transportServices = initial
        )
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                CategoriesScreen(
                    uiState = uiState,
                    onSearchChange = {},
                    onFilterClick = {},
                    onSelectCategory = {},
                    onSelectSubcategory = {},
                    onToggleOffersOnly = {},
                    onProductClick = {},
                    onToggleFavorite = {},
                    onQuickAdd = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("transport_card_${initial.first().id}").assertIsDisplayed()
        composeTestRule.onNodeWithTag("transport_whatsapp_${initial.first().id}").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("transport_call_${initial.first().id}").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `discount banner carousel click navigates to linked category`() {
        val activeBanners = computeActiveDiscountBanners(
            banners = Phase1SeedData.defaultDiscountBanners(),
            categories = CatalogData.categories,
            visibleProducts = CatalogData.products
        )
        assertTrue("Active banners should not be empty", activeBanners.isNotEmpty())
        val firstBanner = activeBanners.first()
        var clickedCategory: CategoryId? = null

        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                DiscountBannerCarousel(
                    activeBanners = activeBanners,
                    onBannerClick = { clickedCategory = it.category.id }
                )
            }
        }

        composeTestRule.onNodeWithTag("discount_banner_${firstBanner.item.id}").performClick()
        composeTestRule.waitForIdle()
        assertEquals(firstBanner.category.id, clickedCategory)
    }

    @Test
    fun `herbs spices category exists and prescription product blocks direct purchase`() {
        assertTrue(CatalogData.categories.any { it.id == CategoryId.HERBS_SPICES && it.title == "العطارة" })
        assertTrue(CatalogData.categories.any { it.id == CategoryId.TRANSPORT && it.title == "المواصلات" && it.id.isServiceCategory })
        assertTrue(CatalogData.products.any { it.categoryId == CategoryId.HERBS_SPICES })

        val prescriptionProduct = CatalogData.products.first { it.categoryId == CategoryId.PHARMACY }
            .copy(requiresPrescription = true)

        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                ProductDetailScreen(
                    product = prescriptionProduct,
                    isFavorite = false,
                    reviews = emptyList(),
                    currentUserId = "local_customer",
                    isSubmittingReview = false,
                    onBack = {},
                    onToggleFavorite = {},
                    onAddToCart = { _, _, _ -> },
                    onOrderNowWhatsApp = { _, _, _ -> },
                    onSubmitReview = { _, _, _ -> },
                    onDeleteReview = {},
                    subcategoryTitle = "أدوية بوصفة طبية"
                )
            }
        }

        composeTestRule.onNodeWithTag("detail_prescription_inquiry_button").assertIsDisplayed()
        assertTrue(
            "Direct add-to-cart button must be hidden for prescription products",
            composeTestRule.onAllNodesWithText("أضف للسلة").fetchSemanticsNodes().isEmpty()
        )
    }

    @Test
    fun `saving product with subcategoryId and requiresPrescription persists in Room`() = runBlocking {
        val addedId = repository.upsertProduct(
            productId = null,
            categoryId = CategoryId.PHARMACY,
            title = "دواء اختبار بوصفة",
            subtitle = "يتطلب وصفة معتمدة",
            description = "منتج لاختبار حفظ الحقول الجديدة",
            merchant = "صيدلية الفشن",
            price = 180.0,
            oldPrice = null,
            stockQty = 5,
            artType = ProductArtType.PHARMACY_BOTTLE,
            imagePath = null,
            variants = listOf("علبة"),
            colors = emptyList(),
            featuredOffer = false,
            bestSeller = false,
            isVisible = true,
            subcategoryId = "sub_ph_pain",
            requiresPrescription = true
        )
        val loaded = repository.observeAllManagedAndCatalogProducts().first().find { it.id == addedId }
        assertNotNull(loaded)
        assertEquals("sub_ph_pain", loaded?.subcategoryId)
        assertTrue(loaded?.requiresPrescription == true)
    }
}
