package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.constants.AdExperienceManager
import com.example.core.constants.AlgerianSeedCatalog
import com.example.data.model.CommunityComment
import com.example.data.model.CommunityPost
import com.example.data.model.GlutenFreeShop
import com.example.data.model.ProductEntry
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.data.model.VitaminSupplement
import com.example.data.model.WeightLog
import com.example.data.repository.CeliacRepository
import com.example.data.repository.GuestDemoStore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainViewModel(
    private val repository: CeliacRepository?,
    val currentUserId: String,
    val isGuestMode: Boolean = false
) : ViewModel() {

    private val guestStore: GuestDemoStore? = if (isGuestMode) GuestDemoStore(currentUserId) else null

    val adExperienceManager = AdExperienceManager()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _newlyAddedShopForViralShare = MutableStateFlow<GlutenFreeShop?>(null)
    val newlyAddedShopForViralShare: StateFlow<GlutenFreeShop?> = _newlyAddedShopForViralShare.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _confirmedShopIds = MutableStateFlow<Set<String>>(emptySet())
    val confirmedShopIds: StateFlow<Set<String>> = _confirmedShopIds.asStateFlow()

    private val _activeCommentsPostId = MutableStateFlow<String?>(null)
    val activeCommentsPostId: StateFlow<String?> = _activeCommentsPostId.asStateFlow()

    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation: StateFlow<Pair<Double, Double>?> = _userLocation.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<T>.toUiState(tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tag", rootError)
                emit(UiState.Error(rootError.message ?: "تعذر تحميل البيانات، يرجى المحاولة لاحقاً."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        if (guestStore != null) {
            guestStore.profile.map<UserProfile, UiState<UserProfile?>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.profile.value))
        } else {
            requireNotNull(repository).observeProfile(currentUserId).toUiState("profile")
        }

    val referralState: StateFlow<UiState<ReferralRecord?>> =
        if (guestStore != null) {
            guestStore.referral.map<ReferralRecord, UiState<ReferralRecord?>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.referral.value))
        } else {
            requireNotNull(repository).observeMyReferral(currentUserId).toUiState("referral")
        }

    val shopsState: StateFlow<UiState<List<GlutenFreeShop>>> =
        if (guestStore != null) {
            guestStore.shops.map<List<GlutenFreeShop>, UiState<List<GlutenFreeShop>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.shops.value))
        } else {
            requireNotNull(repository).observeShops(currentUserId)
                .map { liveShops ->
                    val liveIds = liveShops.map { it.id }.toSet()
                    liveShops + AlgerianSeedCatalog.VERIFIED_REFERENCE_SHOPS.filter { it.id !in liveIds }
                }
                .toUiState("shops")
        }

    val productsState: StateFlow<UiState<List<ProductEntry>>> =
        if (guestStore != null) {
            guestStore.products.map<List<ProductEntry>, UiState<List<ProductEntry>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.products.value))
        } else {
            requireNotNull(repository).observeCommunityProducts(currentUserId)
                .map { liveProducts ->
                    val liveIds = liveProducts.map { it.id }.toSet()
                    liveProducts + AlgerianSeedCatalog.VERIFIED_PRODUCTS.filter { it.id !in liveIds }
                }
                .toUiState("products")
        }

    val weightLogsState: StateFlow<UiState<List<WeightLog>>> =
        if (guestStore != null) {
            guestStore.weightLogs.map<List<WeightLog>, UiState<List<WeightLog>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.weightLogs.value))
        } else {
            requireNotNull(repository).observeWeightLogs(currentUserId).toUiState("weightLogs")
        }

    val vitaminsState: StateFlow<UiState<List<VitaminSupplement>>> =
        if (guestStore != null) {
            guestStore.vitamins.map<List<VitaminSupplement>, UiState<List<VitaminSupplement>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.vitamins.value))
        } else {
            requireNotNull(repository).observeVitamins(currentUserId).toUiState("vitamins")
        }

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        if (guestStore != null) {
            combine(guestStore.posts, guestStore.profile) { posts, profile ->
                val blocked = profile.blockedUserIds.toSet()
                UiState.Success(posts.filter { it.authorId !in blocked }) as UiState<List<CommunityPost>>
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestStore.posts.value))
        } else {
            val repo = requireNotNull(repository)
            combine(
                repo.observeCommunityPosts(currentUserId),
                repo.observeProfile(currentUserId)
            ) { posts, profile ->
                val blocked = profile?.blockedUserIds?.toSet().orEmpty()
                posts.filter { it.authorId !in blocked }
            }.toUiState("communityPosts")
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val activePostCommentsState: StateFlow<UiState<List<CommunityComment>>> =
        if (guestStore != null) {
            combine(_activeCommentsPostId, guestStore.commentsByPost) { postId, map ->
                UiState.Success(if (postId.isNullOrBlank()) emptyList() else map[postId].orEmpty()) as UiState<List<CommunityComment>>
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))
        } else {
            val repo = requireNotNull(repository)
            _activeCommentsPostId.flatMapLatest { postId ->
                if (postId.isNullOrBlank()) flowOf(emptyList())
                else repo.observeComments(currentUserId, postId)
            }.toUiState("comments")
        }

    init {
        if (!isGuestMode && repository != null) {
            viewModelScope.launch {
                repository.ensureUserProfileAndReferral()
                    .onFailure { emitMessage("تعذر مزامنة الملف الشخصي: ${it.localizedMessage ?: "خطأ غير متوقع"}") }
            }
            viewModelScope.launch {
                combine(profileState, referralState) { pState, rState ->
                    val p = (pState as? UiState.Success)?.data
                    val r = (rState as? UiState.Success)?.data
                    p to r
                }.collect { (profile, referral) ->
                    if (profile != null && referral != null && referral.redeemedCount > profile.invitedCount) {
                        repository.syncReferralRewardsIfEarned(profile, referral)
                    }
                }
            }
        }
    }

    private fun emitMessage(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    fun updateUserLocation(lat: Double, lng: Double) {
        _userLocation.value = lat to lng
    }

    fun dismissViralShareModal() {
        _newlyAddedShopForViralShare.value = null
    }

    fun openComments(postId: String?) {
        _activeCommentsPostId.value = postId
    }

    fun checkShopConfirmationStatus(shopId: String) {
        if (isGuestMode || _confirmedShopIds.value.contains(shopId)) return
        val repo = repository ?: return
        viewModelScope.launch {
            if (repo.hasUserConfirmedShop(shopId)) {
                _confirmedShopIds.value = _confirmedShopIds.value + shopId
            }
        }
    }

    // --- Actions ---

    fun addShop(
        name: String,
        category: String,
        wilayaCode: Int,
        address: String,
        latitude: Double,
        longitude: Double,
        availableItems: String,
        onSuccess: () -> Unit
    ) {
        if (guestStore != null) {
            val created = guestStore.addShop(name, category, wilayaCode, address, latitude, longitude, availableItems)
            _confirmedShopIds.value = _confirmedShopIds.value + created.id
            _newlyAddedShopForViralShare.value = created
            onSuccess()
            return
        }
        val repo = repository ?: return
        val currentProfile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.addShop(
                name = name,
                category = category,
                wilayaCode = wilayaCode,
                address = address,
                latitude = latitude,
                longitude = longitude,
                availableItems = availableItems,
                creatorName = currentProfile?.displayName ?: "عضو سيلياك الجزائر"
            )
            _isBusy.value = false
            result.onSuccess { createdShop ->
                _confirmedShopIds.value = _confirmedShopIds.value + createdShop.id
                _newlyAddedShopForViralShare.value = createdShop
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر إضافة المحل")
            }
        }
    }

    fun confirmShop(shop: GlutenFreeShop) {
        if (guestStore != null) {
            if (_confirmedShopIds.value.contains(shop.id)) return
            val res = guestStore.confirmShop(shop.id) ?: return
            _confirmedShopIds.value = _confirmedShopIds.value + shop.id
            val (newCount, isNowVerified) = res
            if (isNowVerified) {
                emitMessage("رائع! تم توثيق «${shop.name}» مجتمعياً بنجاح ($newCount تأكيدات) 🎉")
            } else {
                val left = (AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD - newCount).coerceAtLeast(1)
                emitMessage("شكراً لتأكيدك! تبقّى $left تأكيدات لتوثيق هذا المحل.")
            }
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.confirmShop(shop.id)
            _isBusy.value = false
            result.onSuccess { (newCount, isNowVerified) ->
                _confirmedShopIds.value = _confirmedShopIds.value + shop.id
                if (isNowVerified) {
                    emitMessage("رائع! تم توثيق «${shop.name}» مجتمعياً بنجاح ($newCount تأكيدات) 🎉")
                } else {
                    val left = (AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD - newCount).coerceAtLeast(1)
                    emitMessage("شكراً لتأكيدك! تبقّى $left تأكيدات لتوثيق هذا المحل.")
                }
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر تأكيد المحل")
            }
        }
    }

    fun suggestProduct(
        nameAr: String,
        brand: String,
        category: String,
        safetyStatus: String,
        notesAr: String,
        onSuccess: () -> Unit
    ) {
        if (guestStore != null) {
            guestStore.suggestProduct(nameAr, brand, category, safetyStatus, notesAr)
            emitMessage("تمت إضافة المنتج محلياً في وضع التجربة!")
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.suggestProduct(nameAr, brand, category, safetyStatus, notesAr)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تم إرسال اقتراح المنتج بنجاح، شكراً لمساهمتك!")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر حفظ المنتج")
            }
        }
    }

    fun addWeightLog(weightKg: Double, note: String?, onSuccess: () -> Unit) {
        if (guestStore != null) {
            guestStore.addWeight(weightKg, note)
            emitMessage("تم تسجيل الوزن في وضع التجربة")
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.addWeightLog(weightKg, note)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تم تسجيل الوزن بنجاح")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر تسجيل الوزن")
            }
        }
    }

    fun deleteWeightLog(logId: String) {
        if (guestStore != null) {
            guestStore.deleteWeight(logId)
            emitMessage("تم حذف القراءة")
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.deleteWeightLog(logId)
                .onSuccess { emitMessage("تم حذف القراءة") }
                .onFailure { emitMessage(it.localizedMessage ?: "تعذر الحذف") }
        }
    }

    fun toggleVitaminTaken(vitamin: VitaminSupplement) {
        if (guestStore != null) {
            guestStore.toggleVitaminTaken(vitamin)
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.toggleVitaminTaken(vitamin)
                .onFailure { emitMessage(it.localizedMessage ?: "تعذر تحديث الفيتامين") }
        }
    }

    fun toggleVitaminReminder(vitamin: VitaminSupplement) {
        if (guestStore != null) {
            guestStore.toggleVitaminReminder(vitamin)
            val label = if (!vitamin.reminderEnabled) "تم تفعيل التذكير لـ ${vitamin.nameAr}" else "تم إيقاف التذكير"
            emitMessage(label)
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.toggleVitaminReminder(vitamin)
                .onSuccess {
                    val label = if (!vitamin.reminderEnabled) "تم تفعيل التذكير لـ ${vitamin.nameAr}" else "تم إيقاف التذكير"
                    emitMessage(label)
                }
                .onFailure { emitMessage(it.localizedMessage ?: "تعذر تحديث التذكير") }
        }
    }

    fun addCustomVitamin(nameAr: String, dosage: String, frequency: String, onSuccess: () -> Unit) {
        if (guestStore != null) {
            guestStore.addCustomVitamin(nameAr, dosage, frequency)
            emitMessage("تمت إضافة المكمل الغذائي")
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.addCustomVitamin(nameAr, dosage, frequency)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تمت إضافة المكمل الغذائي")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر الإضافة")
            }
        }
    }

    fun createPost(title: String, body: String, category: String, onSuccess: () -> Unit) {
        if (guestStore != null) {
            guestStore.createPost(title, body, category)
            emitMessage("تم نشر مشاركتك في وضع التجربة")
            onSuccess()
            return
        }
        val repo = repository ?: return
        val currentProfile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.createPost(title, body, category, currentProfile)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تم نشر مشاركتك في المجتمع")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر نشر المشاركة")
            }
        }
    }

    fun toggleLikePost(postId: String) {
        if (guestStore != null) {
            val liked = _likedPostIds.value.contains(postId)
            guestStore.toggleLike(postId, liked)
            _likedPostIds.value = if (liked) _likedPostIds.value - postId else _likedPostIds.value + postId
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.toggleLikePost(postId)
                .onSuccess { nowLiked ->
                    _likedPostIds.value = if (nowLiked) {
                        _likedPostIds.value + postId
                    } else {
                        _likedPostIds.value - postId
                    }
                }
                .onFailure { emitMessage(it.localizedMessage ?: "تعذر تحديث الإعجاب") }
        }
    }

    fun addComment(postId: String, body: String, onSuccess: () -> Unit) {
        if (guestStore != null) {
            guestStore.addComment(postId, body)
            onSuccess()
            return
        }
        val repo = repository ?: return
        val currentProfile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.addComment(postId, body, currentProfile)
            _isBusy.value = false
            result.onSuccess {
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر إضافة التعليق")
            }
        }
    }

    fun submitReport(
        targetType: String,
        targetId: String,
        targetAuthorId: String,
        reason: String,
        details: String,
        onSuccess: () -> Unit
    ) {
        if (guestStore != null) {
            emitMessage("تم استلام بلاغك (وضع التجربة).")
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.submitModerationReport(targetType, targetId, targetAuthorId, reason, details)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تم استلام بلاغك بنجاح وسيتم مراجعته حفاظاً على سلامة المجتمع.")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر إرسال البلاغ")
            }
        }
    }

    fun toggleBlockUser(targetUserId: String) {
        if (guestStore != null) {
            val nowBlocked = guestStore.toggleBlockUser(targetUserId)
            emitMessage(if (nowBlocked) "تم حظر المستخدم وإخفاء منشوراته." else "تم إلغاء حظر المستخدم.")
            return
        }
        val repo = repository ?: return
        val currentBlocked = (profileState.value as? UiState.Success)?.data?.blockedUserIds.orEmpty()
        viewModelScope.launch {
            repo.toggleBlockUser(targetUserId, currentBlocked)
                .onSuccess { nowBlocked ->
                    emitMessage(if (nowBlocked) "تم حظر المستخدم وإخفاء منشوراته." else "تم إلغاء حظر المستخدم.")
                }
                .onFailure { emitMessage(it.localizedMessage ?: "تعذر تحديث قائمة الحظر") }
        }
    }

    fun updateProfile(displayName: String, wilayaCode: Int, roleTag: String, onSuccess: () -> Unit = {}) {
        if (guestStore != null) {
            guestStore.updateProfile(displayName, wilayaCode, roleTag)
            emitMessage("تم حفظ التعديلات محلياً")
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.updateProfile(displayName, wilayaCode, roleTag)
            _isBusy.value = false
            result.onSuccess {
                emitMessage("تم حفظ بيانات الملف الشخصي")
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر تحديث البيانات")
            }
        }
    }

    fun redeemReferralCode(code: String, onSuccess: () -> Unit) {
        if (guestStore != null) {
            emitMessage(guestStore.redeemReferral(code))
            onSuccess()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.redeemReferralCode(code)
            _isBusy.value = false
            result.onSuccess { msg ->
                emitMessage(msg)
                onSuccess()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر تفعيل رمز الدعوة")
            }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        if (guestStore != null) {
            onDeleted()
            return
        }
        val repo = repository ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val result = repo.deleteAccountDataAndAuth()
            _isBusy.value = false
            result.onSuccess {
                onDeleted()
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "تعذر حذف الحساب، يرجى المحاولة مجدداً")
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
