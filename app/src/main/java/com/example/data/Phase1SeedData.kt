package com.example.data

import com.example.data.model.BannerColorPreset
import com.example.data.model.CategoryId
import com.example.data.model.DiscountBannerItem
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.StoreSubcategory
import com.example.data.model.TransportService

object Phase1SeedData {

    private const val DAY_MS = 24L * 60L * 60L * 1000L

    val defaultSubcategories: List<StoreSubcategory> = listOf(
        // Clothes
        StoreSubcategory("sub_cl_men", CategoryId.CLOTHES, "ملابس رجالي", 0),
        StoreSubcategory("sub_cl_women", CategoryId.CLOTHES, "ملابس حريمي", 1),
        StoreSubcategory("sub_cl_kids", CategoryId.CLOTHES, "ملابس أطفال", 2),
        StoreSubcategory("sub_cl_shoes", CategoryId.CLOTHES, "أحذية", 3),
        StoreSubcategory("sub_cl_bags", CategoryId.CLOTHES, "حقائب", 4),
        StoreSubcategory("sub_cl_acc", CategoryId.CLOTHES, "إكسسوارات", 5),

        // Pharmacy
        StoreSubcategory("sub_ph_pain", CategoryId.PHARMACY, "مسكنات", 0),
        StoreSubcategory("sub_ph_cold", CategoryId.PHARMACY, "أدوية البرد والإنفلونزا", 1),
        StoreSubcategory("sub_ph_vitamins", CategoryId.PHARMACY, "الفيتامينات", 2),
        StoreSubcategory("sub_ph_medical", CategoryId.PHARMACY, "مستلزمات طبية", 3),
        StoreSubcategory("sub_ph_care", CategoryId.PHARMACY, "العناية الشخصية", 4),

        // Food & Drinks
        StoreSubcategory("sub_fd_restaurants", CategoryId.FOOD, "مطاعم", 0),
        StoreSubcategory("sub_fd_cafes", CategoryId.FOOD, "كافيهات", 1),
        StoreSubcategory("sub_fd_market", CategoryId.FOOD, "ماركت", 2),
        StoreSubcategory("sub_fd_produce", CategoryId.FOOD, "خضروات وفاكهة", 3),
        StoreSubcategory("sub_fd_bakery", CategoryId.FOOD, "مخابز", 4),
        StoreSubcategory("sub_fd_sweets", CategoryId.FOOD, "حلويات", 5),
        StoreSubcategory("sub_fd_fast", CategoryId.FOOD, "وجبات سريعة", 6),
        StoreSubcategory("sub_fd_meat", CategoryId.FOOD, "محلات اللحوم والدواجن", 7),

        // Mobile & Electronics
        StoreSubcategory("sub_mb_phones", CategoryId.MOBILE_ACCESSORIES, "هواتف", 0),
        StoreSubcategory("sub_mb_acc", CategoryId.MOBILE_ACCESSORIES, "إكسسوارات هواتف", 1),
        StoreSubcategory("sub_mb_electric", CategoryId.MOBILE_ACCESSORIES, "أجهزة كهربائية", 2),
        StoreSubcategory("sub_mb_pc", CategoryId.MOBILE_ACCESSORIES, "كمبيوتر ولابتوب", 3),
        StoreSubcategory("sub_mb_repair", CategoryId.MOBILE_ACCESSORIES, "صيانة إلكترونيات", 4),

        // Home Appliances
        StoreSubcategory("sub_ap_kitchen", CategoryId.HOME_APPLIANCES, "أجهزة مطبخ", 0),
        StoreSubcategory("sub_ap_laundry", CategoryId.HOME_APPLIANCES, "غسالات وتنظيف", 1),
        StoreSubcategory("sub_ap_cooling", CategoryId.HOME_APPLIANCES, "تبريد وتكييف", 2),

        // Perfumes & Accessories
        StoreSubcategory("sub_pf_perfume", CategoryId.PERFUMES, "عطور فاخرة", 0),
        StoreSubcategory("sub_pf_jewelry", CategoryId.PERFUMES, "مجوهرات", 1),
        StoreSubcategory("sub_pf_watches", CategoryId.PERFUMES, "ساعات", 2),
        StoreSubcategory("sub_pf_gifts", CategoryId.PERFUMES, "حقائب وهدايا", 3),

        // Detergents
        StoreSubcategory("sub_dt_laundry", CategoryId.DETERGENTS, "غسيل الملابس", 0),
        StoreSubcategory("sub_dt_kitchen", CategoryId.DETERGENTS, "تنظيف المطبخ", 1),
        StoreSubcategory("sub_dt_disinfect", CategoryId.DETERGENTS, "معقمات ومطهرات", 2),

        // Cosmetics
        StoreSubcategory("sub_cm_makeup", CategoryId.COSMETICS, "مكياج", 0),
        StoreSubcategory("sub_cm_skincare", CategoryId.COSMETICS, "عناية بالبشرة", 1),
        StoreSubcategory("sub_cm_haircare", CategoryId.COSMETICS, "عناية بالشعر", 2),

        // Herbs & Spices (العطارة)
        StoreSubcategory("sub_hb_spices", CategoryId.HERBS_SPICES, "توابل", 0),
        StoreSubcategory("sub_hb_herbs", CategoryId.HERBS_SPICES, "أعشاب", 1),
        StoreSubcategory("sub_hb_oils", CategoryId.HERBS_SPICES, "زيوت", 2),
        StoreSubcategory("sub_hb_beans", CategoryId.HERBS_SPICES, "حبوب وبقوليات", 3),
        StoreSubcategory("sub_hb_drinks", CategoryId.HERBS_SPICES, "مشروبات عشبية", 4),

        // Transport (المواصلات)
        StoreSubcategory("sub_tr_local", CategoryId.TRANSPORT, "خطوط داخل الفشن", 0),
        StoreSubcategory("sub_tr_beni_suef", CategoryId.TRANSPORT, "الفشن إلى بني سويف", 1),
        StoreSubcategory("sub_tr_cairo", CategoryId.TRANSPORT, "الفشن إلى القاهرة", 2),
        StoreSubcategory("sub_tr_govs", CategoryId.TRANSPORT, "مواصلات المحافظات", 3),
        StoreSubcategory("sub_tr_delivery", CategoryId.TRANSPORT, "خدمات النقل والتوصيل", 4)
    )

