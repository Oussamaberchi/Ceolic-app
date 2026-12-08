package com.example.core.constants

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class AlgerianWilaya(
    val code: Int,
    val nameAr: String,
    val nameFr: String,
    val latitude: Double,
    val longitude: Double
) {
    val formattedCode: String get() = code.toString().padStart(2, '0')
    val displayLabel: String get() = "$formattedCode - $nameAr"
}

object AlgerianWilayas {
    val ALL: List<AlgerianWilaya> = listOf(
        AlgerianWilaya(1, "أدرار", "Adrar", 27.8742, -0.2939),
        AlgerianWilaya(2, "الشلف", "Chlef", 36.1653, 1.3345),
        AlgerianWilaya(3, "الأغواط", "Laghouat", 33.8000, 2.8651),
        AlgerianWilaya(4, "أم البواقي", "Oum El Bouaghi", 35.8754, 7.1135),
        AlgerianWilaya(5, "باتنة", "Batna", 35.5559, 6.1741),
        AlgerianWilaya(6, "بجاية", "Béjaïa", 36.7509, 5.0567),
        AlgerianWilaya(7, "بسكرة", "Biskra", 34.8504, 5.7281),
        AlgerianWilaya(8, "بشار", "Béchar", 31.6167, -2.2167),
        AlgerianWilaya(9, "البليدة", "Blida", 36.4700, 2.8277),
        AlgerianWilaya(10, "البويرة", "Bouira", 36.3749, 3.9020),
        AlgerianWilaya(11, "تمنراست", "Tamanrasset", 22.7850, 5.5228),
        AlgerianWilaya(12, "تبسة", "Tébessa", 35.4042, 8.1242),
        AlgerianWilaya(13, "تلمسان", "Tlemcen", 34.8783, -1.3150),
        AlgerianWilaya(14, "تيارت", "Tiaret", 35.3710, 1.3170),
        AlgerianWilaya(15, "تيزي وزو", "Tizi Ouzou", 36.7118, 4.0459),
        AlgerianWilaya(16, "الجزائر", "Alger", 36.7538, 3.0588),
        AlgerianWilaya(17, "الجلفة", "Djelfa", 34.6728, 3.2630),
        AlgerianWilaya(18, "جيجل", "Jijel", 36.8206, 5.7667),
        AlgerianWilaya(19, "سطيف", "Sétif", 36.1898, 5.4108),
        AlgerianWilaya(20, "سعيدة", "Saïda", 34.8303, 0.1517),
        AlgerianWilaya(21, "سكيكدة", "Skikda", 36.8762, 6.9092),
        AlgerianWilaya(22, "سيدي بلعباس", "Sidi Bel Abbès", 35.1899, -0.6308),
        AlgerianWilaya(23, "عنابة", "Annaba", 36.9000, 7.7667),
        AlgerianWilaya(24, "قالمة", "Guelma", 36.4621, 7.4261),
        AlgerianWilaya(25, "قسنطينة", "Constantine", 36.3650, 6.6147),
        AlgerianWilaya(26, "المدية", "Médéa", 36.2642, 2.7539),
        AlgerianWilaya(27, "مستغانم", "Mostaganem", 35.9311, 0.0892),
        AlgerianWilaya(28, "المسيلة", "M'Sila", 35.7058, 4.5419),
        AlgerianWilaya(29, "معسكر", "Mascara", 35.3966, 0.1403),
        AlgerianWilaya(30, "ورقلة", "Ouargla", 31.9493, 5.3250),
        AlgerianWilaya(31, "وهران", "Oran", 35.6971, -0.6308),
        AlgerianWilaya(32, "البيض", "El Bayadh", 33.6832, 1.0193),
        AlgerianWilaya(33, "إليزي", "Illizi", 26.4833, 8.4667),
        AlgerianWilaya(34, "برج بوعريريج", "Bordj Bou Arréridj", 36.0732, 4.7611),
        AlgerianWilaya(35, "بومرداس", "Boumerdès", 36.7664, 3.4772),
        AlgerianWilaya(36, "الطارف", "El Tarf", 36.7672, 8.3138),
        AlgerianWilaya(37, "تندوف", "Tindouf", 27.6711, -8.1474),
        AlgerianWilaya(38, "تيسمسيلت", "Tissemsilt", 35.6072, 1.8108),
        AlgerianWilaya(39, "الوادي", "El Oued", 33.3683, 6.8674),
        AlgerianWilaya(40, "خنشلة", "Khenchela", 35.4358, 7.1433),
        AlgerianWilaya(41, "سوق أهراس", "Souk Ahras", 36.2864, 7.9511),
        AlgerianWilaya(42, "تيبازة", "Tipaza", 36.5897, 2.4475),
        AlgerianWilaya(43, "ميلة", "Mila", 36.4503, 6.2644),
        AlgerianWilaya(44, "عين الدفلى", "Aïn Defla", 36.2640, 1.9679),
        AlgerianWilaya(45, "النعامة", "Naâma", 33.2667, -0.3167),
        AlgerianWilaya(46, "عين تموشنت", "Aïn Témouchent", 35.2975, -1.1404),
        AlgerianWilaya(47, "غرداية", "Ghardaïa", 32.4909, 3.6735),
        AlgerianWilaya(48, "غليزان", "Relizane", 35.7373, 0.5560),
        AlgerianWilaya(49, "تيميمون", "Timimoun", 29.2639, 0.2310),
        AlgerianWilaya(50, "برج باجي مختار", "Bordj Badji Mokhtar", 21.3278, 0.9556),
        AlgerianWilaya(51, "أولاد جلال", "Ouled Djellal", 34.4333, 5.0667),
        AlgerianWilaya(52, "بني عباس", "Béni Abbès", 30.1333, -2.1667),
        AlgerianWilaya(53, "عين صالح", "In Salah", 27.2167, 2.4667),
        AlgerianWilaya(54, "عين قزام", "In Guezzam", 19.5667, 5.7667),
        AlgerianWilaya(55, "تقرت", "Touggourt", 33.1053, 6.0580),
        AlgerianWilaya(56, "جانت", "Djanet", 24.5542, 9.4844),
        AlgerianWilaya(57, "المغير", "El M'Ghair", 33.9500, 5.9167),
        AlgerianWilaya(58, "المنيعة", "El Meniaa", 30.5833, 2.8833)
    )

    fun byCode(code: Int): AlgerianWilaya = ALL.firstOrNull { it.code == code } ?: ALL[15] // Default Algiers (16)

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
