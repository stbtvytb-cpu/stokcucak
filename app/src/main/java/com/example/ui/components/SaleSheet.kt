package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseRecord
import com.example.data.RAW_TO_FINISHED_RATIO
import com.example.data.SaleRecord
import com.example.data.StockItem
import com.example.data.calculateFinishedStockKgExact
import com.example.data.calculateFinishedStockKgLong
import com.example.data.calculateQuickSaleBreakdown
import com.example.data.extractSaleFinishedKg
import com.example.data.extractSaleManualNote
import com.example.data.roundKgValue
import com.example.ui.screens.CalendarDayKey
import com.example.ui.screens.CalendarDayKeySaver
import com.example.ui.screens.dayKeyToTransactionTimestamp
import com.example.ui.screens.rememberCurrentDayKey
import com.example.ui.screens.resolveWriteTimestamp
import com.example.ui.screens.timestampToDayKey
import com.example.ui.theme.fluentGlassAlpha
import com.example.ui.theme.isDarkAppTheme
import com.example.ui.screens.todayCalendarDayKey
import com.google.firebase.Timestamp
import com.example.ui.theme.LocalInsideOverlayWindow
import com.example.ui.theme.Tactile3dButton
import com.example.ui.theme.Tactile3dIconTile
import com.example.ui.theme.VividTone
import com.example.ui.theme.clearOnPress
import com.example.ui.theme.fluentCardContainerColor
import com.example.ui.theme.fluentCardShape
import com.example.ui.theme.fluentControlShape
import com.example.ui.theme.fluentDialogBorderModifier
import com.example.ui.theme.fluentDialogContainerColor
import com.example.ui.theme.fluentDialogElevation
import com.example.ui.theme.fluentDialogShape
import com.example.ui.theme.fluentSheetBorderModifier
import com.example.ui.theme.fluentSheetContainerColor
import com.example.ui.theme.fluentSheetShape
import com.example.ui.theme.fluentSurfaceBorder
import com.example.ui.theme.glassTextFieldColors
import com.example.ui.theme.tactile3dHeroSurface
import com.example.ui.theme.tactile3dSurface
import com.example.ui.theme.vividPaletteFor
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleFormSheet(
    finishedItems: List<StockItem>,
    totalRawKg: Double,
    isSaving: Boolean,
    initialDayKey: CalendarDayKey = todayCalendarDayKey(),
    lockPastDateTransactions: Boolean = false,
    onDismiss: () -> Unit,
    onGoToProduction: () -> Unit,
    onConfirm: (item: StockItem, quantity: Long, unitPrice: Long, note: String, transactionDate: Timestamp?) -> Unit,
) {
    val todayKey = rememberCurrentDayKey()
    var selectedDayKey by rememberSaveable(
        initialDayKey.year,
        initialDayKey.month0,
        initialDayKey.day,
        stateSaver = CalendarDayKeySaver,
    ) {
        mutableStateOf(
            if (lockPastDateTransactions || initialDayKey > todayKey) todayKey else initialDayKey
        )
    }
    val effectiveSelectedDayKey = if (lockPastDateTransactions) todayKey else selectedDayKey
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedItemId by rememberSaveable {
        mutableStateOf(finishedItems.firstOrNull()?.id.orEmpty())
    }
    val selectedItem = finishedItems.firstOrNull { it.id == selectedItemId } ?: finishedItems.firstOrNull()
    var dropdownExpanded by rememberSaveable { mutableStateOf(false) }
    var quantityText by rememberSaveable { mutableStateOf("1") }
    var unitPriceText by rememberSaveable(selectedItem?.id) {
        mutableStateOf(selectedItem?.price?.toString() ?: "0")
    }
    var note by rememberSaveable { mutableStateOf("") }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val calculatedFinishedKg = calculateFinishedStockKgExact(totalRawKg)
    val maxSellableKg = calculateFinishedStockKgLong(totalRawKg)
    val parsedQty = quantityText.toLongOrNull() ?: 0L
    val parsedUnitPrice = unitPriceText.toLongOrNull() ?: 0L
    val computedTotal = runCatching { Math.multiplyExact(parsedQty, parsedUnitPrice) }.getOrNull()
    val rawUsedPreviewKg = parsedQty * RAW_TO_FINISHED_RATIO

    val sheetShape = fluentSheetShape()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = fluentSheetContainerColor(MaterialTheme.colorScheme.surface),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fluentSheetBorderModifier(sheetShape),
    ) {
        CompositionLocalProvider(LocalInsideOverlayWindow provides true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Tactile3dIconTile(
                            tone = VividTone.EMERALD,
                            size = 40.dp,
                            shape = RoundedCornerShape(12.dp),
                            elevation = 6.dp,
                            icon = Icons.Filled.PointOfSale,
                            iconSize = 20.dp,
                        )
                        Text(
                            text = "Input Penjualan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Tutup input penjualan")
                    }
                }

                if (finishedItems.isEmpty()) {
                    val emptyCardShape = fluentCardShape(defaultRadius = 16.dp, fluentRadius = 8.dp)
                    Surface(
                        shape = emptyCardShape,
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactile3dSurface(shape = emptyCardShape, elevation = 6.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Belum ada bahan jadi yang tersedia untuk dijual. Tambahkan produk di menu Bahan Jadi terlebih dahulu.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Tactile3dButton(
                                onClick = onGoToProduction,
                                tone = VividTone.VIOLET,
                                shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("sale_go_to_production_button"),
                            ) {
                                Icon(Icons.Filled.Factory, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Buka Menu Bahan Jadi", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                    ) {
                        OutlinedTextField(
                            value = selectedItem?.let {
                                "${it.name} (${formatRupiah(it.price)})"
                            }.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Bahan Jadi yang Dijual *") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                            },
                            shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = true)
                                .testTag("sale_item_dropdown"),
                        )

                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                    ) {
                        finishedItems.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = formatRupiah(item.price),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                },
                                onClick = {
                                    selectedItemId = item.id
                                    unitPriceText = item.price.toString()
                                    dropdownExpanded = false
                                    validationError = null
                                },
                            )
                        }
                    }
                }

                val stockPreviewShape = fluentCardShape(defaultRadius = 12.dp, fluentRadius = 6.dp)
                Surface(
                    shape = stockPreviewShape,
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .tactile3dSurface(shape = stockPreviewShape, elevation = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Stok Bahan Jadi (${formatKgValue(totalRawKg)} kg bahan baku)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatKgDecimal(calculatedFinishedKg),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (maxSellableKg > 0L) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            },
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { input ->
                            quantityText = input.filter { it.isDigit() }
                            validationError = null
                        },
                        label = { Text("Jumlah (kg) *") },
                        suffix = { Text("kg") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .weight(0.95f)
                            .clearOnPress(
                                value = quantityText,
                                enabled = !isSaving,
                                onClear = {
                                    quantityText = ""
                                    validationError = null
                                },
                            )
                            .testTag("sale_quantity_input"),
                    )

                    OutlinedTextField(
                        value = unitPriceText,
                        onValueChange = { input ->
                            unitPriceText = input.filter { it.isDigit() }
                            validationError = null
                        },
                        label = { Text("Harga / kg") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .weight(1.25f)
                            .clearOnPress(
                                value = unitPriceText,
                                enabled = !isSaving,
                                onClear = {
                                    unitPriceText = ""
                                    validationError = null
                                },
                            )
                            .testTag("sale_unit_price_input"),
                    )
                }

                val isDark = isDarkAppTheme()
                val emeraldPalette = vividPaletteFor(VividTone.EMERALD)
                val totalPreviewShape = fluentCardShape(defaultRadius = 14.dp, fluentRadius = 8.dp)
                val totalContentColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color.White
                val totalSurfaceMod = if (isDark) {
                    Modifier.tactile3dSurface(
                        shape = totalPreviewShape,
                        elevation = 8.dp,
                        accentGlow = emeraldPalette.glow,
                    )
                } else {
                    Modifier.tactile3dHeroSurface(
                        tone = VividTone.EMERALD,
                        shape = totalPreviewShape,
                        elevation = 10.dp,
                    )
                }
                Surface(
                    shape = totalPreviewShape,
                    color = Color.Transparent,
                    contentColor = totalContentColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(totalSurfaceMod),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Total Penjualan",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = totalContentColor,
                            )
                            Text(
                                text = if (computedTotal != null) formatRupiah(computedTotal) else "Melebihi batas",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) emeraldPalette.top else Color.White,
                            )
                        }
                        if (parsedQty > 0L) {
                            Text(
                                text = "Mengambil ${formatKgDecimal(rawUsedPreviewKg)} dari bahan baku",
                                style = MaterialTheme.typography.labelSmall,
                                color = totalContentColor.copy(alpha = 0.90f),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = {
                        if (it.length <= 250) note = it
                        validationError = null
                    },
                    label = { Text("Pembeli / Catatan (opsional)") },
                    placeholder = { Text("Contoh: Pak Budi / Tunai") },
                    singleLine = true,
                    shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearOnPress(
                            value = note,
                            enabled = !isSaving,
                            onClear = {
                                note = ""
                                validationError = null
                            },
                        )
                        .testTag("sale_note_input"),
                )

                TransactionDateField(
                    selectedDayKey = effectiveSelectedDayKey,
                    todayKey = todayKey,
                    onSelectDayKey = { selectedDayKey = it },
                    enabled = !isSaving,
                    allowPastDateTransactions = !lockPastDateTransactions,
                    testTag = "sale_form_date_picker",
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                Tactile3dButton(
                    onClick = {
                        val target = selectedItem
                        val qty = quantityText.toLongOrNull()
                        val price = unitPriceText.ifBlank { "0" }.toLongOrNull()
                        val total = if (qty != null && price != null) {
                            runCatching { Math.multiplyExact(qty, price) }.getOrNull()
                        } else {
                            null
                        }

                        validationError = when {
                            target == null -> "Pilih bahan jadi yang dijual."
                            qty == null || qty !in 1L..10_000_000L -> "Jumlah terjual harus 1 – 10.000.000 kg."
                            maxSellableKg <= 0L -> "Stok bahan baku habis (0 kg bahan jadi tersedia)."
                            qty > maxSellableKg -> "Stok bahan jadi tidak mencukupi (tersedia ${formatKgDecimal(calculatedFinishedKg)})."
                            price == null || price !in 0L..100_000_000_000L -> "Harga satuan tidak valid."
                            total == null -> "Total penjualan melebihi batas maksimum."
                            else -> null
                        }

                        if (validationError == null && target != null && qty != null && price != null) {
                            onConfirm(
                                target,
                                qty,
                                price,
                                note.trim(),
                                resolveWriteTimestamp(effectiveSelectedDayKey, todayKey),
                            )
                        }
                    },
                    enabled = !isSaving,
                    tone = VividTone.EMERALD,
                    shape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_sale_button"),
                ) {
                    Icon(Icons.Filled.PointOfSale, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSaving) "Menyimpan..." else "Simpan Penjualan",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        }
    }
}

