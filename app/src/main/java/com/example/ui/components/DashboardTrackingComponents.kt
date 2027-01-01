package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SalesFinancialSummary
import com.example.data.roundKgValue
import com.example.ui.screens.CalendarDayBucket
import com.example.ui.screens.CalendarDayKey
import com.example.ui.screens.DayStockItemSnapshot
import com.example.ui.screens.DayStockSummary
import com.example.ui.screens.formatDayShortName
import com.example.ui.screens.formatFullIndonesianDate
import com.example.ui.screens.formatMonthShortLabel
import com.example.ui.screens.formatRelativeDayLabel
import com.example.ui.screens.formatTodayShortDate
import com.example.ui.screens.shiftCalendarDay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.Tactile3dIconTile
import com.example.ui.theme.Tactile3dPillBadge
import com.example.ui.theme.VividTone
import com.example.ui.theme.fluentCardBorder
import com.example.ui.theme.fluentCardContainerColor
import com.example.ui.theme.fluentCardShape
import com.example.ui.theme.fluentControlShape
import com.example.ui.theme.fluentGlassAlpha
import com.example.ui.theme.fluentHairlineDividerColor
import com.example.ui.theme.fluentSurfaceBorder
import com.example.ui.theme.glassBlur
import com.example.ui.theme.isDarkAppTheme
import com.example.ui.theme.tactile3dHeroSurface
import com.example.ui.theme.tactile3dSurface
import com.example.ui.theme.vividPaletteFor
import kotlin.math.abs

