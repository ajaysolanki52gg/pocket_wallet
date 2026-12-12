package com.solanki.myapplication.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val LocalThemeStyle = staticCompositionLocalOf { AppThemeStyle.EMERALD }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private fun emeraldLightColors() = lightColorScheme(
    primary = Color(0xFF0F5132),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F3DC),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF0F766E),
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF18181B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18181B),
    surfaceVariant = Color(0xFFEFECE6),
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFD6D3CD),
    outlineVariant = Color(0xFFE6E3DC),
    error = Color(0xFFDC2626)
)

private fun emeraldDarkColors() = darkColorScheme(
    primary = Color(0xFF34D399),
    onPrimary = Color(0xFF032619),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF291D00),
    secondaryContainer = Color(0xFF423007),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF2DD4BF),
    background = Color(0xFF090B0E),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF12161C),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF1B212B),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF2E3644),
    outlineVariant = Color(0xFF222834),
    error = Color(0xFFF87171)
)

private fun glassLightColors() = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE).copy(alpha = 0.85f),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1).copy(alpha = 0.85f),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFF6366F1),
    background = Color(0xFFEAF3F8),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF).copy(alpha = 0.66f),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0).copy(alpha = 0.65f),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFFFFFFF).copy(alpha = 0.7f),
    outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    error = Color(0xFFDC2626)
)

private fun glassDarkColors() = darkColorScheme(
    primary = Color(0xFF38BDF8),
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0E7490).copy(alpha = 0.45f),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFF34D399),
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF065F46).copy(alpha = 0.5f),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = Color(0xFFA78BFA),
    background = Color(0xFF060B16),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF162238).copy(alpha = 0.58f),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E2D47).copy(alpha = 0.6f),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.14f),
    error = Color(0xFFF87171)
)

private fun sapphireLightColors() = lightColorScheme(
    primary = Color(0xFF1D4ED8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF4F6FA),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626)
)

private fun sapphireDarkColors() = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B192C),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131C31),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF243044),
    error = Color(0xFFF87171)
)

private fun sunsetLightColors() = lightColorScheme(
    primary = Color(0xFF9A3412),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFEDD5),
    onPrimaryContainer = Color(0xFF7C2D12),
    secondary = Color(0xFFBE185D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFFBF7F4),
    onBackground = Color(0xFF1C1917),
    surface = Color.White,
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF3EAE3),
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFE2D5CC),
    outlineVariant = Color(0xFFEDE4DC),
    error = Color(0xFFDC2626)
)

private fun sunsetDarkColors() = darkColorScheme(
    primary = Color(0xFFFB923C),
    onPrimary = Color(0xFF2E1004),
    primaryContainer = Color(0xFF7C2D12),
    onPrimaryContainer = Color(0xFFFFEDD5),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF3B0721),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = Color(0xFFFBBF24),
    background = Color(0xFF100C0A),
    onBackground = Color(0xFFFAF5F0),
    surface = Color(0xFF1B1512),
    onSurface = Color(0xFFFAF5F0),
    surfaceVariant = Color(0xFF281F1A),
    onSurfaceVariant = Color(0xFFA8A29E),
    outline = Color(0xFF3F3028),
    outlineVariant = Color(0xFF2F241E),
    error = Color(0xFFF87171)
)

private fun amethystLightColors() = lightColorScheme(
    primary = Color(0xFF5B21B6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFDB2777),
    background = Color(0xFFF7F5FC),
    onBackground = Color(0xFF181424),
    surface = Color.White,
    onSurface = Color(0xFF181424),
    surfaceVariant = Color(0xFFECE8F6),
    onSurfaceVariant = Color(0xFF544E66),
    outline = Color(0xFFD7D1E8),
    outlineVariant = Color(0xFFE7E2F4),
    error = Color(0xFFDC2626)
)