@Composable
fun QuickSalePriceDialog(
    item: StockItem,
    totalRawKg: Double,
    isSaving: Boolean,
    initialDayKey: CalendarDayKey = todayCalendarDayKey(),
    lockPastDateTransactions: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (unitPrices: List<Long>, transactionDate: Timestamp?) -> Unit,
) {
    val todayKey = rememberCurrentDayKey()
    var selectedDayKey by rememberSaveable(
        item.id,
        initialDayKey.year,
        initialDayKey.month0,
        initialDayKey.day,
        stateSaver = CalendarDayKeySaver,
    ) {
        mutableStateOf(
            if (lockPastDateTransactions || initialDayKey > todayKey) todayKey else initialDayKey
        )
    }
    val effectiveSelectedDayKey = if (lockPastDateTransactions) todayKey else selectedDayKey
    var priceText by rememberSaveable(item.id) {
        mutableStateOf(if (item.price > 0L) item.price.toString() else "")
    }
    var queuedPrices by rememberSaveable(
        item.id,
        stateSaver = Saver<List<Long>, LongArray>(
            save = { it.toLongArray() },
            restore = { it.toList() },
        ),
    ) { mutableStateOf(emptyList()) }
    var validationError by rememberSaveable(item.id) { mutableStateOf<String?>(null) }

    val queuedBreakdowns = remember(queuedPrices, item.price) {
        queuedPrices.map { calculateQuickSaleBreakdown(it, item.price) }
    }

    val dialogShape = fluentDialogShape()
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        shape = dialogShape,
        tonalElevation = fluentDialogElevation(),
        containerColor = fluentDialogContainerColor(MaterialTheme.colorScheme.surfaceContainerHigh),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fluentDialogBorderModifier(dialogShape),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Tactile3dIconTile(
                    tone = VividTone.EMERALD,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp),
                    elevation = 6.dp,
                    icon = Icons.Filled.PointOfSale,
                    iconSize = 18.dp,
                )
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalInsideOverlayWindow provides true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (queuedPrices.isNotEmpty()) {
                        val queueShape = fluentCardShape(defaultRadius = 12.dp, fluentRadius = 6.dp)
                        Surface(
                            shape = queueShape,
                            color = fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow),
                            modifier = Modifier
                                .fillMaxWidth()
                                .fluentSurfaceBorder(queueShape)
                                .testTag("quick_sale_queued_list"),
                        ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            queuedPrices.forEachIndexed { idx, price ->
                                val breakdown = queuedBreakdowns.getOrNull(idx)
                                val labelText = if (item.price > 0L && breakdown != null) {
                                    "Transaksi ${idx + 1} (${formatKgDecimal(breakdown.finishedKg)})"
                                } else {
                                    "Transaksi ${idx + 1}"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = labelText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = formatRupiah(price),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        IconButton(
                                            onClick = {
                                                queuedPrices = queuedPrices.toMutableList().apply { removeAt(idx) }
                                                validationError = null
                                            },
                                            enabled = !isSaving,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Hapus transaksi ${idx + 1}",
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            priceText = input.filter { it.isDigit() }
                            validationError = null
                        },
                        label = { Text("Harga (Rp)") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .weight(1f)
                            .clearOnPress(
                                value = priceText,
                                enabled = !isSaving,
                                onClear = {
                                    priceText = ""
                                    validationError = null
                                },
                            )
                            .testTag("quick_sale_price_input"),
                    )

                    Tactile3dButton(
                        onClick = {
                            val parsed = priceText.toLongOrNull()
                            val nextRawNeededKg = if (parsed != null && parsed in 1L..100_000_000_000L) {
                                roundKgValue(
                                    (queuedPrices + parsed).sumOf {
                                        calculateQuickSaleBreakdown(it, item.price).rawUsedKg
                                    }
                                )
                            } else {
                                0.0
                            }
                            when {
                                priceText.isBlank() -> {
                                    validationError = "Masukkan harga terlebih dahulu."
                                }
                                parsed == null || parsed !in 1L..100_000_000_000L -> {
                                    validationError = "Harga harus lebih dari Rp 0."
                                }
                                totalRawKg <= 1e-6 -> {
                                    validationError = "Stok bahan baku habis (0 kg tersedia)."
                                }
                                nextRawNeededKg > totalRawKg + 1e-6 -> {
                                    validationError =
                                        "Stok bahan baku tidak mencukupi (butuh ${formatKgValue(nextRawNeededKg)} kg, tersedia ${formatKgValue(totalRawKg)} kg)."
                                }
                                queuedPrices.size >= 100 -> {
                                    validationError = "Maksimal 100 transaksi sekaligus."
                                }
                                else -> {
                                    queuedPrices = queuedPrices + parsed
                                    priceText = ""
                                    validationError = null
                                }
                            }
                        },
                        enabled = !isSaving,
                        tone = VividTone.OCEAN,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("quick_sale_add_tx_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah transaksi lagi",
                        )
                    }
                }

                TransactionDateField(
                    selectedDayKey = effectiveSelectedDayKey,
                    todayKey = todayKey,
                    onSelectDayKey = { selectedDayKey = it },
                    enabled = !isSaving,
                    allowPastDateTransactions = !lockPastDateTransactions,
                    testTag = "quick_sale_date_picker",
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            }
        },
        confirmButton = {
            Tactile3dButton(
                onClick = {
                    val currentPrice = if (priceText.isBlank()) null else priceText.toLongOrNull()
                    val error = when {
                        priceText.isNotBlank() && (currentPrice == null || currentPrice !in 1L..100_000_000_000L) ->
                            "Harga harus lebih dari Rp 0."
                        priceText.isBlank() && queuedPrices.isEmpty() ->
                            "Masukkan harga terlebih dahulu."
                        else -> null
                    }
                    if (error != null) {
                        validationError = error
                        return@Tactile3dButton
                    }
                    val finalPrices = if (currentPrice != null) queuedPrices + currentPrice else queuedPrices
                    val totalRawNeededKg = roundKgValue(
                        finalPrices.sumOf { calculateQuickSaleBreakdown(it, item.price).rawUsedKg }
                    )
                    when {
                        totalRawKg <= 1e-6 -> {
                            validationError = "Stok bahan baku habis (0 kg tersedia)."
                        }
                        totalRawNeededKg > totalRawKg + 1e-6 -> {
                            validationError =
                                "Stok bahan baku tidak mencukupi (butuh ${formatKgValue(totalRawNeededKg)} kg, tersedia ${formatKgValue(totalRawKg)} kg)."
                        }
                        finalPrices.size > 100 -> {
                            validationError = "Maksimal 100 transaksi sekaligus."
                        }
                        else -> onConfirm(finalPrices, resolveWriteTimestamp(effectiveSelectedDayKey, todayKey))
                    }
                },
                enabled = !isSaving,
                tone = VividTone.EMERALD,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier = Modifier.testTag("quick_sale_save_button"),
            ) {
                Text(
                    text = if (isSaving) "Menyimpan..." else "Simpan",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
            ) {
                Text("Batal")
            }
        },
    )
}

