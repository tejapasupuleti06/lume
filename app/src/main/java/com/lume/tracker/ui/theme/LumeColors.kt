package com.lume.tracker.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Exact custom palette:
 *  - Dark Jungle Green: #071E22
 *  - Myrtle Green:      #1D7874
 *  - Wintergreen Dream: #679289
 *  - Peach Crayola:     #F4C095
 *  - Red Pigment:       #EE2E31
 */
object LumePalette {
    val DarkJungleGreen = Color(0xFF071E22)
    val DeepJungleTeal = Color(0xFF2E5B61)
    val MyrtleGreen = Color(0xFF1D7874)
    val SageMyrtle = Color(0xFF47A396)
    val Wintergreen = Color(0xFF679289)
    val PeachCrayola = Color(0xFFF4C095)
    val RedPigment = Color(0xFFEE2E31)

    val DarkBgTop = Color(0xFF071E22)
    val DarkBgMid = Color(0xFF0B292D)
    val DarkBgBot = Color(0xFF051619)

    val LightBgTop = Color(0xFFE6EFED)
    val LightBgMid = Color(0xFFF6EFE8)
    val LightBgBot = Color(0xFFDDEAE7)

    fun sectorColor(sector: String): Color = when (sector.lowercase()) {
        "food" -> MyrtleGreen
        "transport" -> Wintergreen
        "shopping" -> PeachCrayola
        "bills" -> DeepJungleTeal
        "entertainment" -> RedPigment
        "health" -> SageMyrtle
        else -> Wintergreen
    }

    fun parseHex(hex: String, fallback: Color = MyrtleGreen): Color =
        runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)
}