private fun amethystDarkColors() = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1E103D),
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = Color(0xFF115E59),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = Color(0xFFF472B6),
    background = Color(0xFF0B0914),
    onBackground = Color(0xFFF3F0FA),
    surface = Color(0xFF151224),
    onSurface = Color(0xFFF3F0FA),
    surfaceVariant = Color(0xFF201C36),
    onSurfaceVariant = Color(0xFFA39BB8),
    outline = Color(0xFF362F54),
    outlineVariant = Color(0xFF26213D),
    error = Color(0xFFF87171)
)

private fun colorSchemeFor(style: AppThemeStyle, darkTheme: Boolean): ColorScheme {
    return when (style) {
        AppThemeStyle.EMERALD -> if (darkTheme) emeraldDarkColors() else emeraldLightColors()
        AppThemeStyle.GLASS -> if (darkTheme) glassDarkColors() else glassLightColors()
        AppThemeStyle.SAPPHIRE -> if (darkTheme) sapphireDarkColors() else sapphireLightColors()
        AppThemeStyle.SUNSET -> if (darkTheme) sunsetDarkColors() else sunsetLightColors()
        AppThemeStyle.AMETHYST -> if (darkTheme) amethystDarkColors() else amethystLightColors()
    }
}

@Composable
fun isAppDarkTheme(): Boolean = LocalIsDarkTheme.current

@Composable
fun isGlassTheme(): Boolean = LocalThemeStyle.current.isGlass

@Composable
fun topBarContainerColor(): Color {
    val style = LocalThemeStyle.current
    val isDark = isAppDarkTheme()
    return when {
        style.isGlass && isDark -> Color(0xFF0C1524).copy(alpha = 0.72f)
        style.isGlass && !isDark -> Color.White.copy(alpha = 0.55f)
        isDark -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.primary
    }
}

@Composable
fun topBarContentColor(): Color {
    val style = LocalThemeStyle.current
    val isDark = isAppDarkTheme()
    return when {
        style.isGlass && isDark -> Color(0xFFF8FAFC)
        style.isGlass && !isDark -> Color(0xFF0F172A)
        isDark -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onPrimary
    }
}

@Composable
fun heroSurfaceColor(): Color {
    val isDark = isAppDarkTheme()
    return when (LocalThemeStyle.current) {
        AppThemeStyle.EMERALD -> if (isDark) Color(0xFF0B241B) else Color(0xFF0F5132)
        AppThemeStyle.GLASS -> if (isDark) Color(0xFF0B1F3A) else Color(0xFF0369A1)
        AppThemeStyle.SAPPHIRE -> if (isDark) Color(0xFF0F2547) else Color(0xFF1D4ED8)
        AppThemeStyle.SUNSET -> if (isDark) Color(0xFF2B130B) else Color(0xFF9A3412)
        AppThemeStyle.AMETHYST -> if (isDark) Color(0xFF1E113A) else Color(0xFF5B21B6)
    }
}

@Composable
fun heroElevatedColor(): Color {
    val isDark = isAppDarkTheme()
    return when (LocalThemeStyle.current) {
        AppThemeStyle.EMERALD -> if (isDark) Color(0xFF133A2C) else Color(0xFF146C43)
        AppThemeStyle.GLASS -> if (isDark) Color(0xFF153257) else Color(0xFF0284C7)
        AppThemeStyle.SAPPHIRE -> if (isDark) Color(0xFF173461) else Color(0xFF1E40AF)
        AppThemeStyle.SUNSET -> if (isDark) Color(0xFF421C10) else Color(0xFFC2410C)
        AppThemeStyle.AMETHYST -> if (isDark) Color(0xFF2F1B59) else Color(0xFF6D28D9)
    }
}

