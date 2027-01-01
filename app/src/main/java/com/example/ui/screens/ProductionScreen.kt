package com.example.ui.screens

import androidx.compose.foundation.clickable
import com.example.ui.theme.Tactile3dButton
import com.example.ui.theme.Tactile3dIconTile
import com.example.ui.theme.Tactile3dPillBadge
import com.example.ui.theme.VividTone
import com.example.ui.theme.fluentCardBorder
import com.example.ui.theme.fluentCardContainerColor
import com.example.ui.theme.fluentCardShape
import com.example.ui.theme.fluentControlShape
import com.example.ui.theme.fluentGlassAlpha
import com.example.ui.theme.glassBlur
import com.example.ui.theme.isDarkAppTheme
import com.example.ui.theme.tactile3dHeroSurface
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StockItem
import com.example.data.UiState
import com.example.data.calculateFinishedStockKgExact
import com.example.data.calculateRawTotalKg
import com.example.ui.components.ProductionSheet
import com.example.ui.components.formatKgDecimal
import com.example.ui.components.formatKgValue
import com.example.ui.components.formatRupiah

@Composable
fun ProductionScreen(
    itemsState: UiState<List<StockItem>>,
    isSaving: Boolean,
    sackWeightKg: Int = 25,
    onSaveFinishedGood: (name: String, price: Long, onComplete: () -> Unit) -> Unit,
    onOpenItemDetail: (StockItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showInputSheet by rememberSaveable { mutableStateOf(false) }

    when (itemsState) {
        is UiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = itemsState.message,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
        is UiState.Success -> {
            val allItems = itemsState.data
            val finishedItems = remember(allItems) {
                allItems.filter { it.isFinishedGood }
            }
            val totalRawKg = remember(allItems, sackWeightKg) {
                calculateRawTotalKg(allItems, sackWeightKg)
            }
            val calculatedFinishedKg = remember(totalRawKg) {
                calculateFinishedStockKgExact(totalRawKg)
            }

            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Bahan Jadi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.testTag("production_header_card"),
                        )
                        if (finishedItems.isNotEmpty()) {
                            val badgeShape = fluentControlShape(defaultRadius = 10.dp, fluentRadius = 4.dp)
                            Tactile3dPillBadge(
                                tone = VividTone.VIOLET,
                                shape = badgeShape,
                            ) {
                                Text(
                                    text = "${finishedItems.size} item",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                item {
                    val calcShape = fluentCardShape(defaultRadius = 20.dp, fluentRadius = 8.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .tactile3dHeroSurface(
                                tone = VividTone.INDIGO,
                                shape = calcShape,
                                elevation = 10.dp,
                            )
                            .testTag("production_calculated_stock_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Tactile3dIconTile(
                                tone = VividTone.AMBER,
                                size = 44.dp,
                                shape = RoundedCornerShape(13.dp),
                                elevation = 6.dp,
                                iconRes = R.drawable.ic_flat_production,
                                iconSize = 24.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = "Estimasi Stok Bahan Jadi",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Dari ${formatKgValue(totalRawKg)} kg bahan baku (0,8 kg → 1 kg)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                )
                            }
                            Tactile3dPillBadge(
                                tone = if (totalRawKg > 1e-6) VividTone.EMERALD else VividTone.CORAL,
                                shape = fluentControlShape(defaultRadius = 12.dp),
                            ) {
                                Text(
                                    text = formatKgDecimal(calculatedFinishedKg),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                if (finishedItems.isEmpty()) {
                    item {
                        val emptyCardShape = fluentCardShape(defaultRadius = 22.dp, fluentRadius = 8.dp)
                        Card(
                            shape = emptyCardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            border = fluentCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassBlur(shape = emptyCardShape),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Tactile3dIconTile(
                                    tone = VividTone.VIOLET,
                                    size = 64.dp,
                                    shape = CircleShape,
                                    elevation = 10.dp,
                                    iconRes = R.drawable.ic_flat_production,
                                    iconSize = 34.dp,
                                )
                                Text(
                                    text = "Belum Ada Bahan Jadi",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = "Tekan tombol di bawah untuk membuka form input bahan jadi.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Tactile3dButton(
                                    onClick = { showInputSheet = true },
                                    tone = VividTone.EMERALD,
                                    shape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("add_finished_good_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Tambah Bahan Jadi",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Tactile3dButton(
                            onClick = { showInputSheet = true },
                            tone = VividTone.EMERALD,
                            shape = fluentControlShape(defaultRadius = 14.dp, fluentRadius = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_finished_good_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Tambah Bahan Jadi",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Daftar Bahan Jadi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                        )
                    }

                    items(finishedItems, key = { it.id }) { item ->
                        val itemCardShape = fluentCardShape(defaultRadius = 18.dp, fluentRadius = 8.dp)
                        Card(
                            shape = itemCardShape,
                            colors = CardDefaults.cardColors(
                                containerColor = fluentCardContainerColor(MaterialTheme.colorScheme.surfaceContainerLow),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            border = fluentCardBorder(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassBlur(shape = itemCardShape)
                                .clickable { onOpenItemDetail(item) },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Tactile3dIconTile(
                                    tone = VividTone.TEAL,
                                    size = 42.dp,
                                    shape = RoundedCornerShape(13.dp),
                                    elevation = 5.dp,
                                    iconRes = R.drawable.ic_flat_production,
                                    iconSize = 24.dp,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Stok: ${formatKgDecimal(calculatedFinishedKg)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (totalRawKg > 1e-6) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        },
                                    )
                                }
                                Tactile3dPillBadge(
                                    tone = VividTone.ROYAL_BLUE,
                                    shape = fluentControlShape(defaultRadius = 10.dp),
                                ) {
                                    Text(
                                        text = formatRupiah(item.price),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInputSheet) {
        ProductionSheet(
            isSaving = isSaving,
            onDismiss = {
                if (!isSaving) showInputSheet = false
            },
            onConfirm = { name, price ->
                onSaveFinishedGood(name, price) {
                    showInputSheet = false
                }
            },
        )
    }
}
