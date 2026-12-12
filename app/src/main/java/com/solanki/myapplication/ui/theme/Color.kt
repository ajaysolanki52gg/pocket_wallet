package com.solanki.myapplication.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class AppThemeStyle(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val previewPrimary: Color,
    val previewAccent: Color,
    val isGlass: Boolean = false
) {
    EMERALD(
        id = "emerald",
        displayName = "Emerald",
        subtitle = "Warm ivory & forest green",
        previewPrimary = Color(0xFF0F5132),
        previewAccent = Color(0xFF34D399)
    ),
    GLASS(
        id = "glass",
        displayName = "Liquid Glass",
        subtitle = "Frosted translucent aurora",
        previewPrimary = Color(0xFF0EA5E9),
        previewAccent = Color(0xFF34D399),
        isGlass = true
    ),
    SAPPHIRE(
        id = "sapphire",
        displayName = "Sapphire",
        subtitle = "Crisp slate & cobalt blue",
        previewPrimary = Color(0xFF1D4ED8),
        previewAccent = Color(0xFF60A5FA)
    ),
    SUNSET(
        id = "sunset",
        displayName = "Sunset Copper",
        subtitle = "Warm terracotta & amber",
        previewPrimary = Color(0xFF9A3412),
        previewAccent = Color(0xFFFB923C)
    ),
    AMETHYST(
        id = "amethyst",
        displayName = "Amethyst",
        subtitle = "Royal plum & soft violet",
        previewPrimary = Color(0xFF5B21B6),
        previewAccent = Color(0xFFA78BFA)
    );

    companion object {
        fun fromId(id: String?): AppThemeStyle {
            return entries.find { it.id == id } ?: EMERALD
        }
    }
}

// Semantic Finance Colors
val IncomeGreen = Color(0xFF16A34A)
val ExpenseRed = Color(0xFFDC2626)
val TransferBlue = Color(0xFF0EA5E9)

// Curated editorial account card palette
val BankColors = listOf(
    Color(0xFF0F5132), // Forest Emerald
    Color(0xFF1E293B), // Midnight Navy
    Color(0xFF6D28D9), // Royal Plum
    Color(0xFFC2410C), // Terracotta
    Color(0xFF0F766E), // Ocean Teal
    Color(0xFFBE123C), // Burgundy Rose
    Color(0xFFB45309), // Warm Ochre
    Color(0xFF1D4ED8), // Deep Cobalt
    Color(0xFF374151)  // Graphite
)

fun generateRandomColorHex(): String {
    val red = Random.nextInt(40, 175)
    val green = Random.nextInt(50, 175)
    val blue = Random.nextInt(50, 175)
    return String.format("#%02X%02X%02X", red, green, blue)
}
