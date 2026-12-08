package com.example.data.repository

import com.example.core.constants.AdConfig
import com.example.core.constants.AlgerianSeedCatalog
import com.example.core.constants.AlgerianWilayas
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityPost
import com.example.data.model.GlutenFreeShop
import com.example.data.model.ProductEntry
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.data.model.VitaminSupplement
import com.example.data.model.WeightLog
import kotlinx.coroutines.flow.MutableStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Local in-memory store used ONLY during temporary Guest Preview Mode.
 * Makes zero Firebase Auth or Firestore network calls so unauthenticated users
 * can explore and test every screen before signing in with Google.
 */
class GuestDemoStore(val guestUid: String = "guest_preview") {
    private val now = System.currentTimeMillis()
    private val dayMs = 24L * 60L * 60L * 1000L

    private fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val profile = MutableStateFlow(
        UserProfile(
            id = guestUid,
            userId = guestUid,
            displayName = "ضيف تجريبي",
            wilayaCode = 16L,
            wilayaName = "الجزائر",
            roleTag = "parent",
            referralCode = "DZ-GUEST1",
            invitedCount = 2L,
            verifiedShopsCount = 1L,
            adFreeUntilMillis = 0L,
            blockedUserIds = emptyList()
        )
    )

    val referral = MutableStateFlow(
        ReferralRecord(
            id = "DZ-GUEST1",
            inviterId = guestUid,
            inviterDisplayName = "ضيف تجريبي",
            referralCode = "DZ-GUEST1",
            redeemedCount = 2L,
            visibility = "public"
        )
    )

    val shops = MutableStateFlow(
        listOf(
            GlutenFreeShop(
                id = "guest_pending_blida",
                name = "مخبزة الهضاب الخالية من الغلوتين",
                category = "bakery",
                wilayaCode = 9L,
                wilayaName = "البليدة",
                address = "شارع العربي التبسي، وسط البليدة",
                latitude = 36.4700,
                longitude = 2.8277,
                availableItems = "خبز يومي، كسرة ذرة، بيتزا بدون غلوتين (جرّب الضغط على تأكيد لتوثيقها 5/5!)",
                status = "pending",
                confirmationsCount = 4L,
                createdBy = "demo_user_blida",
                createdByName = "سميرة من البليدة",
                visibility = "public"
            )
        ) + AlgerianSeedCatalog.VERIFIED_REFERENCE_SHOPS
    )

    val products = MutableStateFlow(AlgerianSeedCatalog.VERIFIED_PRODUCTS)

    val weightLogs = MutableStateFlow(
        listOf(
            WeightLog(id = "gw_1", weightKg = 57.2, note = "بداية الحمية الخالية من الغلوتين", loggedDateMillis = now - 28 * dayMs),
            WeightLog(id = "gw_2", weightKg = 57.8, note = "تحسن تدريجي في الهضم", loggedDateMillis = now - 18 * dayMs),
            WeightLog(id = "gw_3", weightKg = 58.3, note = "طاقة أفضل خلال اليوم", loggedDateMillis = now - 9 * dayMs),
            WeightLog(id = "gw_4", weightKg = 59.0, note = "وزن مستقر وممتاز", loggedDateMillis = now - 1 * dayMs)
        )
    )

    val vitamins = MutableStateFlow(
        AlgerianSeedCatalog.DEFAULT_VITAMINS.map { spec ->
            VitaminSupplement(
                id = spec.id,
                nameAr = spec.nameAr,
                dosage = spec.dosage,
                frequency = spec.frequency,
                takenToday = spec.id == "vit_iron",
                reminderEnabled = spec.id == "vit_iron" || spec.id == "vit_d",
                reminderHour = spec.reminderHour.toLong(),
                lastTakenDateKey = if (spec.id == "vit_iron") todayDateKey() else ""
            )
        }
    )

