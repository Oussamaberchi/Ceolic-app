package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.constants.AdConfig
import com.example.core.constants.AlgerianSeedCatalog
import com.example.core.constants.AlgerianWilayas
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityPost
import com.example.data.model.GlutenFreeShop
import com.example.data.model.ProductEntry
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.data.model.VitaminSupplement
import com.example.data.model.WeightLog
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CeliacRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google أولاً.")
    }

    private fun generateReferralCode(uid: String): String {
        val clean = uid.filter { it.isLetterOrDigit() }.uppercase(Locale.US)
        val suffix = (clean + "CELIAC").take(6)
        return "DZ-$suffix"
    }

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, operationType: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operationType, path)
            }
            throw error
        }

    // ==================== USER PROFILE & REFERRALS ====================

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .logAndRethrow(userId, OperationType.GET, path)
        )
    }

    suspend fun ensureUserProfileAndReferral(): Result<UserProfile> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("غير مسجل الدخول"))
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val path = userRef.path
        return try {
            val snap = userRef.get().await()
            val referralCode = generateReferralCode(uid)
            val fallbackName = user.displayName?.trim()?.take(60)?.takeIf { it.isNotBlank() } ?: "عضو سيلياك الجزائر"
            val profile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: UserProfile(id = uid, userId = uid, displayName = fallbackName, referralCode = referralCode)
            } else {
                val wilaya = AlgerianWilayas.byCode(16)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to fallbackName,
                    "wilayaCode" to wilaya.code,
                    "wilayaName" to wilaya.nameAr,
                    "roleTag" to "patient",
                    "referralCode" to referralCode,
                    "invitedCount" to 0,
                    "verifiedShopsCount" to 0,
                    "adFreeUntilMillis" to 0L,
                    "blockedUserIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(payload).await()
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = fallbackName,
                    wilayaCode = wilaya.code.toLong(),
                    wilayaName = wilaya.nameAr,
                    roleTag = "patient",
                    referralCode = referralCode
                )
            }

            // Ensure referral lookup doc exists for this user
            val codeToEnsure = profile.referralCode.ifBlank { referralCode }
            val referralRef = db.collection("referrals").document(codeToEnsure)
            val refSnap = referralRef.get().await()
            if (!refSnap.exists()) {
                referralRef.set(
                    mapOf(
                        "inviterId" to uid,
                        "inviterDisplayName" to profile.displayName.ifBlank { fallbackName },
                        "referralCode" to codeToEnsure,
                        "redeemedCount" to 0,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Seed default celiac vitamins if user has none yet
            val vitSnap = userRef.collection("vitamins").limit(1).get().await()
            if (vitSnap.isEmpty) {
                val batch = db.batch()
                AlgerianSeedCatalog.DEFAULT_VITAMINS.forEach { spec ->
                    val vitDoc = userRef.collection("vitamins").document(spec.id)
                    batch.set(
                        vitDoc,
                        mapOf(
                            "nameAr" to spec.nameAr,
                            "dosage" to spec.dosage,
                            "frequency" to spec.frequency,
                            "takenToday" to false,
                            "reminderEnabled" to false,
                            "reminderHour" to spec.reminderHour,
                            "lastTakenDateKey" to "",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }

            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, wilayaCode: Int, roleTag: String): Result<Unit> {
        val trimmedName = displayName.trim().take(60)
        if (trimmedName.isBlank()) return Result.failure(IllegalArgumentException("يرجى إدخال الاسم"))
        val wilaya = AlgerianWilayas.byCode(wilayaCode)
        val validRole = if (roleTag in setOf("patient", "parent", "family", "supporter")) roleTag else "patient"
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "displayName" to trimmedName,
                    "wilayaCode" to wilaya.code,
                    "wilayaName" to wilaya.nameAr,
                    "roleTag" to validRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMyReferral(userId: String): Flow<ReferralRecord?> = flow {
        val path = "referrals"
        emitAll(
            db.collection("referrals")
                .whereEqualTo("inviterId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun syncReferralRewardsIfEarned(profile: UserProfile, referral: ReferralRecord): Result<Unit> {
        if (referral.redeemedCount <= profile.invitedCount) return Result.success(Unit)
        var docPath = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            if (uid != profile.userId) return Result.success(Unit)
            val newInvites = referral.redeemedCount - profile.invitedCount
            val rewardMillis = newInvites * AdConfig.REFERRAL_REWARD_DAYS * 24L * 60L * 60L * 1000L
            val baseMillis = maxOf(System.currentTimeMillis(), profile.adFreeUntilMillis)
            val updatedAdFreeUntil = baseMillis + rewardMillis
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "invitedCount" to referral.redeemedCount,
                    "adFreeUntilMillis" to updatedAdFreeUntil,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun redeemReferralCode(rawCode: String): Result<String> {
        val code = rawCode.trim().uppercase(Locale.US)
        if (code.length < 4 || code.length > 20 || !code.matches(Regex("^[A-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("صيغة رمز الدعوة غير صحيحة"))
        }
        var docPath = "referrals/$code"
        return try {
            val uid = requireUserId()
            val refDoc = db.collection("referrals").document(code)
            val refSnap = refDoc.get().await()
            if (!refSnap.exists()) {
                return Result.failure(IllegalArgumentException("رمز الدعوة غير موجود"))
            }
            val inviterId = refSnap.getString("inviterId") ?: ""
            if (inviterId == uid) {
                return Result.failure(IllegalArgumentException("لا يمكنك استخدام رمز الدعوة الخاص بك"))
            }
            val redemptionRef = refDoc.collection("redemptions").document(uid)
            if (redemptionRef.get().await().exists()) {
                return Result.failure(IllegalArgumentException("لقد قمت بتفعيل هذا الرمز مسبقاً"))
            }
            val currentCount = refSnap.getLong("redeemedCount") ?: 0L
            val inviterName = refSnap.getString("inviterDisplayName") ?: "صديقك"

            val batch = db.batch()
            batch.set(
                redemptionRef,
                mapOf(
                    "redeemerId" to uid,
                    "referralCode" to code,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                refDoc,
                mapOf(
                    "redeemedCount" to (currentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val rewardUntil = System.currentTimeMillis() + (AdConfig.REFERRAL_REWARD_DAYS * 24L * 60L * 60L * 1000L)
            val myUserRef = db.collection("users").document(uid)
            batch.update(
                myUserRef,
                mapOf(
                    "referredByCode" to code,
                    "adFreeUntilMillis" to rewardUntil,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success("تم تفعيل دعوة $inviterName بنجاح! حصلت على 7 أيام بدون إعلانات.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleBlockUser(targetUserId: String, currentBlocked: List<String>): Result<Boolean> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            if (targetUserId == uid || targetUserId.isBlank()) {
                return Result.failure(IllegalArgumentException("لا يمكن حظر هذا الحساب"))
            }
            val isCurrentlyBlocked = currentBlocked.contains(targetUserId)
            val updatedList = if (isCurrentlyBlocked) {
                currentBlocked - targetUserId
            } else {
                (currentBlocked + targetUserId).distinct().take(100)
            }
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "blockedUserIds" to updatedList,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(!isCurrentlyBlocked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountDataAndAuth(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("غير مسجل الدخول"))
            val uid = user.uid
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path

            // Delete subcollections owned by the user first
            val weightDocs = userRef.collection("weightLogs").get().await()
            weightDocs.documents.forEach { it.reference.delete().await() }

            val vitDocs = userRef.collection("vitamins").get().await()
            vitDocs.documents.forEach { it.reference.delete().await() }

            // Delete referral doc if owned
            val refDocs = db.collection("referrals").whereEqualTo("inviterId", uid).get().await()
            refDocs.documents.forEach { it.reference.delete().await() }

            // Delete profile doc
            userRef.delete().await()

            // Delete Firebase Auth account (Play Store Account Deletion compliance)
            try {
                user.delete().await()
            } catch (_: Exception) {
                // If recent re-authentication is required by Firebase Auth, sign out cleanly after wiping Firestore data
                auth.signOut()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ==================== TAB 1: CROWDSOURCED SHOPS & 5-CONFIRMATION ENGINE ====================

    fun observeShops(userId: String): Flow<List<GlutenFreeShop>> = flow {
        val path = "shops"
        emitAll(
            db.collection("shops")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GlutenFreeShop::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun addShop(
        name: String,
        category: String,
        wilayaCode: Int,
        address: String,
        latitude: Double,
        longitude: Double,
        availableItems: String,
        creatorName: String
    ): Result<GlutenFreeShop> {
        val cleanName = name.trim().take(100)
        val cleanAddress = address.trim().take(200)
        val cleanItems = availableItems.trim().take(300)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("يرجى إدخال اسم المحل"))
        if (cleanAddress.length < 2) return Result.failure(IllegalArgumentException("يرجى إدخال العنوان"))
        val wilaya = AlgerianWilayas.byCode(wilayaCode)
        val safeCat = if (category in setOf("bakery", "supermarket", "pharmacy", "specialty")) category else "specialty"
        val clampedLat = latitude.coerceIn(18.5, 37.5)
        val clampedLng = longitude.coerceIn(-8.8, 12.0)

        var docPath = "shops"
        return try {
            val uid = requireUserId()
            val shopRef = db.collection("shops").document()
            docPath = shopRef.path
            val confirmRef = shopRef.collection("confirmations").document(uid)
            val safeCreator = creatorName.trim().take(60).ifBlank { "عضو سيلياك الجزائر" }

            val shopPayload = mapOf(
                "name" to cleanName,
                "category" to safeCat,
                "wilayaCode" to wilaya.code,
                "wilayaName" to wilaya.nameAr,
                "address" to cleanAddress,
                "latitude" to clampedLat,
                "longitude" to clampedLng,
                "availableItems" to cleanItems,
                "status" to "pending",
                "confirmationsCount" to 1,
                "createdBy" to uid,
                "createdByName" to safeCreator,
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val confirmPayload = mapOf(
                "userId" to uid,
                "shopId" to shopRef.id,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(shopRef, shopPayload)
            batch.set(confirmRef, confirmPayload)
            batch.commit().await()

            // Increment user's contribution counter for Community Badges
            runCatching {
                val userRef = db.collection("users").document(uid)
                val currentVerified = userRef.get().await().getLong("verifiedShopsCount") ?: 0L
                userRef.update(
                    mapOf(
                        "verifiedShopsCount" to (currentVerified + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(
                GlutenFreeShop(
                    id = shopRef.id,
                    name = cleanName,
                    category = safeCat,
                    wilayaCode = wilaya.code.toLong(),
                    wilayaName = wilaya.nameAr,
                    address = cleanAddress,
                    latitude = clampedLat,
                    longitude = clampedLng,
                    availableItems = cleanItems,
                    status = "pending",
                    confirmationsCount = 1L,
                    createdBy = uid,
                    createdByName = safeCreator,
                    visibility = "public"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun confirmShop(shopId: String): Result<Pair<Long, Boolean>> {
        if (shopId.startsWith("seed_shop_")) {
            return Result.failure(IllegalStateException("هذا المحل موثّق مسبقاً في الدليل المرجعي."))
        }
        val docPath = "shops/$shopId"
        return try {
            val uid = requireUserId()
            val shopRef = db.collection("shops").document(shopId)
            val confirmRef = shopRef.collection("confirmations").document(uid)

            if (confirmRef.get().await().exists()) {
                return Result.failure(IllegalStateException("لقد قمت بتأكيد هذا المحل مسبقاً. شكراً لمساهمتك!"))
            }
            val shopSnap = shopRef.get().await()
            if (!shopSnap.exists()) {
                return Result.failure(IllegalStateException("المحل غير موجود."))
            }
            val currentCount = shopSnap.getLong("confirmationsCount") ?: 1L
            val nextCount = currentCount + 1L
            val becomesVerified = nextCount >= AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD
            val nextStatus = if (becomesVerified) "verified" else "pending"

            val batch = db.batch()
            batch.set(
                confirmRef,
                mapOf(
                    "userId" to uid,
                    "shopId" to shopId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                shopRef,
                mapOf(
                    "confirmationsCount" to nextCount,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(nextCount to becomesVerified)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun hasUserConfirmedShop(shopId: String): Boolean {
        if (shopId.startsWith("seed_shop_")) return true
        return try {
            val uid = auth.currentUser?.uid ?: return false
            db.collection("shops").document(shopId)
                .collection("confirmations").document(uid)
                .get().await().exists()
        } catch (_: Exception) {
            false
        }
    }

    // ==================== TAB 2: VERIFIED PRODUCT DIRECTORY ====================

    fun observeCommunityProducts(userId: String): Flow<List<ProductEntry>> = flow {
        val path = "products"
        emitAll(
            db.collection("products")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProductEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun suggestProduct(
        nameAr: String,
        brand: String,
        category: String,
        safetyStatus: String,
        notesAr: String
    ): Result<Unit> {
        val cleanName = nameAr.trim().take(120)
        val cleanBrand = brand.trim().take(80)
        val cleanNotes = notesAr.trim().take(400)
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("يرجى إدخال اسم المنتج"))
        if (cleanBrand.isBlank()) return Result.failure(IllegalArgumentException("يرجى إدخال العلامة التجارية"))
        val safeCat = if (category in setOf("sodas", "dairy", "canned", "flours", "snacks")) category else "snacks"
        val safeStatus = if (safetyStatus in setOf("safe", "traces", "unsafe")) safetyStatus else "traces"

        var docPath = "products"
        return try {
            val uid = requireUserId()
            val ref = db.collection("products").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "nameAr" to cleanName,
                    "brand" to cleanBrand,
                    "category" to safeCat,
                    "safetyStatus" to safeStatus,
                    "verificationStatus" to "suggested",
                    "lastVerifiedDate" to todayDateKey(),
                    "notesAr" to cleanNotes,
                    "submittedBy" to uid,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== TAB 3: PERSONAL HEALTH TRACKER ====================

    fun observeWeightLogs(userId: String): Flow<List<WeightLog>> = flow {
        val path = "users/$userId/weightLogs"
        emitAll(
            db.collection("users").document(userId).collection("weightLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WeightLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.loggedDateMillis }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun addWeightLog(weightKg: Double, note: String?): Result<Unit> {
        if (weightKg < 2.0 || weightKg > 300.0) {
            return Result.failure(IllegalArgumentException("يرجى إدخال وزن صالح بين 2 و 300 كغ"))
        }
        var docPath = "users/unknown/weightLogs"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("weightLogs").document()
            docPath = ref.path
            val cleanNote = note?.trim()?.take(200)?.takeIf { it.isNotBlank() }
            val payload = mapOf(
                "weightKg" to weightKg,
                "note" to cleanNote,
                "loggedDateMillis" to System.currentTimeMillis(),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWeightLog(logId: String): Result<Unit> {
        var docPath = "users/unknown/weightLogs/$logId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("weightLogs").document(logId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeVitamins(userId: String): Flow<List<VitaminSupplement>> = flow {
        val path = "users/$userId/vitamins"
        emitAll(
            db.collection("users").document(userId).collection("vitamins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(VitaminSupplement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.nameAr }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun toggleVitaminTaken(vitamin: VitaminSupplement): Result<Unit> {
        var docPath = "users/unknown/vitamins/${vitamin.id}"
        return try {
            val uid = requireUserId()
            val today = todayDateKey()
            val isTakenToday = vitamin.takenToday && vitamin.lastTakenDateKey == today
            val nextTaken = !isTakenToday
            val ref = db.collection("users").document(uid).collection("vitamins").document(vitamin.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "takenToday" to nextTaken,
                    "lastTakenDateKey" to if (nextTaken) today else "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleVitaminReminder(vitamin: VitaminSupplement): Result<Unit> {
        var docPath = "users/unknown/vitamins/${vitamin.id}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("vitamins").document(vitamin.id)
            docPath = ref.path
            ref.update(
                mapOf(
                    "reminderEnabled" to !vitamin.reminderEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomVitamin(nameAr: String, dosage: String, frequency: String): Result<Unit> {
        val cleanName = nameAr.trim().take(80)
        if (cleanName.isBlank()) return Result.failure(IllegalArgumentException("يرجى إدخال اسم الفيتامين"))
        val cleanDosage = dosage.trim().take(80)
        val safeFreq = if (frequency == "weekly") "weekly" else "daily"
        var docPath = "users/unknown/vitamins"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("vitamins").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "nameAr" to cleanName,
                    "dosage" to cleanDosage,
                    "frequency" to safeFreq,
                    "takenToday" to false,
                    "reminderEnabled" to true,
                    "reminderHour" to 9,
                    "lastTakenDateKey" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // ==================== TAB 4: CELIAC SUPPORT COMMUNITY & UGC MODERATION ====================

    fun observeCommunityPosts(userId: String): Flow<List<CommunityPost>> = flow {
        val path = "communityPosts"
        emitAll(
            db.collection("communityPosts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun createPost(
        title: String,
        body: String,
        category: String,
        profile: UserProfile?
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanBody = body.trim().take(1500)
        if (cleanTitle.length < 3) return Result.failure(IllegalArgumentException("العنوان قصير جداً (3 أحرف على الأقل)"))
        if (cleanBody.length < 5) return Result.failure(IllegalArgumentException("يرجى كتابة تفاصيل المنشور"))
        val safeCat = if (category in setOf("question", "recipe", "tip", "experience")) category else "question"

        var docPath = "communityPosts"
        return try {
            val uid = requireUserId()
            val ref = db.collection("communityPosts").document()
            docPath = ref.path
            val authorName = profile?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName?.take(60)?.ifBlank { null }
                ?: "عضو سيلياك الجزائر"
            val authorWilaya = profile?.wilayaName?.ifBlank { null } ?: "الجزائر"
            val badge = profile?.computedBadge ?: "none"

            ref.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName,
                    "authorWilaya" to authorWilaya,
                    "authorBadge" to badge,
                    "category" to safeCat,
                    "title" to cleanTitle,
                    "body" to cleanBody,
                    "likesCount" to 0,
                    "commentsCount" to 0,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(postId: String): Result<Boolean> {
        val docPath = "communityPosts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(postId)
            val likeRef = postRef.collection("likes").document(uid)
            val postSnap = postRef.get().await()
            if (!postSnap.exists()) return Result.failure(IllegalStateException("المنشور غير موجود"))
            val currentLikes = postSnap.getLong("likesCount") ?: 0L
            val alreadyLiked = likeRef.get().await().exists()

            val batch = db.batch()
            if (alreadyLiked) {
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to (currentLikes - 1L).coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    likeRef,
                    mapOf(
                        "userId" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likesCount" to (currentLikes + 1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(!alreadyLiked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeComments(userId: String, postId: String): Flow<List<CommunityComment>> = flow {
        val path = "communityPosts/$postId/comments"
        emitAll(
            db.collection("communityPosts").document(postId).collection("comments")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun addComment(postId: String, body: String, profile: UserProfile?): Result<Unit> {
        val cleanBody = body.trim().take(600)
        if (cleanBody.isBlank()) return Result.failure(IllegalArgumentException("يرجى كتابة تعليق"))
        val docPath = "communityPosts/$postId/comments"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("communityPosts").document(postId)
            val postSnap = postRef.get().await()
            if (!postSnap.exists()) return Result.failure(IllegalStateException("المنشور غير موجود"))
            val currentCount = postSnap.getLong("commentsCount") ?: 0L

            val commentRef = postRef.collection("comments").document()
            val authorName = profile?.displayName?.ifBlank { null }
                ?: auth.currentUser?.displayName?.take(60)?.ifBlank { null }
                ?: "عضو سيلياك الجزائر"
            val badge = profile?.computedBadge ?: "none"

            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to authorName,
                    "authorBadge" to badge,
                    "body" to cleanBody,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentsCount" to (currentCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitModerationReport(
        targetType: String,
        targetId: String,
        targetAuthorId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val safeType = if (targetType in setOf("post", "comment", "shop", "product")) targetType else "post"
        val cleanReason = reason.trim().take(200)
        if (cleanReason.length < 2) return Result.failure(IllegalArgumentException("يرجى تحديد سبب الإبلاغ"))
        var docPath = "reports"
        return try {
            val uid = requireUserId()
            val ref = db.collection("reports").document()
            docPath = ref.path
            ref.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to safeType,
                    "targetId" to targetId.take(128),
                    "targetAuthorId" to targetAuthorId.take(128),
                    "reason" to cleanReason,
                    "details" to details.trim().take(500),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