@Composable
fun DashboardDaySummaryCard(
    selectedDayKey: CalendarDayKey,
    todayKey: CalendarDayKey,
    daySummary: SalesFinancialSummary,
    salesCount: Int,
    modifier: Modifier = Modifier,
) {
    val isPast = selectedDayKey < todayKey
    val isSurplus = daySummary.profit >= 0L

    val isDark = isDarkAppTheme()
    val summaryCardShape = fluentCardShape(defaultRadius = 22.dp, fluentRadius = 8.dp)
    Card(
        shape = summaryCardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isPast && !isDark) {
                fluentGlassAlpha(MaterialTheme.colorScheme.secondaryContainer, 0.34f)
            } else {
                fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow)
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = if (isPast) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
        } else {
            fluentCardBorder()
        },
        modifier = modifier
            .fillMaxWidth()
            .glassBlur(shape = summaryCardShape)
            .testTag("dashboard_today_summary_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Ringkasan ${formatRelativeDayLabel(selectedDayKey, todayKey)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatFullIndonesianDate(selectedDayKey),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Tactile3dPillBadge(
                    tone = if (isSurplus) VividTone.EMERALD else VividTone.CORAL,
                    shape = fluentControlShape(defaultRadius = 10.dp, fluentRadius = 6.dp),
                ) {
                    Text(
                        text = if (isSurplus) "Surplus" else "Defisit",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            SummaryMetricTile(
                label = "Penjualan",
                value = formatRupiah(daySummary.totalRevenue),
                subtitle = "$salesCount transaksi • ${formatKgDecimal(daySummary.totalSoldKg)}",
                valueColor = if (isDark) vividPaletteFor(VividTone.OCEAN).top else vividPaletteFor(VividTone.ROYAL_BLUE).mid,
                valueStyle = MaterialTheme.typography.headlineSmall,
                tone = VividTone.ROYAL_BLUE,
                icon = Icons.Filled.PointOfSale,
            )

            if (daySummary.rawMaterialUsages.isEmpty()) {
                SummaryMetricTile(
                    label = "Modal Bahan Baku",
                    value = formatRupiah(0L),
                    subtitle = "Belum ada bahan baku terpakai",
                    valueColor = if (isDark) vividPaletteFor(VividTone.AMBER).top else vividPaletteFor(VividTone.AMBER).bottom,
                    valueStyle = MaterialTheme.typography.headlineSmall,
                    tone = VividTone.AMBER,
                    icon = Icons.Filled.ShoppingBag,
                )
            } else {
                daySummary.rawMaterialUsages.forEach { usage ->
                    val usageSubtitle = when {
                        usage.usedSacks > 0L && usage.remainingKg > 1e-6 ->
                            "${usage.usedSacks} sak ${formatKgDecimal(usage.remainingKg)} • ${formatKgDecimal(usage.totalUsedKg)}"
                        usage.usedSacks > 0L ->
                            "${usage.usedSacks} sak • ${formatKgDecimal(usage.totalUsedKg)}"
                        else ->
                            "${formatKgDecimal(usage.totalUsedKg)} terpakai"
                    }
                    SummaryMetricTile(
                        label = "Modal ${usage.itemName}",
                        value = formatRupiah(usage.estimatedCostRupiah),
                        subtitle = usageSubtitle,
                        valueColor = if (isDark) vividPaletteFor(VividTone.AMBER).top else vividPaletteFor(VividTone.AMBER).bottom,
                        valueStyle = MaterialTheme.typography.headlineSmall,
                        tone = VividTone.AMBER,
                        icon = Icons.Filled.ShoppingBag,
                    )
                }
            }

            val totalExpenseSubtitle = when {
                daySummary.rawMaterialCostTotal > 0L && daySummary.manualExpenseTotal > 0L ->
                    "Modal ${formatRupiah(daySummary.rawMaterialCostTotal)} + Biaya ${formatRupiah(daySummary.manualExpenseTotal)}"
                daySummary.rawMaterialCostTotal > 0L ->
                    "Modal bahan baku ${formatRupiah(daySummary.rawMaterialCostTotal)}"
                daySummary.manualExpenseTotal > 0L ->
                    "Biaya operasional ${formatRupiah(daySummary.manualExpenseTotal)}"
                else -> "Modal bahan baku + biaya harian"
            }

            SummaryMetricTile(
                label = "Total Pengeluaran",
                value = formatRupiah(daySummary.totalExpenses),
                subtitle = totalExpenseSubtitle,
                valueColor = if (isDark) vividPaletteFor(VividTone.CORAL).top else vividPaletteFor(VividTone.CORAL).mid,
                valueStyle = MaterialTheme.typography.headlineSmall,
                tone = VividTone.CORAL,
                icon = Icons.Filled.AccountBalanceWallet,
                modifier = Modifier.testTag("dashboard_summary_total_expenses_tile"),
            )

            val profitSubtitle = when {
                daySummary.manualExpenseTotal > 0L && isSurplus ->
                    "Surplus • Biaya ${formatRupiah(daySummary.manualExpenseTotal)}"
                daySummary.manualExpenseTotal > 0L ->
                    "Defisit • Biaya ${formatRupiah(daySummary.manualExpenseTotal)}"
                isSurplus -> "Surplus bersih harian"
                else -> "Defisit harian"
            }

            SummaryMetricTile(
                label = "Laba Bersih",
                value = formatRupiah(daySummary.profit),
                subtitle = profitSubtitle,
                valueColor = if (isSurplus) {
                    if (isDark) vividPaletteFor(VividTone.EMERALD).top else vividPaletteFor(VividTone.EMERALD).bottom
                } else {
                    if (isDark) vividPaletteFor(VividTone.CORAL).top else vividPaletteFor(VividTone.CORAL).mid
                },
                valueStyle = MaterialTheme.typography.headlineMedium,
                tone = if (isSurplus) VividTone.EMERALD else VividTone.CORAL,
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                containerColor = when {
                    isDark -> fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainerHigh, 0.62f)
                    isSurplus -> fluentGlassAlpha(MaterialTheme.colorScheme.tertiaryContainer, 0.40f)
                    else -> fluentGlassAlpha(MaterialTheme.colorScheme.errorContainer, 0.40f)
                },
            )
        }
    }
}

