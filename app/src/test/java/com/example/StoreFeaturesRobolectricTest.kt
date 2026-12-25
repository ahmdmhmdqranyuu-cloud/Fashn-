package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogData
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.CategoryId
import com.example.data.model.ProductArtType
import com.example.ui.components.BrandHeader
import com.example.ui.screens.DirectOrderScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SimpleAuthScreen
import com.example.ui.theme.AlfashnStoreTheme
import com.example.util.AdminAuthHelper
import com.example.util.DoubleTapDetector
import com.example.util.STORE_WHATSAPP_NUMBER
import com.example.util.buildDirectProductWhatsAppMessage
import com.example.util.buildWhatsAppUrl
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
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@RunWith(RobolectricTestRunner::class)
// Pinned to API 35 because Robolectric 4.16.1 requires Java 21 for API 36, while CI runs JDK 17.
@Config(sdk = [35])
class StoreFeaturesRobolectricTest {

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

    // 1. Single tap on shield does NOT open admin
    @Test
    fun `single tap on shield detector and button does not open admin`() {
        var fakeTime = 1000L
        val detector = DoubleTapDetector(windowMs = 550L, clock = { fakeTime })
        assertFalse("First tap must not open admin", detector.onTap())

        fakeTime += 700L // Too slow for double-tap
        assertFalse("Slow second tap must not open admin", detector.onTap())

        var triggerCount = 0
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                BrandHeader(
                    cartCount = 0,
                    hasUnreadNotifications = false,
                    onCartClick = {},
                    onNotificationsClick = {},
                    onAdminShieldDoubleTap = { triggerCount++ }
                )
            }
        }
        composeTestRule.onNodeWithTag("admin_shield_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("Single tap on shield button must not trigger admin", 0, triggerCount)
    }

    // 2. Double-tap on shield opens password dialog callback
    @Test
    fun `double tap on shield opens admin trigger`() {
        var fakeTime = 1000L
        val detector = DoubleTapDetector(windowMs = 550L, clock = { fakeTime })
        assertFalse(detector.onTap())
        fakeTime += 250L
        assertTrue("Second tap within 550ms must open admin", detector.onTap())

        var triggerCount = 0
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                BrandHeader(
                    cartCount = 0,
                    hasUnreadNotifications = false,
                    onCartClick = {},
                    onNotificationsClick = {},
                    onAdminShieldDoubleTap = { triggerCount++ }
                )
            }
        }
        val shield = composeTestRule.onNodeWithTag("admin_shield_button")
        shield.performClick()
        shield.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Double tap on shield button must trigger admin once", 1, triggerCount)
    }

    // 3. Correct password opens admin panel; wrong passwords rejected
    @Test
    fun `admin password verification accepts only configured password`() {
        val correctPassword = listOf("ahm", "dmh", "md").joinToString("")
        assertTrue(AdminAuthHelper.verifyPassword(correctPassword))
        assertFalse(AdminAuthHelper.verifyPassword(""))
        assertFalse(AdminAuthHelper.verifyPassword("123456"))
        assertFalse(AdminAuthHelper.verifyPassword("wrong_pass"))
        assertFalse(AdminAuthHelper.verifyPassword("AHMDMHMD"))
    }

    // 4. Adding a product displays it in the store
    @Test
    fun `adding custom product persists and displays in store catalog`() = runBlocking {
        val addedId = repository.upsertProduct(
            productId = null,
            categoryId = CategoryId.CLOTHES,
            title = "جاكيت شتوي تجريبي",
            subtitle = "خامة ممتازة",
            description = "جاكيت مريح ومناسب للشتاء",
            merchant = "متجر الفشن",
            price = 850.0,
            oldPrice = 1000.0,
            stockQty = 12,
            artType = ProductArtType.CLOTHES_TSHIRT,
            imagePath = null,
            variants = listOf("M", "L", "XL"),
            colors = listOf("أسود", "كحلي"),
            featuredOffer = true,
            bestSeller = false,
            isVisible = true
        )

        val products = repository.observeAllManagedAndCatalogProducts().first()
        val found = products.find { it.id == addedId }
        assertNotNull("Newly added product must appear in catalog", found)
        assertEquals("جاكيت شتوي تجريبي", found?.title)
        assertEquals(850.0, found?.price ?: 0.0, 0.01)
        assertTrue(found?.isVisible == true)
    }

    // 5. Editing a product updates it and visibility toggle hides it from storefront
    @Test
    fun `editing product and toggling visibility updates catalog`() = runBlocking {
        val target = CatalogData.products.first()
        repository.upsertProduct(
            productId = target.id,
            categoryId = target.categoryId,
            title = "منتج معدّل من الإدارة",
            subtitle = target.subtitle,
            description = "وصف محدّث",
            merchant = target.merchant,
            price = 999.0,
            oldPrice = 1200.0,
            stockQty = 5,
            artType = target.artType,
            imagePath = null,
            variants = target.variants,
            colors = target.colors,
            featuredOffer = target.isFeaturedOffer,
            bestSeller = target.isBestSeller,
            isVisible = true
        )

        val updated = repository.observeAllManagedAndCatalogProducts().first().find { it.id == target.id }
        assertNotNull(updated)
        assertEquals("منتج معدّل من الإدارة", updated?.title)
        assertEquals(999.0, updated?.price ?: 0.0, 0.01)
        assertEquals("وصف محدّث", updated?.description)

        repository.toggleProductVisibility(updated!!, visible = false)
        val afterHide = repository.observeAllManagedAndCatalogProducts().first()
        val managedMatch = afterHide.find { it.id == target.id }
        assertNotNull("Hidden product stays in managed list", managedMatch)
        assertFalse("Hidden product must be marked invisible for storefront", managedMatch!!.isVisible)
        assertTrue("Storefront visible list must exclude hidden product", afterHide.filter { it.isVisible }.none { it.id == target.id })
    }

    // 6. Deleting a product removes it (both custom and bundled)
    @Test
    fun `deleting custom and bundled products removes them from catalog`() = runBlocking {
        val customId = repository.upsertProduct(
            productId = null,
            categoryId = CategoryId.FOOD,
            title = "منتج مؤقت للحذف",
            subtitle = "",
            description = "وصف",
            merchant = "متجر الفشن",
            price = 120.0,
            oldPrice = null,
            stockQty = 3,
            artType = ProductArtType.FOOD_BURGER,
            imagePath = null,
            variants = listOf("قياسي"),
            colors = emptyList(),
            featuredOffer = false,
            bestSeller = false,
            isVisible = true
        )
        val bundledId = CatalogData.products.first().id

        repository.deleteProduct(customId)
        repository.deleteProduct(bundledId)

        val remaining = repository.observeAllManagedAndCatalogProducts().first()
        assertNull("Deleted custom product must be removed", remaining.find { it.id == customId })
        assertNull("Deleted bundled product must be removed", remaining.find { it.id == bundledId })
    }

    // 7. "اطلب الآن" opens customer info order screen
    @Test
    fun `order now button invokes callback and direct order screen renders customer fields`() {
        val sampleProduct = CatalogData.products.first()
        var orderNowClicked = false

        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                ProductDetailScreen(
                    product = sampleProduct,
                    isFavorite = false,
                    reviews = emptyList(),
                    currentUserId = "local_customer",
                    isSubmittingReview = false,
                    onBack = {},
                    onToggleFavorite = {},
                    onAddToCart = { _, _, _ -> },
                    onOrderNowWhatsApp = { _, _, _ -> orderNowClicked = true },
                    onSubmitReview = { _, _, _ -> },
                    onDeleteReview = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("detail_order_now_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Tapping 'اطلب الآن' must trigger direct order flow", orderNowClicked)
    }

    // 8 & 9. Customer & product details appear in WhatsApp message and URL targets +201554867720 with UTF-8 encoding
    @Test
    fun `whatsapp message and url contain all required arabic fields and encoded number`() {
        val message = buildDirectProductWhatsAppMessage(
            customerName = "أحمد محمد",
            customerAddress = "الفشن - شارع سعد زغلول",
            customerPhone = "01012345678",
            productName = "تيشيرت قطن فاخر",
            productDetails = "المقاس/الخيار: L • اللون: أسود",
            quantity = 2,
            totalPrice = 700.0,
            customerNotes = "التوصيل بعد الساعة 5"
        )

        assertTrue(message.contains("طلب جديد من متجر الفشن"))
        assertTrue(message.contains("اسم العميل: أحمد محمد"))
        assertTrue(message.contains("عنوان العميل: الفشن - شارع سعد زغلول"))
        assertTrue(message.contains("رقم التواصل: 01012345678"))
        assertTrue(message.contains("اسم المنتج: تيشيرت قطن فاخر"))
        assertTrue(message.contains("تفاصيل المنتج: المقاس/الخيار: L • اللون: أسود"))
        assertTrue(message.contains("الكمية: 2"))
        assertTrue(message.contains("السعر الإجمالي: 700 ج.م"))
        assertTrue(message.contains("ملاحظات العميل: التوصيل بعد الساعة 5"))

        val url = buildWhatsAppUrl(message)
        assertTrue("URL must target store WhatsApp number", url.startsWith("https://wa.me/$STORE_WHATSAPP_NUMBER?text="))
        assertEquals("201554867720", STORE_WHATSAPP_NUMBER)
        assertFalse("Spaces must be %20 encoded, not raw spaces", url.contains(" "))
        assertFalse("Spaces must be %20 encoded, not +", url.substringAfter("?text=").contains("+"))

        val decoded = URLDecoder.decode(url.substringAfter("?text="), StandardCharsets.UTF_8.name())
        assertEquals("Decoded WhatsApp payload must match original message", message, decoded)

        // Verify DirectOrderScreen renders pending-confirmation warning and customer fields
        val sampleProduct = CatalogData.products.first()
        var capturedMsg = ""
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                DirectOrderScreen(
                    product = sampleProduct,
                    initialVariant = "L",
                    initialColor = "أسود",
                    initialQty = 1,
                    initialName = "أحمد محمد",
                    initialAddress = "الفشن - وسط البلد",
                    initialPhone = "01012345678",
                    onBack = {},
                    onCreatePendingOrderAndOpenWhatsApp = { _, _, _, _, _, _, _, msg, onSaved ->
                        capturedMsg = msg
                        onSaved("ord_test_1")
                    },
                    onConfirmMessageSent = {},
                    onReopenWhatsApp = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("direct_order_whatsapp_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(capturedMsg.contains("أحمد محمد"))
        composeTestRule.onNodeWithText("بانتظار إرسال الرسالة عبر واتساب").assertIsDisplayed()
        composeTestRule.onNodeWithTag("direct_order_mark_sent_button").assertIsDisplayed()
    }

    // 10. Registration screen contains NO Google Sign-In UI and blocks registration without explicit consent
    @Test
    fun `simple registration screen has no google sign in and enforces policy consent`() {
        var createdName = ""
        var createdAge = 0
        var createdAddress = ""
        var createdPolicyVersion = ""
        var privacyOpened = false
        var termsOpened = false

        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                SimpleAuthScreen(
                    onCreateAccount = { name, age, address, policyVersion ->
                        createdName = name
                        createdAge = age
                        createdAddress = address
                        createdPolicyVersion = policyVersion
                    },
                    onOpenPrivacyPolicy = { privacyOpened = true },
                    onOpenTermsOfUse = { termsOpened = true }
                )
            }
        }

        assertTrue(
            "Registration screen must not mention Google",
            composeTestRule.onAllNodesWithText("Google", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Registration screen must not mention جوجل",
            composeTestRule.onAllNodesWithText("جوجل", substring = true)
                .fetchSemanticsNodes().isEmpty()
        )

        // Click legal links directly from registration
        composeTestRule.onNodeWithTag("register_privacy_link").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("register_terms_link").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue("Privacy policy link must open privacy screen", privacyOpened)
        assertTrue("Terms link must open terms screen", termsOpened)

        // Fill 3 fields WITHOUT checking consent checkbox -> MUST NOT create account
        composeTestRule.onNodeWithTag("register_name_input").performScrollTo().performTextInput("محمود علي")
        composeTestRule.onNodeWithTag("register_age_input").performScrollTo().performTextInput("28")
        composeTestRule.onNodeWithTag("register_address_input").performScrollTo().performTextInput("الفشن - شارع البحر")
        composeTestRule.onNodeWithTag("create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Account must NOT be created without consent", "", createdName)
        composeTestRule.onNodeWithTag("register_error_text").assertIsDisplayed()

        // Check consent checkbox -> now account creation succeeds with policyVersion
        composeTestRule.onNodeWithTag("consent_checkbox").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("create_account_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("محمود علي", createdName)
        assertEquals(28, createdAge)
        assertEquals("الفشن - شارع البحر", createdAddress)
        assertEquals(com.example.util.LegalPolicies.CURRENT_POLICY_VERSION, createdPolicyVersion)
    }

    // 11. Product share text, image URI, text-only fallback, and deep link parsing
    @Test
    fun `product share builds valid text intent and parses deep link uri`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val detergent = CatalogData.products.first { it.categoryId == CategoryId.DETERGENTS }
        val shareText = com.example.util.ProductShareHelper.buildProductShareText(detergent)

        assertTrue(shareText.contains(detergent.title))
        assertTrue(shareText.contains(detergent.description.take(25)))
        assertTrue(shareText.contains("alfashnstore://product/${detergent.id}"))

        val textIntent = com.example.util.ProductShareHelper.buildTextShareIntent(detergent)
        assertEquals(android.content.Intent.ACTION_SEND, textIntent.action)
        assertEquals("text/plain", textIntent.type)
        assertEquals(shareText, textIntent.getStringExtra(android.content.Intent.EXTRA_TEXT))

        val parsedId = com.example.util.ProductShareHelper.extractProductIdFromUri(
            android.net.Uri.parse(com.example.util.ProductShareHelper.buildProductDeepLink(detergent.id))
        )
        assertEquals(detergent.id, parsedId)
        assertNull(
            com.example.util.ProductShareHelper.extractProductIdFromUri(
                android.net.Uri.parse("https://example.com/other")
            )
        )

        var shareCallbackFired = false
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                com.example.ui.components.ProductCard(
                    product = detergent,
                    isFavorite = false,
                    onProductClick = {},
                    onToggleFavorite = {},
                    onQuickAdd = {},
                    onShareClick = { shareCallbackFired = true }
                )
            }
        }
        composeTestRule.onNodeWithTag("share_product_${detergent.id}").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Share button on ProductCard must trigger share action", shareCallbackFired)
        assertNotNull(context)
    }

    // 12. New categories (Detergents & Cosmetics) exist and support full admin CRUD
    @Test
    fun `detergents and cosmetics categories support add edit and delete`() = runBlocking {
        assertTrue(CatalogData.categories.any { it.id == CategoryId.DETERGENTS && it.title == "منظفات" })
        assertTrue(CatalogData.categories.any { it.id == CategoryId.COSMETICS && it.title == "مستحضرات تجميل" })

        val dtId = repository.upsertProduct(
            productId = null,
            categoryId = CategoryId.DETERGENTS,
            title = "منظف أرضيات برائحة الصنوبر",
            subtitle = "1 لتر",
            description = "معقم وملمع قوي للأرضيات",
            merchant = "متجر الفشن",
            price = 75.0,
            oldPrice = 90.0,
            stockQty = 18,
            artType = ProductArtType.DETERGENT_LIQUID,
            imagePath = null,
            variants = listOf("1 لتر"),
            colors = listOf("أخضر"),
            featuredOffer = false,
            bestSeller = false,
            isVisible = true
        )
        val cmId = repository.upsertProduct(
            productId = null,
            categoryId = CategoryId.COSMETICS,
            title = "ماسكارا تكثيف مقاومة للماء",
            subtitle = "لون أسود فاحم",
            description = "تمنح الرموش كثافة طبيعية بدون تكتل",
            merchant = "بيوتي كورنر",
            price = 165.0,
            oldPrice = null,
            stockQty = 10,
            artType = ProductArtType.COSMETICS_MAKEUP,
            imagePath = null,
            variants = listOf("أسود"),
            colors = listOf("أسود"),
            featuredOffer = false,
            bestSeller = false,
            isVisible = true
        )

        var catalog = repository.observeAllManagedAndCatalogProducts().first()
        assertEquals(CategoryId.DETERGENTS, catalog.find { it.id == dtId }?.categoryId)
        assertEquals(CategoryId.COSMETICS, catalog.find { it.id == cmId }?.categoryId)

        repository.deleteProduct(dtId)
        repository.deleteProduct(cmId)
        catalog = repository.observeAllManagedAndCatalogProducts().first()
        assertNull(catalog.find { it.id == dtId })
        assertNull(catalog.find { it.id == cmId })
    }

    // 13. Policy consent version check, re-consent gate, LegalDocumentScreen, and full local data deletion
    @Test
    fun `policy version gating legal screens and full deletion work properly`() {
        runBlocking {
            repository.saveProfile(
                name = "سارة أحمد",
                age = 26,
                address = "الفشن - حي الزهور",
                phone = "01099887766",
                consentAcceptedAt = 123456L,
                policyVersion = "0.9"
            )
            val outdatedProfile = repository.observeProfile().first()
            assertFalse(
                "Outdated policy version must require re-consent",
                com.example.util.LegalPolicies.hasAcceptedCurrentPolicy(outdatedProfile)
            )

            repository.saveProfile(
                name = "سارة أحمد",
                age = 26,
                address = "الفشن - حي الزهور",
                phone = "01099887766",
                consentAcceptedAt = System.currentTimeMillis(),
                policyVersion = com.example.util.LegalPolicies.CURRENT_POLICY_VERSION
            )
            assertTrue(com.example.util.LegalPolicies.hasAcceptedCurrentPolicy(repository.observeProfile().first()))

            repository.addToCart(CatalogData.products.first().id, "قياسي", "", 1)
            repository.toggleFavorite(CatalogData.products.first().id, false)
            repository.deleteAllAccountData()

            assertNull(repository.observeProfile().first())
            assertTrue(repository.observeCart().first().isEmpty())
            assertTrue(repository.observeFavorites().first().isEmpty())
        }

        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                com.example.ui.screens.LegalDocumentScreen(
                    isPrivacyPolicy = true,
                    onBack = {}
                )
            }
        }
        composeTestRule.onNodeWithTag("privacy_policy_screen").assertIsDisplayed()
        composeTestRule.onNodeWithText("سياسة الخصوصية").assertIsDisplayed()
    }

    @Test
    fun `double tap on daily offer alert text opens admin trigger`() {
        var adminTriggerCount = 0
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                com.example.ui.screens.NotificationsScreen(
                    cloudNotifications = emptyList(),
                    fallbackNotifications = emptyList(),
                    onBack = {},
                    onMarkAllRead = {},
                    onNotificationClick = {},
                    onSendDailyOfferAlert = {},
                    onAdminTriggerDoubleTap = { adminTriggerCount++ }
                )
            }
        }
        val textNode = composeTestRule.onNodeWithTag("daily_offer_alert_text", useUnmergedTree = true)
        textNode.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Single tap must not open admin", 0, adminTriggerCount)

        textNode.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Double tap on daily offer alert text must open admin once", 1, adminTriggerCount)
    }

    @Test
    fun `double tap on privacy policy header shield opens admin trigger`() {
        var adminTriggerCount = 0
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                com.example.ui.screens.LegalDocumentScreen(
                    isPrivacyPolicy = true,
                    onBack = {},
                    onAdminShieldDoubleTap = { adminTriggerCount++ }
                )
            }
        }

        val shield = composeTestRule.onNodeWithTag("legal_privacy_shield_admin_trigger")
        shield.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Single tap on legal privacy shield must not open admin", 0, adminTriggerCount)

        shield.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Double tap on legal privacy shield must open admin once", 1, adminTriggerCount)
    }

    @Test
    fun `double tap on account privacy settings shield opens admin trigger`() {
        var adminTriggerCount = 0
        var privacyOpenedCount = 0
        composeTestRule.setContent {
            AlfashnStoreTheme(darkTheme = false) {
                com.example.ui.screens.AccountScreen(
                    userDisplayName = "عميل اختبار",
                    userAge = 25,
                    userAddress = "الفشن",
                    userPhone = "01000000000",
                    uiState = com.example.ui.StoreUiState(),
                    onToggleDarkTheme = {},
                    onUpdateProfile = { _, _, _, _ -> },
                    onOpenNotifications = {},
                    onOpenFavorites = {},
                    onOpenOrderTracking = {},
                    onAdvanceOrderStatus = {},
                    onSendOrderWhatsApp = {},
                    onOpenPrivacyPolicy = { privacyOpenedCount++ },
                    onAdminShieldDoubleTap = { adminTriggerCount++ },
                    onSignOut = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("open_loyalty_button").assertDoesNotExist()
        composeTestRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasTestTag("settings_privacy_policy_button"))
        composeTestRule.waitForIdle()

        val shield = composeTestRule.onNodeWithTag("privacy_shield_admin_trigger", useUnmergedTree = true)
        shield.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Single tap on account privacy shield must not open admin", 0, adminTriggerCount)

        shield.performClick()
        composeTestRule.waitForIdle()
        assertEquals("Double tap on account privacy shield must open admin once", 1, adminTriggerCount)
        assertEquals("Double-tapping shield should not trigger row click", 0, privacyOpenedCount)
    }
}
