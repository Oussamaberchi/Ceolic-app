package com.example.ui.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.BakeryDining
import androidx.compose.material.icons.outlined.HourglassTop
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.constants.AlgerianSeedCatalog
import com.example.core.constants.AlgerianWilayas
import com.example.core.constants.ShareHelper
import com.example.data.model.CategoryLabels
import com.example.data.model.GlutenFreeShop
import com.example.data.model.UserProfile
import com.example.ui.UiState
import com.example.ui.components.WilayaPickerBottomSheet
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenInk
import com.example.ui.theme.SafeGreenSoft
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberInk
import com.example.ui.theme.WarningAmberSoft
import com.google.android.gms.location.LocationServices
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun ShopsMapTab(
    shopsState: UiState<List<GlutenFreeShop>>,
    profile: UserProfile?,
    confirmedShopIds: Set<String>,
    userLocation: Pair<Double, Double>?,
    newlyAddedShopForViralShare: GlutenFreeShop?,
    isBusy: Boolean,
    onUpdateUserLocation: (Double, Double) -> Unit,
    onCheckShopConfirmed: (String) -> Unit,
    onConfirmShop: (GlutenFreeShop) -> Unit,
    onAddShop: (
        name: String,
        category: String,
        wilayaCode: Int,
        address: String,
        lat: Double,
        lng: Double,
        items: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDismissViralModal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedWilayaCode by remember { mutableStateOf<Int?>(null) }
    var verifiedOnly by remember { mutableStateOf(false) }
    var nearMeActive by remember { mutableStateOf(false) }
    var focusNorthAlgeria by remember { mutableStateOf(true) }

    var showWilayaFilterSheet by remember { mutableStateOf(false) }
    var showAddShopSheet by remember { mutableStateOf(false) }
    var selectedShop by remember { mutableStateOf<GlutenFreeShop?>(null) }

    @SuppressLint("MissingPermission")
    fun fetchLastLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                onUpdateUserLocation(loc.latitude, loc.longitude)
            } else {
                val fallback = AlgerianWilayas.byCode(profile?.wilayaCode?.toInt() ?: 16)
                onUpdateUserLocation(fallback.latitude, fallback.longitude)
            }
        }.addOnFailureListener {
            val fallback = AlgerianWilayas.byCode(profile?.wilayaCode?.toInt() ?: 16)
            onUpdateUserLocation(fallback.latitude, fallback.longitude)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        nearMeActive = true
        if (granted) {
            fetchLastLocation()
        } else {
            val fallback = AlgerianWilayas.byCode(profile?.wilayaCode?.toInt() ?: 16)
            onUpdateUserLocation(fallback.latitude, fallback.longitude)
        }
    }

    val allShops = (shopsState as? UiState.Success)?.data.orEmpty()
    val referencePoint = userLocation ?: AlgerianWilayas.byCode(profile?.wilayaCode?.toInt() ?: 16)
        .let { it.latitude to it.longitude }

    val filteredShops = remember(allShops, selectedWilayaCode, verifiedOnly, nearMeActive, referencePoint) {
        allShops
            .filter { shop ->
                (selectedWilayaCode == null || shop.wilayaCode.toInt() == selectedWilayaCode) &&
                    (!verifiedOnly || shop.status == "verified")
            }
            .let { list ->
                if (nearMeActive) {
                    list.sortedBy {
                        AlgerianWilayas.distanceKm(
                            referencePoint.first,
                            referencePoint.second,
                            it.latitude,
                            it.longitude
                        )
                    }
                } else list
            }
    }

    // Keep selectedShop fresh if confirmations update live
    LaunchedEffect(allShops, selectedShop?.id) {
        val currentId = selectedShop?.id ?: return@LaunchedEffect
        val fresh = allShops.firstOrNull { it.id == currentId }
        if (fresh != null) selectedShop = fresh
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Chips Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = nearMeActive,
                        onClick = {
                            if (nearMeActive) {
                                nearMeActive = false
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    nearMeActive = true
                                    fetchLastLocation()
                                } else {
                                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                }
                            }
                        },
                        label = { Text("بالقرب مني") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.MyLocation,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_near_me_chip")
                    )

                    FilterChip(
                        selected = selectedWilayaCode != null,
                        onClick = { showWilayaFilterSheet = true },
                        label = {
                            val label = selectedWilayaCode?.let { AlgerianWilayas.byCode(it).displayLabel }
                                ?: "كل الولايات (58)"
                            Text(label)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("filter_wilaya_chip")
                    )

                    FilterChip(
                        selected = verifiedOnly,
                        onClick = { verifiedOnly = !verifiedOnly },
                        label = { Text("موثّق فقط") },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Verified,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SafeGreenSoft,
                            selectedLabelColor = SafeGreenInk
                        ),
                        modifier = Modifier.testTag("filter_verified_only_chip")
                    )
                }
            }

            // Interactive Algeria Map Card
            item {
                InteractiveAlgeriaMapCard(
                    shops = filteredShops,
                    selectedShopId = selectedShop?.id,
                    focusNorthAlgeria = focusNorthAlgeria,
                    onToggleZoom = { focusNorthAlgeria = !focusNorthAlgeria },
                    onShopPinClick = { shop ->
                        onCheckShopConfirmed(shop.id)
                        selectedShop = shop
                    }
                )
            }

            // Results count header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "المحلات المتوفرة (${filteredShops.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "التوثيق تلقائي عند 5 تأكيدات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when (shopsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = shopsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (filteredShops.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Storefront,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "لا توجد محلات مطابقة في هذه الولاية بعد",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "كن أول من يساعد مرضى السيلياك في ولايتك وأضف محلاً تعرفه!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredShops, key = { it.id }) { shop ->
                            val distanceKm = if (nearMeActive) {
                                AlgerianWilayas.distanceKm(
                                    referencePoint.first,
                                    referencePoint.second,
                                    shop.latitude,
                                    shop.longitude
                                )
                            } else null
                            ShopListCard(
                                shop = shop,
                                distanceKm = distanceKm,
                                onOpenDetails = {
                                    onCheckShopConfirmed(shop.id)
                                    selectedShop = shop
                                },
                                onShare = { ShareHelper.shareShop(context, shop) }
                            )
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddShopSheet = true },
            icon = { Icon(Icons.Filled.AddLocationAlt, contentDescription = null) },
            text = { Text("أضف محلاً جديداً") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("add_shop_fab")
        )
    }

    if (showWilayaFilterSheet) {
        WilayaPickerBottomSheet(
            title = "تصفية المحلات حسب الولاية",
            includeAllOption = true,
            selectedWilayaCode = selectedWilayaCode,
            onSelect = { selectedWilayaCode = it?.code },
            onDismiss = { showWilayaFilterSheet = false }
        )
    }

    if (showAddShopSheet) {
        AddShopBottomSheet(
            initialWilayaCode = profile?.wilayaCode?.toInt() ?: 16,
            isBusy = isBusy,
            onDismiss = { showAddShopSheet = false },
            onSubmit = { name, category, wilayaCode, address, lat, lng, items ->
                onAddShop(name, category, wilayaCode, address, lat, lng, items) {
                    showAddShopSheet = false
                }
            }
        )
    }

    selectedShop?.let { shop ->
        ShopDetailBottomSheet(
            shop = shop,
            alreadyConfirmed = shop.isSeededReference || confirmedShopIds.contains(shop.id),
            isBusy = isBusy,
            onDismiss = { selectedShop = null },
            onConfirm = { onConfirmShop(shop) },
            onShare = { ShareHelper.shareShop(context, shop) },
            onOpenMaps = { ShareHelper.openInGoogleMaps(context, shop.latitude, shop.longitude, shop.name) }
        )
    }

    // Viral Sharing Modal immediately after adding a new shop
    newlyAddedShopForViralShare?.let { addedShop ->
        val remaining = (AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD - addedShop.confirmationsCount)
            .coerceAtLeast(1)
        AlertDialog(
            onDismissRequest = onDismissViralModal,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "تمت إضافة المحل بنجاح! 🌿",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "تبقّى $remaining تأكيدات فقط لتوثيق «${addedShop.name}» مجتمعياً — شاركه الآن مع أهل ولاية ${addedShop.wilayaName} لتسريع التوثيق!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Surface(
                        color = WarningAmberSoft,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "التقدم الحالي: ${addedShop.confirmationsCount} من ${AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD} تأكيدات",
                            style = MaterialTheme.typography.labelMedium,
                            color = WarningAmberInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        ShareHelper.shareShop(context, addedShop)
                        onDismissViralModal()
                    },
                    modifier = Modifier.testTag("viral_share_whatsapp_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة عبر واتساب / فيسبوك")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissViralModal) {
                    Text("لاحقاً")
                }
            }
        )
    }
}

