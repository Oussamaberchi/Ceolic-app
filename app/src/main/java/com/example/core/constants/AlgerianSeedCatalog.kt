package com.example.core.constants

import com.example.data.model.GlutenFreeShop
import com.example.data.model.ProductEntry

object AlgerianSeedCatalog {

    const val VERIFICATION_CONFIRMATION_THRESHOLD = 5

    // 15 realistic Algerian everyday supermarket products with celiac safety ratings
    val VERIFIED_PRODUCTS: List<ProductEntry> = listOf(
        ProductEntry(
            id = "seed_prod_01",
            nameAr = "حمود بوعلام الأبيض (الليمون)",
            brand = "Hamoud Boualem",
            category = "sodas",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-18",
            notesAr = "مشروب غازي شفاف خالٍ من الغلوتين ومن الملونات المستخرجة من الشعير.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_02",
            nameAr = "سيلكتو (Selecto)",
            brand = "Hamoud Boualem",
            category = "sodas",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-18",
            notesAr = "خالٍ من الغلوتين. يُنصح دائماً بالتأكد من الملصق عند تغيير خطوط الإنتاج.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_03",
            nameAr = "إفري فواكه ومياه معدنية",
            brand = "Ifri",
            category = "sodas",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-10",
            notesAr = "المياه المعدنية والمشروبات الغازية البسيطة من إفري آمنة لمرضى السيلياك.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_04",
            nameAr = "ياغورت طبيعي صومام (بدون إضافات)",
            brand = "Soummam",
            category = "dairy",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-22",
            notesAr = "العلبة الطبيعية فقط آمنة. تجنب الأنواع التي تحتوي على رقائق الحبوب أو البسكويت.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_05",
            nameAr = "حليب كونديا كامل الدسم (Candia)",
            brand = "Candia Algérie",
            category = "dairy",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-14",
            notesAr = "حليب بقري طبيعي 100% خالٍ من الغلوتين ومن أي مثخنات نشوية.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_06",
            nameAr = "جبن مثلثات البقرة الضاحكة",
            brand = "La Vache qui rit DZ",
            category = "dairy",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-05",
            notesAr = "النسخة الكلاسيكية العادية خالية من الغلوتين ومناسبة لفطور الأطفال.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_07",
            nameAr = "رايب ولبن حضنة الطبيعي",
            brand = "Hodna Lait",
            category = "dairy",
            safetyStatus = "traces",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-10-28",
            notesAr = "المكونات الأساسية خالية من الغلوتين، لكن قد تُصنّع بعض النكهات في خطوط مشتركة.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_08",
            nameAr = "معجون طماطم عمور بن عمر (علبة 400غ)",
            brand = "Amor Benamor",
            category = "canned",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-20",
            notesAr = "طماطم مركزة 100% بدون نشاء قمح أو مواد مضافة تحتوي على غلوتين.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_09",
            nameAr = "تونة طبيعية بزيت الزيتون (Ricamar)",
            brand = "Ricamar",
            category = "canned",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-12",
            notesAr = "التونة بالزيت أو بالماء آمنة. انتبه عند شراء التونة بصلصة الطماطم الجاهزة.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_10",
            nameAr = "هريسة معلبة بالتوابل (خط إنتاج مشترك)",
            brand = "Harissa Classique",
            category = "canned",
            safetyStatus = "traces",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-10-30",
            notesAr = "بعض التوابل المطحونة صناعياً قد تحتوي على آثار قمح؛ ابحث عن شهادة خالٍ من الغلوتين.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_11",
            nameAr = "فرينة خالية من الغلوتين متعددة الاستعمالات",
            brand = "Linat / Schär",
            category = "flours",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-25",
            notesAr = "معتمدة بعلامة السنبلة المشطوبة، ممتازة للخبز والكسرة والمعجنات المنزلية.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_12",
            nameAr = "معكرونة الذرة والأرز بدون غلوتين",
            brand = "Samia / Barilla GF",
            category = "flours",
            safetyStatus = "safe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-19",
            notesAr = "مصنوعة من 100% دقيق الذرة والأرز. يُرجى طبخها في قدر ومصفاة نظيفة تماماً.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_13",
            nameAr = "سميد القمح التقليدي والكسكسي العادي",
            brand = "منتجات القمح المحلية",
            category = "flours",
            safetyStatus = "unsafe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-25",
            notesAr = "يحتوي على نسبة عالية جداً من الغلوتين. يجب استبداله بكسكسي الذرة أو الأرز المعتمد.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_14",
            nameAr = "كريمة البندق والشوكولاتة (المرجان)",
            brand = "El Mordjene",
            category = "snacks",
            safetyStatus = "traces",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-08",
            notesAr = "لا تحتوي على قمح في الوصفة، لكن المصنع ينتج ويفر وبسكويت؛ قد تحتوي على آثار.",
            submittedBy = "verified_directory",
            visibility = "public"
        ),
        ProductEntry(
            id = "seed_prod_15",
            nameAr = "بسكويت بيمو قوفريط وشوكو",
            brand = "Bimo",
            category = "snacks",
            safetyStatus = "unsafe",
            verificationStatus = "verified",
            lastVerifiedDate = "2026-11-25",
            notesAr = "يحتوي على دقيق القمح والشعير بشكل أساسي — غير مناسب إطلاقاً لمرضى السيلياك.",
            submittedBy = "verified_directory",
            visibility = "public"
        )
    )

