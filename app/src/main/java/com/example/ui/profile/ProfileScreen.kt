package com.example.ui.profile

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.constants.AdConfig
import com.example.core.constants.AlgerianWilayas
import com.example.core.constants.ShareHelper
import com.example.data.model.CategoryLabels
import com.example.data.model.ReferralRecord
import com.example.data.model.UserProfile
import com.example.ui.components.CommunityBadgePill
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.WilayaPickerBottomSheet
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedInk
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.SafeGreenSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    referral: ReferralRecord?,
    remainingAdFreeDays: Int,
    isGuestMode: Boolean = false,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (displayName: String, wilayaCode: Int, roleTag: String) -> Unit,
    onRedeemReferral: (code: String, onSuccess: () -> Unit) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    onShowLocalMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var displayName by remember { mutableStateOf(profile?.displayName.orEmpty()) }
    var wilayaCode by remember { mutableIntStateOf(profile?.wilayaCode?.toInt() ?: 16) }
    var roleTag by remember { mutableStateOf(profile?.roleTag ?: "patient") }
    var friendCodeInput by remember { mutableStateOf("") }

    var showWilayaPicker by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(profile?.userId, profile?.displayName, profile?.wilayaCode, profile?.roleTag) {
        if (profile != null) {
            if (displayName.isBlank()) displayName = profile.displayName
            wilayaCode = profile.wilayaCode.toInt()
            roleTag = profile.roleTag
        }
    }

    val personalCode = profile?.referralCode?.ifBlank { "DZ-CELIAC" } ?: "DZ-CELIAC"
    val impactCount = maxOf(profile?.invitedCount ?: 0L, referral?.redeemedCount ?: 0L)
    val selectedWilaya = AlgerianWilayas.byCode(wilayaCode)
    val roles = listOf("patient", "parent", "family", "supporter")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الملف الشخصي والدعوات") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Impact Counter & Referral Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldPrimary, EmeraldPrimaryDark)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CardGiftcard,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                    Text(
                                        text = "أثرك المجتمعي والمكافآت",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White
                                    )
                                }
                                if (profile != null) {
                                    CommunityBadgePill(badge = profile.computedBadge)
                                }
                            }

                            Text(
                                text = "لقد ساعدت $impactCount أشخاص في اكتشاف دليل السيلياك 🌿",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )

                            Text(
                                text = "عند تسجيل كل صديق عبر رمزك، تحصل تلقائياً على ${AdConfig.REFERRAL_REWARD_DAYS} أيام بدون إعلانات!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )

                            if (remainingAdFreeDays > 0) {
                                Surface(
                                    color = SafeGreenSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = null,
                                            tint = EmeraldPrimaryDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "مفعّل لديك الآن: $remainingAdFreeDays يوم بدون إعلانات 🎉",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldPrimaryDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Referral code box
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "رمز الدعوة الخاص بك",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = personalCode,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(personalCode))
                                                onShowLocalMessage("تم نسخ رمز الدعوة: $personalCode")
                                            },
                                            modifier = Modifier.testTag("copy_referral_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "نسخ الرمز",
                                                tint = Color.White
                                            )
                                        }
                                        IconButton(
                                            onClick = { ShareHelper.shareReferral(context, personalCode) },
                                            modifier = Modifier.testTag("share_referral_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "مشاركة الدعوة",
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Redeem a friend's code (if not redeemed yet)
                if (profile?.referredByCode.isNullOrBlank()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "هل دعاك صديق؟ فعّل رمز الدعوة",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = friendCodeInput,
                                    onValueChange = { friendCodeInput = it },
                                    placeholder = { Text("مثال: DZ-A1B2C3") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("redeem_code_input")
                                )
                                Button(
                                    onClick = {
                                        onRedeemReferral(friendCodeInput) { friendCodeInput = "" }
                                    },
                                    enabled = !isBusy && friendCodeInput.trim().length >= 4,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("redeem_code_button")
                                ) {
                                    Text("تفعيل")
                                }
                            }
                        }
                    }
                }

                // Personal Info Card (Optional basic fields only — no medical proof)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "معلوماتك الأساسية",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("الاسم الظاهر في المجتمع") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input")
                        )

                        OutlinedButton(
                            onClick = { showWilayaPicker = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("profile_wilaya_button")
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ولايتي: ${selectedWilaya.displayLabel}")
                        }

                        Text(
                            text = "صفتك في التطبيق (الجميع مرحب بهم):",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            roles.forEach { r ->
                                FilterChip(
                                    selected = roleTag == r,
                                    onClick = { roleTag = r },
                                    label = { Text(CategoryLabels.roleTagAr(r)) }
                                )
                            }
                        }

                        Button(
                            onClick = { onSaveProfile(displayName, wilayaCode, roleTag) },
                            enabled = !isBusy && displayName.trim().isNotEmpty(),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_profile_button")
                        ) {
                            Text("حفظ التعديلات", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Legal, Privacy, Sign Out & Delete Account (Google Play Mandatory Compliance)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "الخصوصية وإدارة الحساب",
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedButton(
                            onClick = { showPrivacyPolicy = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_privacy_policy_button")
                        ) {
                            Icon(Icons.Outlined.PrivacyTip, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("سياسة الخصوصية وحماية البيانات")
                        }

                        if (isGuestMode) {
                            Button(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("guest_return_to_google_button")
                            ) {
                                Text("العودة لتسجيل الدخول بحساب Google", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_sign_out_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("تسجيل الخروج")
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = DangerRedSoft.copy(alpha = 0.4f),
                                    contentColor = DangerRedInk
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("delete_account_button")
                            ) {
                                Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = DangerRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("حذف حسابي نهائياً", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showWilayaPicker) {
        WilayaPickerBottomSheet(
            title = "اختر ولايتك (58 ولاية)",
            includeAllOption = false,
            selectedWilayaCode = wilayaCode,
            onSelect = { picked ->
                if (picked != null) wilayaCode = picked.code
            },
            onDismiss = { showWilayaPicker = false }
        )
    }

    if (showPrivacyPolicy) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyPolicy = false })
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = DangerRed) },
            title = { Text("تأكيد حذف الحساب نهائياً") },
            text = {
                Text(
                    "سيؤدي هذا الإجراء إلى حذف ملفك الشخصي وجميع سجلات الوزن والفيتامينات الخاصة بك نهائياً من التطبيق ولا يمكن التراجع عنه. هل أنت متأكد؟"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("نعم، احذف حسابي")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
