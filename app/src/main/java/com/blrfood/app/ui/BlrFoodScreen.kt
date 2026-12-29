package com.blrfood.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blrfood.app.model.Restaurant
import com.blrfood.app.model.computeLiveStatus
import com.blrfood.app.ui.components.DetailSheet
import com.blrfood.app.ui.components.DiscoveryToolbar
import com.blrfood.app.ui.components.FilterBottomSheet
import com.blrfood.app.ui.components.HeroHeaderSection
import com.blrfood.app.ui.components.InteractiveBengaluruMap
import com.blrfood.app.ui.components.RestaurantCard
import com.blrfood.app.ui.components.RouletteDialog
import com.blrfood.app.ui.components.ShareTrailSheet
import com.blrfood.app.ui.components.WishlistSheet
import com.blrfood.app.ui.theme.LocalBlrPalette
import com.blrfood.app.util.StoryCardGenerator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlrFoodScreen(
    uiState: BlrFoodUiState,
    isDarkTheme: Boolean,
    viewModel: BlrFoodViewModel
) {
    val palette = LocalBlrPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    var predictiveBackProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeToast()
    }

    PredictiveBackHandler(enabled = uiState.isMapMode) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                predictiveBackProgress = backEvent.progress
            }
            predictiveBackProgress = 0f
            viewModel.switchViewMode(false)
        } catch (_: CancellationException) {
            predictiveBackProgress = 0f
        }
    }

    val viewModeKey = when {
        uiState.isLoading -> 0
        uiState.isMapMode -> 1
        else -> 2
    }

    Scaffold(
        containerColor = palette.bgBody,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.96f),
                    titleContentColor = palette.textMain
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.clickable {
                            viewModel.switchViewMode(false)
                            scope.launch { listState.animateScrollToItem(0) }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.terracotta),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🍛", fontSize = 20.sp)
                        }
                        Column {
                            Text(
                                text = "BLRfood",
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                color = palette.textMain
                            )
                            Text(
                                text = "blrfood.com • Bengaluru Guide",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleDarkMode(isDarkTheme) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle Dark or Light Theme",
                            tint = palette.textMain
                        )
                    }

                    IconButton(
                        onClick = { viewModel.setWishlistSheetOpen(true) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.wishlistIds.isNotEmpty()) {
                                    Badge(containerColor = palette.terracotta, contentColor = Color.White) {
                                        Text(uiState.wishlistIds.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Open Wishlist",
                                tint = if (uiState.wishlistIds.isNotEmpty()) Color(0xFFE11D48) else palette.textMain
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.openRoulette() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = "Surprise Me Roulette",
                            tint = palette.terracotta
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = palette.textMain,
                tonalElevation = 2.dp
            ) {
                val navItemColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = palette.terracotta,
                    selectedTextColor = palette.terracotta,
                    indicatorColor = palette.terracottaSoft,
                    unselectedIconColor = palette.textMuted,
                    unselectedTextColor = palette.textMuted
                )

                NavigationBarItem(
                    selected = uiState.activeTab == BottomNavTab.HOME,
                    onClick = {
                        viewModel.selectBottomTab(BottomNavTab.HOME)
                        scope.launch { listState.animateScrollToItem(0) }
                    },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                    label = { Text("Home", maxLines = 1) },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = uiState.activeTab == BottomNavTab.SEARCH,
                    onClick = { viewModel.selectBottomTab(BottomNavTab.SEARCH) },
                    icon = { Icon(Icons.Rounded.Search, contentDescription = "Filters") },
                    label = { Text("Filters", maxLines = 1) },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = uiState.activeTab == BottomNavTab.MAP,
                    onClick = { viewModel.selectBottomTab(BottomNavTab.MAP) },
                    icon = { Icon(Icons.Rounded.Map, contentDescription = "Map") },
                    label = { Text("Map", maxLines = 1) },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = uiState.activeTab == BottomNavTab.WISHLIST,
                    onClick = { viewModel.selectBottomTab(BottomNavTab.WISHLIST) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.wishlistIds.isNotEmpty()) {
                                    Badge(containerColor = palette.terracotta, contentColor = Color.White) {
                                        Text(uiState.wishlistIds.size.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = "Wishlist")
                        }
                    },
                    label = { Text("Wishlist", maxLines = 1) },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = uiState.activeTab == BottomNavTab.SURPRISE,
                    onClick = { viewModel.selectBottomTab(BottomNavTab.SURPRISE) },
                    icon = { Icon(Icons.Rounded.Casino, contentDescription = "Surprise") },
                    label = { Text("Surprise", maxLines = 1) },
                    colors = navItemColors
                )
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = viewModeKey,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(180))
            },
            label = "main_view_mode"
        ) { targetMode ->
            when (targetMode) {
                0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.terracotta)
                    }
                }
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                            .imePadding()
                            .graphicsLayer {
                                val scale = 1f - (predictiveBackProgress * 0.06f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (predictiveBackProgress * 0.25f)
                            }
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        DiscoveryToolbar(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onOpenFilters = { viewModel.setFilterSheetOpen(true) },
                            onSelectCategory = viewModel::selectCategory,
                            onToggleVeg = viewModel::toggleVegOnly,
                            onToggleBar = viewModel::toggleBarOnly,
                            onToggleValet = viewModel::toggleValetOnly,
                            onToggleLateNight = viewModel::toggleLateNightOnly,
                            onToggleTopRated = viewModel::toggleTopRatedOnly,
                            onToggleSaved = viewModel::toggleSavedOnly,
                            onResetFilters = viewModel::resetAllFilters,
                            onSwitchViewMode = viewModel::switchViewMode
                        )
                        InteractiveBengaluruMap(
                            restaurants = uiState.filteredRestaurants,
                            liveStatusById = uiState.liveStatusById,
                            selectedRestaurant = uiState.focusedMapRestaurant,
                            flyToTrigger = uiState.mapFlyToTrigger,
                            onSelectRestaurant = viewModel::selectMapPin,
                            onOpenDetails = viewModel::openDetailModal,
                            onOpenDirections = { openGoogleMaps(context, it) },
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = 12.dp)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .consumeWindowInsets(innerPadding)
                            .imePadding(),
                        contentPadding = PaddingValues(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding() + 20.dp
                        )
                    ) {
                        item(key = "hero", contentType = "hero") {
                            HeroHeaderSection(
                                totalCount = uiState.allRestaurants.size,
                                onExploreClick = {
                                    scope.launch { listState.animateScrollToItem(1) }
                                },
                                onOpenMapClick = { viewModel.switchViewMode(true) },
                                onShareTrailClick = { viewModel.setShareDialogOpen(true) }
                            )
                        }

                        item(key = "toolbar", contentType = "toolbar") {
                            DiscoveryToolbar(
                                uiState = uiState,
                                onSearchChange = viewModel::updateSearchQuery,
                                onOpenFilters = { viewModel.setFilterSheetOpen(true) },
                                onSelectCategory = viewModel::selectCategory,
                                onToggleVeg = viewModel::toggleVegOnly,
                                onToggleBar = viewModel::toggleBarOnly,
                                onToggleValet = viewModel::toggleValetOnly,
                                onToggleLateNight = viewModel::toggleLateNightOnly,
                                onToggleTopRated = viewModel::toggleTopRatedOnly,
                                onToggleSaved = viewModel::toggleSavedOnly,
                                onResetFilters = viewModel::resetAllFilters,
                                onSwitchViewMode = viewModel::switchViewMode
                            )
                        }

                        if (uiState.filteredRestaurants.isEmpty()) {
                            item(key = "empty", contentType = "empty") {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, palette.borderCard)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(28.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = "🔍", fontSize = 36.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "No matching restaurants found",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textMain
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Try resetting filters, searching with different terms, or choosing another neighborhood.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textMuted,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(
                                            onClick = viewModel::resetAllFilters,
                                            modifier = Modifier.height(48.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.terracotta,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Reset All Filters", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        } else {
                            items(
                                items = uiState.filteredRestaurants,
                                key = { it.id },
                                contentType = { "restaurant_card" }
                            ) { restaurant ->
                                val liveStatus = uiState.liveStatusById[restaurant.id]
                                    ?: restaurant.computeLiveStatus()
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)) {
                                    RestaurantCard(
                                        restaurant = restaurant,
                                        liveStatus = liveStatus,
                                        isFavorite = restaurant.id in uiState.wishlistIds,
                                        onToggleFavorite = { viewModel.toggleFavorite(restaurant) },
                                        onOpenDetails = { viewModel.openDetailModal(restaurant) },
                                        onLocateOnMap = { viewModel.locateRestaurantOnMap(restaurant) },
                                        onOpenDirections = { openGoogleMaps(context, restaurant) }
                                    )
                                }
                            }
                        }

                        item(key = "footer", contentType = "footer") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "BLRfood 🍛 • blrfood.com",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textMain
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Authenticated by The Hindu Metroplus, Deccan Herald, Condé Nast Traveller India, Times Food & Nightlife, and LBB Bangalore.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheets & Dialogs
    if (uiState.isFilterSheetOpen) {
        FilterBottomSheet(
            uiState = uiState,
            onDismiss = { viewModel.setFilterSheetOpen(false) },
            onSelectArea = viewModel::selectArea,
            onSelectSort = viewModel::selectSort,
            onSelectPriceTier = viewModel::selectPriceTier,
            onToggleVeg = viewModel::toggleVegOnly,
            onToggleBar = viewModel::toggleBarOnly,
            onToggleValet = viewModel::toggleValetOnly,
            onToggleLateNight = viewModel::toggleLateNightOnly,
            onToggleTopRated = viewModel::toggleTopRatedOnly,
            onToggleSaved = viewModel::toggleSavedOnly,
            onResetAll = viewModel::resetAllFilters
        )
    }

    uiState.detailRestaurant?.let { restaurant ->
        val liveStatus = uiState.liveStatusById[restaurant.id] ?: restaurant.computeLiveStatus()
        DetailSheet(
            restaurant = restaurant,
            liveStatus = liveStatus,
            isFavorite = restaurant.id in uiState.wishlistIds,
            onDismiss = { viewModel.closeDetailModal() },
            onToggleFavorite = { viewModel.toggleFavorite(restaurant) },
            onLocateOnMap = { viewModel.locateRestaurantOnMap(restaurant) },
            onOpenDirections = { openGoogleMaps(context, restaurant) },
            onCopyDetails = {
                copyRestaurantDetails(context, restaurant)
                viewModel.showToast("Copied ${restaurant.name} details to clipboard! 📋")
            },
            onCallPhone = { dialPhone(context, restaurant.phone) }
        )
    }

    if (uiState.isWishlistSheetOpen) {
        WishlistSheet(
            savedRestaurants = uiState.wishlistRestaurants,
            onDismiss = { viewModel.setWishlistSheetOpen(false) },
            onViewDetails = { restaurant ->
                viewModel.setWishlistSheetOpen(false)
                viewModel.openDetailModal(restaurant)
            },
            onRemove = viewModel::toggleFavorite,
            onShareTrail = {
                viewModel.setWishlistSheetOpen(false)
                viewModel.setShareDialogOpen(true)
            },
            onClearAll = viewModel::clearWishlist
        )
    }

    if (uiState.isRouletteOpen && uiState.rouletteRestaurant != null) {
        val chosen = uiState.rouletteRestaurant
        val liveStatus = uiState.liveStatusById[chosen.id] ?: chosen.computeLiveStatus()
        RouletteDialog(
            restaurant = chosen,
            liveStatus = liveStatus,
            onDismiss = { viewModel.closeRoulette() },
            onSpinAgain = { viewModel.spinRouletteAgain() },
            onOpenDetails = {
                viewModel.closeRoulette()
                viewModel.openDetailModal(chosen)
            },
            onOpenDirections = { openGoogleMaps(context, chosen) }
        )
    }

    if (uiState.isShareDialogOpen) {
        ShareTrailSheet(
            trailPlaces = uiState.trailRestaurantsForShare,
            hasCustomWishlist = uiState.wishlistIds.isNotEmpty(),
            onDismiss = { viewModel.setShareDialogOpen(false) },
            onShareWhatsApp = {
                val text = viewModel.buildShareTrailText()
                val encoded = URLEncoder.encode(text, "UTF-8")
                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=$encoded"))
                runCatching { context.startActivity(waIntent) }
                    .onFailure { sharePlainText(context, text) }
            },
            onShareNative = {
                sharePlainText(context, viewModel.buildShareTrailText())
            },
            onCopyItinerary = {
                copyText(context, "BLRfood Trail", viewModel.buildShareTrailText())
                viewModel.showToast("Food trail copied to clipboard! 📋")
            },
            onShareEmail = {
                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_SUBJECT, "My Bangalore Food Trail - Curated on BLRfood")
                    putExtra(Intent.EXTRA_TEXT, viewModel.buildShareTrailText())
                }
                runCatching { context.startActivity(emailIntent) }
                    .onFailure { viewModel.showToast("No email app found") }
            },
            onShareStoryImage = {
                scope.launch {
                    val uri = withContext(Dispatchers.IO) {
                        val bmp = StoryCardGenerator.renderStoryBitmap(
                            places = uiState.trailRestaurantsForShare,
                            hasCustomWishlist = uiState.wishlistIds.isNotEmpty()
                        )
                        StoryCardGenerator.saveStoryToCacheAndGetUri(context, bmp)
                    }
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share BLRfood Story Card"))
                }
            },
            onSaveStoryImage = {
                scope.launch {
                    val saved = withContext(Dispatchers.IO) {
                        val bmp = StoryCardGenerator.renderStoryBitmap(
                            places = uiState.trailRestaurantsForShare,
                            hasCustomWishlist = uiState.wishlistIds.isNotEmpty()
                        )
                        StoryCardGenerator.saveStoryToGallery(context, bmp)
                    }
                    viewModel.showToast(
                        if (saved) "Story Card PNG saved to Pictures/BLRfood 📸"
                        else "Could not save Story Card image"
                    )
                }
            }
        )
    }
}

private fun openGoogleMaps(context: Context, restaurant: Restaurant) {
    val query = URLEncoder.encode(restaurant.googleMapsQuery(), "UTF-8")
    val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    runCatching { context.startActivity(intent) }
}

private fun dialPhone(context: Context, phone: String) {
    val uri = Uri.parse("tel:${phone.trim()}")
    val intent = Intent(Intent.ACTION_DIAL, uri)
    runCatching { context.startActivity(intent) }
}

private fun copyRestaurantDetails(context: Context, r: Restaurant) {
    val text = buildString {
        appendLine("🍛 ${r.name} (${r.area})")
        appendLine("⭐ Rating: ${"%.1f".format(r.rating)}★ (${r.reviewsCount})")
        appendLine("🕒 Hours: ${r.timings}")
        appendLine("🚗 Parking: ${r.parking}")
        appendLine("💰 Cost: ${r.priceForTwo}")
        appendLine("✨ Must-Try: ${r.mustTry.joinToString(", ")}")
        appendLine("📍 Address: ${r.address}")
        appendLine()
        append("Recommended by BLRfood (blrfood.com)")
    }
    copyText(context, r.name, text)
}

private fun copyText(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun sharePlainText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "My Curated BLRfood Trail")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share BLRfood Trail"))
}
