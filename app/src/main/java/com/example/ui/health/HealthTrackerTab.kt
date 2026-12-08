package com.example.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.VitaminSupplement
import com.example.data.model.WeightLog
import com.example.ui.UiState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tab 3: Personal Health Tracker (`صحتي`)
 * Strictly free of interstitial or pop-up ads for a calm, private wellness experience.
 */
@Composable
fun HealthTrackerTab(
    weightLogsState: UiState<List<WeightLog>>,
    vitaminsState: UiState<List<VitaminSupplement>>,
    isBusy: Boolean,
    onAddWeightLog: (Double, String?, () -> Unit) -> Unit,
    onDeleteWeightLog: (String) -> Unit,
    onToggleVitaminTaken: (VitaminSupplement) -> Unit,
    onToggleVitaminReminder: (VitaminSupplement) -> Unit,
    onAddCustomVitamin: (String, String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddWeightDialog by remember { mutableStateOf(false) }
    var showAddVitaminDialog by remember { mutableStateOf(false) }

    val weightLogs = (weightLogsState as? UiState.Success)?.data.orEmpty()
    val vitamins = (vitaminsState as? UiState.Success)?.data.orEmpty()
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val takenCount = vitamins.count { it.takenToday && it.lastTakenDateKey == todayKey }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "مساحتك الصحية الخاصة — محمية بالكامل وخالية تماماً من الإعلانات.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        item {
            WeightTrackingCard(
                logs = weightLogs,
                onAddClick = { showAddWeightDialog = true },
                onDeleteLog = onDeleteWeightLog
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                                imageVector = Icons.Outlined.Medication,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "الفيتامينات والمكملات",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        OutlinedButton(
                            onClick = { showAddVitaminDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("add_vitamin_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إضافة", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    val progress = if (vitamins.isEmpty()) 0f else takenCount.toFloat() / vitamins.size.toFloat()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "إنجاز اليوم",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$takenCount من ${vitamins.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = SafeGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        items(vitamins, key = { it.id }) { vitamin ->
            val isTakenToday = vitamin.takenToday && vitamin.lastTakenDateKey == todayKey
            VitaminChecklistCard(
                vitamin = vitamin,
                isTakenToday = isTakenToday,
                onToggleTaken = { onToggleVitaminTaken(vitamin) },
                onToggleReminder = { onToggleVitaminReminder(vitamin) }
            )
        }
    }

    if (showAddWeightDialog) {
        AddWeightDialog(
            isBusy = isBusy,
            onDismiss = { showAddWeightDialog = false },
            onConfirm = { weight, note ->
                onAddWeightLog(weight, note) {
                    showAddWeightDialog = false
                }
            }
        )
    }

    if (showAddVitaminDialog) {
        AddVitaminDialog(
            isBusy = isBusy,
            onDismiss = { showAddVitaminDialog = false },
            onConfirm = { name, dosage, freq ->
                onAddCustomVitamin(name, dosage, freq) {
                    showAddVitaminDialog = false
                }
            }
        )
    }
}

@Composable
private fun WeightTrackingCard(
    logs: List<WeightLog>,
    onAddClick: () -> Unit,
    onDeleteLog: (String) -> Unit
) {
    val latest = logs.lastOrNull()
    val previous = if (logs.size >= 2) logs[logs.size - 2] else null
    val delta = if (latest != null && previous != null) latest.weightKg - previous.weightKg else null
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale.US) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        imageVector = Icons.Outlined.MonitorWeight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "متابعة الوزن",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_weight_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تسجيل وزن", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (latest != null) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${String.format(Locale.US, "%.1f", latest.weightKg)} كغ",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (delta != null) {
                        val sign = if (delta >= 0) "+" else ""
                        Surface(
                            color = SafeGreenSoft,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "$sign${String.format(Locale.US, "%.1f", delta)} كغ عن آخر قياس",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            if (logs.size >= 2) {
                WeightTrendChart(logs = logs.takeLast(10))
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (logs.isEmpty()) {
                            "سجّل وزنك الأول لمتابعة تحسن الامتصاص والوزن مع الحمية الخالية من الغلوتين."
                        } else {
                            "أضف قراءة ثانية ليظهر المنحنى البياني لتطور الوزن."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (logs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    logs.reversed().take(4).forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", entry.weightKg)} كغ • ${dateFormat.format(Date(entry.loggedDateMillis))}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                if (!entry.note.isNullOrBlank()) {
                                    Text(
                                        text = entry.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onDeleteLog(entry.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "حذف القراءة",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightTrendChart(logs: List<WeightLog>) {
    val minW = (logs.minOf { it.weightKg } - 1.5).coerceAtLeast(0.0)
    val maxW = logs.maxOf { it.weightKg } + 1.5
    val range = (maxW - minW).coerceAtLeast(1.0)
    val dateFormat = remember { SimpleDateFormat("dd/MM", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "أعلى: ${String.format(Locale.US, "%.1f", logs.maxOf { it.weightKg })} كغ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "أدنى: ${String.format(Locale.US, "%.1f", logs.minOf { it.weightKg })} كغ",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 18f
            val padY = 14f
            val usableW = (w - padX * 2).coerceAtLeast(1f)
            val usableH = (h - padY * 2).coerceAtLeast(1f)

            val points = logs.mapIndexed { idx, log ->
                val x = padX + (idx.toFloat() / (logs.size - 1).coerceAtLeast(1)) * usableW
                val normY = ((log.weightKg - minW) / range).toFloat()
                val y = padY + (1f - normY) * usableH
                Offset(x, y)
            }

            for (g in 0..2) {
                val y = padY + (usableH * g / 2f)
                drawLine(
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.5f
                )
            }

            val areaPath = Path().apply {
                moveTo(points.first().x, h - padY)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, h - padY)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(EmeraldPrimary.copy(alpha = 0.28f), Color.Transparent)
                )
            )

            val linePath = Path().apply {
                points.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }
            drawPath(
                path = linePath,
                color = EmeraldPrimary,
                style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            points.forEach { pt ->
                drawCircle(color = Color.White, radius = 9f, center = pt)
                drawCircle(color = EmeraldPrimary, radius = 6f, center = pt)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dateFormat.format(Date(logs.first().loggedDateMillis)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = dateFormat.format(Date(logs.last().loggedDateMillis)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun VitaminChecklistCard(
    vitamin: VitaminSupplement,
    isTakenToday: Boolean,
    onToggleTaken: () -> Unit,
    onToggleReminder: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTakenToday) SafeGreenSoft.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isTakenToday) SafeGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleTaken)
            .testTag("vitamin_card_${vitamin.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isTakenToday) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isTakenToday) "تم تناوله" else "لم يتم تناوله بعد",
                tint = if (isTakenToday) SafeGreen else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vitamin.nameAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (vitamin.frequency == "weekly") "أسبوعي" else "يومي",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (vitamin.dosage.isNotBlank()) {
                        Text(
                            text = "• ${vitamin.dosage}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(
                onClick = onToggleReminder,
                modifier = Modifier.testTag("vitamin_reminder_${vitamin.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (vitamin.reminderEnabled) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (vitamin.reminderEnabled) Icons.Filled.NotificationsActive
                        else Icons.Outlined.NotificationsNone,
                        contentDescription = "تبديل التذكير",
                        tint = if (vitamin.reminderEnabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWeightDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double, String?) -> Unit
) {
    var weightInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val parsedWeight = weightInput.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل قراءة وزن جديدة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("الوزن (كغ)") },
                    placeholder = { Text("مثال: 62.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_kg_input")
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("ملاحظة اختيارية (مثال: تحسن الشهية)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsedWeight?.let { onConfirm(it, noteInput) } },
                enabled = !isBusy && parsedWeight != null && parsedWeight in 2.0..300.0,
                modifier = Modifier.testTag("confirm_add_weight_button")
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
private fun AddVitaminDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var nameAr by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var frequency by remember { mutableStateOf("daily") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة فيتامين أو مكمل") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text("اسم المكمل (مثال: زنك، مغنيسيوم)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("الجرعة (اختياري)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = frequency == "daily",
                        onClick = { frequency = "daily" },
                        label = { Text("يومي") }
                    )
                    FilterChip(
                        selected = frequency == "weekly",
                        onClick = { frequency = "weekly" },
                        label = { Text("أسبوعي") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(nameAr, dosage, frequency) },
                enabled = !isBusy && nameAr.trim().isNotEmpty()
            ) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