@Composable
fun heroGradientBrush(): Brush {
    val isDark = isAppDarkTheme()
    val colors = when (LocalThemeStyle.current) {
        AppThemeStyle.EMERALD -> if (isDark) listOf(Color(0xFF0B241B), Color(0xFF071610)) else listOf(Color(0xFF0F5132), Color(0xFF0A3A24))
        AppThemeStyle.GLASS -> if (isDark) listOf(Color(0xFF091B33), Color(0xFF0D2E38), Color(0xFF071121)) else listOf(Color(0xFF0369A1), Color(0xFF0F766E))
        AppThemeStyle.SAPPHIRE -> if (isDark) listOf(Color(0xFF0F2547), Color(0xFF09162B)) else listOf(Color(0xFF1D4ED8), Color(0xFF1E3A8A))
        AppThemeStyle.SUNSET -> if (isDark) listOf(Color(0xFF2B130B), Color(0xFF170B07)) else listOf(Color(0xFF9A3412), Color(0xFF7C2D12))
        AppThemeStyle.AMETHYST -> if (isDark) listOf(Color(0xFF1E113A), Color(0xFF100921)) else listOf(Color(0xFF5B21B6), Color(0xFF4C1D95))
    }
    return Brush.verticalGradient(colors)
}

@Composable
fun themedCardColors(): CardColors {
    return CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
}

@Composable
fun themedCardBorder(): BorderStroke {
    val isGlass = isGlassTheme()
    val isDark = isAppDarkTheme()
    return if (isGlass) {
        val brush = if (isDark) {
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
            )
        } else {
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.35f))
            )
        }
        BorderStroke(1.dp, brush)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
}

/**
 * Provides an atmospheric aurora mesh backdrop for Liquid Glass themes and a clean
 * solid background for standard themes.
 */
@Composable
fun AppThemedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isGlass = isGlassTheme()
    val isDark = isAppDarkTheme()

    if (!isGlass) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            content = content
        )
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val baseBrush = if (isDark) {
                    Brush.verticalGradient(
                        listOf(Color(0xFF060B16), Color(0xFF0B1628), Color(0xFF09131F))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFFDFF2FA), Color(0xFFEAF7F3), Color(0xFFEDE9FE))
                    )
                }
                drawRect(brush = baseBrush)

                // Ambient glowing orbs behind frosted cards
                val orb1 = if (isDark) Color(0xFF0EA5E9).copy(alpha = 0.24f) else Color(0xFF38BDF8).copy(alpha = 0.35f)
                val orb2 = if (isDark) Color(0xFF10B981).copy(alpha = 0.20f) else Color(0xFF34D399).copy(alpha = 0.30f)
                val orb3 = if (isDark) Color(0xFF8B5CF6).copy(alpha = 0.18f) else Color(0xFFA78BFA).copy(alpha = 0.28f)

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb1, Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.14f),
                        radius = size.width * 0.72f
                    ),
                    center = Offset(size.width * 0.15f, size.height * 0.14f),
                    radius = size.width * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb2, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.48f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.48f),
                    radius = size.width * 0.75f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(orb3, Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.86f),
                        radius = size.width * 0.70f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.86f),
                    radius = size.width * 0.70f
                )
            }
            content()
        }
    }
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme {
    val spec = tween<Color>(durationMillis = 900)
    return target.copy(
        primary = animateColorAsState(target.primary, spec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, spec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, spec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, spec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(target.secondary, spec, label = "secondary").value,
        onSecondary = animateColorAsState(target.onSecondary, spec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(target.secondaryContainer, spec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(target.onSecondaryContainer, spec, label = "onSecondaryContainer").value,
        tertiary = animateColorAsState(target.tertiary, spec, label = "tertiary").value,
        background = animateColorAsState(target.background, spec, label = "background").value,
        onBackground = animateColorAsState(target.onBackground, spec, label = "onBackground").value,
        surface = animateColorAsState(target.surface, spec, label = "surface").value,
        onSurface = animateColorAsState(target.onSurface, spec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, spec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, spec, label = "onSurfaceVariant").value,
        outline = animateColorAsState(target.outline, spec, label = "outline").value,
        outlineVariant = animateColorAsState(target.outlineVariant, spec, label = "outlineVariant").value,
        error = animateColorAsState(target.error, spec, label = "error").value
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeStyle: AppThemeStyle = AppThemeStyle.EMERALD,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val targetScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> colorSchemeFor(themeStyle, darkTheme)
    }

    val colorScheme = animatedColorScheme(targetScheme)

    CompositionLocalProvider(
        LocalThemeStyle provides themeStyle,
        LocalIsDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