@Composable
private fun InteractiveAlgeriaMapCard(
    shops: List<GlutenFreeShop>,
    selectedShopId: String?,
    focusNorthAlgeria: Boolean,
    onToggleZoom: () -> Unit,
    onShopPinClick: (GlutenFreeShop) -> Unit
) {
    // Lat/Lng bounding box: North Algeria (32..37.5, -2.5..9.0) vs Full Algeria (19..37.5, -8.8..12.0)
    val minLat = if (focusNorthAlgeria) 32.0 else 19.0
    val maxLat = 37.5
    val minLng = if (focusNorthAlgeria) -2.5 else -8.8
    val maxLng = if (focusNorthAlgeria) 9.2 else 12.0

    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(215.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFD6EEF8), Color(0xFFEAF5EF), Color(0xFFF3EFE2))
                        )
                    )
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(shops, focusNorthAlgeria) {
                            detectTapGestures { tapOffset ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                var closestShop: GlutenFreeShop? = null
                                var closestDist = 72f
                                shops.forEach { shop ->
                                    val px = ((shop.longitude - minLng) / (maxLng - minLng)).toFloat() * w
                                    val py = ((maxLat - shop.latitude) / (maxLat - minLat)).toFloat() * h
                                    val d = hypot(tapOffset.x - px, tapOffset.y - py)
                                    if (d < closestDist) {
                                        closestDist = d
                                        closestShop = shop
                                    }
                                }
                                closestShop?.let(onShopPinClick)
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    fun project(lat: Double, lng: Double): Offset {
                        val x = ((lng - minLng) / (maxLng - minLng)).toFloat() * w
                        val y = ((maxLat - lat) / (maxLat - minLat)).toFloat() * h
                        return Offset(x, y)
                    }

                    // Soft Algeria landmass polygon approximation
                    val coastPoints = listOf(
                        35.1 to -2.2, 35.7 to -0.6, 36.6 to 1.3, 36.75 to 3.05,
                        36.85 to 5.05, 36.9 to 7.77, 36.8 to 8.6,
                        33.5 to 8.9, 26.5 to 9.5, 19.5 to 5.7, 25.0 to -4.5,
                        27.6 to -8.4, 32.0 to -2.5
                    )
                    val landPath = Path().apply {
                        coastPoints.forEachIndexed { idx, (lat, lng) ->
                            val pt = project(lat, lng)
                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                        }
                        close()
                    }
                    drawPath(
                        path = landPath,
                        color = Color(0xFFE3F2EA)
                    )
                    drawPath(
                        path = landPath,
                        color = EmeraldPrimary.copy(alpha = 0.35f),
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )

                    // Subtle coordinate grid lines
                    for (step in 1..4) {
                        val y = h * step / 5f
                        drawLine(
                            color = EmeraldPrimary.copy(alpha = 0.08f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.5f
                        )
                    }

                    // Draw shop pins
                    shops.forEach { shop ->
                        val pt = project(shop.latitude, shop.longitude)
                        if (pt.x in -10f..(w + 10f) && pt.y in -10f..(h + 10f)) {
                            val isSelected = shop.id == selectedShopId
                            val pinColor = if (shop.status == "verified") SafeGreen else WarningAmber
                            val radius = if (isSelected) 16f else 11f
                            drawCircle(
                                color = pinColor.copy(alpha = 0.25f),
                                radius = radius + 8f,
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = radius + 3f,
                                center = pt
                            )
                            drawCircle(
                                color = pinColor,
                                radius = radius,
                                center = pt
                            )
                        }
                    }
                }

                // Top overlay controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MapLegendDot(color = SafeGreen, label = "موثّق")
                            MapLegendDot(color = WarningAmber, label = "قيد التحقق")
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleZoom)
                            .testTag("map_zoom_toggle")
                    ) {
                        Text(
                            text = if (focusNorthAlgeria) "عرض كامل الجزائر" else "تقريب الشمال",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "اضغط على أي نقطة خضراء أو صفراء لعرض تفاصيل المحل وتأكيده",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ShopListCard(
    shop: GlutenFreeShop,
    distanceKm: Double?,
    onOpenDetails: () -> Unit,
    onShare: () -> Unit
) {
    val isVerified = shop.status == "verified"
    val catIcon = when (shop.category) {
        "bakery" -> Icons.Outlined.BakeryDining
        "supermarket" -> Icons.Outlined.ShoppingCart
        "pharmacy" -> Icons.Outlined.LocalPharmacy
        else -> Icons.Outlined.Store
    }

    Card(
        onClick = onOpenDetails,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(
            1.dp,
            if (isVerified) SafeGreen.copy(alpha = 0.25f) else WarningAmber.copy(alpha = 0.30f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_card_${shop.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = shop.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append(shop.wilayaName)
                                append(" • ")
                                append(CategoryLabels.shopCategoryAr(shop.category))
                                if (distanceKm != null) {
                                    append(" • ")
                                    append("${distanceKm.roundToInt()} كم")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("shop_share_btn_${shop.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "مشاركة المحل",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (shop.availableItems.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = shop.availableItems,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isVerified) SafeGreenSoft else WarningAmberSoft,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isVerified) Icons.Filled.Verified else Icons.Outlined.HourglassTop,
                            contentDescription = null,
                            tint = if (isVerified) SafeGreen else WarningAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isVerified) {
                                "موثّق مجتمعياً (${shop.confirmationsCount})"
                            } else {
                                "قيد التحقق (${shop.confirmationsCount}/${AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD})"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isVerified) SafeGreenInk else WarningAmberInk
                        )
                    }
                }
                Text(
                    text = "التفاصيل والتأكيد ←",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShopDetailBottomSheet(
    shop: GlutenFreeShop,
    alreadyConfirmed: Boolean,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onShare: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isVerified = shop.status == "verified"
    val threshold = AlgerianSeedCatalog.VERIFICATION_CONFIRMATION_THRESHOLD
    val progress = (shop.confirmationsCount.toFloat() / threshold.toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isVerified) SafeGreenSoft else WarningAmberSoft,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (isVerified) "موثّق مجتمعياً ✅" else "قيد التحقق المجتمعي ⏳",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isVerified) SafeGreenInk else WarningAmberInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "${shop.wilayaName} • ${CategoryLabels.shopCategoryAr(shop.category)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = shop.name,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "📍 ${shop.address}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (shop.availableItems.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "المنتجات الخالية من الغلوتين المتوفرة:",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = shop.availableItems,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Community Verification Progress Card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "تأكيدات المجتمع",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isVerified) "${shop.confirmationsCount} تأكيد"
                            else "${shop.confirmationsCount} من $threshold",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (isVerified) SafeGreen else WarningAmber,
                        trackColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    if (!isVerified) {
                        val remaining = (threshold - shop.confirmationsCount).coerceAtLeast(1)
                        Text(
                            text = "يحتاج $remaining تأكيدات إضافية من مستخدمين مختلفين ليصبح موثّقاً مجتمعياً.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Confirm Gluten-Free Products Button
            Button(
                onClick = onConfirm,
                enabled = !alreadyConfirmed && !isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = SafeGreenSoft,
                    disabledContentColor = SafeGreenInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_shop_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (alreadyConfirmed) "تم تأكيد هذا المحل من قبلك ✅"
                    else "تأكيد توفر منتجات خالية من الغلوتين",
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenMaps,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_google_maps_button")
                ) {
                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الاتجاهات")
                }
                OutlinedButton(
                    onClick = onShare,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_shop_detail_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مشاركة واتساب")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddShopBottomSheet(
    initialWilayaCode: Int,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        category: String,
        wilayaCode: Int,
        address: String,
        lat: Double,
        lng: Double,
        items: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("bakery") }
    var wilayaCode by remember { mutableIntStateOf(initialWilayaCode) }
    var address by remember { mutableStateOf("") }
    var availableItems by remember { mutableStateOf("") }
    var pinLat by remember { mutableDoubleStateOf(AlgerianWilayas.byCode(initialWilayaCode).latitude) }
    var pinLng by remember { mutableDoubleStateOf(AlgerianWilayas.byCode(initialWilayaCode).longitude) }
    var showWilayaPicker by remember { mutableStateOf(false) }

    val selectedWilaya = AlgerianWilayas.byCode(wilayaCode)
    val categories = listOf(
        "bakery" to "مخبزة",
        "supermarket" to "سوبر ماركت",
        "pharmacy" to "صيدلية",
        "specialty" to "محل متخصص"
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إضافة محل خالٍ من الغلوتين",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "سيظهر المحل فوراً بحالة «قيد التحقق» ويصبح موثّقاً مجتمعياً فور وصوله إلى 5 تأكيدات.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("اسم المحل أو المخبزة") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_shop_name_input")
            )

            // Wilaya Selector Button
            OutlinedButton(
                onClick = { showWilayaPicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("add_shop_wilaya_btn")
            ) {
                Icon(Icons.Filled.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("الولاية: ${selectedWilaya.displayLabel}")
            }

            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { (key, label) ->
                    FilterChip(
                        selected = category == key,
                        onClick = { category = key },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("العنوان أو الحي") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_shop_address_input")
            )

            OutlinedTextField(
                value = availableItems,
                onValueChange = { availableItems = it },
                label = { Text("المنتجات المتوفرة (مثال: خبز، فرينة، معكرونة)") },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_shop_items_input")
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📍 إحداثيات الموقع المثبتة لولاية ${selectedWilaya.nameAr}: (${String.format("%.4f", pinLat)}, ${String.format("%.4f", pinLng)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Button(
                onClick = {
                    onSubmit(name, category, wilayaCode, address, pinLat, pinLng, availableItems)
                },
                enabled = !isBusy && name.trim().length >= 2 && address.trim().length >= 2,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_new_shop_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("إضافة المحل ومشاركته", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showWilayaPicker) {
        WilayaPickerBottomSheet(
            title = "اختر ولاية المحل",
            includeAllOption = false,
            selectedWilayaCode = wilayaCode,
            onSelect = { picked ->
                if (picked != null) {
                    wilayaCode = picked.code
                    pinLat = picked.latitude
                    pinLng = picked.longitude
                }
            },
            onDismiss = { showWilayaPicker = false }
        )
    }
}