    // Starter verified Algerian gluten-free reference stores across major wilayas
    val VERIFIED_REFERENCE_SHOPS: List<GlutenFreeShop> = listOf(
        GlutenFreeShop(
            id = "seed_shop_algiers",
            name = "دار الصحة بدون غلوتين - حيدرة",
            category = "specialty",
            wilayaCode = 16,
            wilayaName = "الجزائر",
            address = "شارع سيدي يحيى، حيدرة، الجزائر العاصمة",
            latitude = 36.7435,
            longitude = 3.0355,
            availableItems = "فرينة معتمدة، خبز طازج يومياً، معكرونة ذرة، بسكويت أطفال بدون غلوتين",
            status = "verified",
            confirmationsCount = 14,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        ),
        GlutenFreeShop(
            id = "seed_shop_oran",
            name = "مخبزة وهران الخالية من الغلوتين",
            category = "bakery",
            wilayaCode = 31,
            wilayaName = "وهران",
            address = "حي العقيد لطفي، وهران",
            latitude = 35.7069,
            longitude = -0.6062,
            availableItems = "خبز مطلوع بدون غلوتين، بيتزا، كرواسون، حلويات تقليدية آمنة",
            status = "verified",
            confirmationsCount = 9,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        ),
        GlutenFreeShop(
            id = "seed_shop_constantine",
            name = "سوق الأمل للمنتجات الصحية",
            category = "supermarket",
            wilayaCode = 25,
            wilayaName = "قسنطينة",
            address = "المدينة الجديدة علي منجلي، الوحدة الجوارية 6",
            latitude = 36.2564,
            longitude = 6.5718,
            availableItems = "ركن كامل للسيلياك: كسكسي ذرة، شوكولاتة معتمدة، صلصات وتوابل خالية من الغلوتين",
            status = "verified",
            confirmationsCount = 8,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        ),
        GlutenFreeShop(
            id = "seed_shop_setif",
            name = "صيدلية الشفاء والمكملات الغذائية",
            category = "pharmacy",
            wilayaCode = 19,
            wilayaName = "سطيف",
            address = "وسط مدينة سطيف، قرب عين الفوارة",
            latitude = 36.1898,
            longitude = 5.4108,
            availableItems = "مكملات الحديد وفيتامين د خالية من الغلوتين، حليب أطفال، فرينة طبية",
            status = "verified",
            confirmationsCount = 7,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        ),
        GlutenFreeShop(
            id = "seed_shop_tizi",
            name = "بيت التغذية السليمة - تيزي وزو",
            category = "specialty",
            wilayaCode = 15,
            wilayaName = "تيزي وزو",
            address = "المدينة الجديدة، تيزي وزو",
            latitude = 36.7118,
            longitude = 4.0459,
            availableItems = "دقيق الأرز والعدس، خبز تقليدي خالٍ من الغلوتين، حلويات للأطفال",
            status = "verified",
            confirmationsCount = 6,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        ),
        GlutenFreeShop(
            id = "seed_shop_annaba",
            name = "مخبزة النخيل الخالية من الغلوتين",
            category = "bakery",
            wilayaCode = 23,
            wilayaName = "عنابة",
            address = "حي الكورنيش، عنابة",
            latitude = 36.9078,
            longitude = 7.7681,
            availableItems = "خبز يومي، كعك أعياد الميلاد بدون غلوتين، معجنات ذرة",
            status = "verified",
            confirmationsCount = 6,
            createdBy = "verified_directory",
            createdByName = "فريق دليل السيلياك",
            visibility = "public"
        )
    )

    data class DefaultVitaminSpec(
        val id: String,
        val nameAr: String,
        val dosage: String,
        val frequency: String,
        val reminderHour: Int
    )

    val DEFAULT_VITAMINS: List<DefaultVitaminSpec> = listOf(
        DefaultVitaminSpec("vit_iron", "الحديد (Iron)", "حسب وصفة الطبيب", "daily", 9),
        DefaultVitaminSpec("vit_d", "فيتامين د (Vitamin D)", "جرعة أسبوعية أو يومية", "weekly", 10),
        DefaultVitaminSpec("vit_b12", "فيتامين ب12 (Vitamin B12)", "قرص واحد", "daily", 9),
        DefaultVitaminSpec("vit_calcium", "الكالسيوم (Calcium)", "500 ملغ بعد الوجبة", "daily", 14),
        DefaultVitaminSpec("vit_folic", "حمض الفوليك (Folic Acid)", "قرص يومي", "daily", 20)
    )
}
