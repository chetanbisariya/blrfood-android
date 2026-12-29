package com.blrfood.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blrfood.app.model.RestaurantCategory
import com.blrfood.app.ui.BlrFoodUiState
import com.blrfood.app.ui.theme.LocalBlrPalette

@Composable
fun DiscoveryToolbar(
    uiState: BlrFoodUiState,
    onSearchChange: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onSelectCategory: (RestaurantCategory) -> Unit,
    onToggleVeg: () -> Unit,
    onToggleBar: () -> Unit,
    onToggleValet: () -> Unit,
    onToggleLateNight: () -> Unit,
    onToggleTopRated: () -> Unit,
    onToggleSaved: () -> Unit,
    onResetFilters: () -> Unit,
    onSwitchViewMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalBlrPalette.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Search Input + Filter Sheet Trigger
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        "Search dosas, breweries, areas...",
                        maxLines = 1,
                        fontSize = 14.sp,
                        color = palette.textMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = palette.textMuted
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = palette.textMuted
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedBorderColor = palette.terracotta,
                    unfocusedBorderColor = palette.borderCard,
                    focusedTextColor = palette.textMain,
                    unfocusedTextColor = palette.textMain
                )
            )

            Surface(
                onClick = onOpenFilters,
                shape = RoundedCornerShape(16.dp),
                color = if (uiState.activeFilterCount > 0) palette.terracottaSoft else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(
                    1.dp,
                    if (uiState.activeFilterCount > 0) palette.terracotta else palette.borderCard
                ),
                modifier = Modifier.height(54.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.Tune,
                        contentDescription = "Filters",
                        tint = if (uiState.activeFilterCount > 0) palette.terracotta else palette.textMain,
                        modifier = Modifier.size(20.dp)
                    )
                    if (uiState.activeFilterCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(palette.terracotta),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.activeFilterCount.toString(),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Chips with keys & contentType
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(
                items = RestaurantCategory.entries,
                key = { it.id },
                contentType = { "category_chip" }
            ) { cat ->
                val selected = uiState.selectedCategory == cat
                val count = uiState.categoryCounts[cat] ?: 0
                Surface(
                    onClick = { onSelectCategory(cat) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) palette.terracotta else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        1.dp,
                        if (selected) palette.terracotta else palette.borderCard
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = cat.emoji, fontSize = 14.sp)
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color.White else palette.textMain
                        )
                        Surface(
                            color = if (selected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else palette.textMuted,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Feature Toggles Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickFilterPill(
                label = "🌱 Pure Veg",
                active = uiState.vegOnly,
                activeBg = palette.vegBg,
                activeFg = palette.vegText,
                activeBorder = palette.vegBorder,
                onClick = onToggleVeg
            )
            QuickFilterPill(
                label = "🍺 Craft Beer & Bar",
                active = uiState.barOnly,
                activeBg = palette.barBg,
                activeFg = palette.barText,
                activeBorder = palette.barBorder,
                onClick = onToggleBar
            )
            QuickFilterPill(
                label = "🚗 Valet Parking",
                active = uiState.valetOnly,
                activeBg = palette.terracottaSoft,
                activeFg = palette.terracotta,
                activeBorder = palette.terracotta,
                onClick = onToggleValet
            )
            QuickFilterPill(
                label = "🌙 Late Night",
                active = uiState.lateNightOnly,
                activeBg = palette.amberSoft,
                activeFg = palette.ratingText,
                activeBorder = palette.amber,
                onClick = onToggleLateNight
            )
            QuickFilterPill(
                label = "⭐ 4.6★+ Top Rated",
                active = uiState.topRatedOnly,
                activeBg = palette.amberSoft,
                activeFg = palette.ratingText,
                activeBorder = palette.amber,
                onClick = onToggleTopRated
            )
            QuickFilterPill(
                label = "❤️ Wishlist (${uiState.wishlistIds.size})",
                active = uiState.savedOnly,
                activeBg = Color(0xFFFFE4E6),
                activeFg = Color(0xFF9F1239),
                activeBorder = Color(0xFFFB7185),
                onClick = onToggleSaved
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Results Count Strip + Grid/Map Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Showing ${uiState.filteredRestaurants.size} of ${uiState.allRestaurants.size} spots",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                    color = palette.textMain
                )
                if (uiState.activeFilterCount > 0 || uiState.searchQuery.isNotBlank()) {
                    TextButton(
                        onClick = onResetFilters,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "Reset all filters",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.terracotta
                        )
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.borderLight)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    ViewSwitchChip(
                        icon = Icons.Rounded.GridView,
                        label = "List",
                        selected = !uiState.isMapMode,
                        onClick = { onSwitchViewMode(false) }
                    )
                    ViewSwitchChip(
                        icon = Icons.Rounded.Map,
                        label = "Map",
                        selected = uiState.isMapMode,
                        onClick = { onSwitchViewMode(true) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

@Composable
private fun QuickFilterPill(
    label: String,
    active: Boolean,
    activeBg: Color,
    activeFg: Color,
    activeBorder: Color,
    onClick: () -> Unit
) {
    val palette = LocalBlrPalette.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (active) activeBg else MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, if (active) activeBorder else palette.borderLight)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) activeFg else palette.textBody,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun ViewSwitchChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalBlrPalette.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) palette.terracotta else palette.textMuted,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) palette.textMain else palette.textMuted
        )
    }
}