    val defaultSubcategoryByProductId: Map<String, String> = mapOf(
        "ph_1" to "sub_ph_vitamins",
        "ph_2" to "sub_ph_pain",
        "ph_3" to "sub_ph_care",
        "ph_4" to "sub_ph_vitamins",
        "fd_1" to "sub_fd_fast",
        "fd_2" to "sub_fd_restaurants",
        "fd_3" to "sub_fd_cafes",
        "fd_4" to "sub_fd_produce",
        "cl_1" to "sub_cl_men",
        "cl_2" to "sub_cl_men",
        "cl_3" to "sub_cl_shoes",
        "cl_4" to "sub_cl_men",
        "cl_5" to "sub_cl_men",
        "cl_6" to "sub_cl_women",
        "mb_1" to "sub_mb_acc",
        "mb_2" to "sub_mb_acc",
        "mb_3" to "sub_mb_acc",
        "mb_4" to "sub_mb_acc",
        "ap_1" to "sub_ap_cooling",
        "ap_2" to "sub_ap_laundry",
        "ap_3" to "sub_ap_kitchen",
        "ap_4" to "sub_ap_kitchen",
        "pf_1" to "sub_pf_perfume",
        "pf_2" to "sub_pf_jewelry",
        "pf_3" to "sub_pf_watches",
        "pf_4" to "sub_pf_gifts",
        "dt_1" to "sub_dt_laundry",
        "dt_2" to "sub_dt_kitchen",
        "dt_3" to "sub_dt_disinfect",
        "dt_4" to "sub_dt_laundry",
        "cm_1" to "sub_cm_skincare",
        "cm_2" to "sub_cm_makeup",
        "cm_3" to "sub_cm_skincare",
        "cm_4" to "sub_cm_makeup"
    )

