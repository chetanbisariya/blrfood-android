package com.blrfood.app.model

import androidx.compose.ui.graphics.Color
import java.time.LocalTime
import kotlin.math.roundToInt

enum class RestaurantCategory(
    val id: String,
    val label: String,
    val emoji: String,
    val markerColor: Color
) {
    ALL("all", "All Spots", "🍽️", Color(0xFFC84C1C)),
    SOUTH_INDIAN("south-indian", "South Indian", "🥥", Color(0xFF059669)),
    NORTH_INDIAN("north-indian", "North Indian", "🍲", Color(0xFFD97706)),
    GUJARATI("gujarati", "Gujarati/Rajasthani", "🥗", Color(0xFFEA580C)),
    BIRYANI("biryani", "Biryani & Messes", "🍛", Color(0xFFDC2626)),
    CAFES("cafes", "Cafés & Bakeries", "☕", Color(0xFF854D0E)),
    NIGHTLIFE("nightlife", "Nightlife & Breweries", "🍸", Color(0xFF7C3AED)),
    INTERNATIONAL("international", "International", "🌍", Color(0xFF2563EB)),
    STREET_FOOD("street-food", "Street Food", "🍢", Color(0xFFDB2777));

    companion object {
        fun fromId(id: String): RestaurantCategory =
            entries.find { it.id == id } ?: ALL
    }
}

enum class SortOption(val id: String, val label: String) {
    RATING_DESC("rating-desc", "⭐ Highest Rated"),
    REVIEWS_DESC("reviews-desc", "🔥 Most Reviewed"),
    PRICE_ASC("price-asc", "💰 Price: Low to High"),
    PRICE_DESC("price-desc", "💎 Price: High to Low"),
    NAME_ASC("name-asc", "🔤 Name: A to Z")
}

enum class PriceTier(val rangeValue: Int?, val shortLabel: String, val fullLabel: String) {
    ALL(null, "All", "All Budgets"),
    BUDGET(1, "₹ <400", "₹ Budget (< ₹400)"),
    MODERATE(2, "₹₹ 400–1.2k", "₹₹ Moderate (₹400–₹1,200)"),
    UPSCALE(3, "₹₹₹ 1.2–2.5k", "₹₹₹ Upscale (₹1,200–₹2,500)"),
    LUXURY(4, "₹₹₹₹ 2.5k+", "₹₹₹₹ Luxury (₹2,500+)")
}

data class NeighborhoodFilter(
    val queryKey: String,
    val label: String
)

val NEIGHBORHOOD_FILTERS = listOf(
    NeighborhoodFilter("all", "📍 All Neighborhoods"),
    NeighborhoodFilter("Indiranagar", "Indiranagar (100ft & 12th Main)"),
    NeighborhoodFilter("Koramangala", "Koramangala (4th & 5th Block)"),
    NeighborhoodFilter("Malleshwaram", "Malleshwaram"),
    NeighborhoodFilter("Basavanagudi", "Basavanagudi & Gandhi Bazaar"),
    NeighborhoodFilter("Jayanagar", "Jayanagar"),
    NeighborhoodFilter("MG Road", "MG Road & Lavelle Road"),
    NeighborhoodFilter("Whitefield", "Whitefield"),
    NeighborhoodFilter("Central", "Central Bangalore / Sankey Rd"),
    NeighborhoodFilter("Hennur", "Hennur & North Bangalore"),
    NeighborhoodFilter("Devanahalli", "Devanahalli")
)

data class Restaurant(
    val id: String,
    val name: String,
    val category: String,
    val categoryLabel: String,
    val area: String,
    val rating: Double,
    val reviewsCount: String,
    val pressSource: String,
    val pressQuote: String,
    val timings: String,
    val openHour: Double,
    val closeHour: Double,
    val parking: String,
    val hasValet: Boolean,
    val priceForTwo: String,
    val priceRange: Int,
    val isVeg: Boolean,
    val hasBar: Boolean,
    val isLateNight: Boolean,
    val mustTry: List<String>,
    val description: String,
    val insiderTip: String,
    val address: String,
    val mapsQuery: String,
    val phone: String,
    val lat: Double,
    val lng: Double,
    val logoUrl: String = ""
) {
    val categoryEnum: RestaurantCategory
        get() = RestaurantCategory.fromId(category)

    val numericReviewCount: Int
        get() = reviewsCount.filter { it.isDigit() }.toIntOrNull() ?: 0

    val rupeeSymbolTier: String
        get() = "₹".repeat(priceRange.coerceIn(1, 4))

    val monogramInitials: String
        get() = name
            .split(" ", "–", "-", "/")
            .mapNotNull { part -> part.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "BL" }

    fun googleMapsQuery(): String =
        mapsQuery.ifBlank { "$name $area Bangalore" }
}

data class LiveStatus(
    val isOpen: Boolean,
    val badgeText: String,
    val shortBadgeText: String
)

fun Restaurant.computeLiveStatus(now: LocalTime = LocalTime.now()): LiveStatus {
    val currentHour = now.hour + (now.minute / 60.0)
    val isOpen = if (closeHour > 24.0) {
        currentHour >= openHour || currentHour < (closeHour - 24.0)
    } else {
        currentHour >= openHour && currentHour < closeHour
    }

    fun formatHour(h: Double): String {
        val norm = h % 24.0
        val suffix = if (norm >= 12.0) "PM" else "AM"
        var hour12 = (norm % 12.0).toInt()
        if (hour12 == 0) hour12 = 12
        val mins = ((norm % 1.0) * 60.0).roundToInt() % 60
        val minsStr = if (mins > 0) ":${mins.toString().padStart(2, '0')}" else ""
        return "$hour12$minsStr $suffix"
    }

    return if (isOpen) {
        val closeStr = formatHour(closeHour)
        LiveStatus(
            isOpen = true,
            badgeText = "Open Now • Closes $closeStr",
            shortBadgeText = "Open until $closeStr"
        )
    } else {
        val openStr = formatHour(openHour)
        LiveStatus(
            isOpen = false,
            badgeText = "Closed • Opens $openStr",
            shortBadgeText = "Opens $openStr"
        )
    }
}