@Composable
fun DashboardDateTrackerCard(
    selectedDayKey: CalendarDayKey,
    todayKey: CalendarDayKey,
    dayBuckets: Map<CalendarDayKey, CalendarDayBucket>,
    onSelectDayKey: (CalendarDayKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val isPast = selectedDayKey < todayKey

    val windowEndDay = remember(selectedDayKey, todayKey) {
        val candidateEnd = shiftCalendarDay(selectedDayKey, 2)
        if (candidateEnd > todayKey) todayKey else candidateEnd
    }
    val trackingStripDays = remember(windowEndDay) {
        (-6..0).map { offset -> shiftCalendarDay(windowEndDay, offset) }
    }

    val stripScrollState = rememberScrollState()
    LaunchedEffect(selectedDayKey, trackingStripDays, stripScrollState.maxValue) {
        if (stripScrollState.maxValue > 0 && trackingStripDays.size > 1) {
            val idx = trackingStripDays.indexOf(selectedDayKey).coerceAtLeast(0)
            val target = (stripScrollState.maxValue * idx) / (trackingStripDays.size - 1)
            stripScrollState.scrollTo(target)
        }
    }

    val isDark = isDarkAppTheme()
    val trackerCardShape = fluentCardShape(defaultRadius = 22.dp, fluentRadius = 8.dp)
    Card(
        shape = trackerCardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isPast && !isDark) {
                fluentGlassAlpha(MaterialTheme.colorScheme.secondaryContainer, 0.34f)
            } else {
                fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow)
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = if (isPast) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
        } else {
            fluentCardBorder()
        },
        modifier = modifier
            .glassBlur(shape = trackerCardShape)
            .testTag("dashboard_date_tracker_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Vertical Date Navigator (^ / Tanggal / v)
            val navigatorShape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp)
            Surface(
                shape = navigatorShape,
                color = fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainer, 0.52f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .glassBlur(shape = navigatorShape),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconButton(
                        onClick = { onSelectDayKey(shiftCalendarDay(selectedDayKey, -1)) },
                        modifier = Modifier.testTag("dashboard_tracker_prev_day"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowUp,
                            contentDescription = "Tanggal sebelumnya",
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(fluentControlShape(defaultRadius = 10.dp, fluentRadius = 6.dp))
                            .clickable(
                                onClick = { showDatePicker = true },
                                role = Role.Button,
                                onClickLabel = "Pilih tanggal di kalender",
                            )
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("dashboard_tracker_pick_date"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Pilih tanggal di kalender",
                            tint = if (isPast) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${selectedDayKey.day} ${formatMonthShortLabel(selectedDayKey.month0)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = {
                            val next = shiftCalendarDay(selectedDayKey, 1)
                            onSelectDayKey(if (next > todayKey) todayKey else next)
                        },
                        enabled = selectedDayKey < todayKey,
                        modifier = Modifier.testTag("dashboard_tracker_next_day"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Tanggal berikutnya",
                        )
                    }
                }
            }

            HorizontalDivider(color = fluentHairlineDividerColor())

            // 7-Day Vertical Date Tracking Strip
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(stripScrollState)
                    .testTag("dashboard_tracker_week_strip"),
            ) {
                trackingStripDays.forEach { dayKey ->
                    val isSelected = dayKey == selectedDayKey
                    val isCurrentToday = dayKey == todayKey
                    val bucket = dayBuckets[dayKey]
                    val hasSales = (bucket?.salesCount ?: 0) > 0
                    val hasMovements = (bucket?.movementCount ?: 0) > 0
                    val hasExpenses = (bucket?.expenseCount ?: 0) > 0

                    val containerColor = when {
                        isSelected && isDark -> fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainerHigh, 0.78f)
                        isSelected -> fluentGlassAlpha(MaterialTheme.colorScheme.primary, 0.88f)
                        isCurrentToday && isDark -> fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainerHigh, 0.62f)
                        isCurrentToday -> fluentGlassAlpha(MaterialTheme.colorScheme.primaryContainer, 0.58f)
                        else -> fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainer, 0.52f)
                    }
                    val dayPillShape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp)
                    val selectedPalette = vividPaletteFor(VividTone.PRIMARY)
                    val contentColor = when {
                        isSelected -> selectedPalette.onAccent
                        isCurrentToday && isDark -> MaterialTheme.colorScheme.primary
                        isCurrentToday -> MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Surface(
                        shape = dayPillShape,
                        color = if (isSelected) Color.Transparent else containerColor,
                        border = if (isSelected) {
                            null
                        } else if (isCurrentToday) {
                            BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            fluentCardBorder(selected = false)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.tactile3dHeroSurface(
                                        tone = VividTone.PRIMARY,
                                        shape = dayPillShape,
                                        elevation = 6.dp,
                                    )
                                } else {
                                    Modifier.tactile3dSurface(
                                        shape = dayPillShape,
                                        baseColor = containerColor,
                                        elevation = 3.dp,
                                    )
                                }
                            )
                            .clickable { onSelectDayKey(dayKey) }
                            .testTag("dashboard_strip_day_${dayKey.year}_${dayKey.month0 + 1}_${dayKey.day}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = formatDayShortName(dayKey),
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = if (isSelected) 0.92f else 0.78f),
                                maxLines = 1,
                            )
                            Text(
                                text = dayKey.day.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = contentColor,
                                maxLines = 1,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.height(5.dp),
                            ) {
                                if (hasSales) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) selectedPalette.onAccent
                                                else vividPaletteFor(VividTone.ROYAL_BLUE).mid
                                            ),
                                    )
                                }
                                if (hasMovements) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) selectedPalette.onAccent.copy(alpha = 0.85f)
                                                else vividPaletteFor(VividTone.EMERALD).mid
                                            ),
                                    )
                                }
                                if (hasExpenses) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isSelected) selectedPalette.onAccent.copy(alpha = 0.75f)
                                                else vividPaletteFor(VividTone.CORAL).mid
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        PastDatePickerDialog(
            initialDayKey = selectedDayKey,
            todayKey = todayKey,
            onDismiss = { showDatePicker = false },
            onConfirm = { picked ->
                onSelectDayKey(picked)
                showDatePicker = false
            },
        )
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    valueStyle: TextStyle,
    modifier: Modifier = Modifier,
    tone: VividTone = VividTone.PRIMARY,
    icon: ImageVector? = null,
    containerColor: Color = fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainer, 0.56f),
) {
    val cellShape = fluentCardShape(defaultRadius = 16.dp, fluentRadius = 6.dp)
    val palette = vividPaletteFor(tone)
    Surface(
        shape = cellShape,
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .tactile3dSurface(
                shape = cellShape,
                baseColor = containerColor,
                elevation = 4.dp,
                accentGlow = palette.glow.copy(alpha = 0.25f),
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.verticalGradient(listOf(palette.top, palette.mid, palette.bottom))),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = value,
                    style = valueStyle,
                    fontWeight = FontWeight.Bold,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (icon != null) {
                Tactile3dIconTile(
                    tone = tone,
                    size = 34.dp,
                    shape = RoundedCornerShape(10.dp),
                    elevation = 4.dp,
                    icon = icon,
                    iconSize = 18.dp,
                )
            }
        }
    }
}

