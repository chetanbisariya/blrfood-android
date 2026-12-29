package com.blrfood.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blrfood.app.data.RestaurantRepository
import com.blrfood.app.model.LiveStatus
import com.blrfood.app.model.PriceTier
import com.blrfood.app.model.Restaurant
import com.blrfood.app.model.RestaurantCategory
import com.blrfood.app.model.SortOption
import com.blrfood.app.model.computeLiveStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.time.LocalTime

enum class BottomNavTab {
    HOME, SEARCH, MAP, WISHLIST, SURPRISE
}

data class BlrFoodUiState(
    val isLoading: Boolean = true,
    val allRestaurants: List<Restaurant> = emptyList(),
    val filteredRestaurants: List<Restaurant> = emptyList(),
    val liveStatusById: Map<String, LiveStatus> = emptyMap(),
    val categoryCounts: Map<RestaurantCategory, Int> = emptyMap(),
    val searchQuery: String = "",
    val selectedCategory: RestaurantCategory = RestaurantCategory.ALL,
    val selectedArea: String = "all",
    val selectedSort: SortOption = SortOption.RATING_DESC,
    val selectedPriceTier: PriceTier = PriceTier.ALL,
    val vegOnly: Boolean = false,
    val barOnly: Boolean = false,
    val valetOnly: Boolean = false,
    val lateNightOnly: Boolean = false,
    val topRatedOnly: Boolean = false,
    val savedOnly: Boolean = false,
    val wishlistIds: Set<String> = emptySet(),
    val activeTab: BottomNavTab = BottomNavTab.HOME,
    val isMapMode: Boolean = false,
    val focusedMapRestaurant: Restaurant? = null,
    val mapFlyToTrigger: Int = 0,
    val detailRestaurant: Restaurant? = null,
    val rouletteRestaurant: Restaurant? = null,
    val isFilterSheetOpen: Boolean = false,
    val isWishlistSheetOpen: Boolean = false,
    val isShareDialogOpen: Boolean = false,
    val isRouletteOpen: Boolean = false,
    val darkModeOverride: Boolean? = null,
    val toastMessage: String? = null
) {
    val activeFilterCount: Int
        get() {
            var count = 0
            if (selectedCategory != RestaurantCategory.ALL) count++
            if (selectedArea != "all") count++
            if (selectedPriceTier != PriceTier.ALL) count++
            if (selectedSort != SortOption.RATING_DESC) count++
            if (vegOnly) count++
            if (barOnly) count++
            if (valetOnly) count++
            if (lateNightOnly) count++
            if (topRatedOnly) count++
            if (savedOnly) count++
            return count
        }

    val wishlistRestaurants: List<Restaurant>
        get() = allRestaurants.filter { it.id in wishlistIds }

    val trailRestaurantsForShare: List<Restaurant>
        get() = wishlistRestaurants.ifEmpty { allRestaurants.take(5) }
}

class BlrFoodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RestaurantRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(BlrFoodUiState())
    val uiState: StateFlow<BlrFoodUiState> = _uiState.asStateFlow()

    private var filterJob: Job? = null

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val (loaded, counts, statusMap, wishlist, savedDark) = withContext(Dispatchers.IO) {
                val list = repository.loadRestaurants()
                val wish = repository.getWishlistIds().toSet()
                val dark = repository.getSavedDarkMode()
                val now = LocalTime.now()
                val statuses = HashMap<String, LiveStatus>(list.size)
                list.forEach { r -> statuses[r.id] = r.computeLiveStatus(now) }
                val catCounts = buildMap {
                    put(RestaurantCategory.ALL, list.size)
                    RestaurantCategory.entries.filter { it != RestaurantCategory.ALL }.forEach { cat ->
                        put(cat, list.count { it.category == cat.id })
                    }
                }
                InitialPayload(list, catCounts, statuses, wish, dark)
            }

            val initialState = _uiState.value.copy(
                isLoading = false,
                allRestaurants = loaded,
                categoryCounts = counts,
                liveStatusById = statusMap,
                wishlistIds = wishlist,
                darkModeOverride = savedDark
            )
            val initialFiltered = withContext(Dispatchers.Default) {
                computeFiltered(initialState)
            }
            _uiState.value = initialState.copy(filteredRestaurants = initialFiltered)
        }
    }

    private data class InitialPayload(
        val restaurants: List<Restaurant>,
        val counts: Map<RestaurantCategory, Int>,
        val statuses: Map<String, LiveStatus>,
        val wishlist: Set<String>,
        val savedDark: Boolean?
    )

    fun refreshLiveStatuses() {
        val current = _uiState.value.allRestaurants
        if (current.isEmpty()) return
        viewModelScope.launch(Dispatchers.Default) {
            val now = LocalTime.now()
            val updated = HashMap<String, LiveStatus>(current.size)
            current.forEach { r -> updated[r.id] = r.computeLiveStatus(now) }
            _uiState.update { it.copy(liveStatusById = updated) }
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        val nextDark = !currentlyDark
        repository.saveDarkMode(nextDark)
        _uiState.update {
            it.copy(
                darkModeOverride = nextDark,
                toastMessage = if (nextDark) "Switched to Dark Mode 🌙" else "Switched to Light Mode ☀️"
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        scheduleFilter(debounceMs = 130L)
    }

    fun selectCategory(category: RestaurantCategory) = updateFiltersAsync { it.copy(selectedCategory = category) }
    fun selectArea(area: String) = updateFiltersAsync { it.copy(selectedArea = area) }
    fun selectSort(sort: SortOption) = updateFiltersAsync { it.copy(selectedSort = sort) }
    fun selectPriceTier(tier: PriceTier) = updateFiltersAsync { it.copy(selectedPriceTier = tier) }

    fun toggleVegOnly() = updateFiltersAsync { it.copy(vegOnly = !it.vegOnly) }
    fun toggleBarOnly() = updateFiltersAsync { it.copy(barOnly = !it.barOnly) }
    fun toggleValetOnly() = updateFiltersAsync { it.copy(valetOnly = !it.valetOnly) }
    fun toggleLateNightOnly() = updateFiltersAsync { it.copy(lateNightOnly = !it.lateNightOnly) }
    fun toggleTopRatedOnly() = updateFiltersAsync { it.copy(topRatedOnly = !it.topRatedOnly) }
    fun toggleSavedOnly() = updateFiltersAsync { it.copy(savedOnly = !it.savedOnly) }

    fun resetAllFilters() {
        updateFiltersAsync { state ->
            state.copy(
                searchQuery = "",
                selectedCategory = RestaurantCategory.ALL,
                selectedArea = "all",
                selectedSort = SortOption.RATING_DESC,
                selectedPriceTier = PriceTier.ALL,
                vegOnly = false,
                barOnly = false,
                valetOnly = false,
                lateNightOnly = false,
                topRatedOnly = false,
                savedOnly = false,
                toastMessage = "All filters reset to default! ✨"
            )
        }
    }

    fun toggleFavorite(restaurant: Restaurant) {
        _uiState.update { state ->
            val current = state.wishlistIds.toMutableSet()
            val added = if (current.contains(restaurant.id)) {
                current.remove(restaurant.id)
                false
            } else {
                current.add(restaurant.id)
                true
            }
            repository.saveWishlistIds(current.toList())
            state.copy(
                wishlistIds = current,
                toastMessage = if (added) {
                    "Added ${restaurant.name} to Wishlist! ❤️"
                } else {
                    "Removed ${restaurant.name} from Wishlist 🤍"
                }
            )
        }
        if (_uiState.value.savedOnly) {
            scheduleFilter(debounceMs = 0L)
        }
    }

    fun clearWishlist() {
        if (_uiState.value.wishlistIds.isEmpty()) return
        repository.saveWishlistIds(emptyList())
        _uiState.update {
            it.copy(
                wishlistIds = emptySet(),
                toastMessage = "Wishlist cleared! ✨"
            )
        }
        if (_uiState.value.savedOnly) {
            scheduleFilter(debounceMs = 0L)
        }
    }

    fun switchViewMode(mapMode: Boolean) {
        _uiState.update { state ->
            state.copy(
                isMapMode = mapMode,
                activeTab = if (mapMode) BottomNavTab.MAP else BottomNavTab.HOME,
                focusedMapRestaurant = if (mapMode) state.focusedMapRestaurant else null
            )
        }
    }

    fun selectBottomTab(tab: BottomNavTab) {
        when (tab) {
            BottomNavTab.HOME -> switchViewMode(false)
            BottomNavTab.SEARCH -> _uiState.update {
                it.copy(activeTab = BottomNavTab.SEARCH, isFilterSheetOpen = true)
            }
            BottomNavTab.MAP -> switchViewMode(true)
            BottomNavTab.WISHLIST -> _uiState.update {
                it.copy(activeTab = BottomNavTab.WISHLIST, isWishlistSheetOpen = true)
            }
            BottomNavTab.SURPRISE -> openRoulette()
        }
    }

    fun locateRestaurantOnMap(restaurant: Restaurant) {
        _uiState.update { state ->
            state.copy(
                isMapMode = true,
                activeTab = BottomNavTab.MAP,
                focusedMapRestaurant = restaurant,
                mapFlyToTrigger = state.mapFlyToTrigger + 1,
                detailRestaurant = null
            )
        }
    }

    fun selectMapPin(restaurant: Restaurant?) {
        _uiState.update { it.copy(focusedMapRestaurant = restaurant) }
    }

    fun openDetailModal(restaurant: Restaurant) {
        _uiState.update { it.copy(detailRestaurant = restaurant) }
    }

    fun closeDetailModal() {
        _uiState.update { it.copy(detailRestaurant = null) }
    }

    fun setFilterSheetOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isFilterSheetOpen = open,
                activeTab = if (!open) {
                    if (it.isMapMode) BottomNavTab.MAP else BottomNavTab.HOME
                } else {
                    it.activeTab
                }
            )
        }
    }

    fun setWishlistSheetOpen(open: Boolean) {
        _uiState.update {
            it.copy(
                isWishlistSheetOpen = open,
                activeTab = if (!open) {
                    if (it.isMapMode) BottomNavTab.MAP else BottomNavTab.HOME
                } else {
                    it.activeTab
                }
            )
        }
    }

    fun setShareDialogOpen(open: Boolean) {
        _uiState.update { it.copy(isShareDialogOpen = open) }
    }

    fun openRoulette() {
        val list = _uiState.value.allRestaurants
        if (list.isEmpty()) return
        val picked = list.random()
        _uiState.update {
            it.copy(
                isRouletteOpen = true,
                rouletteRestaurant = picked,
                activeTab = BottomNavTab.SURPRISE
            )
        }
    }

    fun spinRouletteAgain() {
        val list = _uiState.value.allRestaurants
        if (list.isEmpty()) return
        val currentId = _uiState.value.rouletteRestaurant?.id
        val pool = if (list.size > 1) list.filter { it.id != currentId } else list
        _uiState.update { it.copy(rouletteRestaurant = pool.random()) }
    }

    fun closeRoulette() {
        _uiState.update {
            it.copy(
                isRouletteOpen = false,
                activeTab = if (it.isMapMode) BottomNavTab.MAP else BottomNavTab.HOME
            )
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun consumeToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun buildShareTrailText(): String {
        val list = _uiState.value.trailRestaurantsForShare
        return buildString {
            appendLine("🍛 *My Curated BLRfood Bengaluru Trail* 🍛")
            appendLine()
            list.forEachIndexed { idx, p ->
                val encodedQuery = URLEncoder.encode(p.googleMapsQuery(), "UTF-8")
                appendLine("${idx + 1}. *${p.name}* (${p.categoryLabel})")
                appendLine("   ⭐ ${"%.1f".format(p.rating)}★ | 📍 ${p.area} | 💰 ${p.priceForTwo}")
                appendLine("   ✨ Must-Try: ${p.mustTry.take(3).joinToString(", ")}")
                appendLine("   🗺️ https://maps.google.com/?q=$encodedQuery")
                appendLine()
            }
            append("Explore verified Bangalore food & nightlife on BLRfood: https://blrfood.com")
        }
    }

    private fun updateFiltersAsync(transform: (BlrFoodUiState) -> BlrFoodUiState) {
        _uiState.update(transform)
        scheduleFilter(debounceMs = 0L)
    }

    private fun scheduleFilter(debounceMs: Long) {
        filterJob?.cancel()
        filterJob = viewModelScope.launch {
            if (debounceMs > 0L) delay(debounceMs)
            val snapshot = _uiState.value
            val result = withContext(Dispatchers.Default) {
                computeFiltered(snapshot)
            }
            _uiState.update { it.copy(filteredRestaurants = result) }
        }
    }

    private fun computeFiltered(state: BlrFoodUiState): List<Restaurant> {
        val query = state.searchQuery.trim().lowercase()
        val areaFilter = state.selectedArea.lowercase()

        val filtered = state.allRestaurants.filter { item ->
            if (state.selectedCategory != RestaurantCategory.ALL &&
                item.category != state.selectedCategory.id
            ) return@filter false

            val tierRange = state.selectedPriceTier.rangeValue
            if (tierRange != null && item.priceRange != tierRange) return@filter false

            if (areaFilter != "all" && !item.area.lowercase().contains(areaFilter)) {
                return@filter false
            }

            if (query.isNotEmpty()) {
                val matches = item.name.lowercase().contains(query) ||
                    item.area.lowercase().contains(query) ||
                    item.description.lowercase().contains(query) ||
                    item.categoryLabel.lowercase().contains(query) ||
                    item.mustTry.any { it.lowercase().contains(query) } ||
                    item.pressSource.lowercase().contains(query) ||
                    item.pressQuote.lowercase().contains(query)
                if (!matches) return@filter false
            }

            if (state.vegOnly && !item.isVeg) return@filter false
            if (state.barOnly && !item.hasBar) return@filter false
            if (state.valetOnly && !item.hasValet) return@filter false
            if (state.lateNightOnly && !item.isLateNight) return@filter false
            if (state.topRatedOnly && item.rating < 4.6) return@filter false
            if (state.savedOnly && item.id !in state.wishlistIds) return@filter false

            true
        }

        return when (state.selectedSort) {
            SortOption.RATING_DESC -> filtered.sortedByDescending { it.rating }
            SortOption.REVIEWS_DESC -> filtered.sortedByDescending { it.numericReviewCount }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.priceRange }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.priceRange }
            SortOption.NAME_ASC -> filtered.sortedBy { it.name }
        }
    }
}