    val herbsProducts: List<Product> = listOf(
        Product(
            id = "hb_1",
            categoryId = CategoryId.HERBS_SPICES,
            title = "بهارات مشكلة فاخرة (كركم، كمون، بابريكا)",
            subtitle = "مطحونة طازجاً • 250 جرام",
            description = "خلطة توابل طبيعية 100% خالية من الألوان الصناعية والمواد الحافظة، معبأة بعناية للحفاظ على النكهة والرائحة الزكية.",
            merchant = "عطارة النور - الفشن",
            price = 75.0,
            oldPrice = 100.0,
            rating = 4.9,
            reviewCount = 128,
            artType = ProductArtType.HERBS_SPICES_JAR,
            variants = listOf("100 جم", "250 جم", "500 جم"),
            colors = emptyList(),
            stockQty = 40,
            isFeaturedOffer = true,
            isBestSeller = true,
            subcategoryId = "sub_hb_spices"
        ),
        Product(
            id = "hb_2",
            categoryId = CategoryId.HERBS_SPICES,
            title = "كركديه أسواني وأعشاب طبيعية مشكلة",
            subtitle = "أوراق كاملة عالية الجودة",
            description = "مجموعة أعشاب طبيعية تشمل الكركديه الأسواني والنعناع البري واليانسون للمشروبات الساخنة والباردة المنعشة.",
            merchant = "عطارة النور - الفشن",
            price = 64.0,
            oldPrice = 80.0,
            rating = 4.8,
            reviewCount = 93,
            artType = ProductArtType.HERBS_TEA,
            variants = listOf("250 جم", "500 جم"),
            colors = emptyList(),
            stockQty = 35,
            subcategoryId = "sub_hb_herbs"
        ),
        Product(
            id = "hb_3",
            categoryId = CategoryId.HERBS_SPICES,
            title = "زيت زيتون بكر ممتاز معصور على البارد",
            subtitle = "عبوة زجاجية داكنة • 500 مل",
            description = "زيت زيتون طبيعي نقي غني بمضادات الأكسدة ومناسب للطبخ الصحي والسلطات والعناية بالبشرة والشعر.",
            merchant = "معصرة الخير - الفشن",
            price = 210.0,
            oldPrice = 250.0,
            rating = 4.9,
            reviewCount = 82,
            artType = ProductArtType.HERBS_OIL,
            variants = listOf("250 مل", "500 مل", "1 لتر"),
            colors = emptyList(),
            stockQty = 20,
            isFeaturedOffer = true,
            subcategoryId = "sub_hb_oils"
        ),
        Product(
            id = "hb_4",
            categoryId = CategoryId.HERBS_SPICES,
            title = "عدس أصفر وحبوب وبقوليات بلدي منقّاة",
            subtitle = "تعبئة نظيفة • 1 كيلو",
            description = "بقوليات بلدي فرز أول نظيفة وسريعة التسوية، مثالية للوجبات المنزلية الصحية والغنية بالبروتين النباتي.",
            merchant = "عطارة بركة - الفشن",
            price = 58.0,
            oldPrice = 70.0,
            rating = 4.7,
            reviewCount = 67,
            artType = ProductArtType.HERBS_BEANS,
            variants = listOf("500 جم", "1 كيلو", "2 كيلو"),
            colors = emptyList(),
            stockQty = 55,
            subcategoryId = "sub_hb_beans"
        ),
        Product(
            id = "hb_5",
            categoryId = CategoryId.HERBS_SPICES,
            title = "مشروب عشبي مهدئ (نعناع، بابونج، ينسون)",
            subtitle = "عبوة اقتصادية • 20 كيس",
            description = "مزيج عطري طبيعي يساعد على الاسترخاء وتحسين الهضم بنكهة هادئة ومنعشة.",
            merchant = "عطارة بركة - الفشن",
            price = 45.0,
            rating = 4.8,
            reviewCount = 54,
            artType = ProductArtType.HERBS_TEA,
            variants = listOf("20 كيس", "40 كيس"),
            colors = emptyList(),
            stockQty = 30,
            subcategoryId = "sub_hb_drinks"
        )
    )

    val defaultTransportServices: List<TransportService> = listOf(
        TransportService(
            id = "tr_1",
            subcategoryId = "sub_tr_local",
            providerName = "منسّق سيارات أجرة الفشن",
            vehicleType = "سيارة أجرة",
            route = "مشاوير داخل مدينة الفشن والقرى المجاورة",
            phone = "+201554867720",
            tripPrice = 25.0,
            scheduleNote = "متاح يومياً من 7 صباحاً حتى 11 مساءً",
            isAvailable = true
        ),
        TransportService(
            id = "tr_2",
            subcategoryId = "sub_tr_beni_suef",
            providerName = "خط موقف الفشن الرئيسي",
            vehicleType = "ميكروباص",
            route = "موقف الفشن ← محطة وموقف بني سويف",
            phone = "+201554867720",
            tripPrice = 20.0,
            scheduleNote = "رحلات كل 20 دقيقة من 6 ص إلى 10 م",
            isAvailable = true
        ),
        TransportService(
            id = "tr_3",
            subcategoryId = "sub_tr_cairo",
            providerName = "خط سفر الفشن - القاهرة",
            vehicleType = "ميكروباص مكيف",
            route = "الفشن ← المنيب / رمسيس (القاهرة)",
            phone = "+201554867720",
            tripPrice = 95.0,
            scheduleNote = "رحلات صباحية ومسائية بالحجز المسبق",
            isAvailable = true
        ),
        TransportService(
            id = "tr_4",
            subcategoryId = "sub_tr_govs",
            providerName = "تنسيق سفر المحافظات",
            vehicleType = "نقل بين المحافظات",
            route = "الفشن ← المنيا / الفيوم / الجيزة",
            phone = "+201554867720",
            tripPrice = 65.0,
            scheduleNote = "بالتنسيق المسبق حسب الموعد وعدد الركاب",
            isAvailable = true
        ),
        TransportService(
            id = "tr_5",
            subcategoryId = "sub_tr_delivery",
            providerName = "خدمة توصيل متجر الفشن",
            vehicleType = "توصيل سريع",
            route = "توصيل الطلبات والمشتريات داخل الفشن",
            phone = "+201554867720",
            tripPrice = 25.0,
            scheduleNote = "توصيل سريع خلال 30 - 60 دقيقة",
            isAvailable = true
        )
    )