@Composable
fun DayStockBreakdownCard(
    daySummary: DayStockSummary,
    todayKey: CalendarDayKey,
    useSackUnit: Boolean,
    sackWeightKg: Int,
    onItemClick: ((DayStockItemSnapshot) -> Unit)? = null,
    onOpenCatalog: (() -> Unit)? = null,
    onAddNewItem: (() -> Unit)? = null,
    testTagPrefix: String = "day_stock",
    modifier: Modifier = Modifier,
) {
    val isPast = daySummary.dayKey < todayKey
    val sortedItems = remember(daySummary.items) {
        daySummary.items
            .filter { it.existedOnDay }
            .sortedWith(
                compareBy<DayStockItemSnapshot> { it.item.isFinishedGood }
                    .thenBy { it.item.name.lowercase() }
            )
    }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val visibleItems = if (expanded || sortedItems.size <= 5) {
        sortedItems
    } else {
        sortedItems.take(5)
    }
    val hasRawItems = sortedItems.any { !it.item.isFinishedGood }

    val isDark = isDarkAppTheme()
    val cardShape = fluentCardShape(defaultRadius = 22.dp, fluentRadius = 8.dp)
    Card(
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isPast && !isDark) {
                fluentGlassAlpha(MaterialTheme.colorScheme.secondaryContainer, 0.34f)
            } else {
                fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow)
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = if (isPast) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
        } else {
            fluentCardBorder()
        },
        modifier = modifier
            .fillMaxWidth()
            .glassBlur(shape = cardShape)
            .testTag("${testTagPrefix}_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Stok Barang • ${formatRelativeDayLabel(daySummary.dayKey, todayKey)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Posisi akhir ${formatFullIndonesianDate(daySummary.dayKey)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                val badgeText = if (hasRawItems) {
                    "${formatCompactNumber(daySummary.rawTotalSacks)} sak • ${formatKgDecimal(daySummary.rawTotalKg)}"
                } else {
                    "${sortedItems.size} barang"
                }
                Tactile3dPillBadge(
                    tone = if (isPast) VividTone.AMBER else VividTone.OCEAN,
                    shape = fluentControlShape(defaultRadius = 10.dp, fluentRadius = 6.dp),
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            if (sortedItems.isEmpty()) {
                Text(
                    text = "Belum ada barang yang tercatat pada ${formatTodayShortDate(daySummary.dayKey)}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val rowShape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleItems.forEach { snapshot ->
                        val item = snapshot.item
                        val deltaKg = roundKgValue(snapshot.dayNetDeltaKg)
                        val deltaLabel = when {
                            snapshot.dayMovementCount == 0 -> null
                            abs(deltaKg) < 1e-6 && snapshot.dayNetDeltaSacks == 0L ->
                                "${snapshot.dayMovementCount} mutasi"
                            !item.isFinishedGood && useSackUnit &&
                                abs(deltaKg) >= sackWeightKg &&
                                abs(deltaKg % sackWeightKg) < 1e-6 -> {
                                val sign = if (deltaKg > 0) "+" else "-"
                                "$sign${abs(deltaKg / sackWeightKg).toLong()} sak"
                            }
                            else -> {
                                val sign = if (deltaKg > 0) "+" else "-"
                                "$sign${formatKgDecimal(abs(deltaKg))}"
                            }
                        }
                        val deltaColor = when {
                            deltaKg > 1e-6 -> MaterialTheme.colorScheme.tertiary
                            deltaKg < -1e-6 -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        val primaryQtyText = if (item.isFinishedGood) {
                            formatKgDecimal(daySummary.finishedStockKgExact)
                        } else {
                            formatStockDisplay(item.quantity, item.extraKg, useSackUnit)
                        }
                        val secondaryQtyText = if (item.isFinishedGood) {
                            "Bahan jadi • rasio 0,8:1"
                        } else {
                            formatTotalWeightKg(item.quantity, sackWeightKg, item.extraKg)
                        }

                        val rowBg = fluentGlassAlpha(MaterialTheme.colorScheme.surfaceContainer, 0.56f)
                        Surface(
                            shape = rowShape,
                            color = rowBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactile3dSurface(shape = rowShape, baseColor = rowBg, elevation = 3.dp)
                                .then(
                                    if (onItemClick != null) {
                                        Modifier
                                            .clip(rowShape)
                                            .clickable { onItemClick(snapshot) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .testTag("${testTagPrefix}_item_${item.id}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Tactile3dIconTile(
                                    tone = if (item.isFinishedGood) VividTone.EMERALD else VividTone.INDIGO,
                                    size = 34.dp,
                                    shape = RoundedCornerShape(10.dp),
                                    elevation = 4.dp,
                                    icon = Icons.Filled.Inventory2,
                                    iconSize = 18.dp,
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (item.isFinishedGood) {
                                                "Bahan Jadi"
                                            } else if (item.sku.isNotBlank()) {
                                                item.sku
                                            } else {
                                                "Bahan Baku"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (deltaLabel != null) {
                                            Text(
                                                text = "• $deltaLabel",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = deltaColor,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = primaryQtyText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = secondaryQtyText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                if (sortedItems.size > 5 || onOpenCatalog != null || onAddNewItem != null) {
                    HorizontalDivider(color = fluentHairlineDividerColor())
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (sortedItems.size > 5) {
                            TextButton(
                                onClick = { expanded = !expanded },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("${testTagPrefix}_toggle_all_button"),
                            ) {
                                Text(
                                    if (expanded) {
                                        "Ringkas"
                                    } else {
                                        "Lihat Semua (${sortedItems.size})"
                                    }
                                )
                            }
                        } else if (onAddNewItem != null) {
                            TextButton(
                                onClick = onAddNewItem,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("${testTagPrefix}_add_item_button"),
                            ) {
                                Text("Tambah Barang")
                            }
                        } else {
                            Spacer(Modifier.width(1.dp))
                        }

                        if (onOpenCatalog != null) {
                            TextButton(
                                onClick = onOpenCatalog,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("${testTagPrefix}_open_catalog_button"),
                            ) {
                                Text("Buka Daftar Barang")
                            }
                        }
                    }
                }
            }
        }
    }
}