    val posts = MutableStateFlow(
        listOf(
            CommunityPost(
                id = "gp_1",
                authorId = "demo_ambassador_16",
                authorName = "أم ياسين",
                authorWilaya = "الجزائر",
                authorBadge = "wilaya_ambassador",
                category = "recipe",
                title = "وصفة كسرة بدون غلوتين طرية ومضمونة 100%",
                body = "استعملت كأسين دقيق ذرة ناعم + نصف كأس دقيق أرز + ملعقتين زيت زيتون وماء دافئ، والنتيجة رائعة ولا تتفتت أبداً.",
                likesCount = 14L,
                commentsCount = 2L,
                visibility = "public"
            ),
            CommunityPost(
                id = "gp_2",
                authorId = "demo_contrib_31",
                authorName = "كريم بن عبد الله",
                authorWilaya = "وهران",
                authorBadge = "verified_contributor",
                category = "question",
                title = "ما هي أفضل لمجة مدرسية آمنة للأطفال في الجزائر؟",
                body = "ابني عمره 7 سنوات وشُخّص مؤخراً بالسيلياك، أبحث عن أفكار سهلة لوجبة المدرسة الصباحية.",
                likesCount = 9L,
                commentsCount = 1L,
                visibility = "public"
            ),
            CommunityPost(
                id = "gp_3",
                authorId = "demo_contrib_25",
                authorName = "نورة قسنطينة",
                authorWilaya = "قسنطينة",
                authorBadge = "verified_contributor",
                category = "tip",
                title = "نصيحة مهمة حول التلوث المتبادل في المطبخ",
                body = "خصصنا مصفاة ولوح تقطيع وإسفنجة غسيل خاصة بطفلنا السيلياك بلون أخضر مختلف، وهذا أزال الأعراض تماماً خلال أسبوعين.",
                likesCount = 19L,
                commentsCount = 0L,
                visibility = "public"
            )
        )
    )

    val commentsByPost = MutableStateFlow<Map<String, List<CommunityComment>>>(
        mapOf(
            "gp_1" to listOf(
                CommunityComment(
                    id = "gc_1",
                    postId = "gp_1",
                    authorId = "demo_contrib_31",
                    authorName = "كريم بن عبد الله",
                    authorBadge = "verified_contributor",
                    body = "جربتها اليوم لابني وأحبها كثيراً، بارك الله فيك!",
                    visibility = "public"
                ),
                CommunityComment(
                    id = "gc_2",
                    postId = "gp_1",
                    authorId = "demo_contrib_25",
                    authorName = "نورة قسنطينة",
                    authorBadge = "verified_contributor",
                    body = "هل يمكن إضافة قليل من بذور الكتان؟",
                    visibility = "public"
                )
            ),
            "gp_2" to listOf(
                CommunityComment(
                    id = "gc_3",
                    postId = "gp_2",
                    authorId = "demo_ambassador_16",
                    authorName = "أم ياسين",
                    authorBadge = "wilaya_ambassador",
                    body = "فواكه مقطعة + ياغورت صومام طبيعي + كعك منزلي بدقيق الذرة خيار ممتاز وصحي.",
                    visibility = "public"
                )
            )
        )
    )

    fun addShop(
        name: String,
        category: String,
        wilayaCode: Int,
        address: String,
        lat: Double,
        lng: Double,
        items: String
    ): GlutenFreeShop {
        val wilaya = AlgerianWilayas.byCode(wilayaCode)
        val created = GlutenFreeShop(
            id = "guest_shop_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            category = category,
            wilayaCode = wilaya.code.toLong(),
            wilayaName = wilaya.nameAr,
            address = address.trim(),
            latitude = lat,
            longitude = lng,
            availableItems = items.trim(),
            status = "pending",
            confirmationsCount = 1L,
            createdBy = guestUid,
            createdByName = profile.value.displayName,
            visibility = "public"
        )
        shops.value = listOf(created) + shops.value
        profile.value = profile.value.copy(verifiedShopsCount = profile.value.verifiedShopsCount + 1L)
        return created
    }

    fun confirmShop(shopId: String): Pair<Long, Boolean>? {
        val existing = shops.value.firstOrNull { it.id == shopId } ?: return null
        val nextCount = existing.confirmationsCount + 1L
        val becomesVerified = nextCount >= AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD
        val updated = existing.copy(
            confirmationsCount = nextCount,
            status = if (becomesVerified) "verified" else "pending"
        )
        shops.value = shops.value.map { if (it.id == shopId) updated else it }
        return nextCount to becomesVerified
    }

    fun suggestProduct(nameAr: String, brand: String, category: String, safetyStatus: String, notesAr: String) {
        val entry = ProductEntry(
            id = "guest_prod_${UUID.randomUUID().toString().take(8)}",
            nameAr = nameAr.trim(),
            brand = brand.trim(),
            category = category,
            safetyStatus = safetyStatus,
            verificationStatus = "suggested",
            lastVerifiedDate = todayDateKey(),
            notesAr = notesAr.trim(),
            submittedBy = guestUid,
            visibility = "public"
        )
        products.value = listOf(entry) + products.value
    }

