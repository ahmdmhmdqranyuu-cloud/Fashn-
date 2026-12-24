package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.data.model.CategoryId
import com.example.data.model.Product
import com.example.data.model.ProductArtType
import com.example.data.model.PromoBanner
import com.example.data.model.StoreCategory
import com.example.data.model.StoreNotification

object CatalogData {

    val availableSizes: List<String> = listOf(
        "S", "M", "L", "XL", "XXL",
        "30", "32", "34", "36",
        "40", "41", "42", "43", "44"
    )

    val availableColors: List<Pair<String, Color>> = listOf(
        "برتقالي" to Color(0xFFFF6B00),
        "كحلي" to Color(0xFF1D3557),
        "أزرق" to Color(0xFF2563EB),
        "أسود" to Color(0xFF1E1E24),
        "أبيض" to Color(0xFFF5F5F4),
        "بيج" to Color(0xFFD6B999),
        "رمادي" to Color(0xFF7B808A),
        "وردي" to Color(0xFFE91E63),
        "فضي" to Color(0xFFB0BEC5),
        "أخضر" to Color(0xFF1B8A5A)
    )

    val categories: List<StoreCategory> = listOf(
        StoreCategory(
            id = CategoryId.PHARMACY,
            title = "أدوية",
            subtitle = "صيدلية • عناية صحية",
            gradientStart = Color(0xFFE0F6E7),
            gradientEnd = Color(0xFFBFECCB),
            accentCircleColor = Color(0x558FD6A7),
            accentTextColor = Color(0xFF1F6E43)
        ),
        StoreCategory(
            id = CategoryId.FOOD,
            title = "أكل وشرب",
            subtitle = "مطاعم • سوبر ماركت • مشروبات",
            gradientStart = Color(0xFFFFEBD6),
            gradientEnd = Color(0xFFFFD3A6),
            accentCircleColor = Color(0x55FFAC63),
            accentTextColor = Color(0xFF9E4B00)
        ),
        StoreCategory(
            id = CategoryId.CLOTHES,
            title = "ملابس",
            subtitle = "رجالي • نسائي • أطفال",
            gradientStart = Color(0xFFFFE5D9),
            gradientEnd = Color(0xFFFFCCB6),
            accentCircleColor = Color(0x55F79A75),
            accentTextColor = Color(0xFF9A3412)
        ),
        StoreCategory(
            id = CategoryId.MOBILE_ACCESSORIES,
            title = "إكسسوارات محمول",
            subtitle = "شواحن • سماعات • حماية",
            gradientStart = Color(0xFFE8E6FF),
            gradientEnd = Color(0xFFD0CCFF),
            accentCircleColor = Color(0x55A49BF7),
            accentTextColor = Color(0xFF3E359B)
        ),
        StoreCategory(
            id = CategoryId.HOME_APPLIANCES,
            title = "أجهزة منزلية",
            subtitle = "أجهزة مطبخ • تنظيف • تبريد",
            gradientStart = Color(0xFFDCF0FF),
            gradientEnd = Color(0xFFB9DFFF),
            accentCircleColor = Color(0x5576BBF5),
            accentTextColor = Color(0xFF0E5A9C)
        ),
        StoreCategory(
            id = CategoryId.PERFUMES,
            title = "عطور وإكسسوار",
            subtitle = "عطور • مجوهرات • ساعات • حقائب",
            gradientStart = Color(0xFFFFE3EC),
            gradientEnd = Color(0xFFFFC7DA),
            accentCircleColor = Color(0x55F08FB1),
            accentTextColor = Color(0xFF9E2052)
        ),
        StoreCategory(
            id = CategoryId.DETERGENTS,
            title = "منظفات",
            subtitle = "غسيل • مطبخ • معقمات",
            gradientStart = Color(0xFFDDF7F5),
            gradientEnd = Color(0xFFB5EAE5),
            accentCircleColor = Color(0x556BCFC7),
            accentTextColor = Color(0xFF0E6A63)
        ),
        StoreCategory(
            id = CategoryId.COSMETICS,
            title = "مستحضرات تجميل",
            subtitle = "مكياج • عناية بالبشرة • شعر",
            gradientStart = Color(0xFFF3E5F5),
            gradientEnd = Color(0xFFE1C4EB),
            accentCircleColor = Color(0x55C48FD6),
            accentTextColor = Color(0xFF6A247E)
        ),
        StoreCategory(
            id = CategoryId.HERBS_SPICES,
            title = "العطارة",
            subtitle = "توابل • أعشاب • زيوت • بقوليات",
            gradientStart = Color(0xFFFFF3D6),
            gradientEnd = Color(0xFFF8DFA2),
            accentCircleColor = Color(0x55E5A93C),
            accentTextColor = Color(0xFF8A4B08)
        ),
        StoreCategory(
            id = CategoryId.FRUITS_VEG,
            title = "خضار وفاكهة",
            subtitle = "طازج يومياً • بلدي",
            gradientStart = Color(0xFFEAF7D9),
            gradientEnd = Color(0xFFD2EEB0),
            accentCircleColor = Color(0x559CD15E),
            accentTextColor = Color(0xFF3E6E12)
        ),
        StoreCategory(
            id = CategoryId.MEAT_POULTRY,
            title = "لحوم ودواجن",
            subtitle = "بلدي • طازج • مذبوح يومياً",
            gradientStart = Color(0xFFFFE4DC),
            gradientEnd = Color(0xFFFFC7B7),
            accentCircleColor = Color(0x55F29074),
            accentTextColor = Color(0xFF962D18)
        ),
        StoreCategory(
            id = CategoryId.BAKERY_SWEETS,
            title = "مخبوزات وحلويات",
            subtitle = "مخبوزات طازجة • تورتات • شرقي",
            gradientStart = Color(0xFFFFF1D4),
            gradientEnd = Color(0xFFFFDFA6),
            accentCircleColor = Color(0x55F5BC5E),
            accentTextColor = Color(0xFF8F5400)
        ),
        StoreCategory(
            id = CategoryId.TOYS_GIFTS,
            title = "ألعاب وهدايا",
            subtitle = "ألعاب أطفال • بوكسات هدايا",
            gradientStart = Color(0xFFEFE6FF),
            gradientEnd = Color(0xFFDCCBFF),
            accentCircleColor = Color(0x55B293F2),
            accentTextColor = Color(0xFF532F99)
        ),
        StoreCategory(
            id = CategoryId.STATIONERY,
            title = "مكتبة وأدوات مدرسية",
            subtitle = "كتب • كشاكيل • شنط مدرسية",
            gradientStart = Color(0xFFE0F2FF),
            gradientEnd = Color(0xFFC2E3FF),
            accentCircleColor = Color(0x5575BCF2),
            accentTextColor = Color(0xFF0C5A96)
        ),
        StoreCategory(
            id = CategoryId.BABY_SUPPLIES,
            title = "مستحضرات أطفال",
            subtitle = "ببرونات • حفاضات • عناية للرضع",
            gradientStart = Color(0xFFFFE7E2),
            gradientEnd = Color(0xFFFFCFC4),
            accentCircleColor = Color(0x55F59D8A),
            accentTextColor = Color(0xFF9E3A26)
        ),
        StoreCategory(
            id = CategoryId.PLUMBING_ELECTRICAL,
            title = "سباكة وكهرباء",
            subtitle = "عدد • قطع غيار • كابلات",
            gradientStart = Color(0xFFDDF5EB),
            gradientEnd = Color(0xFFB9E8D5),
            accentCircleColor = Color(0x556BC9A4),
            accentTextColor = Color(0xFF116B4B)
        ),
        StoreCategory(
            id = CategoryId.AGRICULTURE,
            title = "زراعة وأسمدة",
            subtitle = "بذور • شتلات • أسمدة ومبيدات",
            gradientStart = Color(0xFFE8F5D4),
            gradientEnd = Color(0xFFCFE8AA),
            accentCircleColor = Color(0x5597C955),
            accentTextColor = Color(0xFF3E6914)
        ),
        StoreCategory(
            id = CategoryId.TRANSPORT,
            title = "المواصلات",
            subtitle = "أجرة • ميكروباص • خطوط • توصيل",
            gradientStart = Color(0xFFD8F3FF),
            gradientEnd = Color(0xFFB8E8DC),
            accentCircleColor = Color(0x5556B4D3),
            accentTextColor = Color(0xFF0C5B6E)
        ),
        StoreCategory(
            id = CategoryId.DELIVERY_SHIPPING,
            title = "توصيل وشحن",
            subtitle = "طلبات فورية • طرود داخل وخارج الفشن",
            gradientStart = Color(0xFFFFEBD8),
            gradientEnd = Color(0xFFFFD5AE),
            accentCircleColor = Color(0x55F7AA68),
            accentTextColor = Color(0xFF9C4700)
        ),
        StoreCategory(
            id = CategoryId.REAL_ESTATE,
            title = "عقارات",
            subtitle = "شقق للبيع • إيجار • محلات وأراضي",
            gradientStart = Color(0xFFDFF4E8),
            gradientEnd = Color(0xFFBCE6CE),
            accentCircleColor = Color(0x5575C79B),
            accentTextColor = Color(0xFF136841)
        ),
        StoreCategory(
            id = CategoryId.MAINTENANCE,
            title = "خدمات وصيانة",
            subtitle = "تكييفات • كهرباء • سباكة • أجهزة",
            gradientStart = Color(0xFFE3F5F3),
            gradientEnd = Color(0xFFC0E9E4),
            accentCircleColor = Color(0x5564C4BA),
            accentTextColor = Color(0xFF0E635C)
        )
    )

