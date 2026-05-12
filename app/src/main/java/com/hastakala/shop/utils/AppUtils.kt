package com.hastakala.shop.utils

import androidx.annotation.DrawableRes
import com.hastakala.shop.R

/**
 * Maps product categories to vector drawable icons.
 * Falls back gracefully — callers show the emoji if the result is null.
 */
object CategoryIconMapper {

    private val categoryIconMap = mapOf(
        // Bags & Carriers
        "bag"           to R.drawable.ic_category_bag,
        "handbag"       to R.drawable.ic_category_bag,
        "tote"          to R.drawable.ic_category_bag,
        "purse"         to R.drawable.ic_category_bag,

        // Keychains
        "keychain"      to R.drawable.ic_category_keychain,
        "keyring"       to R.drawable.ic_category_keychain,

        // Wallets & Purses
        "wallet"        to R.drawable.ic_category_wallet,
        "cardholder"    to R.drawable.ic_category_wallet,

        // Jewelry & Accessories
        "bracelet"      to R.drawable.ic_category_bracelet,
        "necklace"      to R.drawable.ic_category_bracelet,
        "bead"          to R.drawable.ic_category_bracelet,
        "jewelry"       to R.drawable.ic_category_bracelet,

        // Notebooks & Stationery
        "notebook"      to R.drawable.ic_category_notebook,
        "diary"         to R.drawable.ic_category_notebook,
        "cover"         to R.drawable.ic_category_notebook,

        // Scarves & Fabric
        "scarf"         to R.drawable.ic_category_scarf,
        "shawl"         to R.drawable.ic_category_scarf,
        "textile"       to R.drawable.ic_category_scarf,
        "cloth"         to R.drawable.ic_category_scarf,

        // Pottery & Decor
        "vase"          to R.drawable.ic_category_pottery,
        "pot"           to R.drawable.ic_category_pottery,
        "clay"          to R.drawable.ic_category_pottery,
        "pottery"       to R.drawable.ic_category_pottery,
        "decor"         to R.drawable.ic_category_pottery,
        "home"          to R.drawable.ic_category_pottery,

        // Default / Craft
        "craft"         to R.drawable.ic_category_craft,
        "other"         to R.drawable.ic_category_craft,
    )

    /**
     * Returns a drawable res for the given category string, or null if unknown.
     * Case-insensitive, trims whitespace.
     */
    @DrawableRes
    fun getIcon(category: String): Int? {
        val key = category.lowercase().trim()
        // First try direct match
        categoryIconMap[key]?.let { return it }
        // Then try if any key is contained within the category string
        return categoryIconMap.entries.firstOrNull { (k, _) -> key.contains(k) }?.value
    }

    /** Returns true when we have a vector icon for the given category. */
    fun hasIcon(category: String): Boolean = getIcon(category) != null
}

/** Produces a color-swatch value from a color name string. */
object ColorMapper {

    fun toColorInt(colorName: String): Int {
        if (colorName.startsWith("#")) {
            return try { android.graphics.Color.parseColor(colorName) } catch (e: Exception) { 0xFF999999.toInt() }
        }
        return when (colorName.lowercase().trim()) {
            "red"    -> 0xFFFF4444.toInt()
            "blue"   -> 0xFF4488FF.toInt()
            "green"  -> 0xFF44CC44.toInt()
            "yellow" -> 0xFFFFCC00.toInt()
            "pink"   -> 0xFFFF66AA.toInt()
            "orange" -> 0xFFFF8800.toInt()
            "purple" -> 0xFFAA66FF.toInt()
            "brown"  -> 0xFF885533.toInt()
            "teal"   -> 0xFF00AAAA.toInt()
            "white"  -> 0xFFEEEEEE.toInt()
            "black"  -> 0xFF222222.toInt()
            else     -> 0xFF999999.toInt() // fallback grey
        }
    }
}

/** Date/time utilities used across the app. */
object DateUtils {
    fun startOfDay(epochMillis: Long = System.currentTimeMillis()): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = epochMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun startOfWeek(): Long {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.DAY_OF_WEEK, firstDayOfWeek)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun startOfMonth(): Long {
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun startOfPreviousMonth(): Long {
        val cal = java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.MONTH, -1)
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun formatDate(epochMillis: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(epochMillis))
    }

    fun formatShortDate(epochMillis: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(epochMillis))
    }
}
