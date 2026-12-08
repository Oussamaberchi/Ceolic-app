package com.example.ui.products

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.constants.AdConfig
import com.example.core.constants.ShareHelper
import com.example.data.model.CategoryLabels
import com.example.data.model.ProductEntry
import com.example.ui.UiState
import com.example.ui.components.SafetyBadgeChip
import com.example.ui.components.SponsoredWellnessCard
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
fun ProductsDirectoryTab(
    productsState: UiState<List<ProductEntry>>,
    isAdFreeActive: Boolean,
    isBusy: Boolean,
    onSuggestProduct: (
        nameAr: String,
        brand: String,
        category: String,
        safetyStatus: String,
        notesAr: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onNavigateToReferrals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var selectedSafety by remember { mutableStateOf("all") }
    var showSuggestSheet by remember { mutableStateOf(false) }

    val categories = listOf(
        "all" to "الكل",
        "sodas" to "مشروبات غازية",
        "dairy" to "ألبان وأجبان",
        "canned" to "معلبات",
        "flours" to "دقيق ومعجنات",
        "snacks" to "حلويات"
    )

    val allProducts = (productsState as? UiState.Success)?.data.orEmpty()
    val filteredProducts = remember(allProducts, searchQuery, selectedCategory, selectedSafety) {
        val q = searchQuery.trim().lowercase()
        allProducts.filter { p ->
            val matchesCat = selectedCategory == "all" || p.category == selectedCategory
            val matchesSafety = selectedSafety == "all" || p.safetyStatus == selectedSafety
            val matchesSearch = q.isEmpty() ||
                p.nameAr.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.notesAr.lowercase().contains(q)
            matchesCat && matchesSafety && matchesSearch
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Instant Supermarket Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث بسرعة في السوبر ماركت (مثال: حمود، صومام، بيمو)...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_search_input")
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { selectedCategory = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("product_cat_$key")
                        )
                    }
                }
            }

            // Safety Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val safetyOptions = listOf(
                        "all" to "كل الحالات",
                        "safe" to "آمن ✅",
                        "traces" to "آثار ⚠️",
                        "unsafe" to "غير آمن ❌"
                    )
                    safetyOptions.forEach { (key, label) ->
                        val chipColors = when (key) {
                            "safe" -> FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SafeGreenSoft,
                                selectedLabelColor = SafeGreenInk
                            )
                            "traces" -> FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WarningAmberSoft,
                                selectedLabelColor = WarningAmberInk
                            )
                            "unsafe" -> FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DangerRedSoft,
                                selectedLabelColor = DangerRedInk
                            )
                            else -> FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        FilterChip(
                            selected = selectedSafety == key,
                            onClick = { selectedSafety = key },
                            label = { Text(label) },
                            colors = chipColors
                        )
                    }
                }
            }

            when (productsState) {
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
                                text = productsState.message,
                                modifier = Modifier.padding(16.dp),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
                is UiState.Success -> {
                    if (filteredProducts.isEmpty()) {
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
                                        imageVector = Icons.Outlined.Inventory2,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "لم نجد هذا المنتج في الدليل",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "يمكنك اقتراحه للمراجعة ليتم إضافته ومساعدة العائلات الأخرى.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(filteredProducts, key = { _, item -> item.id }) { index, product ->
                            ProductCard(
                                product = product,
                                onShare = { ShareHelper.shareProduct(context, product) }
                            )
                            // Native sponsored card every 8 items (disabled if ad-free reward is active)
                            if (!isAdFreeActive && (index + 1) % AdConfig.PRODUCT_NATIVE_INTERVAL == 0) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SponsoredWellnessCard(onInviteClick = onNavigateToReferrals)
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showSuggestSheet = true },
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("اقتراح منتج") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .testTag("suggest_product_fab")
        )
    }

    if (showSuggestSheet) {
        SuggestProductBottomSheet(
            isBusy = isBusy,
            onDismiss = { showSuggestSheet = false },
            onSubmit = { name, brand, cat, status, notes ->
                onSuggestProduct(name, brand, cat, status, notes) {
                    showSuggestSheet = false
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: ProductEntry,
    onShare: () -> Unit
) {
    val borderTint = when (product.safetyStatus) {
        "safe" -> SafeGreen.copy(alpha = 0.25f)
        "traces" -> WarningAmber.copy(alpha = 0.35f)
        else -> DangerRed.copy(alpha = 0.30f)
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, borderTint),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SafetyBadgeChip(safetyStatus = product.safetyStatus)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (product.verificationStatus == "suggested") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "مقترح للمراجعة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.testTag("share_product_btn_${product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = "مشاركة المنتج",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.nameAr,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${product.brand} • ${CategoryLabels.productCategoryAr(product.category)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (product.notesAr.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = product.notesAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "آخر تحقق: ${product.lastVerifiedDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuggestProductBottomSheet(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameAr by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("snacks") }
    var safetyStatus by remember { mutableStateOf("safe") }
    var notesAr by remember { mutableStateOf("") }

    val categories = listOf(
        "sodas" to "مشروبات غازية",
        "dairy" to "ألبان وأجبان",
        "canned" to "معلبات",
        "flours" to "دقيق ومعجنات",
        "snacks" to "حلويات"
    )
    val statuses = listOf(
        "safe" to "آمن ✅",
        "traces" to "قد يحتوي على آثار ⚠️",
        "unsafe" to "غير آمن ❌"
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
                text = "اقتراح منتج جديد للدليل",
                style = MaterialTheme.typography.titleLarge
            )
            OutlinedTextField(
                value = nameAr,
                onValueChange = { nameAr = it },
                label = { Text("اسم المنتج بالعربية") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("suggest_product_name_input")
            )
            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("العلامة التجارية (Brand)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("suggest_product_brand_input")
            )

            Text("الفئة:", style = MaterialTheme.typography.labelLarge)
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

            Text("حالة الأمان حسب المكونات:", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { (key, label) ->
                    FilterChip(
                        selected = safetyStatus == key,
                        onClick = { safetyStatus = key },
                        label = { Text(label) }
                    )
                }
            }

            OutlinedTextField(
                value = notesAr,
                onValueChange = { notesAr = it },
                label = { Text("ملاحظات حول المكونات أو الملصق") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSubmit(nameAr, brand, category, safetyStatus, notesAr) },
                enabled = !isBusy && nameAr.trim().length >= 2 && brand.trim().isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_product_suggestion_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("إرسال الاقتراح للمراجعة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
