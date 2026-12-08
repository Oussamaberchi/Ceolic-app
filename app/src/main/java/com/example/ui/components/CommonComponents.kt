package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.constants.AdConfig
import com.example.core.constants.AlgerianWilaya
import com.example.core.constants.AlgerianWilayas
import com.example.data.model.CategoryLabels
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedInk
import com.example.ui.theme.DangerRedSoft
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenInk
import com.example.ui.theme.SafeGreenSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberInk
import com.example.ui.theme.WarningAmberSoft

@Composable
fun SafetyBadgeChip(
    safetyStatus: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg, icon) = when (safetyStatus) {
        "safe" -> Triple(SafeGreenSoft, SafeGreenInk, Icons.Filled.CheckCircle)
        "traces" -> Triple(WarningAmberSoft, WarningAmberInk, Icons.Filled.Warning)
        else -> Triple(DangerRedSoft, DangerRedInk, Icons.Filled.Dangerous)
    }
    val iconTint = when (safetyStatus) {
        "safe" -> SafeGreen
        "traces" -> WarningAmber
        else -> DangerRed
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = CategoryLabels.safetyStatusAr(safetyStatus),
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = CategoryLabels.safetyStatusAr(safetyStatus),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun CommunityBadgePill(
    badge: String,
    modifier: Modifier = Modifier
) {
    val label = CategoryLabels.badgeAr(badge) ?: return
    val isAmbassador = badge == "wilaya_ambassador"
    val bg = if (isAmbassador) WarningAmberSoft else MaterialTheme.colorScheme.primaryContainer
    val fg = if (isAmbassador) WarningAmberInk else MaterialTheme.colorScheme.onPrimaryContainer
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = if (isAmbassador) Icons.Outlined.WorkspacePremium else Icons.Filled.Verified,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

/**
 * Elegantly styled Material 3 Native Sponsor Card matching the app's calm aesthetic.
 * Automatically hidden when the user has active 7-day referral ad-free days.
 */
@Composable
fun SponsoredWellnessCard(
    onInviteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Campaign,
                            contentDescription = "إعلان مدمج",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "مساحة داعمة للتطبيق المجاني",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Text(
                    text = "AdMob • Test",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "تطبيق سيلياك الجزائر مجاني 100% لجميع العائلات الجزائرية بفضل هذه المساحات الهادئة.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ادعُ صديقاً واحصل على ${AdConfig.REFERRAL_REWARD_DAYS} أيام بدون إعلانات",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(
                    onClick = onInviteClick,
                    modifier = Modifier.testTag("sponsored_card_invite_button")
                ) {
                    Text("دعوة صديق")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WilayaPickerBottomSheet(
    title: String = "اختر الولاية (58 ولاية)",
    includeAllOption: Boolean = false,
    selectedWilayaCode: Int?,
    onSelect: (AlgerianWilaya?) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) AlgerianWilayas.ALL
        else AlgerianWilayas.ALL.filter {
            it.nameAr.contains(q) ||
                it.nameFr.lowercase().contains(q) ||
                it.formattedCode.contains(q) ||
                it.code.toString() == q
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث باسم الولاية أو الرقم (مثلاً: 16 أو وهران)...") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "بحث عن ولاية")
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wilaya_search_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (includeAllOption && searchQuery.isBlank()) {
                    item {
                        WilayaRowItem(
                            codeText = "الكل",
                            nameAr = "جميع الولايات الجزائرية (58)",
                            nameFr = "Toute l'Algérie",
                            isSelected = selectedWilayaCode == null,
                            onClick = {
                                onSelect(null)
                                onDismiss()
                            }
                        )
                    }
                }
                items(filtered, key = { it.code }) { wilaya ->
                    WilayaRowItem(
                        codeText = wilaya.formattedCode,
                        nameAr = wilaya.nameAr,
                        nameFr = wilaya.nameFr,
                        isSelected = selectedWilayaCode == wilaya.code,
                        onClick = {
                            onSelect(wilaya)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WilayaRowItem(
    codeText: String,
    nameAr: String,
    nameFr: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = codeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = nameFr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "محدد",
                    tint = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.PrivacyTip,
                contentDescription = "سياسة الخصوصية",
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "سياسة الخصوصية وحماية البيانات",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "• لا نطلب أي ملف طبي أو شهادة طبية للتسجيل. التطبيق مفتوح ومجاني لمرضى السيلياك وأولياء الأمور والأقارب.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• بيانات صحتك (الوزن وقائمة الفيتامينات) خاصة بك وحدك ومحميّة بقواعد أمان صارمة ولا تظهر لأي مستخدم آخر.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• الموقع الجغرافي يُستخدم فقط عند اختيارك «بالقرب مني» لترتيب المحلات الخالية من الغلوتين الأقرب إليك ولا يُخزن في الخادم.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• يمكنك حذف حسابك وجميع بياناتك الشخصية في أي وقت بضغطة زر من شاشة الملف الشخصي.",
                    style = MaterialTheme.typography.bodyMedium
                )
                HorizontalDivider()
                Text(
                    text = "ملاحظة طبية: المعلومات الموجودة في دليل المنتجات والمجتمع هي للتوعية والمساعدة اليومية ولا تغني عن استشارة طبيبك المختص.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("حسناً، فهمت")
            }
        }
    )
}
