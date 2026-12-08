package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val wilayaCode: Long = 16L,
    val wilayaName: String = "الجزائر",
    val roleTag: String = "patient",
    val referralCode: String = "",
    val referredByCode: String? = null,
    val invitedCount: Long = 0L,
    val verifiedShopsCount: Long = 0L,
    val adFreeUntilMillis: Long = 0L,
    val blockedUserIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val computedBadge: String
        get() = when {
            invitedCount >= 3 || verifiedShopsCount >= 3 -> "wilaya_ambassador"
            invitedCount >= 1 || verifiedShopsCount >= 1 -> "verified_contributor"
            else -> "none"
        }
}

@Keep
@IgnoreExtraProperties
data class WeightLog(
    @DocumentId val id: String = "",
    val weightKg: Double = 0.0,
    val note: String? = null,
    val loggedDateMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VitaminSupplement(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val dosage: String = "",
    val frequency: String = "daily",
    val takenToday: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Long = 9L,
    val lastTakenDateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlutenFreeShop(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "specialty",
    val wilayaCode: Long = 16L,
    val wilayaName: String = "الجزائر",
    val address: String = "",
    val latitude: Double = 36.7538,
    val longitude: Double = 3.0588,
    val availableItems: String = "",
    val status: String = "pending",
    val confirmationsCount: Long = 1L,
    val createdBy: String = "",
    val createdByName: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isSeededReference: Boolean get() = id.startsWith("seed_shop_")
}

@Keep
@IgnoreExtraProperties
data class ProductEntry(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val brand: String = "",
    val category: String = "sodas",
    val safetyStatus: String = "safe",
    val verificationStatus: String = "verified",
    val lastVerifiedDate: String = "",
    val notesAr: String = "",
    val submittedBy: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorWilaya: String = "الجزائر",
    val authorBadge: String = "none",
    val category: String = "question",
    val title: String = "",
    val body: String = "",
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorBadge: String = "none",
    val body: String = "",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val inviterId: String = "",
    val inviterDisplayName: String = "",
    val referralCode: String = "",
    val redeemedCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object CategoryLabels {
    fun shopCategoryAr(category: String): String = when (category) {
        "bakery" -> "مخبزة بدون غلوتين"
        "supermarket" -> "سوبر ماركت"
        "pharmacy" -> "صيدلية"
        else -> "محل متخصص"
    }

    fun productCategoryAr(category: String): String = when (category) {
        "sodas" -> "مشروبات غازية"
        "dairy" -> "ألبان وأجبان"
        "canned" -> "معلبات"
        "flours" -> "دقيق ومعجنات"
        "snacks" -> "حلويات"
        else -> "الكل"
    }

    fun safetyStatusAr(status: String): String = when (status) {
        "safe" -> "آمن"
        "traces" -> "قد يحتوي على آثار"
        else -> "غير آمن"
    }

    fun postCategoryAr(category: String): String = when (category) {
        "question" -> "سؤال واستفسار"
        "recipe" -> "وصفة بدون غلوتين"
        "tip" -> "نصيحة مفيدة"
        "experience" -> "تجربة شخصية"
        else -> "الكل"
    }

    fun badgeAr(badge: String): String? = when (badge) {
        "wilaya_ambassador" -> "سفير الولاية"
        "verified_contributor" -> "مساهم موثّق"
        else -> null
    }

    fun roleTagAr(role: String): String = when (role) {
        "patient" -> "مريض سيلياك"
        "parent" -> "أم / أب لطفل سيلياك"
        "family" -> "قريب أو فرد من العائلة"
        else -> "داعم وصديق"
    }
}