    fun defaultDiscountBanners(nowMillis: Long = System.currentTimeMillis()): List<DiscountBannerItem> {
        val start = nowMillis - 2L * DAY_MS
        val end = nowMillis + 45L * DAY_MS
        return listOf(
            DiscountBannerItem(
                id = "bn_mobile",
                categoryId = CategoryId.MOBILE_ACCESSORIES,
                title = "إكسسوارات المحمول",
                description = "سماعات وشواحن سريعة بأسعار مخفضة",
                configuredDiscountPercent = 30,
                colorPreset = BannerColorPreset.INDIGO.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 0
            ),
            DiscountBannerItem(
                id = "bn_clothes",
                categoryId = CategoryId.CLOTHES,
                title = "عروض الملابس",
                description = "تشكيلة الموسم رجالي وحريمي وأحذية",
                configuredDiscountPercent = 30,
                colorPreset = BannerColorPreset.ORANGE.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 1
            ),
            DiscountBannerItem(
                id = "bn_herbs",
                categoryId = CategoryId.HERBS_SPICES,
                title = "عروض العطارة",
                description = "توابل وأعشاب طبيعية وزيوت طازجة",
                configuredDiscountPercent = 25,
                colorPreset = BannerColorPreset.AMBER.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 2
            ),
            DiscountBannerItem(
                id = "bn_perfumes",
                categoryId = CategoryId.PERFUMES,
                title = "العطور والإكسسوار",
                description = "هدايا وعطور شرقية ثابتة",
                configuredDiscountPercent = 25,
                colorPreset = BannerColorPreset.CRIMSON.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 3
            ),
            DiscountBannerItem(
                id = "bn_food",
                categoryId = CategoryId.FOOD,
                title = "عروض الأكل والشرب",
                description = "وجبات سريعة ومطاعم وعصائر طازجة",
                configuredDiscountPercent = 20,
                colorPreset = BannerColorPreset.ORANGE.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 4
            ),
            DiscountBannerItem(
                id = "bn_detergents",
                categoryId = CategoryId.DETERGENTS,
                title = "عروض المنظفات",
                description = "غسيل وتنظيف المطبخ ومعقمات",
                configuredDiscountPercent = 20,
                colorPreset = BannerColorPreset.TEAL.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 5
            ),
            DiscountBannerItem(
                id = "bn_cosmetics",
                categoryId = CategoryId.COSMETICS,
                title = "مستحضرات التجميل",
                description = "عناية بالبشرة ومكياج يومي",
                configuredDiscountPercent = 20,
                colorPreset = BannerColorPreset.PURPLE.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 6
            ),
            DiscountBannerItem(
                id = "bn_pharmacy",
                categoryId = CategoryId.PHARMACY,
                title = "العناية والفيتامينات",
                description = "مكملات ومستلزمات العناية اليومية",
                configuredDiscountPercent = 18,
                colorPreset = BannerColorPreset.EMERALD.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 7
            ),
            DiscountBannerItem(
                id = "bn_appliances",
                categoryId = CategoryId.HOME_APPLIANCES,
                title = "الأجهزة المنزلية",
                description = "تجهيز المطبخ والمنزل بضمان رسمي",
                configuredDiscountPercent = 15,
                colorPreset = BannerColorPreset.BLUE.key,
                startDateMillis = start,
                endDateMillis = end,
                isEnabled = true,
                showInMainBanner = true,
                sortOrder = 8
            )
        )
    }
}
