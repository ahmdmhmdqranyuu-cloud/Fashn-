package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.LocalStoreDatabase
import com.example.data.local.LocalStoreRepository
import com.example.data.model.AdminSession
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.ui.StoreUiState
import com.example.ui.screens.AdminWhatsAppSettingsTab
import com.example.ui.theme.AlfashnStoreTheme
import com.example.util.TelegramImageStorageHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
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
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class TelegramImageStorageTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: LocalStoreDatabase
    private lateinit var repo: LocalStoreRepository

    private val sampleFileId = "AgACAgIAAxkBAAIB_real_tg_file_id_987654"
    private val sampleProxy = "https://alfashn-telegram-proxy.example.workers.dev"

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, LocalStoreDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = LocalStoreRepository(db.dao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun fakeClient(
        code: Int = 200,
        bodyJson: String = "",
        ioException: IOException? = null,
        onRequest: (okhttp3.Request) -> Unit = {}
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val req = chain.request()
            onRequest(req)
            if (ioException != null) throw ioException
            Response.Builder()
                .request(req)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message(if (code in 200..299) "OK" else "ERR")
                .body(bodyJson.toResponseBody("application/json; charset=utf-8".toMediaType()))
                .build()
        }
        .build()

    @Test
    fun normalizeProxyBaseUrl_requiresHttpsInProd_andStripsTrailingSlash() {
        assertEquals(sampleProxy, TelegramImageStorageHelper.normalizeProxyBaseUrl("  $sampleProxy///  "))
        assertEquals("", TelegramImageStorageHelper.normalizeProxyBaseUrl("http://insecure.example.com"))
        assertEquals("", TelegramImageStorageHelper.normalizeProxyBaseUrl("$sampleProxy?token=abc"))
        assertEquals("", TelegramImageStorageHelper.normalizeProxyBaseUrl(""))
        assertEquals(
            "http://127.0.0.1:8787",
            TelegramImageStorageHelper.normalizeProxyBaseUrl("http://127.0.0.1:8787/", allowInsecureForTests = true)
        )
    }

    @Test
    fun uploadProductImageBytes_succeedsWithBearerAuth_andReturnsTelegramFileIdAndUrl() = runBlocking {
        var capturedAuth: String? = null
        var capturedUrl: String? = null
        val client = fakeClient(
            code = 200,
            bodyJson = """{"ok":true,"file_id":"$sampleFileId","message_id":42,"image_url":"$sampleProxy/image/$sampleFileId"}""",
            onRequest = { req ->
                capturedAuth = req.header("Authorization")
                capturedUrl = req.url.toString()
            }
        )

        val res = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0x01),
            productId = "prod_tg_1",
            proxyBaseUrl = sampleProxy,
            idToken = "firebase_id_token_abc",
            client = client
        )

        assertTrue(res.isSuccess)
        val uploaded = res.getOrThrow()
        assertEquals(sampleFileId, uploaded.fileId)
        assertEquals("$sampleProxy/image/$sampleFileId", uploaded.imageUrl)
        assertEquals(42L, uploaded.messageId)
        assertEquals("Bearer firebase_id_token_abc", capturedAuth)
        assertEquals("$sampleProxy/upload", capturedUrl)
    }

    @Test
    fun uploadProductImageBytes_failsHonestly_onMissingConfigAuthHttpOrNetworkError() = runBlocking {
        val bytes = byteArrayOf(1, 2, 3, 4)

        val missingProxy = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = bytes,
            productId = "p1",
            proxyBaseUrl = "",
            idToken = "tok",
            client = fakeClient()
        )
        assertTrue(missingProxy.isFailure)

        val missingToken = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = bytes,
            productId = "p1",
            proxyBaseUrl = sampleProxy,
            idToken = "",
            client = fakeClient()
        )
        assertTrue(missingToken.isFailure)

        val forbidden = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = bytes,
            productId = "p1",
            proxyBaseUrl = sampleProxy,
            idToken = "tok",
            client = fakeClient(code = 403, bodyJson = """{"ok":false,"error":"غير مصرح"}""")
        )
        assertTrue(forbidden.isFailure)
        assertTrue(forbidden.exceptionOrNull()?.message.orEmpty().contains("غير مصرح"))

        val offline = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = bytes,
            productId = "p1",
            proxyBaseUrl = sampleProxy,
            idToken = "tok",
            client = fakeClient(ioException = IOException("No internet"))
        )
        assertTrue(offline.isFailure)
        assertTrue(offline.exceptionOrNull()?.message.orEmpty().contains("الاتصال"))

        val invalidFileId = TelegramImageStorageHelper.uploadProductImageBytes(
            jpegBytes = bytes,
            productId = "p1",
            proxyBaseUrl = sampleProxy,
            idToken = "tok",
            client = fakeClient(code = 200, bodyJson = """{"ok":true,"file_id":"bad"}""")
        )
        assertTrue(invalidFileId.isFailure)
    }

    @Test
    fun deleteProductImageIfUnused_skipsSharedFileId_andDeletesWhenUnused() = runBlocking {
        var deleteCalls = 0
        val client = fakeClient(
            code = 200,
            bodyJson = """{"ok":true,"deleted":true}""",
            onRequest = { req ->
                if (req.url.encodedPath == "/delete") deleteCalls++
            }
        )

        val skipped = TelegramImageStorageHelper.deleteProductImageIfUnused(
            fileId = sampleFileId,
            imageUrl = "$sampleProxy/image/$sampleFileId",
            allRemainingFileIds = setOf(sampleFileId),
            allRemainingImageUrls = emptySet(),
            messageId = 42L,
            proxyBaseUrl = sampleProxy,
            idToken = "tok",
            client = client
        )
        assertTrue(skipped.isSuccess)
        assertEquals(false, skipped.getOrNull())
        assertEquals(0, deleteCalls)

        val deleted = TelegramImageStorageHelper.deleteProductImageIfUnused(
            fileId = sampleFileId,
            imageUrl = "$sampleProxy/image/$sampleFileId",
            allRemainingFileIds = emptySet(),
            allRemainingImageUrls = emptySet(),
            messageId = 42L,
            proxyBaseUrl = sampleProxy,
            idToken = "tok",
            client = client
        )
        assertTrue(deleted.isSuccess)
        assertEquals(true, deleted.getOrNull())
        assertEquals(1, deleteCalls)
    }

    @Test
    fun checkHealth_reportsReachableAndConfiguredStates() = runBlocking {
        val okHealth = TelegramImageStorageHelper.checkHealth(
            proxyBaseUrl = sampleProxy,
            client = fakeClient(code = 200, bodyJson = """{"ok":true,"configured":true}""")
        )
        assertTrue(okHealth.reachable)
        assertTrue(okHealth.configured)

        val partialHealth = TelegramImageStorageHelper.checkHealth(
            proxyBaseUrl = sampleProxy,
            client = fakeClient(code = 200, bodyJson = """{"ok":true,"configured":false}""")
        )
        assertTrue(partialHealth.reachable)
        assertFalse(partialHealth.configured)

        val downHealth = TelegramImageStorageHelper.checkHealth(
            proxyBaseUrl = sampleProxy,
            client = fakeClient(ioException = IOException("timeout"))
        )
        assertFalse(downHealth.reachable)
        assertFalse(downHealth.configured)
    }

    @Test
    fun productCrud_syncMerge_andSharedFileIdReferenceTracking_workEndToEnd() = runBlocking {
        val imgUrl = "$sampleProxy/image/$sampleFileId"
        val p1Id = repo.upsertProduct(
            productId = "tg_p1",
            categoryId = CategoryId.CLOTHES,
            title = "تيشيرت قطني",
            subtitle = "مريح",
            description = "قطن مصري",
            merchant = "متجر الفشن",
            price = 250.0,
            oldPrice = 320.0,
            stockQty = 10,
            artType = ProductArtType.CLOTHES_TSHIRT,
            imagePath = null,
            variants = listOf("L"),
            colors = listOf("أبيض"),
            featuredOffer = true,
            bestSeller = false,
            isVisible = true,
            imageUrl = imgUrl,
            telegramFileId = sampleFileId
        )

        // Add second product sharing the same Telegram file_id
        repo.upsertProduct(
            productId = "tg_p2",
            categoryId = CategoryId.CLOTHES,
            title = "هودي شتوي",
            subtitle = "ثقيل",
            description = "قطن مبطن",
            merchant = "متجر الفشن",
            price = 480.0,
            oldPrice = null,
            stockQty = 6,
            artType = ProductArtType.CLOTHES_TSHIRT,
            imagePath = null,
            variants = listOf("XL"),
            colors = listOf("أسود"),
            featuredOffer = false,
            bestSeller = true,
            isVisible = true,
            imageUrl = imgUrl,
            telegramFileId = sampleFileId
        )

        assertTrue(repo.getAllReferencedTelegramFileIds(excludingProductId = p1Id).contains(sampleFileId))

        // Edit p1 image & clear image check
        repo.upsertProduct(
            productId = p1Id,
            categoryId = CategoryId.CLOTHES,
            title = "تيشيرت قطني معدل",
            subtitle = "مريح",
            description = "قطن مصري",
            merchant = "متجر الفشن",
            price = 240.0,
            oldPrice = 320.0,
            stockQty = 8,
            artType = ProductArtType.CLOTHES_TSHIRT,
            imagePath = null,
            variants = listOf("L"),
            colors = listOf("أبيض"),
            featuredOffer = true,
            bestSeller = false,
            isVisible = true,
            clearImageUrl = true
        )
        val edited = repo.observeAllManagedAndCatalogProducts().first().first { it.id == p1Id }
        assertNull(edited.imageUrl)
        assertNull(edited.telegramFileId)

        // p2's Telegram file_id remains intact
        val p2 = repo.observeAllManagedAndCatalogProducts().first().first { it.id == "tg_p2" }
        assertEquals(sampleFileId, p2.telegramFileId)

        // Sync merge preserves telegramFileId & resolves proxy URL fallback
        val synced = Product(
            id = "tg_synced_3",
            categoryId = CategoryId.HERBS_SPICES,
            title = "كمون بلدي",
            subtitle = "250 جم",
            description = "كمون مطحون",
            merchant = "عطارة الفشن",
            price = 75.0,
            oldPrice = 95.0,
            rating = 4.9,
            reviewCount = 3,
            artType = ProductArtType.HERBS_SPICES_JAR,
            imageUrl = null,
            telegramFileId = sampleFileId
        )
        repo.mergeSyncedCatalogProducts(listOf(synced))
        val merged = repo.observeAllManagedAndCatalogProducts().first().first { it.id == "tg_synced_3" }
        assertEquals(sampleFileId, merged.telegramFileId)
        assertEquals(
            "$sampleProxy/image/$sampleFileId",
            TelegramImageStorageHelper.resolveEffectiveImageUrl(merged.imageUrl, merged.telegramFileId, sampleProxy)
        )

        // Delete p2
        repo.deleteProduct("tg_p2")
        val remaining = repo.observeAllManagedAndCatalogProducts().first()
        assertNull(remaining.firstOrNull { it.id == "tg_p2" })
    }

    @Test
    fun roomMigration5To6_preservesLegacyProducts_andAddsTelegramFileIdColumn() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val dbName = "migration_5_6_test.db"
        context.deleteDatabase(dbName)

        // Create a v5 schema database with an existing product row
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbName)
            .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE product_overrides (
                            id TEXT NOT NULL PRIMARY KEY,
                            categoryId TEXT NOT NULL,
                            title TEXT NOT NULL,
                            subtitle TEXT NOT NULL,
                            description TEXT NOT NULL,
                            merchant TEXT NOT NULL,
                            price REAL NOT NULL,
                            oldPrice REAL,
                            stockQty INTEGER NOT NULL,
                            artType TEXT NOT NULL,
                            imagePath TEXT,
                            variantsCsv TEXT NOT NULL,
                            colorsCsv TEXT NOT NULL,
                            featuredOffer INTEGER NOT NULL,
                            bestSeller INTEGER NOT NULL,
                            isVisible INTEGER NOT NULL DEFAULT 1,
                            isDeleted INTEGER NOT NULL DEFAULT 0,
                            isCustom INTEGER NOT NULL DEFAULT 0,
                            rating REAL NOT NULL DEFAULT 4.9,
                            reviewCount INTEGER NOT NULL DEFAULT 1,
                            updatedAt INTEGER NOT NULL DEFAULT 0,
                            subcategoryId TEXT,
                            requiresPrescription INTEGER NOT NULL DEFAULT 0,
                            imageUrl TEXT,
                            whatsappNumber TEXT
                        )
                        """.trimIndent()
                    )
                    db.execSQL(
                        """
                        INSERT INTO product_overrides (
                            id, categoryId, title, subtitle, description, merchant, price, stockQty,
                            artType, variantsCsv, colorsCsv, featuredOffer, bestSeller, imageUrl
                        ) VALUES (
                            'legacy_1', 'CLOTHES', 'منتج قديم محفوظ', 'وصف', 'تفاصيل', 'متجر الفشن', 199.0, 5,
                            'CLOTHES_TSHIRT', 'M', 'أسود', 0, 0, 'https://example.com/legacy.jpg'
                        )
                        """.trimIndent()
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()

        val rawHelper = FrameworkSQLiteOpenHelperFactory().create(config)
        val writable = rawHelper.writableDatabase
        LocalStoreDatabase.MIGRATION_5_6.migrate(writable)

        val cursor = writable.query("SELECT id, title, imageUrl, telegramFileId FROM product_overrides WHERE id = 'legacy_1'")
        assertTrue(cursor.moveToFirst())
        assertEquals("legacy_1", cursor.getString(0))
        assertEquals("منتج قديم محفوظ", cursor.getString(1))
        assertEquals("https://example.com/legacy.jpg", cursor.getString(2))
        assertTrue(cursor.isNull(3))
        cursor.close()
        rawHelper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun adminSettingsTab_validatesTelegramProxyUrl_andSavesHttpsUrl() {
        var savedUrl: String? = null
        val state = StoreUiState(
            adminSession = AdminSession.superAdmin(),
            defaultWhatsAppNumber = "201554867720",
            telegramProxyUrl = ""
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                AlfashnStoreTheme {
                    AdminWhatsAppSettingsTab(
                        uiState = state,
                        onSaveDefaultWhatsApp = { _, cb -> cb(true, "") },
                        onSaveTelegramProxyUrl = { url, cb ->
                            savedUrl = url
                            cb(true, "تم الحفظ")
                        }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("admin_whatsapp_settings_tab")
            .performScrollToNode(hasTestTag("admin_telegram_settings_card"))

        composeTestRule.onNodeWithTag("admin_telegram_proxy_input")
            .performScrollTo()
            .assertIsDisplayed()
            .performTextInput("http://not-secure.example.com")

        composeTestRule.onNodeWithTag("admin_save_telegram_proxy_button")
            .performScrollTo()
            .assertIsNotEnabled()

        composeTestRule.onNodeWithTag("admin_telegram_proxy_input")
            .performScrollTo()
            .performTextClearance()
        composeTestRule.onNodeWithTag("admin_telegram_proxy_input")
            .performScrollTo()
            .performTextInput(sampleProxy)

        composeTestRule.onNodeWithTag("admin_save_telegram_proxy_button")
            .performScrollTo()
            .assertIsEnabled()
            .performClick()

        assertEquals(sampleProxy, savedUrl)
        assertNotNull(savedUrl)
    }
}
