package com.blrfood.app.data

import android.content.Context
import android.content.SharedPreferences
import com.blrfood.app.model.Restaurant
import org.json.JSONArray

class RestaurantRepository(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadRestaurants(): List<Restaurant> {
        val jsonText = context.assets.open("restaurants.json")
            .bufferedReader()
            .use { it.readText() }
        val array = JSONArray(jsonText)
        val result = ArrayList<Restaurant>(array.length())

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val mustTryArray = obj.optJSONArray("mustTry") ?: JSONArray()
            val mustTry = buildList(mustTryArray.length()) {
                for (j in 0 until mustTryArray.length()) {
                    add(mustTryArray.optString(j))
                }
            }
            result.add(
                Restaurant(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    category = obj.getString("category"),
                    categoryLabel = obj.getString("categoryLabel"),
                    area = obj.getString("area"),
                    rating = obj.getDouble("rating"),
                    reviewsCount = obj.getString("reviewsCount"),
                    pressSource = obj.getString("pressSource"),
                    pressQuote = obj.getString("pressQuote"),
                    timings = obj.getString("timings"),
                    openHour = obj.getDouble("openHour"),
                    closeHour = obj.getDouble("closeHour"),
                    parking = obj.getString("parking"),
                    hasValet = obj.optBoolean("hasValet", false),
                    priceForTwo = obj.getString("priceForTwo"),
                    priceRange = obj.optInt("priceRange", 2),
                    isVeg = obj.optBoolean("isVeg", false),
                    hasBar = obj.optBoolean("hasBar", false),
                    isLateNight = obj.optBoolean("isLateNight", false),
                    mustTry = mustTry,
                    description = obj.getString("description"),
                    insiderTip = obj.getString("insiderTip"),
                    address = obj.getString("address"),
                    mapsQuery = obj.optString("mapsQuery", ""),
                    phone = obj.optString("phone", ""),
                    lat = obj.optDouble("lat", 12.9716),
                    lng = obj.optDouble("lng", 77.5946),
                    logoUrl = obj.optString("logoUrl", "")
                )
            )
        }
        return result
    }

    fun getWishlistIds(): List<String> {
        val raw = prefs.getString(KEY_WISHLIST, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }

    fun saveWishlistIds(ids: List<String>) {
        prefs.edit().putString(KEY_WISHLIST, ids.joinToString("|")).apply()
    }

    /**
     * Returns null if user hasn't overridden system theme yet.
     */
    fun getSavedDarkMode(): Boolean? {
        if (!prefs.contains(KEY_DARK_MODE)) return null
        return prefs.getBoolean(KEY_DARK_MODE, false)
    }

    fun saveDarkMode(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, isDark).apply()
    }

    private companion object {
        const val PREFS_NAME = "blrfood_prefs"
        const val KEY_WISHLIST = "saved_place_ids"
        const val KEY_DARK_MODE = "is_dark_mode"
    }
}
