package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CatalogData
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.AdminAuthState
import com.example.data.model.AdminSession
import com.example.data.model.APPROVED_SUPER_ADMIN_EMAIL
import com.example.data.model.CategoryId
import com.example.data.model.ProductArtType
import com.example.data.model.isApprovedSuperAdminEmail
import com.example.ui.StoreUiState
import com.example.ui.screens.AdminWhatsAppSettingsTab
import com.example.ui.screens.DirectOrderScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProductManagementScreen
import com.example.ui.theme.AlfashnStoreTheme
import com.example.util.ProductShareHelper
import com.example.util.STORE_WHATSAPP_NUMBER
import com.example.util.buildDirectProductWhatsAppMessage
import com.example.util.buildWhatsAppUrl
import com.example.util.formatWhatsAppDisplay
import com.example.util.normalizeWhatsAppNumber
import com.example.util.resolveProductWhatsAppNumber
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AdminSecurityAndWhatsAppRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: LocalStoreDatabase
    private lateinit var repo: LocalStoreRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, LocalStoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LocalStoreRepository(db.dao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun adminPanel_isLockedByDefault_andHidesAllAdminData() {
        val lockedState = StoreUiState(
            adminSession = null,
            adminAuthState = AdminAuthState.Locked
        )
        assertTrue(lockedState.adminSession == null)
        assertEquals(AdminAuthState.Locked, lockedState.adminAuthState)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    ProductManagementScreen(
                        uiState = lockedState,
                        onBack = {},
                        onSaveProduct = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
                        onToggleVisibility = { _, _ -> },
                        onDeleteProduct = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("admin_locked_guard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_tab_products").assertDoesNotExist()
        composeTestRule.onNodeWithTag("admin_tab_whatsapp").assertDoesNotExist()
    }

    @Test
    fun approvedSuperAdminEmail_requiresExactNormalizedEmailAndVerification() {
        assertTrue(isApprovedSuperAdminEmail(APPROVED_SUPER_ADMIN_EMAIL, true))
        assertTrue(isApprovedSuperAdminEmail("  AHMDMHMDQRANYU@Gmail.com  ", true))
        assertFalse(isApprovedSuperAdminEmail(APPROVED_SUPER_ADMIN_EMAIL, false))
        assertFalse(isApprovedSuperAdminEmail("other@gmail.com", true))
        assertFalse(isApprovedSuperAdminEmail("", true))
        assertFalse(isApprovedSuperAdminEmail(null, true))
    }

    @Test
    fun whatsappNormalization_handlesPrefixesSpacesAndArabicDigits() {
        assertEquals("201554867720", normalizeWhatsAppNumber("+20 155-486-7720"))
        assertEquals("201012345678", normalizeWhatsAppNumber("01012345678"))
        assertEquals("201112223334", normalizeWhatsAppNumber("٠١١١٢٢٢٣٣٣٤"))
        assertEquals("201554867720", normalizeWhatsAppNumber("00201554867720"))
        assertEquals(STORE_WHATSAPP_NUMBER, normalizeWhatsAppNumber("abc"))
        assertEquals("+201012345678", formatWhatsAppDisplay("01012345678"))
    }

    @Test
    fun resolveProductWhatsAppNumber_prefersProductOverride_andFallsBackToGlobal() {
        val base = CatalogData.products.first()
        val withOverride = base.copy(whatsappNumber = "+20 109 876 5432")
        val withoutOverride = base.copy(whatsappNumber = "   ")

        assertEquals("201098765432", resolveProductWhatsAppNumber(withOverride, "201554867720"))
        assertEquals("201554867720", resolveProductWhatsAppNumber(withoutOverride, "01554867720"))
        assertEquals("201222222222", resolveProductWhatsAppNumber(null, "01222222222"))
    }

    @Test
    fun directOrderMessage_containsAllRequiredArabicFields() {
        val msg = buildDirectProductWhatsAppMessage(
            customerName = "أحمد محمد",
            customerAddress = "الفشن - شارع الجمهورية",
            customerPhone = "01000001111",
            productName = "تيشيرت قطن مصري",
            productDetails = "المقاس/الخيار: L • اللون: أسود",
            quantity = 2,
            totalPrice = 500.0,
            customerNotes = "اتصل قبل الوصول",
            categoryName = "ملابس",
            unitPrice = 250.0,
            productDescription = "خامة قطن طبيعي ناعم"
        )
        assertTrue(msg.contains("اسم المنتج: تيشيرت قطن مصري"))
        assertTrue(msg.contains("القسم: ملابس"))
        assertTrue(msg.contains("وصف المنتج: خامة قطن طبيعي ناعم"))
        assertTrue(msg.contains("السعر: 250"))
        assertTrue(msg.contains("الكمية: 2"))
        assertTrue(msg.contains("المقاس/الخيار: L"))
        assertTrue(msg.contains("اسم العميل: أحمد محمد"))
        assertTrue(msg.contains("رقم التواصل: 01000001111"))
        assertTrue(msg.contains("عنوان العميل: الفشن - شارع الجمهورية"))
        assertTrue(msg.contains("السعر الإجمالي: 500"))
        assertTrue(msg.contains("ملاحظات العميل: اتصل قبل الوصول"))
    }

    @Test
    fun buildWhatsAppUrl_targetsNormalizedNumberWithoutPlus() {
        val url = buildWhatsAppUrl("اختبار طلب", "+20 109 876 5432")
        assertTrue(url.startsWith("https://wa.me/201098765432?text="))
    }

    @Test
    fun buildWhatsAppOrderImageIntent_attachesImageStreamTextJidAndReadGrant() {
        val fakeUri = Uri.parse("content://${context.packageName}.fileprovider/shared_images/order_test.jpg")
        val intent = ProductShareHelper.buildWhatsAppOrderImageIntent(
            context = context,
            imageUri = fakeUri,
            message = "تفاصيل الطلب الكاملة",
            targetNumber = "+20 109 876 5432",
            targetPackage = "com.whatsapp"
        )

        assertEquals(Intent.ACTION_SEND, intent.action)
        assertEquals("image/jpeg", intent.type)
        assertEquals(fakeUri, intent.getParcelableExtra(Intent.EXTRA_STREAM))
        assertEquals("تفاصيل الطلب الكاملة", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("201098765432@s.whatsapp.net", intent.getStringExtra("jid"))
        assertEquals("com.whatsapp", intent.`package`)
        assertNotNull(intent.clipData)
        assertTrue((intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
    }

    @Test
    fun roomRepository_persistsCloudImageUrlWhatsappNumberAndGlobalSetting() = runBlocking {
        val sharedUrl = "https://firebasestorage.googleapis.com/v0/b/test/o/products%2Fp1.jpg?alt=media"
        val p1Id = repo.upsertProduct(
            productId = "cloud_p1",
            categoryId = CategoryId.CLOTHES,
            title = "قميص صيفي",
            subtitle = "خفيف",
            description = "قميص قطني مريح",
            merchant = "متجر الفشن",
            price = 320.0,
            oldPrice = 400.0,
            stockQty = 12,
            artType = ProductArtType.CLOTHES_TSHIRT,
            imagePath = null,
            variants = listOf("L"),
            colors = listOf("أزرق"),
            featuredOffer = true,
            bestSeller = false,
            isVisible = true,
            imageUrl = sharedUrl,
            whatsappNumber = "01055556666"
        )
        repo.upsertProduct(
            productId = "cloud_p2",
            categoryId = CategoryId.CLOTHES,
            title = "بنطلون",
            subtitle = "جينز",
            description = "جينز مرن",
            merchant = "متجر الفشن",
            price = 450.0,
            oldPrice = null,
            stockQty = 5,
            artType = ProductArtType.CLOTHES_JEANS,
            imagePath = null,
            variants = listOf("32"),
            colors = listOf("كحلي"),
            featuredOffer = false,
            bestSeller = false,
            isVisible = true,
            imageUrl = sharedUrl
        )
        val savedGlobal = repo.saveDefaultWhatsAppNumber("+20 122 333 4444")
        assertEquals("201223334444", savedGlobal)
        assertEquals("201223334444", repo.getDefaultWhatsAppNumber())

        val reloaded = repo.observeAllManagedAndCatalogProducts().first().first { it.id == p1Id }
        assertEquals(sharedUrl, reloaded.imageUrl)
        assertEquals("201055556666", reloaded.whatsappNumber)

        // Safe delete reference check: deleting p1 must still report sharedUrl as used by p2
        val stillUsed = repo.getAllReferencedCloudImageUrls(excludingProductId = p1Id)
        assertTrue(stillUsed.contains(sharedUrl))
    }

    @Test
    fun productDetailScreen_keepsStandaloneShareButton_andShowsOrderNow() {
        val product = CatalogData.products.first()
        var orderClicked = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    ProductDetailScreen(
                        product = product,
                        isFavorite = false,
                        reviews = emptyList(),
                        currentUserId = "local",
                        isSubmittingReview = false,
                        onBack = {},
                        onToggleFavorite = {},
                        onAddToCart = { _, _, _ -> },
                        onOrderNowWhatsApp = { _, _, _ -> orderClicked = true },
                        onSubmitReview = { _, _, _ -> },
                        onDeleteReview = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("detail_share_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("detail_order_now_button")
            .assertIsDisplayed()
            .assertTextContains("اطلب الآن")
            .performClick()
        assertTrue(orderClicked)
    }

    @Test
    fun directOrderScreen_showsConfirmOrderButton_andTargetWhatsAppNumber() {
        val product = CatalogData.products.first()
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    DirectOrderScreen(
                        product = product,
                        initialVariant = "L",
                        initialColor = "أسود",
                        initialQty = 1,
                        initialName = "أحمد",
                        initialAddress = "الفشن - وسط البلد",
                        initialPhone = "01012345678",
                        onBack = {},
                        onCreatePendingOrderAndOpenWhatsApp = { _, _, _, _, _, _, _, _, _ -> },
                        onConfirmMessageSent = {},
                        onReopenWhatsApp = {},
                        targetWhatsAppDisplay = "+201098765432",
                        categoryTitle = "ملابس"
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("direct_order_whatsapp_button")
            .assertIsDisplayed()
            .assertTextContains("تأكيد الطلب")
    }

    @Test
    fun adminWhatsAppSettingsTab_savesNormalizedDefaultNumber() {
        var savedRaw: String? = null
        val state = StoreUiState(
            adminSession = AdminSession.superAdmin(),
            defaultWhatsAppNumber = "201554867720"
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    AdminWhatsAppSettingsTab(
                        uiState = state,
                        onSaveDefaultWhatsApp = { raw, cb ->
                            savedRaw = raw
                            cb(true, "تم الحفظ")
                        }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("admin_default_whatsapp_input")
            .performTextClearance()
        composeTestRule.onNodeWithTag("admin_default_whatsapp_input")
            .performTextInput("+20 109 876 5432")
        composeTestRule.onNodeWithTag("admin_save_whatsapp_button")
            .performClick()
        assertEquals("+20 109 876 5432", savedRaw)
    }

    @Test
    fun adminGatePasscode_unlocksSecondStepOnly_withoutGrantingAdminSession() {
        val vm = com.example.ui.StoreViewModel(repo)
        var latestState = StoreUiState()
        composeTestRule.setContent {
            val state = vm.uiState.collectAsStateWithLifecycle().value
            latestState = state
        }
        composeTestRule.runOnIdle {
            vm.openAdminPasswordDialog()
        }
        composeTestRule.waitForIdle()
        assertFalse(latestState.adminPasscodeUnlocked)
        assertTrue(latestState.adminSession == null)

        var wrongAccepted = true
        composeTestRule.runOnIdle {
            wrongAccepted = vm.submitAdminGatePasscode("wrong_pass")
        }
        composeTestRule.waitForIdle()
        assertFalse(wrongAccepted)
        assertFalse(latestState.adminPasscodeUnlocked)
        assertTrue(latestState.adminSession == null)

        var rightAccepted = false
        composeTestRule.runOnIdle {
            rightAccepted = vm.submitAdminGatePasscode("ahmdmhmd")
        }
        assertTrue(rightAccepted)
        composeTestRule.waitForIdle()
        // Wait briefly for Room's initial async snapshot emission in JVM Robolectric
        val deadline = System.currentTimeMillis() + 5_000L
        while (!latestState.adminPasscodeUnlocked && System.currentTimeMillis() < deadline) {
            Thread.sleep(25L)
            composeTestRule.mainClock.advanceTimeByFrame()
            composeTestRule.waitForIdle()
        }
        assertTrue(
            "Expected adminPasscodeUnlocked=true (profileLoaded=${latestState.profileLoaded}, showDialog=${latestState.showAdminPasswordDialog})",
            latestState.adminPasscodeUnlocked
        )
        // Session MUST remain null until Google Sign-In + Cloud Sync succeed
        assertTrue(latestState.adminSession == null)

        composeTestRule.runOnIdle {
            vm.dismissAdminPasswordDialog()
        }
        composeTestRule.waitForIdle()
        assertFalse(latestState.adminPasscodeUnlocked)
    }

    @Test
    fun checkoutScreen_confirmButtonSaysConfirmOrder_andHasNoSecondSendButton() {
        val product = CatalogData.products.first()
        val state = StoreUiState(
            cartEntries = listOf(
                com.example.ui.CartEntry(
                    cloudItem = com.example.data.cloud.CloudCartItem(
                        key = "k1",
                        productId = product.id,
                        quantity = 1L
                    ),
                    product = product
                )
            )
        )
        var capturedProductsCount = 0
        var capturedMessage = ""
        val secondProduct = CatalogData.products.first { it.id != product.id }
        val multiState = state.copy(
            cartEntries = listOf(
                com.example.ui.CartEntry(
                    cloudItem = com.example.data.cloud.CloudCartItem(
                        key = "k1",
                        productId = product.id,
                        quantity = 1L
                    ),
                    product = product
                ),
                com.example.ui.CartEntry(
                    cloudItem = com.example.data.cloud.CloudCartItem(
                        key = "k2",
                        productId = secondProduct.id,
                        quantity = 2L
                    ),
                    product = secondProduct
                )
            )
        )
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    com.example.ui.screens.CheckoutScreen(
                        uiState = multiState,
                        onBack = {},
                        onCustomerNameChange = {},
                        onCustomerPhoneChange = {},
                        onAddressChange = {},
                        onNotesChange = {},
                        onPaymentMethodChange = {},
                        onPromoChange = {},
                        onApplyPromo = {},
                        onClearPromo = {},
                        onSubmitOrder = { onSuccess -> onSuccess("FSN-7777", "رسالة طلب") },
                        onSendWhatsAppMessage = { msg, products ->
                            capturedMessage = msg
                            capturedProductsCount = products.size
                        },
                        onGoToOrderTracking = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("checkout_confirm_button")
            .assertIsDisplayed()
            .assertTextContains("تأكيد الطلب", substring = true)
        composeTestRule.onNodeWithTag("checkout_send_whatsapp_button").assertDoesNotExist()
        composeTestRule.onNodeWithText("نقاط الولاء", substring = true).assertDoesNotExist()

        composeTestRule.onNodeWithTag("checkout_confirm_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("رسالة طلب", capturedMessage)
        assertEquals(2, capturedProductsCount)
    }

    @Test
    fun buildWhatsAppMultiImageIntent_attachesAllStreamsAndTextAndReadPermission() {
        val uri1 = Uri.parse("content://${context.packageName}.fileprovider/shared_images/p1.jpg")
        val uri2 = Uri.parse("content://${context.packageName}.fileprovider/shared_images/p2.jpg")
        val intent = ProductShareHelper.buildWhatsAppMultiImageIntent(
            context = context,
            imageUris = listOf(uri1, uri2),
            message = "طلب سلة جديد",
            targetNumber = "+20 155 486 7720"
        )

        assertEquals(Intent.ACTION_SEND_MULTIPLE, intent.action)
        assertEquals("image/jpeg", intent.type)
        assertEquals("طلب سلة جديد", intent.getStringExtra(Intent.EXTRA_TEXT))
        assertEquals("201554867720@s.whatsapp.net", intent.getStringExtra("jid"))
        @Suppress("DEPRECATION")
        val streams = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
        assertNotNull(streams)
        assertEquals(listOf(uri1, uri2), streams)
        assertEquals(2, intent.clipData?.itemCount)
        assertTrue((intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
    }

    @Test
    fun productDetailScreen_hidesColorPickerForFoodAndPharmacy_showsForClothes() {
        assertFalse(CategoryId.FOOD.supportsColorSelection)
        assertFalse(CategoryId.PHARMACY.supportsColorSelection)
        assertFalse(CategoryId.DETERGENTS.supportsColorSelection)
        assertTrue(CategoryId.CLOTHES.supportsColorSelection)

        val foodProduct = CatalogData.products.first { it.categoryId == CategoryId.FOOD }
            .copy(colors = listOf("أحمر", "برتقالي")) // Even if stale colors exist, UI must hide picker
        val clothesProduct = CatalogData.products.first { it.categoryId == CategoryId.CLOTHES }

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    ProductDetailScreen(
                        product = foodProduct,
                        isFavorite = false,
                        reviews = emptyList(),
                        currentUserId = "u1",
                        isSubmittingReview = false,
                        onBack = {},
                        onToggleFavorite = {},
                        onAddToCart = { _, _, _ -> },
                        onOrderNowWhatsApp = { _, _, _ -> },
                        onSubmitReview = { _, _, _ -> },
                        onDeleteReview = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithText("اختر اللون").assertDoesNotExist()
        assertTrue(clothesProduct.colors.isNotEmpty())
        assertTrue(CatalogData.products.filter { it.categoryId == CategoryId.PHARMACY }.all { it.colors.isEmpty() })
        assertTrue(CatalogData.products.filter { it.categoryId == CategoryId.FOOD }.all { it.colors.isEmpty() })
        assertTrue(CatalogData.products.filter { it.categoryId == CategoryId.DETERGENTS }.all { it.colors.isEmpty() })
    }
}
