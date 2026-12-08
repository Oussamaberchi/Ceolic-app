package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.signOutUser
import com.example.data.repository.CeliacRepository
import com.example.ui.community.CommunitySupportTab
import com.example.ui.health.HealthTrackerTab
import com.example.ui.map.ShopsMapTab
import com.example.ui.products.ProductsDirectoryTab
import com.example.ui.profile.ProfileScreen
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class MainTab(
    val titleAr: String,
    val subtitleAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    MAP("الخريطة", "محلات خالية من الغلوتين في 58 ولاية", Icons.Filled.Map, Icons.Outlined.Map, "tab_map"),
    PRODUCTS("المنتجات", "دليل المنتجات الجزائرية الموثّق", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag, "tab_products"),
    HEALTH("صحتي", "متابعة الوزن والفيتامينات بهدوء", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "tab_health"),
    COMMUNITY("المجتمع", "تعاون ودعم عائلات السيلياك", Icons.Filled.Forum, Icons.Outlined.Forum, "tab_community")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    currentUserId: String,
    isGuestMode: Boolean = false,
    onExitGuestMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Keyed by currentUserId so signing out or switching between Guest and Google account creates a clean ViewModel
    val viewModel: MainViewModel = viewModel(
        key = if (isGuestMode) "guest_preview" else currentUserId,
        factory = viewModelFactory {
            initializer {
                if (isGuestMode) {
                    MainViewModel(repository = null, currentUserId = currentUserId, isGuestMode = true)
                } else {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    MainViewModel(repository = CeliacRepository(db), currentUserId = currentUserId, isGuestMode = false)
                }
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val referralState by viewModel.referralState.collectAsStateWithLifecycle()
    val shopsState by viewModel.shopsState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val weightLogsState by viewModel.weightLogsState.collectAsStateWithLifecycle()
    val vitaminsState by viewModel.vitaminsState.collectAsStateWithLifecycle()
    val postsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val commentsState by viewModel.activePostCommentsState.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val confirmedShopIds by viewModel.confirmedShopIds.collectAsStateWithLifecycle()
    val userLocation by viewModel.userLocation.collectAsStateWithLifecycle()
    val newlyAddedShop by viewModel.newlyAddedShopForViralShare.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val referral = (referralState as? UiState.Success)?.data
    val adFreeUntil = profile?.adFreeUntilMillis ?: 0L
    val isAdFreeActive = viewModel.adExperienceManager.isAdFreeActive(adFreeUntil)
    val remainingAdFreeDays = viewModel.adExperienceManager.remainingAdFreeDays(adFreeUntil)

    var activeTab by rememberSaveable { mutableStateOf(MainTab.MAP) }
    var showProfileScreen by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    if (showProfileScreen) {
        ProfileScreen(
            profile = profile,
            referral = referral,
            remainingAdFreeDays = remainingAdFreeDays,
            isGuestMode = isGuestMode,
            isBusy = isBusy,
            onBack = { showProfileScreen = false },
            onSaveProfile = { name, wilayaCode, role ->
                viewModel.updateProfile(name, wilayaCode, role)
            },
            onRedeemReferral = { code, onSuccess ->
                viewModel.redeemReferralCode(code, onSuccess)
            },
            onSignOut = {
                if (isGuestMode) {
                    onExitGuestMode()
                } else {
                    signOutUser(credentialManager, scope)
                }
            },
            onDeleteAccount = {
                if (isGuestMode) {
                    onExitGuestMode()
                } else {
                    viewModel.deleteAccount {
                        signOutUser(credentialManager, scope)
                    }
                }
            },
            onShowLocalMessage = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = activeTab.titleAr,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = buildString {
                                    if (isGuestMode) append("وضع الضيف التجريبي • ")
                                    append(
                                        profile?.wilayaName?.let { "ولاية $it • ${activeTab.subtitleAr}" }
                                            ?: activeTab.subtitleAr
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isGuestMode) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showProfileScreen = true },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("open_profile_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                val initial = profile?.displayName?.trim()?.firstOrNull()?.toString()
                                if (initial != null) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = "الملف الشخصي",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    },
                    windowInsets = WindowInsets.statusBars,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.titleAr
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.titleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.titleAr
                                    )
                                },
                                label = { Text(tab.titleAr) },
                                modifier = Modifier.testTag("rail_${tab.tag}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (activeTab) {
                        MainTab.MAP -> ShopsMapTab(
                            shopsState = shopsState,
                            profile = profile,
                            confirmedShopIds = confirmedShopIds,
                            userLocation = userLocation,
                            newlyAddedShopForViralShare = newlyAddedShop,
                            isBusy = isBusy,
                            onUpdateUserLocation = viewModel::updateUserLocation,
                            onCheckShopConfirmed = viewModel::checkShopConfirmationStatus,
                            onConfirmShop = viewModel::confirmShop,
                            onAddShop = viewModel::addShop,
                            onDismissViralModal = viewModel::dismissViralShareModal
                        )
                        MainTab.PRODUCTS -> ProductsDirectoryTab(
                            productsState = productsState,
                            isAdFreeActive = isAdFreeActive,
                            isBusy = isBusy,
                            onSuggestProduct = viewModel::suggestProduct,
                            onNavigateToReferrals = { showProfileScreen = true }
                        )
                        MainTab.HEALTH -> HealthTrackerTab(
                            weightLogsState = weightLogsState,
                            vitaminsState = vitaminsState,
                            isBusy = isBusy,
                            onAddWeightLog = viewModel::addWeightLog,
                            onDeleteWeightLog = viewModel::deleteWeightLog,
                            onToggleVitaminTaken = viewModel::toggleVitaminTaken,
                            onToggleVitaminReminder = viewModel::toggleVitaminReminder,
                            onAddCustomVitamin = viewModel::addCustomVitamin
                        )
                        MainTab.COMMUNITY -> CommunitySupportTab(
                            postsState = postsState,
                            commentsState = commentsState,
                            currentUserId = currentUserId,
                            likedPostIds = likedPostIds,
                            isAdFreeActive = isAdFreeActive,
                            isBusy = isBusy,
                            onCreatePost = viewModel::createPost,
                            onToggleLike = viewModel::toggleLikePost,
                            onOpenComments = viewModel::openComments,
                            onAddComment = viewModel::addComment,
                            onSubmitReport = viewModel::submitReport,
                            onBlockUser = viewModel::toggleBlockUser,
                            onNavigateToReferrals = { showProfileScreen = true }
                        )
                    }
                }
            }
        }
    }
}
