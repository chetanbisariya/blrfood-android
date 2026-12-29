package com.blrfood.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.blrfood.app.model.NEIGHBORHOOD_FILTERS
import com.blrfood.app.model.PriceTier
import com.blrfood.app.model.SortOption
import com.blrfood.app.ui.BlrFoodUiState
import com.blrfood.app.ui.theme.LocalBlrPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    uiState: BlrFoodUiState,
    onDismiss: () -> Unit,
    onSelectArea: (String) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onSelectPriceTier: (PriceTier) -> Unit,
    onToggleVeg: () -> Unit,
    onToggleBar: () -> Unit,
    onToggleValet: () -> Unit,
    onToggleLateNight: () -> Unit,
    onToggleTopRated: () -> Unit,
    onToggleSaved: () -> Unit,
    onResetAll: () -> Unit
) {
    val palette = LocalBlrPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.bgSurface,
        contentColor = palette.textMain
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚡ Filter & Sort",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textMain
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close filters", tint = palette.textMain)
                }
            }

            HorizontalDivider(color = palette.borderLight)

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Neighborhoods
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "📍 NEIGHBORHOOD",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NEIGHBORHOOD_FILTERS.forEach { area ->
                            val selected = uiState.selectedArea == area.queryKey
                            SheetChoiceChip(
                                label = area.label,
                                selected = selected,
                                onClick = { onSelectArea(area.queryKey) }
                            )
                        }
                    }
                }

                // Sort By
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "⚡ SORT BY",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SortOption.entries.forEach { option ->
                            SheetChoiceChip(
                                label = option.label,
                                selected = uiState.selectedSort == option,
                                onClick = { onSelectSort(option) }
                            )
                        }
                    }
                }

                // Budget Range
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "💰 BUDGET RANGE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PriceTier.entries.forEach { tier ->
                            SheetChoiceChip(
                                label = tier.shortLabel,
                                selected = uiState.selectedPriceTier == tier,
                                onClick = { onSelectPriceTier(tier) }
                            )
                        }
                    }
                }

                // Features & Diet
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "✨ FEATURES & DIET",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textMuted
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetChoiceChip("🌱 Pure Veg Only", uiState.vegOnly, onToggleVeg)
                        SheetChoiceChip("🍺 Craft Beer & Bar", uiState.barOnly, onToggleBar)
                        SheetChoiceChip("🚗 Valet Parking", uiState.valetOnly, onToggleValet)
                        SheetChoiceChip("🌙 Open Late Night", uiState.lateNightOnly, onToggleLateNight)
                        SheetChoiceChip("⭐ 4.6★+ Top Rated", uiState.topRatedOnly, onToggleTopRated)
                        SheetChoiceChip("❤️ My Wishlist Only", uiState.savedOnly, onToggleSaved)
                    }
                }
            }

            HorizontalDivider(color = palette.borderLight)

            // Sticky Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onResetAll,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.borderCard)
                ) {
                    Text("Reset All", color = palette.textMain, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1.4f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.terracotta,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        "Show Spots (${uiState.filteredRestaurants.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalBlrPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) palette.terracottaSoft else palette.bgSubtle,
        border = BorderStroke(
            1.dp,
            if (selected) palette.terracotta else palette.borderLight
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) palette.terracotta else palette.textBody,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
        )
    }
}
