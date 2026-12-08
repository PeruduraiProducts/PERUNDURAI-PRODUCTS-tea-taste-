package com.example.model

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

enum class TeaVariety(
    val displayName: String,
    val shortLabel: String,
    val tempMinC: Int,
    val tempMaxC: Int,
    val recommendedTempC: Int,
    val steepSecondsMin: Int,
    val steepSecondsMax: Int,
    val recommendedSteepSeconds: Int,
    val leafGramsPer150ml: Double,
    val maxInfusions: Int,
    val waterNote: String,
    val tastingNote: String,
    val accentColor: Color
) {
    GREEN(
        displayName = "Green Tea",
        shortLabel = "Green",
        tempMinC = 72,
        tempMaxC = 80,
        recommendedTempC = 78,
        steepSecondsMin = 60,
        steepSecondsMax = 120,
        recommendedSteepSeconds = 90,
        leafGramsPer150ml = 2.5,
        maxInfusions = 3,
        waterNote = "Use soft, low-mineral water cooled off the boil to preserve sweetness and avoid bitterness.",
        tastingNote = "Fresh grass, steamed greens, sweet umami",
        accentColor = Color(0xFF3E7A52)
    ),
    MATCHA(
        displayName = "Matcha",
        shortLabel = "Matcha",
        tempMinC = 70,
        tempMaxC = 76,
        recommendedTempC = 74,
        steepSecondsMin = 25,
        steepSecondsMax = 45,
        recommendedSteepSeconds = 35,
        leafGramsPer150ml = 2.0,
        maxInfusions = 1,
        waterNote = "Whisk briskly in a W-motion with 70 ml warm water until velvety microfoam forms.",
        tastingNote = "Creamy umami, sweet nori, vibrant jade finish",
        accentColor = Color(0xFF2D6A4F)
    ),
    WHITE(
        displayName = "White Tea",
        shortLabel = "White",
        tempMinC = 76,
        tempMaxC = 85,
        recommendedTempC = 80,
        steepSecondsMin = 120,
        steepSecondsMax = 180,
        recommendedSteepSeconds = 150,
        leafGramsPer150ml = 2.5,
        maxInfusions = 4,
        waterNote = "Gentle heat coaxes delicate honey and floral aromatics from downy buds.",
        tastingNote = "White peach, wildflower honey, crisp hay",
        accentColor = Color(0xFF8C8568)
    ),
    YELLOW(
        displayName = "Yellow Tea",
        shortLabel = "Yellow",
        tempMinC = 75,
        tempMaxC = 82,
        recommendedTempC = 78,
        steepSecondsMin = 90,
        steepSecondsMax = 150,
        recommendedSteepSeconds = 120,
        leafGramsPer150ml = 2.5,
        maxInfusions = 3,
        waterNote = "Slightly warmer than delicate green tea, mellowed by traditional sweltering.",
        tastingNote = "Toasted chestnut, sweet corn, soft orchid",
        accentColor = Color(0xFFB5892E)
    ),
    OOLONG_LIGHT(
        displayName = "Light Oolong",
        shortLabel = "Light Oolong",
        tempMinC = 85,
        tempMaxC = 92,
        recommendedTempC = 88,
        steepSecondsMin = 60,
        steepSecondsMax = 150,
        recommendedSteepSeconds = 90,
        leafGramsPer150ml = 3.5,
        maxInfusions = 6,
        waterNote = "Pre-warm teapot so rolled leaves unfurl evenly across multiple short infusions.",
        tastingNote = "Gardenia, sweet cream, alpine stone fruit",
        accentColor = Color(0xFF4F8A7B)
    ),
    OOLONG_ROASTED(
        displayName = "Roasted Oolong",
        shortLabel = "Dark Oolong",
        tempMinC = 92,
        tempMaxC = 97,
        recommendedTempC = 95,
        steepSecondsMin = 45,
        steepSecondsMax = 120,
        recommendedSteepSeconds = 75,
        leafGramsPer150ml = 4.0,
        maxInfusions = 7,
        waterNote = "High heat unlocks charcoal roast depth and lingering mineral sweetness.",
        tastingNote = "Roasted cacao, caramelized plum, warm rock",
        accentColor = Color(0xFF9C522F)
    ),
    BLACK(
        displayName = "Black Tea",
        shortLabel = "Black",
        tempMinC = 90,
        tempMaxC = 98,
        recommendedTempC = 94,
        steepSecondsMin = 150,
        steepSecondsMax = 240,
        recommendedSteepSeconds = 180,
        leafGramsPer150ml = 2.5,
        maxInfusions = 3,
        waterNote = "Near-boiling water extracts full malt body; drop to 90°C for delicate first-flush Darjeeling.",
        tastingNote = "Dark malt, dried apricot, brisk cocoa",
        accentColor = Color(0xFF7B3B2B)
    ),
    PUERH(
        displayName = "Pu-erh",
        shortLabel = "Pu-erh",
        tempMinC = 96,
        tempMaxC = 100,
        recommendedTempC = 99,
        steepSecondsMin = 20,
        steepSecondsMax = 60,
        recommendedSteepSeconds = 40,
        leafGramsPer150ml = 4.5,
        maxInfusions = 10,
        waterNote = "Quickly rinse leaves for 5 seconds at boiling before the first gongfu steep.",
        tastingNote = "Damp forest floor, sweet jujube, smooth wood",
        accentColor = Color(0xFF5D4037)
    ),
    HERBAL(
        displayName = "Herbal & Tisane",
        shortLabel = "Herbal",
        tempMinC = 96,
        tempMaxC = 100,
        recommendedTempC = 100,
        steepSecondsMin = 240,
        steepSecondsMax = 420,
        recommendedSteepSeconds = 300,
        leafGramsPer150ml = 2.5,
        maxInfusions = 2,
        waterNote = "Cover cup while steeping at a full boil to trap volatile essential oils.",
        tastingNote = "Botanical blossoms, citrus peel, spiced roots",
        accentColor = Color(0xFF7B5EA7)
    );

    companion object {
        fun fromName(raw: String?): TeaVariety =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GREEN
    }
}

fun celsiusToFahrenheit(celsius: Int): Int = ((celsius * 9.0 / 5.0) + 32.0).roundToInt()

fun formatTemperature(celsius: Int, useFahrenheit: Boolean): String =
    if (useFahrenheit) "${celsiusToFahrenheit(celsius)}°F" else "${celsius}°C"

fun formatTemperatureRange(minC: Int, maxC: Int, useFahrenheit: Boolean): String =
    if (useFahrenheit) {
        "${celsiusToFahrenheit(minC)}–${celsiusToFahrenheit(maxC)}°F"
    } else {
        "$minC–$maxC°C"
    }

fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return when {
        mins == 0 -> "${secs}s"
        secs == 0 -> "${mins}m"
        else -> "${mins}m ${secs}s"
    }
}

fun formatCountdown(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "%02d:%02d".format(mins, secs)
}