    fun addWeight(weightKg: Double, note: String?) {
        val entry = WeightLog(
            id = "gw_${UUID.randomUUID().toString().take(8)}",
            weightKg = weightKg,
            note = note?.trim()?.takeIf { it.isNotBlank() },
            loggedDateMillis = System.currentTimeMillis()
        )
        weightLogs.value = (weightLogs.value + entry).sortedBy { it.loggedDateMillis }
    }

    fun deleteWeight(logId: String) {
        weightLogs.value = weightLogs.value.filterNot { it.id == logId }
    }

    fun toggleVitaminTaken(vitamin: VitaminSupplement) {
        val today = todayDateKey()
        val isTaken = vitamin.takenToday && vitamin.lastTakenDateKey == today
        val next = !isTaken
        vitamins.value = vitamins.value.map {
            if (it.id == vitamin.id) it.copy(
                takenToday = next,
                lastTakenDateKey = if (next) today else ""
            ) else it
        }
    }

    fun toggleVitaminReminder(vitamin: VitaminSupplement) {
        vitamins.value = vitamins.value.map {
            if (it.id == vitamin.id) it.copy(reminderEnabled = !it.reminderEnabled) else it
        }
    }

    fun addCustomVitamin(nameAr: String, dosage: String, frequency: String) {
        val item = VitaminSupplement(
            id = "gv_${UUID.randomUUID().toString().take(8)}",
            nameAr = nameAr.trim(),
            dosage = dosage.trim(),
            frequency = frequency,
            takenToday = false,
            reminderEnabled = true,
            reminderHour = 9L,
            lastTakenDateKey = ""
        )
        vitamins.value = (vitamins.value + item).sortedBy { it.nameAr }
    }

    fun createPost(title: String, body: String, category: String) {
        val p = profile.value
        val post = CommunityPost(
            id = "gp_${UUID.randomUUID().toString().take(8)}",
            authorId = guestUid,
            authorName = p.displayName,
            authorWilaya = p.wilayaName,
            authorBadge = p.computedBadge,
            category = category,
            title = title.trim(),
            body = body.trim(),
            likesCount = 0L,
            commentsCount = 0L,
            visibility = "public"
        )
        posts.value = listOf(post) + posts.value
    }

    fun toggleLike(postId: String, currentlyLiked: Boolean) {
        posts.value = posts.value.map {
            if (it.id == postId) {
                val next = if (currentlyLiked) (it.likesCount - 1L).coerceAtLeast(0L) else it.likesCount + 1L
                it.copy(likesCount = next)
            } else it
        }
    }

    fun addComment(postId: String, body: String) {
        val p = profile.value
        val comment = CommunityComment(
            id = "gc_${UUID.randomUUID().toString().take(8)}",
            postId = postId,
            authorId = guestUid,
            authorName = p.displayName,
            authorBadge = p.computedBadge,
            body = body.trim(),
            visibility = "public"
        )
        val existing = commentsByPost.value[postId].orEmpty()
        commentsByPost.value = commentsByPost.value + (postId to (existing + comment))
        posts.value = posts.value.map {
            if (it.id == postId) it.copy(commentsCount = it.commentsCount + 1L) else it
        }
    }

    fun toggleBlockUser(targetUserId: String): Boolean {
        val current = profile.value.blockedUserIds
        val wasBlocked = current.contains(targetUserId)
        val updated = if (wasBlocked) current - targetUserId else (current + targetUserId).distinct()
        profile.value = profile.value.copy(blockedUserIds = updated)
        return !wasBlocked
    }

    fun updateProfile(displayName: String, wilayaCode: Int, roleTag: String) {
        val w = AlgerianWilayas.byCode(wilayaCode)
        profile.value = profile.value.copy(
            displayName = displayName.trim(),
            wilayaCode = w.code.toLong(),
            wilayaName = w.nameAr,
            roleTag = roleTag
        )
    }

    fun redeemReferral(code: String): String {
        val rewardUntil = System.currentTimeMillis() + (AdConfig.REFERRAL_REWARD_DAYS * dayMs)
        profile.value = profile.value.copy(
            referredByCode = code.trim().uppercase(Locale.US),
            adFreeUntilMillis = rewardUntil
        )
        return "تم تفعيل رمز الدعوة في وضع التجربة! حصلت على 7 أيام بدون إعلانات."
    }
}