    val banners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "banner_food_50",
            headlineTop = "خصومات تصل إلى",
            highlightValue = "50%",
            headlineBottom = "على منتجات مختارة",
            ctaText = "تسوق الآن",
            targetCategory = null,
            gradientStart = Color(0xFFFF5900),
            gradientEnd = Color(0xFFFF9A1F),
            useHeroPhoto = true
        ),
        PromoBanner(
            id = "banner_clothes_35",
            headlineTop = "تشكيلة الموسم في الفشن",
            highlightValue = "35%",
            headlineBottom = "خصم على الملابس والأحذية",
            ctaText = "اكتشف العرض",
            targetCategory = CategoryId.CLOTHES,
            gradientStart = Color(0xFFE84D0E),
            gradientEnd = Color(0xFFFF884D),
            useHeroPhoto = false
        ),
        PromoBanner(
            id = "banner_perfumes_30",
            headlineTop = "هدايا وعطور فاخرة",
            highlightValue = "30%",
            headlineBottom = "توصيل مجاني للطلبات فوق 500 ج.م",
            ctaText = "اطلب الآن",
            targetCategory = CategoryId.PERFUMES,
            gradientStart = Color(0xFFD81B60),
            gradientEnd = Color(0xFFFF7597),
            useHeroPhoto = false
        )
    )

    val products: List<Product> = listOf(
        // Pharmacy
        Product(
            id = "ph_1",
            categoryId = CategoryId.PHARMACY,
            title = "فيتامينات يومية متكاملة",
            subtitle = "60 كبسولة • دعم المناعة",
            description = "مكمل غذائي متوازن يحتوي على الفيتامينات الأساسية والمعادن لدعم النشاط اليومي وتقوية المناعة طوال العام.",
            merchant = "صيدلية النور - الفشن",
            price = 185.0,
            oldPrice = 220.0,
            rating = 4.8,
            reviewCount = 142,
            artType = ProductArtType.PHARMACY_VITAMINS,
            variants = listOf("30 كبسولة", "60 كبسولة", "90 كبسولة"),
            colors = listOf("أبيض"),
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "ph_2",
            categoryId = CategoryId.PHARMACY,
            title = "مسكن وخافض حرارة سريع",
            subtitle = "شريط 20 قرص",
            description = "تركيبة سريعة الامتصاص لتخفيف الصداع وآلام العضلات وخفض الحرارة بأمان للكبار.",
            merchant = "صيدلية الشفاء - الفشن",
            price = 42.0,
            rating = 4.7,
            reviewCount = 89,
            artType = ProductArtType.PHARMACY_BOTTLE,
            variants = listOf("شريط 10 أقراص", "علبة 20 قرص"),
            colors = listOf("أبيض")
        ),
        Product(
            id = "ph_3",
            categoryId = CategoryId.PHARMACY,
            title = "مجموعة العناية اليومية بالبشرة",
            subtitle = "ترطيب وحماية طوال اليوم",
            description = "لوشن مرطب غني بالمكونات الطبيعية والنعناع المهدئ، مناسب للبشرة الحساسة والجافة دون أثر دهني.",
            merchant = "صيدلية النور - الفشن",
            price = 145.0,
            oldPrice = 175.0,
            rating = 4.9,
            reviewCount = 67,
            artType = ProductArtType.PHARMACY_CREAM,
            variants = listOf("100 مل", "250 مل"),
            colors = listOf("أخضر", "أبيض")
        ),
        Product(
            id = "ph_4",
            categoryId = CategoryId.PHARMACY,
            title = "أقراص فيتامين سي بالزنك",
            subtitle = "دعم الطاقة والمناعة",
            description = "أقراص عالية الجودة تساعد على تقليل الإجهاد وتعزيز صحة البشرة والجهاز المناعي.",
            merchant = "صيدلية الرحمة - الفشن",
            price = 110.0,
            oldPrice = 135.0,
            rating = 4.6,
            reviewCount = 53,
            artType = ProductArtType.PHARMACY_BOTTLE,
            variants = listOf("30 قرص", "60 قرص"),
            colors = listOf("برتقالي", "أبيض")
        ),

        // Food & Drink
        Product(
            id = "fd_1",
            categoryId = CategoryId.FOOD,
            title = "كومبو برجر دبل بالجبنة",
            subtitle = "مع بطاطس ومشروب بارد",
            description = "قطعتان من اللحم الطازج المشوي مع جبن شيدر ذائب، خس طازج وصوص خاص مع مشروب برتقال مثلج.",
            merchant = "مطعم الركن السريع - الفشن",
            price = 159.0,
            oldPrice = 199.0,
            rating = 4.9,
            reviewCount = 318,
            artType = ProductArtType.FOOD_BURGER,
            variants = listOf("عادي", "حار", "وجبة عائلية"),
            colors = listOf("برتقالي"),
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "fd_2",
            categoryId = CategoryId.FOOD,
            title = "بيتزا بيبروني إيطالي وسط",
            subtitle = "عجينة طازجة وموزاريلا",
            description = "بيتزا مخبوزة على الحجر بصلصة الطماطم الإيطالية وجبن الموزاريلا الغني وشرائح البيبروني اللذيذة.",
            merchant = "بيتزا بلازا - الفشن",
            price = 135.0,
            oldPrice = 165.0,
            rating = 4.7,
            reviewCount = 204,
            artType = ProductArtType.FOOD_PIZZA,
            variants = listOf("وسط", "كبير", "أطراف جبنة"),
            colors = listOf("برتقالي")
        ),
        Product(
            id = "fd_3",
            categoryId = CategoryId.FOOD,
            title = "عصير برتقال طبيعي طازج",
            subtitle = "بدون سكر مضاف • 500 مل",
            description = "عصير برتقال معصور يومياً من أجود ثمار الفشن والمزارع المحلية، منعش وغني بفيتامين سي.",
            merchant = "فريش بار - الفشن",
            price = 38.0,
            oldPrice = 48.0,
            rating = 4.8,
            reviewCount = 125,
            artType = ProductArtType.FOOD_JUICE,
            variants = listOf("330 مل", "500 مل", "1 لتر"),
            colors = listOf("برتقالي")
        ),
        Product(
            id = "fd_4",
            categoryId = CategoryId.FOOD,
            title = "سلطة خضراء طازجة بالصوص",
            subtitle = "وجبة خفيفة وصحية",
            description = "تشكيلة خضروات موسمية مقطعة طازجة مع طماطم كرزية وخيار وزيت زيتون بكر.",
            merchant = "فريش بار - الفشن",
            price = 55.0,
            rating = 4.6,
            reviewCount = 74,
            artType = ProductArtType.FOOD_BURGER,
            variants = listOf("صغير", "كبير"),
            colors = listOf("أخضر")
        ),

        // Clothes (rich size + color diversity for advanced filtering!)
        Product(
            id = "cl_1",
            categoryId = CategoryId.CLOTHES,
            title = "تيشيرت قطن صيفي برتقالي",
            subtitle = "قطن مصري 100%",
            description = "تيشيرت كاجوال بقصة عصرية وخامة قطن مصري ناعم مريح طوال اليوم، مناسب للخروج والجامعة.",
            merchant = "بوتيك ستايل - الفشن",
            price = 249.0,
            oldPrice = 340.0,
            rating = 4.8,
            reviewCount = 165,
            artType = ProductArtType.CLOTHES_TSHIRT,
            variants = listOf("S", "M", "L", "XL", "XXL"),
            colors = listOf("برتقالي", "أبيض", "أسود"),
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "cl_2",
            categoryId = CategoryId.CLOTHES,
            title = "بنطلون جينز أزرق كحلي",
            subtitle = "قصة مريحة وجودة عالية",
            description = "جينز متين ومرن بلون كحلي أنيق يحافظ على شكله ولونه بعد الغسيل المتكرر.",
            merchant = "بوتيك ستايل - الفشن",
            price = 480.0,
            oldPrice = 590.0,
            rating = 4.7,
            reviewCount = 92,
            artType = ProductArtType.CLOTHES_JEANS,
            variants = listOf("30", "32", "34", "36"),
            colors = listOf("كحلي", "أزرق", "أسود")
        ),
        Product(
            id = "cl_3",
            categoryId = CategoryId.CLOTHES,
            title = "حذاء رياضي كاجوال بيج",
            subtitle = "نعل طبي خفيف الوزن",
            description = "سنيكرز جلد صناعي فاخر بلون بيج محايد يليق بجميع الإطلالات اليومية مع بطانة مريحة للمشي.",
            merchant = "أحذية الفشن الحديثة",
            price = 620.0,
            oldPrice = 799.0,
            rating = 4.9,
            reviewCount = 114,
            artType = ProductArtType.CLOTHES_SNEAKER,
            variants = listOf("40", "41", "42", "43", "44"),
            colors = listOf("بيج", "أبيض", "أسود")
        ),
        Product(
            id = "cl_4",
            categoryId = CategoryId.CLOTHES,
            title = "طقم كاجوال رجالي متكامل",
            subtitle = "تيشيرت + جينز",
            description = "تنسيق جاهز يجمع بين التيشيرت القطن العملي وبنطلون الجينز الكحلي بسعر موفر.",
            merchant = "بوتيك ستايل - الفشن",
            price = 650.0,
            oldPrice = 850.0,
            rating = 4.8,
            reviewCount = 48,
            artType = ProductArtType.CLOTHES_TSHIRT,
            variants = listOf("M", "L", "XL"),
            colors = listOf("برتقالي", "كحلي")
        ),
        Product(
            id = "cl_5",
            categoryId = CategoryId.CLOTHES,
            title = "قميص أوكسفورد كلاسيك",
            subtitle = "قصة سليم فيت أنيقة",
            description = "قميص قطني رسمي وشبه رسمي مناسب للعمل والمناسبات مع ياقة متماسكة وتشطيب دقيق.",
            merchant = "دار الأزياء - الفشن",
            price = 395.0,
            oldPrice = 490.0,
            rating = 4.7,
            reviewCount = 78,
            artType = ProductArtType.CLOTHES_TSHIRT,
            variants = listOf("S", "M", "L", "XL"),
            colors = listOf("أبيض", "أزرق", "رمادي")
        ),
        Product(
            id = "cl_6",
            categoryId = CategoryId.CLOTHES,
            title = "هودي شتوي مبطن فليس",
            subtitle = "دفء فائق وخامة ثقيلة",
            description = "سويت شيرت بغطاء رأس وجيب أمامي واسع، مبطن بطبقة ناعمة ومناسب لأجواء الشتاء في الفشن.",
            merchant = "بوتيك ستايل - الفشن",
            price = 540.0,
            oldPrice = 690.0,
            rating = 4.9,
            reviewCount = 136,
            artType = ProductArtType.CLOTHES_TSHIRT,
            variants = listOf("M", "L", "XL", "XXL"),
            colors = listOf("أسود", "رمادي", "أخضر", "وردي"),
            isFeaturedOffer = true
        ),

        // Mobile Accessories
        Product(
            id = "mb_1",
            categoryId = CategoryId.MOBILE_ACCESSORIES,
            title = "سماعات لاسلكية برو بعزل ضوضاء",
            subtitle = "بطارية تدوم 24 ساعة",
            description = "سماعات بلوتوث بتصميم مريح للأذن وصوت نقي مع علبة شحن سريعة وعزل فعال للضوضاء أثناء المكالمات.",
            merchant = "تكنو سنتر - الفشن",
            price = 490.0,
            oldPrice = 700.0,
            rating = 4.9,
            reviewCount = 286,
            artType = ProductArtType.MOBILE_EARBUDS,
            variants = listOf("أبيض لؤلؤي", "أسود مطفي"),
            colors = listOf("أبيض", "أسود"),
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "mb_2",
            categoryId = CategoryId.MOBILE_ACCESSORIES,
            title = "شاحن سريع 45 واط + كابل مضفر",
            subtitle = "حماية من ارتفاع الحرارة",
            description = "رأس شاحن أصلي يدعم الشحن السريع مع كابل USB-C قماشي مضفر مقاوم للقطع بطول 1.5 متر.",
            merchant = "تكنو سنتر - الفشن",
            price = 280.0,
            oldPrice = 360.0,
            rating = 4.7,
            reviewCount = 173,
            artType = ProductArtType.MOBILE_CHARGER,
            variants = listOf("Type-C", "Lightning"),
            colors = listOf("برتقالي", "أسود")
        ),
        Product(
            id = "mb_3",
            categoryId = CategoryId.MOBILE_ACCESSORIES,
            title = "جراب حماية شفاف + اسكرينة زجاج",
            subtitle = "ضد الصدمات والخدوش",
            description = "مجموعة حماية كاملة للهاتف بحواف بارزة لحماية الكاميرا وزجاج مقوى 9H عالي الشفافية.",
            merchant = "موبايل شوب - الفشن",
            price = 120.0,
            oldPrice = 160.0,
            rating = 4.6,
            reviewCount = 98,
            artType = ProductArtType.MOBILE_PHONE_CASE,
            variants = listOf("آيفون", "سامسونج", "شاومي"),
            colors = listOf("أبيض", "أسود", "أزرق")
        ),
        Product(
            id = "mb_4",
            categoryId = CategoryId.MOBILE_ACCESSORIES,
            title = "كابل شحن سريع برتقالي 2 متر",
            subtitle = "نقل بيانات وشحن مستقر",
            description = "كابل عملي بطول إضافي مناسب للاستخدام أثناء الشحن في المنزل أو السيارة.",
            merchant = "موبايل شوب - الفشن",
            price = 85.0,
            oldPrice = 110.0,
            rating = 4.5,
            reviewCount = 61,
            artType = ProductArtType.MOBILE_CHARGER,
            variants = listOf("1 متر", "2 متر"),
            colors = listOf("برتقالي")
        ),

        // Home Appliances
        Product(
            id = "ap_1",
            categoryId = CategoryId.HOME_APPLIANCES,
            title = "ثلاجة نوفروست 18 قدم ديجيتال",
            subtitle = "موفرة للطاقة • ضمان 5 سنوات",
            description = "ثلاجة ستانلس ستيل بتبريد مزدوج متوازن وتقنية إنفرتر لتقليل استهلاك الكهرباء والحفاظ على الطعام طازجاً.",
            merchant = "معرض الهلال للأجهزة - الفشن",
            price = 18900.0,
            oldPrice = 21500.0,
            rating = 4.9,
            reviewCount = 47,
            artType = ProductArtType.APPLIANCE_FRIDGE,
            variants = listOf("فضي ستانلس", "أسود زجاجي"),
            colors = listOf("فضي", "أسود"),
            isBestSeller = true
        ),
        Product(
            id = "ap_2",
            categoryId = CategoryId.HOME_APPLIANCES,
            title = "غسالة أوتوماتيك 8 كيلو أمامية",
            subtitle = "14 برنامج غسيل + بخار",
            description = "غسالة هادئة الصوت مع دورة غسيل سريع وتعقيم بالبخار وحوض ستانلس مقاوم للصدأ.",
            merchant = "معرض الهلال للأجهزة - الفشن",
            price = 13500.0,
            oldPrice = 15200.0,
            rating = 4.8,
            reviewCount = 39,
            artType = ProductArtType.APPLIANCE_WASHER,
            variants = listOf("7 كيلو", "8 كيلو", "10 كيلو"),
            colors = listOf("أبيض", "فضي")
        ),
        Product(
            id = "ap_3",
            categoryId = CategoryId.HOME_APPLIANCES,
            title = "ميكروويف ديجيتال 25 لتر",
            subtitle = "تسخين سريع وإذابة ثلج",
            description = "تصميم عصري سهل التنظيف مع 8 برامج طهي جاهزة وشاشة رقمية واضحة وقفل أمان للأطفال.",
            merchant = "بيت الأجهزة - الفشن",
            price = 3850.0,
            oldPrice = 4400.0,
            rating = 4.7,
            reviewCount = 81,
            artType = ProductArtType.APPLIANCE_MICROWAVE,
            variants = listOf("20 لتر", "25 لتر"),
            colors = listOf("أبيض", "فضي"),
            isFeaturedOffer = true
        ),
        Product(
            id = "ap_4",
            categoryId = CategoryId.HOME_APPLIANCES,
            title = "مجموعة مطبخ عصرية متكاملة",
            subtitle = "تجهيز سريع للبيت الجديد",
            description = "عرض خاص على الأجهزة الأساسية للمطبخ مع توصيل وتركيب مجاني داخل مدينة الفشن.",
            merchant = "معرض الهلال للأجهزة - الفشن",
            price = 7900.0,
            oldPrice = 9100.0,
            rating = 4.8,
            reviewCount = 29,
            artType = ProductArtType.APPLIANCE_FRIDGE,
            variants = listOf("باقة أساسية", "باقة فاخرة"),
            colors = listOf("فضي", "أبيض")
        ),

        // Perfumes & Accessories
        Product(
            id = "pf_1",
            categoryId = CategoryId.PERFUMES,
            title = "عطر عنبر ملكي أو دو برفيوم",
            subtitle = "ثبات عالي • 100 مل",
            description = "مزيج شرقي دافئ من العنبر الفاخر والفانيليا وخشب الصندل يمنحك حضوراً أنيقاً طوال اليوم.",
            merchant = "دار العطور - الفشن",
            price = 420.0,
            oldPrice = 560.0,
            rating = 4.9,
            reviewCount = 194,
            artType = ProductArtType.PERFUME_AMBER,
            variants = listOf("50 مل", "100 مل"),
            colors = listOf("بيج", "وردي"),
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "pf_2",
            categoryId = CategoryId.PERFUMES,
            title = "طقم عقد وأقراط مطلي ذهب",
            subtitle = "تصميم ناعم للهدايا",
            description = "طقم إكسسوار راقي مقاوم لتغير اللون مع علبة هدايا فخمة مناسب للمناسبات والسهرات.",
            merchant = "لمسة ذهب - الفشن",
            price = 295.0,
            oldPrice = 390.0,
            rating = 4.8,
            reviewCount = 108,
            artType = ProductArtType.PERFUME_JEWELRY,
            variants = listOf("ذهبي", "فضي"),
            colors = listOf("بيج", "فضي")
        ),
        Product(
            id = "pf_3",
            categoryId = CategoryId.PERFUMES,
            title = "خاتم فص لامع بتصميم كلاسيكي",
            subtitle = "فصوص زركون عالية البريق",
            description = "خاتم أنيق بتفاصيل دقيقة يضيف لمسة فخامة هادئة لكل إطلالة.",
            merchant = "لمسة ذهب - الفشن",
            price = 175.0,
            oldPrice = 230.0,
            rating = 4.7,
            reviewCount = 76,
            artType = ProductArtType.PERFUME_WATCH,
            variants = listOf("6", "7", "8"),
            colors = listOf("فضي", "بيج")
        ),
        Product(
            id = "pf_4",
            categoryId = CategoryId.PERFUMES,
            title = "ثنائي عطور عنبر وورد",
            subtitle = "مجموعة هدايا فاخرة",
            description = "عبوتان متناغمتان من أفخم الروائح الدافئة والزهرية في تغليف أنيق وجاهز للإهداء.",
            merchant = "دار العطور - الفشن",
            price = 690.0,
            oldPrice = 890.0,
            rating = 4.9,
            reviewCount = 62,
            artType = ProductArtType.PERFUME_AMBER,
            variants = listOf("مجموعة الهدايا"),
            colors = listOf("وردي", "بيج")
        ),

        // Detergents
        Product(
            id = "dt_1",
            categoryId = CategoryId.DETERGENTS,
            title = "جل غسيل أوتوماتيك مركز 3 لتر",
            subtitle = "نظافة عميقة ورائحة منعشة",
            description = "سائل غسيل عالي التركيز يحافظ على ألوان الملابس ويزيل البقع الصعبة حتى في المياه الباردة.",
            merchant = "هايبر النظافة - الفشن",
            price = 215.0,
            oldPrice = 260.0,
            rating = 4.8,
            reviewCount = 91,
            artType = ProductArtType.DETERGENT_LIQUID,
            variants = listOf("1.5 لتر", "3 لتر", "5 لتر"),
            colors = listOf("أزرق"),
            stockQty = 30,
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "dt_2",
            categoryId = CategoryId.DETERGENTS,
            title = "سائل تنظيف أطباق بالليمون المركز",
            subtitle = "قوة إذابة الدهون • لطيف على اليدين",
            description = "تركيبة فعالة برغوة كثيفة تزيل الدهون العنيدة سريعاً مع خلاصة الليمون الطبيعية.",
            merchant = "هايبر النظافة - الفشن",
            price = 55.0,
            oldPrice = 70.0,
            rating = 4.7,
            reviewCount = 112,
            artType = ProductArtType.DETERGENT_LIQUID,
            variants = listOf("750 مل", "1.5 لتر"),
            colors = listOf("أخضر", "أبيض"),
            stockQty = 45
        ),
        Product(
            id = "dt_3",
            categoryId = CategoryId.DETERGENTS,
            title = "بخاخ منظف ومطهر متعدد الاستخدام",
            subtitle = "للمطبخ والأسطح • 500 مل",
            description = "سبراي سريع المفعول لتنظيف وتلميع الرخام والبوتاجاز والأجهزة برائحة الأوكالبتوس المنعشة.",
            merchant = "بيت التوفير - الفشن",
            price = 68.0,
            rating = 4.6,
            reviewCount = 54,
            artType = ProductArtType.DETERGENT_SPRAY,
            variants = listOf("500 مل", "1 لتر"),
            colors = listOf("أزرق", "أبيض"),
            stockQty = 28
        ),
        Product(
            id = "dt_4",
            categoryId = CategoryId.DETERGENTS,
            title = "مسحوق غسيل أبيض وملون 4 كيلو",
            subtitle = "اقتصادي للغسالات العادية والأوتوماتيك",
            description = "مسحوق حبيبات سريعة الذوبان يمنح الملابس إشراقاً ونعومة فائقة مع عطر يدوم طويلاً.",
            merchant = "بيت التوفير - الفشن",
            price = 240.0,
            oldPrice = 290.0,
            rating = 4.8,
            reviewCount = 67,
            artType = ProductArtType.DETERGENT_POWDER,
            variants = listOf("2 كيلو", "4 كيلو"),
            colors = listOf("أبيض", "أزرق"),
            stockQty = 20
        ),

        // Cosmetics
        Product(
            id = "cm_1",
            categoryId = CategoryId.COSMETICS,
            title = "سيروم هيالورونيك لترطيب البشرة",
            subtitle = "إشراقة ونضارة يومية • 30 مل",
            description = "سيروم خفيف سريع الامتصاص بتركيز متوازن من حمض الهيالورونيك وفيتامين B5 لبشرة ناعمة ومشرقة.",
            merchant = "بيوتي كورنر - الفشن",
            price = 295.0,
            oldPrice = 370.0,
            rating = 4.9,
            reviewCount = 138,
            artType = ProductArtType.COSMETICS_SKINCARE,
            variants = listOf("30 مل", "50 مل"),
            colors = listOf("أبيض"),
            stockQty = 22,
            isFeaturedOffer = true,
            isBestSeller = true
        ),
        Product(
            id = "cm_2",
            categoryId = CategoryId.COSMETICS,
            title = "أحمر شفاه مطفي مخملي ثابت",
            subtitle = "لون غني لا يسبب الجفاف",
            description = "روج بتركيبة كريمية ناعمة غنية بفيتامين E يمنحك ثباتاً طويلاً وإطلالة أنيقة طوال اليوم.",
            merchant = "بيوتي كورنر - الفشن",
            price = 145.0,
            oldPrice = 185.0,
            rating = 4.8,
            reviewCount = 104,
            artType = ProductArtType.COSMETICS_MAKEUP,
            variants = listOf("نود وردي", "كشمير", "أحمر كلاسيك"),
            colors = listOf("وردي", "بيج"),
            stockQty = 35
        ),
        Product(
            id = "cm_3",
            categoryId = CategoryId.COSMETICS,
            title = "كريم ترطيب نهاري للبشرة الحساسة",
            subtitle = "حماية ونعومة طوال اليوم • 50 مل",
            description = "كريم متوازن خالٍ من العطور القوية يرطب البشرة بعمق ويترك ملمساً ناعماً غير دهني.",
            merchant = "لمسة جمال - الفشن",
            price = 220.0,
            oldPrice = 275.0,
            rating = 4.7,
            reviewCount = 72,
            artType = ProductArtType.COSMETICS_SKINCARE,
            variants = listOf("50 مل", "100 مل"),
            colors = listOf("أبيض", "وردي"),
            stockQty = 18
        ),
        Product(
            id = "cm_4",
            categoryId = CategoryId.COSMETICS,
            title = "بودرة وجه مضغوطة + فرشاة ناعمة",
            subtitle = "تغطية طبيعية تدوم طويلاً",
            description = "بودرة حريرية خفيفة توحد لون البشرة وتتحكم باللمعان دون تكتل، مع مرآة وفرشاة فاخرة.",
            merchant = "لمسة جمال - الفشن",
            price = 260.0,
            rating = 4.8,
            reviewCount = 63,
            artType = ProductArtType.COSMETICS_MAKEUP,
            variants = listOf("فاتح", "طبيعي", "حنطي"),
            colors = listOf("بيج", "وردي"),
            stockQty = 25,
            isFeaturedOffer = true
        )
    ).map { product ->
        product.copy(
            subcategoryId = product.subcategoryId ?: Phase1SeedData.defaultSubcategoryByProductId[product.id]
        )
    } + Phase1SeedData.herbsProducts + Phase1SeedData.extraMockupCategoryProducts

    val initialNotifications: List<StoreNotification> = listOf(
        StoreNotification(
            id = "n1",
            title = "خصم 50% على وجبات اليوم",
            body = "استمتع بعروض مطاعم الفشن لفترة محدودة مع توصيل سريع خلال 30 دقيقة.",
            timeAgo = "منذ 15 دقيقة",
            isUnread = true
        ),
        StoreNotification(
            id = "n2",
            title = "كود خصم خاص لك: FASHN10",
            body = "احصل على خصم إضافي 10% على إجمالي سلتك عند استخدام الكود في صفحة الدفع.",
            timeAgo = "منذ ساعتين",
            isUnread = true
        ),
        StoreNotification(
            id = "n3",
            title = "تشكيلة العطور الجديدة وصلت",
            body = "اكتشف أحدث العطور الشرقية وأطقم الهدايا الفاخرة من دار العطور في الفشن.",
            timeAgo = "أمس",
            isUnread = false
        )
    )

    fun categoryById(id: CategoryId): StoreCategory =
        categories.first { it.id == id }

    fun productById(id: String): Product? =
        products.firstOrNull { it.id == id }
}
