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
        StoreSubcategory("sub_tr_delivery", CategoryId.TRANSPORT, "خدمات النقل والتوصيل", 4),

        // Fruits & Vegetables
        StoreSubcategory("sub_fv_veg", CategoryId.FRUITS_VEG, "خضار طازج", 0),
        StoreSubcategory("sub_fv_fruit", CategoryId.FRUITS_VEG, "فاكهة موسمية", 1),

        // Meat & Poultry
        StoreSubcategory("sub_mp_beef", CategoryId.MEAT_POULTRY, "لحوم بلدي", 0),
        StoreSubcategory("sub_mp_poultry", CategoryId.MEAT_POULTRY, "دواجن طازجة", 1),

        // Bakery & Sweets
        StoreSubcategory("sub_bk_bread", CategoryId.BAKERY_SWEETS, "مخبوزات طازجة", 0),
        StoreSubcategory("sub_bk_sweets", CategoryId.BAKERY_SWEETS, "حلويات وتورتات", 1),

        // Toys & Gifts
        StoreSubcategory("sub_ty_toys", CategoryId.TOYS_GIFTS, "ألعاب أطفال", 0),
        StoreSubcategory("sub_ty_gifts", CategoryId.TOYS_GIFTS, "هدايا وبوكسات", 1),

        // Stationery & School Supplies
        StoreSubcategory("sub_st_school", CategoryId.STATIONERY, "أدوات مدرسية", 0),
        StoreSubcategory("sub_st_books", CategoryId.STATIONERY, "كتب وقرطاسية", 1),

        // Baby Supplies
        StoreSubcategory("sub_bb_care", CategoryId.BABY_SUPPLIES, "عناية وحفاضات", 0),
        StoreSubcategory("sub_bb_feed", CategoryId.BABY_SUPPLIES, "رضاعة وتغذية", 1),

        // Plumbing & Electrical
        StoreSubcategory("sub_pe_plumbing", CategoryId.PLUMBING_ELECTRICAL, "أدوات سباكة", 0),
        StoreSubcategory("sub_pe_electric", CategoryId.PLUMBING_ELECTRICAL, "كهرباء وإضاءة", 1),

        // Agriculture & Fertilizers
        StoreSubcategory("sub_ag_seeds", CategoryId.AGRICULTURE, "بذور وشتلات", 0),
        StoreSubcategory("sub_ag_fert", CategoryId.AGRICULTURE, "أسمدة وعناية زراعية", 1),

        // Delivery & Shipping
        StoreSubcategory("sub_dl_instant", CategoryId.DELIVERY_SHIPPING, "توصيل طلبات سريع", 0),
        StoreSubcategory("sub_dl_cargo", CategoryId.DELIVERY_SHIPPING, "شحن طرود ومستلزمات", 1),

        // Real Estate
        StoreSubcategory("sub_re_sale", CategoryId.REAL_ESTATE, "شقق ومنازل للبيع", 0),
        StoreSubcategory("sub_re_rent", CategoryId.REAL_ESTATE, "إيجار ومحلات", 1),

        // Maintenance & Services
        StoreSubcategory("sub_mn_ac", CategoryId.MAINTENANCE, "صيانة أجهزة وتكييف", 0),
        StoreSubcategory("sub_mn_home", CategoryId.MAINTENANCE, "سباكة وكهرباء منزلية", 1)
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

    val extraMockupCategoryProducts: List<Product> = listOf(
        Product(
            id = "fv_1",
            categoryId = CategoryId.FRUITS_VEG,
            title = "سلة خضار وفاكهة طازجة يومية (5 كيلو)",
            subtitle = "طماطم، خيار، جزر، تفاح وموز بلدي",
            description = "مجموعة منتقاة بعناية من مزارع الفشن وبني سويف تصل طازجة لباب منزلك نفس اليوم.",
            merchant = "خضروات الخير - الفشن",
            price = 145.0,
            oldPrice = 180.0,
            rating = 4.9,
            reviewCount = 86,
            artType = ProductArtType.FRUITS_VEG_ART,
            variants = listOf("3 كيلو", "5 كيلو", "8 كيلو"),
            colors = emptyList(),
            stockQty = 35,
            isFeaturedOffer = true,
            subcategoryId = "sub_fv_veg"
        ),
        Product(
            id = "mp_1",
            categoryId = CategoryId.MEAT_POULTRY,
            title = "بوكس لحوم ودواجن بلدي طازج",
            subtitle = "ذبح يومي وتقطيع وتغليف نظيف",
            description = "لحم بلدي فريش ودواجن مزارع موثوقة معبأة ومبردة وجاهزة للطهي والتسوية.",
            merchant = "جزارة البركة - الفشن",
            price = 420.0,
            oldPrice = 490.0,
            rating = 4.8,
            reviewCount = 64,
            artType = ProductArtType.MEAT_POULTRY_ART,
            variants = listOf("1 كيلو لحم", "فرخة + كيلو لحم"),
            colors = emptyList(),
            stockQty = 18,
            subcategoryId = "sub_mp_beef"
        ),
        Product(
            id = "bk_1",
            categoryId = CategoryId.BAKERY_SWEETS,
            title = "صندوق مخبوزات وحلويات صباحية مشكّل",
            subtitle = "كرواسون، باتيه، دونات وكب كيك طازج",
            description = "مخبوزات ساخنة يومياً من الفرن مباشرة مع تشكيلة حلويات شرقية وغربية فاخرة.",
            merchant = "حلواني ومخبز الصفوة - الفشن",
            price = 165.0,
            oldPrice = 200.0,
            rating = 4.9,
            reviewCount = 112,
            artType = ProductArtType.BAKERY_SWEETS_ART,
            variants = listOf("صغير", "عائلي"),
            colors = emptyList(),
            stockQty = 25,
            subcategoryId = "sub_bk_bread"
        ),
        Product(
            id = "ty_1",
            categoryId = CategoryId.TOYS_GIFTS,
            title = "بوكس هدايا وألعاب أطفال مميز",
            subtitle = "دبدوب ناعم مع تغليف هدايا فاخر",
            description = "هدية رائعة لأعياد الميلاد والمناسبات السعيدة تشمل تغليفاً أنيقاً وبطاقة إهداء.",
            merchant = "عالم الهدايا - الفشن",
            price = 290.0,
            oldPrice = 360.0,
            rating = 4.8,
            reviewCount = 47,
            artType = ProductArtType.TOYS_GIFTS_ART,
            variants = listOf("وسط", "كبير"),
            colors = listOf("وردي", "أزرق"),
            stockQty = 22,
            subcategoryId = "sub_ty_gifts"
        ),
        Product(
            id = "st_1",
            categoryId = CategoryId.STATIONERY,
            title = "طقم أدوات مدرسية وشنطة متكاملة",
            subtitle = "أقلام، دفاتر، مسطرة، مقص وشنطة",
            description = "كل مستلزمات العام الدراسي في طقم واحد عملي ومتين بأسعار مخفضة للطلاب.",
            merchant = "مكتبة النجاح - الفشن",
            price = 240.0,
            oldPrice = 295.0,
            rating = 4.7,
            reviewCount = 58,
            artType = ProductArtType.STATIONERY_ART,
            variants = listOf("ابتدائي", "إعدادي/ثانوي"),
            colors = listOf("أزرق", "برتقالي"),
            stockQty = 40,
            subcategoryId = "sub_st_school"
        ),
        Product(
            id = "bb_1",
            categoryId = CategoryId.BABY_SUPPLIES,
            title = "مجموعة العناية اليومية للطفل الرضيع",
            subtitle = "ببرونة آمنة + لهاية + حفاضات",
            description = "منتجات طبية آمنة ومناسبة لبشرة الأطفال الحساسة وخالية من المواد الضارة.",
            merchant = "بيبي كير - الفشن",
            price = 310.0,
            oldPrice = 370.0,
            rating = 4.9,
            reviewCount = 74,
            artType = ProductArtType.BABY_SUPPLIES_ART,
            variants = listOf("حديث الولادة", "6-12 شهر"),
            colors = listOf("أبيض", "أزرق"),
            stockQty = 28,
            subcategoryId = "sub_bb_care"
        ),
        Product(
            id = "pe_1",
            categoryId = CategoryId.PLUMBING_ELECTRICAL,
            title = "حقيبة عدد وصيانة سباكة وكهرباء",
            subtitle = "مفك، مفتاح، جهاز قياس وكابلات",
            description = "طقم عملي عالي الجودة للاستخدام المنزلي وأعمال التركيب والصيانة اليومية.",
            merchant = "مخزن الإيمان للعدد - الفشن",
            price = 385.0,
            oldPrice = 450.0,
            rating = 4.8,
            reviewCount = 41,
            artType = ProductArtType.PLUMBING_ELECTRICAL_ART,
            variants = listOf("طقم أساسي", "طقم محترف"),
            colors = listOf("برتقالي"),
            stockQty = 16,
            subcategoryId = "sub_pe_plumbing"
        ),
        Product(
            id = "ag_1",
            categoryId = CategoryId.AGRICULTURE,
            title = "مجموعة بذور وأسمدة ومستلزمات زراعة منزلية",
            subtitle = "تربة غنية + شتلات + رشاش ري",
            description = "مستلزمات زراعية موثوقة للحدائق المنزلية والأراضي الزراعية في مركز الفشن.",
            merchant = "المركز الزراعي - الفشن",
            price = 195.0,
            oldPrice = 240.0,
            rating = 4.8,
            reviewCount = 39,
            artType = ProductArtType.AGRICULTURE_ART,
            variants = listOf("عبوة منزلية", "عبوة مزرعة"),
            colors = listOf("أخضر"),
            stockQty = 30,
            subcategoryId = "sub_ag_seeds"
        ),
        Product(
            id = "dl_1",
            categoryId = CategoryId.DELIVERY_SHIPPING,
            title = "خدمة توصيل سريع داخل الفشن والقرى",
            subtitle = "مندوب خاص خلال 30 دقيقة عبر واتساب",
            description = "أرسل واستلم طلباتك وأغراضك بأمان وسرعة مع متابعة مباشرة عبر الهاتف أو واتساب.",
            merchant = "توصيل الفشن السريع",
            price = 25.0,
            rating = 4.9,
            reviewCount = 138,
            artType = ProductArtType.DELIVERY_SHIPPING_ART,
            variants = listOf("داخل المدينة", "للقرى المجاورة"),
            colors = emptyList(),
            stockQty = 99,
            subcategoryId = "sub_dl_instant"
        ),
        Product(
            id = "re_1",
            categoryId = CategoryId.REAL_ESTATE,
            title = "شقق ومحلات للإيجار والبيع داخل الفشن",
            subtitle = "تواصل مباشر للمعاينة وحجز الموعد",
            description = "عروض عقارية محدثة في أبرز مناطق مدينة الفشن (شارع الجيش، المحطة، وسط المدينة).",
            merchant = "عقارات الفشن الموثوقة",
            price = 1500.0,
            rating = 4.7,
            reviewCount = 31,
            artType = ProductArtType.REAL_ESTATE_ART,
            variants = listOf("معاينة إيجار", "معاينة شراء"),
            colors = emptyList(),
            stockQty = 10,
            subcategoryId = "sub_re_sale"
        ),
        Product(
            id = "mn_1",
            categoryId = CategoryId.MAINTENANCE,
            title = "زيارة فني صيانة منزلية وتكييفات",
            subtitle = "فحص وإصلاح فوري مع ضمان الخدمة",
            description = "فنيون متخصصون في الكهرباء والسباكة وصيانة التكييفات والأجهزة المنزلية داخل الفشن.",
            merchant = "مركز الصيانة الشامل - الفشن",
            price = 120.0,
            oldPrice = 160.0,
            rating = 4.9,
            reviewCount = 92,
            artType = ProductArtType.MAINTENANCE_ART,
            variants = listOf("سباكة/كهرباء", "تكييف/أجهزة"),
            colors = emptyList(),
            stockQty = 50,
            subcategoryId = "sub_mn_ac"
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