private fun formatKgForEditField(kg: Double): String {
    val rounded = roundKgValue(kg).coerceAtLeast(0.0)
    val whole = rounded.roundToLong()
    return if (kotlin.math.abs(rounded - whole) < 1e-6) {
        whole.toString()
    } else {
        String.format(java.util.Locale.US, "%.2f", rounded)
            .trimEnd('0')
            .trimEnd('.')
            .replace('.', ',')
    }
}

@Composable
fun EditSaleDialog(
    sale: SaleRecord,
    linkedItemUnitPrice: Long,
    totalRawKg: Double,
    isSaving: Boolean,
    lockPastDateTransactions: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (newQuantityKg: Double, newUnitPrice: Long, newTotalPrice: Long, newManualNote: String, newCreatedAt: Timestamp?) -> Unit,
) {
    val todayKey = rememberCurrentDayKey()
    val initialDayKey = remember(sale.id, todayKey) {
        val saleDay = timestampToDayKey(sale.createdAt) ?: todayKey
        if (saleDay > todayKey) todayKey else saleDay
    }
    val isPastRecordLocked = lockPastDateTransactions && initialDayKey < todayKey
    var selectedDayKey by rememberSaveable(sale.id, stateSaver = CalendarDayKeySaver) {
        mutableStateOf(initialDayKey)
    }
    val effectiveSelectedDayKey = when {
        isPastRecordLocked -> initialDayKey
        lockPastDateTransactions && selectedDayKey < todayKey -> todayKey
        else -> selectedDayKey
    }
    val initialFinishedKg = remember(sale.id) { extractSaleFinishedKg(sale) }
    val initialManualNote = remember(sale.id) { extractSaleManualNote(sale) }
    val initialUnitPrice = remember(sale.id, linkedItemUnitPrice) {
        val cleanNote = sale.note.trim()
        val hasKgTag = cleanNote.matches(Regex("""^\d+(?:[.,]\d+)?\s*kg(?:\s*•\s*.*)?$"""))
        if (hasKgTag) {
            when {
                linkedItemUnitPrice > 0L -> linkedItemUnitPrice
                initialFinishedKg > 0.0 -> (sale.totalPrice.toDouble() / initialFinishedKg).roundToLong()
                else -> sale.unitPrice
            }
        } else {
            sale.unitPrice
        }
    }

    var quantityText by rememberSaveable(sale.id) {
        mutableStateOf(formatKgForEditField(initialFinishedKg))
    }
    var unitPriceText by rememberSaveable(sale.id) { mutableStateOf(initialUnitPrice.toString()) }
    var totalPriceText by rememberSaveable(sale.id) { mutableStateOf(sale.totalPrice.toString()) }
    var noteText by rememberSaveable(sale.id) { mutableStateOf(initialManualNote) }
    var validationError by rememberSaveable(sale.id) { mutableStateOf<String?>(null) }

    val parsedQtyKg = parseDecimalKgInput(quantityText)
    val neededRawKg = if (parsedQtyKg != null && parsedQtyKg > 0.0) {
        roundKgValue(parsedQtyKg * RAW_TO_FINISHED_RATIO)
    } else {
        0.0
    }
    val maxAvailableRawKg = roundKgValue(totalRawKg + initialFinishedKg * RAW_TO_FINISHED_RATIO)

    val dialogShape = fluentDialogShape()
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        shape = dialogShape,
        tonalElevation = fluentDialogElevation(),
        containerColor = fluentDialogContainerColor(MaterialTheme.colorScheme.surfaceContainerHigh),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fluentDialogBorderModifier(dialogShape),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Tactile3dIconTile(
                    tone = VividTone.ROYAL_BLUE,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp),
                    elevation = 6.dp,
                    icon = Icons.Filled.PointOfSale,
                    iconSize = 18.dp,
                )
                Text(
                    text = "Edit ${sale.itemName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalInsideOverlayWindow provides true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isPastRecordLocked) {
                        val lockBannerShape = fluentCardShape(defaultRadius = 12.dp, fluentRadius = 6.dp)
                        Surface(
                            shape = lockBannerShape,
                            color = fluentGlassAlpha(MaterialTheme.colorScheme.secondaryContainer, 0.68f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Transaksi pada tanggal lalu tidak dapat diubah karena dikunci di Pengaturan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { input ->
                                val sanitized = sanitizeDecimalKgInput(input)
                                quantityText = sanitized
                                val newQty = parseDecimalKgInput(sanitized)
                                val currentPrice = unitPriceText.toLongOrNull()
                                if (newQty != null && newQty > 0.0 && currentPrice != null) {
                                    totalPriceText = kotlin.math.round(newQty * currentPrice.toDouble())
                                        .toLong()
                                        .coerceAtLeast(0L)
                                        .toString()
                                }
                                validationError = null
                            },
                            label = { Text("Jumlah (kg)") },
                            suffix = { Text("kg") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                            shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                            colors = glassTextFieldColors(),
                            modifier = Modifier
                                .weight(0.9f)
                                .clearOnPress(
                                    value = quantityText,
                                    enabled = !isSaving,
                                    onClear = {
                                        quantityText = ""
                                        validationError = null
                                    },
                                )
                                .testTag("edit_sale_quantity_input"),
                        )

                    OutlinedTextField(
                        value = unitPriceText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            unitPriceText = digits
                            val newPrice = digits.toLongOrNull()
                            val currentQty = parseDecimalKgInput(quantityText)
                            if (currentQty != null && currentQty > 0.0 && newPrice != null) {
                                totalPriceText = kotlin.math.round(currentQty * newPrice.toDouble())
                                    .toLong()
                                    .coerceAtLeast(0L)
                                    .toString()
                            }
                            validationError = null
                        },
                        label = { Text("Harga (Rp)") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .weight(1.1f)
                            .clearOnPress(
                                value = unitPriceText,
                                enabled = !isSaving,
                                onClear = {
                                    unitPriceText = ""
                                    validationError = null
                                },
                            )
                            .testTag("edit_sale_price_input"),
                    )
                }

                OutlinedTextField(
                    value = totalPriceText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        totalPriceText = digits
                        val newTotal = digits.toLongOrNull()
                        val currentPrice = unitPriceText.toLongOrNull()
                        if (newTotal != null && newTotal > 0L && currentPrice != null && currentPrice > 0L) {
                            val calculatedQty = roundKgValue(newTotal.toDouble() / currentPrice.toDouble())
                                .coerceAtLeast(0.01)
                            quantityText = formatKgForEditField(calculatedQty)
                        }
                        validationError = null
                    },
                    label = { Text("Total (Rp)") },
                    prefix = { Text("Rp ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearOnPress(
                            value = totalPriceText,
                            enabled = !isSaving,
                            onClear = {
                                totalPriceText = ""
                                validationError = null
                            },
                        )
                        .testTag("edit_sale_total_input"),
                )

                if (parsedQtyKg != null && parsedQtyKg > 0.0) {
                    val infoShape = fluentCardShape(defaultRadius = 12.dp, fluentRadius = 6.dp)
                    Surface(
                        shape = infoShape,
                        color = fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .fluentSurfaceBorder(infoShape),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Bahan baku ${formatKgDecimal(neededRawKg)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Tersedia ${formatKgDecimal(maxAvailableRawKg)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { input ->
                        if (input.length <= 200) noteText = input
                        validationError = null
                    },
                    label = { Text("Keterangan") },
                    placeholder = { Text("Isi keterangan manual...") },
                    singleLine = true,
                    shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                    colors = glassTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clearOnPress(
                            value = noteText,
                            enabled = !isSaving,
                            onClear = {
                                noteText = ""
                                validationError = null
                            },
                        )
                        .testTag("edit_sale_note_input"),
                )

                TransactionDateField(
                    selectedDayKey = effectiveSelectedDayKey,
                    todayKey = todayKey,
                    onSelectDayKey = { selectedDayKey = it },
                    enabled = !isSaving && !isPastRecordLocked,
                    allowPastDateTransactions = !lockPastDateTransactions,
                    testTag = "edit_sale_date_picker",
                )

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            }
        },
        confirmButton = {
            Tactile3dButton(
                onClick = {
                    if (isPastRecordLocked) return@Tactile3dButton
                    val qtyKg = parseDecimalKgInput(quantityText)
                    val unitPrice = unitPriceText.toLongOrNull()
                    val total = totalPriceText.toLongOrNull()
                    val rawNeeded = if (qtyKg != null && qtyKg > 0.0) {
                        roundKgValue(qtyKg * RAW_TO_FINISHED_RATIO)
                    } else {
                        0.0
                    }

                    validationError = when {
                        qtyKg == null || qtyKg < 0.01 || qtyKg > 10_000_000.0 ->
                            "Jumlah harus antara 0,01 – 10.000.000 kg."
                        unitPrice == null || unitPrice !in 0L..100_000_000_000L ->
                            "Harga tidak valid."
                        total == null || total !in 1L..100_000_000_000L ->
                            "Total harus lebih dari Rp 0."
                        rawNeeded > maxAvailableRawKg + 1e-6 ->
                            "Stok bahan baku tidak mencukupi (butuh ${formatKgValue(rawNeeded)} kg, tersedia ${formatKgValue(maxAvailableRawKg)} kg)."
                        else -> null
                    }

                    if (validationError == null && qtyKg != null && unitPrice != null && total != null) {
                        val targetCreatedAt = dayKeyToTransactionTimestamp(effectiveSelectedDayKey, sale.createdAt)
                        onConfirm(qtyKg, unitPrice, total, noteText.trim(), targetCreatedAt)
                    }
                },
                enabled = !isSaving && !isPastRecordLocked,
                tone = VividTone.ROYAL_BLUE,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier = Modifier.testTag("edit_sale_save_button"),
            ) {
                Text(
                    text = if (isSaving) "Menyimpan..." else "Simpan",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
            ) {
                Text("Batal")
            }
        },
    )
}

@Composable
fun ExpenseFormDialog(
    existingExpense: ExpenseRecord?,
    isSaving: Boolean,
    initialDayKey: CalendarDayKey = todayCalendarDayKey(),
    lockPastDateTransactions: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (title: String, amount: Long, note: String, transactionDate: Timestamp?) -> Unit,
) {
    val isEdit = existingExpense != null
    val todayKey = rememberCurrentDayKey()
    val resolvedInitialDay = remember(existingExpense?.id, initialDayKey, todayKey) {
        val candidate = existingExpense?.createdAt?.let { timestampToDayKey(it) } ?: initialDayKey
        if (candidate > todayKey) todayKey else candidate
    }
    val isPastRecordLocked = isEdit && lockPastDateTransactions && resolvedInitialDay < todayKey
    var selectedDayKey by rememberSaveable(
        existingExpense?.id,
        resolvedInitialDay.year,
        resolvedInitialDay.month0,
        resolvedInitialDay.day,
        stateSaver = CalendarDayKeySaver,
    ) {
        mutableStateOf(
            if (!isEdit && lockPastDateTransactions) todayKey else resolvedInitialDay
        )
    }
    val effectiveSelectedDayKey = when {
        isPastRecordLocked -> resolvedInitialDay
        lockPastDateTransactions -> todayKey
        else -> selectedDayKey
    }
    var titleText by rememberSaveable(existingExpense?.id) { mutableStateOf(existingExpense?.title.orEmpty()) }
    var amountText by rememberSaveable(existingExpense?.id) {
        mutableStateOf(existingExpense?.amount?.takeIf { it > 0L }?.toString().orEmpty())
    }
    var noteText by rememberSaveable(existingExpense?.id) { mutableStateOf(existingExpense?.note.orEmpty()) }
    var validationError by rememberSaveable(existingExpense?.id) { mutableStateOf<String?>(null) }

    val dialogShape = fluentDialogShape()
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        shape = dialogShape,
        tonalElevation = fluentDialogElevation(),
        containerColor = fluentDialogContainerColor(MaterialTheme.colorScheme.surfaceContainerHigh),
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fluentDialogBorderModifier(dialogShape),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Tactile3dIconTile(
                    tone = VividTone.CORAL,
                    size = 38.dp,
                    shape = RoundedCornerShape(12.dp),
                    elevation = 6.dp,
                    icon = Icons.Filled.Add,
                    iconSize = 18.dp,
                )
                Text(
                    text = if (isEdit) "Edit Pengeluaran" else "Tambah Pengeluaran",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalInsideOverlayWindow provides true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isPastRecordLocked) {
                        val lockBannerShape = fluentCardShape(defaultRadius = 12.dp, fluentRadius = 6.dp)
                        Surface(
                            shape = lockBannerShape,
                            color = fluentGlassAlpha(MaterialTheme.colorScheme.secondaryContainer, 0.68f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Pengeluaran pada tanggal lalu tidak dapat diubah karena dikunci di Pengaturan.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = titleText,
                        onValueChange = { input ->
                            if (input.length <= 100) titleText = input
                            validationError = null
                        },
                        label = { Text("Nama Pengeluaran *") },
                        placeholder = { Text("Contoh: Plastik, Listrik, Ongkos") },
                        singleLine = true,
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clearOnPress(
                                value = titleText,
                                enabled = !isSaving,
                                onClear = {
                                    titleText = ""
                                    validationError = null
                                },
                            )
                            .testTag("expense_title_input"),
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            amountText = input.filter { it.isDigit() }
                            validationError = null
                        },
                        label = { Text("Nominal (Rp) *") },
                        prefix = { Text("Rp ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clearOnPress(
                                value = amountText,
                                enabled = !isSaving,
                                onClear = {
                                    amountText = ""
                                    validationError = null
                                },
                            )
                            .testTag("expense_amount_input"),
                    )

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { input ->
                            if (input.length <= 250) noteText = input
                            validationError = null
                        },
                        label = { Text("Keterangan") },
                        placeholder = { Text("Catatan tambahan (opsional)") },
                        singleLine = true,
                        shape = fluentControlShape(defaultRadius = 12.dp, fluentRadius = 6.dp),
                        colors = glassTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clearOnPress(
                                value = noteText,
                                enabled = !isSaving,
                                onClear = {
                                    noteText = ""
                                    validationError = null
                                },
                            )
                            .testTag("expense_note_input"),
                    )

                    TransactionDateField(
                        selectedDayKey = effectiveSelectedDayKey,
                        todayKey = todayKey,
                        onSelectDayKey = { selectedDayKey = it },
                        enabled = !isSaving && !isPastRecordLocked,
                        allowPastDateTransactions = !lockPastDateTransactions,
                        testTag = "expense_date_picker",
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Tactile3dButton(
                onClick = {
                    if (isPastRecordLocked) return@Tactile3dButton
                    val cleanTitle = titleText.trim()
                    val parsedAmount = amountText.toLongOrNull()
                    validationError = when {
                        cleanTitle.isEmpty() -> "Nama pengeluaran wajib diisi."
                        parsedAmount == null || parsedAmount !in 1L..100_000_000_000L ->
                            "Nominal pengeluaran harus lebih dari Rp 0."
                        else -> null
                    }
                    if (validationError == null && parsedAmount != null) {
                        val targetTimestamp = if (existingExpense != null) {
                            dayKeyToTransactionTimestamp(effectiveSelectedDayKey, existingExpense.createdAt)
                        } else {
                            resolveWriteTimestamp(effectiveSelectedDayKey, todayKey)
                        }
                        onConfirm(cleanTitle, parsedAmount, noteText.trim(), targetTimestamp)
                    }
                },
                enabled = !isSaving && !isPastRecordLocked,
                tone = VividTone.CORAL,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                modifier = Modifier.testTag("expense_save_button"),
            ) {
                Text(
                    text = if (isSaving) "Menyimpan..." else "Simpan",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
            ) {
                Text("Batal")
            }
        },
    )
}

