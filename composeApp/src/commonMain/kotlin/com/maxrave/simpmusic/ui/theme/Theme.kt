package com.maxrave.simpmusic.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme
import com.maxrave.domain.manager.DataStoreManager
import com.maxrave.simpmusic.expect.ui.SystemBarAppearanceEffect
import com.maxrave.simpmusic.expect.ui.platformDynamicColorScheme

/**
 * Semantic colors that sit outside the Material 3 ColorScheme.
 * Read them via [LocalAppColors] inside composables.
 */
@Immutable
data class AppColors(
    val favorite: Color,
    val lyricActive: Color,
    val shimmerBackground: Color,
    val shimmerLine: Color,
    val overlay: Color,
    val overlayHeavy: Color,
)

private val DarkAppColors =
    AppColors(
        favorite = favoriteColor,
        lyricActive = lyricActiveColor,
        shimmerBackground = shimmerBackground,
        shimmerLine = shimmerLine,
        overlay = overlay,
        overlayHeavy = blackMoreOverlay,
    )

// Overlays stay dark in both themes: they cover artwork, where content is always light.
private val LightAppColors =
    DarkAppColors.copy(
        shimmerBackground = shimmerBackgroundLight,
        shimmerLine = shimmerLineLight,
    )

val LocalAppColors = staticCompositionLocalOf { DarkAppColors }

/** The one corner every rounded artwork takes — covers, thumbnails, sleeves — as Spotify's 4dp. */
val ArtworkShape = RoundedCornerShape(4.dp)

/** True in dark theme. Provided by [AppTheme] so platform glass (blur/tint) can adapt reliably. */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

/**
 * Whether liquid-glass surfaces may actually draw glass.
 *
 * Provided by [AppTheme] from the user's setting; the default is true so previews and anything
 * composed outside [AppTheme] keep today's look. The setting row is Android-only, so Desktop always
 * provides true — its capsule player and detail-screen buttons are glass by design, with no switch.
 */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { true }

/**
 * Whether long text may scroll ([com.maxrave.simpmusic.extension.titleMarquee]). Provided by
 * [AppTheme] from the "Scroll long text" setting, and by the Desktop mini player window, which sits
 * outside it; true elsewhere, which is today's behaviour.
 */
val LocalTitleMarquee = staticCompositionLocalOf { true }

/** Whether the AMOLED theme is on: pure black pages, which the Desktop panels follow too ([desktopPanelDark]). */
val LocalIsAmoled = staticCompositionLocalOf { false }

/**
 * The dark scheme to use for immersive screens while the app itself is on the light theme.
 * Provided by [AppTheme], consumed by [ForceDarkContent]; null only outside of [AppTheme].
 */
val LocalForcedDarkColorScheme = staticCompositionLocalOf<ColorScheme?> { null }

/**
 * The app's own scheme and light/dark, as [AppTheme] resolved them, so [SheetTheme] can give a sheet
 * the app theme back inside a [ForceDarkContent] screen. Null/true only outside of [AppTheme].
 */
val LocalAppColorScheme = staticCompositionLocalOf<ColorScheme?> { null }
val LocalAppIsDark = staticCompositionLocalOf { true }

/**
 * True inside a sheet that [SheetTheme] took out of a [ForceDarkContent] screen: the sheet follows the
 * app theme while the page behind it stays dark, which the sheet's glass has to account for.
 */
val LocalSheetOverDarkScreen = staticCompositionLocalOf { false }

/** Parses "RRGGBB" or "AARRGGBB" (optionally "#"-prefixed) into a [Color]; null if malformed. */
fun parseThemeColorHex(hex: String): Color? {
    val clean = hex.trim().removePrefix("#")
    val argb =
        when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return null
        }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

/**
 * Neutral surfaces for the light theme, on a pure neutral-grey ramp (R=G=B, no seed tint);
 * primary/secondary/tertiary stay seed-derived.
 */
private fun ColorScheme.withNeutralLightSurfaces(): ColorScheme =
    copy(
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF1B1B1B),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF1B1B1B),
        surfaceVariant = Color(0xFFE2E2E2),
        onSurfaceVariant = Color(0xFF474747),
        surfaceTint = primary,
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFDADADA),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF1F1F1),
        surfaceContainerHigh = Color(0xFFECECEC),
        surfaceContainerHighest = Color(0xFFE6E6E6),
        outline = Color(0xFF777777),
        outlineVariant = Color(0xFFC7C7C7),
        inverseSurface = Color(0xFF303030),
        inverseOnSurface = Color(0xFFF1F1F1),
    )

/**
 * Full-screen tinted surfaces: blends the user's chosen seedColor directly into background,
 * cards, containers, and borders so the entire app changes tone instead of just accent buttons.
 */
private fun ColorScheme.withFullScreenTint(
    seedColor: Color,
    isDark: Boolean,
): ColorScheme {
    val baseBg = if (isDark) Color(0xFF09090B) else Color(0xFFF7F7F9)
    val bg = lerp(baseBg, seedColor, if (isDark) 0.28f else 0.16f)
    val surfLowest = lerp(if (isDark) Color(0xFF050507) else Color(0xFFFFFFFF), seedColor, if (isDark) 0.22f else 0.10f)
    val surfLow = lerp(if (isDark) Color(0xFF101014) else Color(0xFFF2F2F5), seedColor, if (isDark) 0.32f else 0.20f)
    val surf = lerp(if (isDark) Color(0xFF141419) else Color(0xFFECECF0), seedColor, if (isDark) 0.35f else 0.23f)
    val surfHigh = lerp(if (isDark) Color(0xFF1B1B22) else Color(0xFFE4E4EA), seedColor, if (isDark) 0.38f else 0.26f)
    val surfHighest = lerp(if (isDark) Color(0xFF23232C) else Color(0xFFDDDDE4), seedColor, if (isDark) 0.42f else 0.30f)
    val surfVariant = lerp(if (isDark) Color(0xFF282832) else Color(0xFFD6D6DF), seedColor, if (isDark) 0.44f else 0.32f)

    val isBgLight = bg.luminance() > 0.45f
    val mainText = if (isBgLight) Color(0xFF121214) else Color(0xFFF4F4F6)
    val subText = if (isBgLight) Color(0xFF42424A) else Color(0xFFC8C8D0)
    val borderColor = lerp(if (isBgLight) Color(0xFF888892) else Color(0xFF6E6E7A), seedColor, 0.35f)

    return copy(
        background = bg,
        onBackground = mainText,
        surface = bg,
        onSurface = mainText,
        surfaceVariant = surfVariant,
        onSurfaceVariant = subText,
        surfaceTint = seedColor,
        surfaceBright = surfHighest,
        surfaceDim = surfLowest,
        surfaceContainerLowest = surfLowest,
        surfaceContainerLow = surfLow,
        surfaceContainer = surf,
        surfaceContainerHigh = surfHigh,
        surfaceContainerHighest = surfHighest,
        outline = borderColor,
        outlineVariant = borderColor.copy(alpha = 0.5f),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppTheme(
    themeMode: String = DataStoreManager.THEME_MODE_DARK,
    themeColorSource: String = DataStoreManager.THEME_COLOR_DEFAULT,
    customThemeColor: Color? = null,
    liquidGlassEnabled: Boolean = true,
    titleMarquee: Boolean = true,
    content:
        @Composable()
        () -> Unit,
) {
    val isDark = isDarkTheme(themeMode)
    val isAmoled = themeMode == DataStoreManager.THEME_MODE_AMOLED
    val isCustomColor = themeColorSource == DataStoreManager.THEME_COLOR_CUSTOM
    val wallpaperScheme =
        if (themeColorSource == DataStoreManager.THEME_COLOR_WALLPAPER) {
            platformDynamicColorScheme(isDark)?.let { scheme ->
                if (isAmoled) scheme.copy(background = Color.Black, surface = Color.Black) else scheme
            }
        } else {
            null
        }
    val seedColor =
        if (isCustomColor) {
            customThemeColor ?: seed
        } else {
            seed
        }
    val colorScheme =
        wallpaperScheme
            ?: rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = isDark,
                isAmoled = isAmoled,
                style = if (isCustomColor) PaletteStyle.Fidelity else PaletteStyle.TonalSpot,
                modifyColorScheme = { cs ->
                    when {
                        isCustomColor && !isAmoled -> cs.withFullScreenTint(seedColor, isDark)
                        isDark -> cs
                        else -> cs.withNeutralLightSurfaces()
                    }
                },
            )
    val forcedDarkScheme =
        if (isDark) {
            colorScheme
        } else {
            rememberDynamicColorScheme(
                seedColor = seedColor,
                isDark = true,
                style = if (isCustomColor) PaletteStyle.Fidelity else PaletteStyle.TonalSpot,
                modifyColorScheme = { cs ->
                    if (isCustomColor) cs.withFullScreenTint(seedColor, true) else cs
                },
            )
        }
    SystemBarAppearanceEffect(isDark)
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        content = {
            CompositionLocalProvider(
                LocalRippleConfiguration provides SoftRippleConfiguration,
                LocalContentColor provides colorScheme.onSurfaceVariant,
                LocalAppColors provides if (isDark) DarkAppColors else LightAppColors,
                LocalIsDarkTheme provides isDark,
                LocalForcedDarkColorScheme provides forcedDarkScheme,
                LocalAppColorScheme provides colorScheme,
                LocalAppIsDark provides isDark,
                LocalLiquidGlassEnabled provides liquidGlassEnabled,
                LocalTitleMarquee provides titleMarquee,
                LocalIsAmoled provides isAmoled,
                content = content,
            )
        },
        typography = typo(colorScheme),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
private val SoftRippleConfiguration =
    RippleConfiguration(
        rippleAlpha =
            RippleAlpha(
                draggedAlpha = 0.06f,
                focusedAlpha = 0.04f,
                hoveredAlpha = 0.03f,
                pressedAlpha = 0.04f,
            ),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ForceDarkContent(content: @Composable () -> Unit) {
    val darkScheme = LocalForcedDarkColorScheme.current ?: MaterialTheme.colorScheme
    MaterialExpressiveTheme(
        colorScheme = darkScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides true,
                LocalIsDarkTheme provides true,
                LocalContentColor provides darkScheme.onSurfaceVariant,
                LocalAppColors provides DarkAppColors,
                content = content,
            )
        },
        typography = typo(darkScheme, forceDark = true),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SheetTheme(content: @Composable () -> Unit) {
    val appScheme = LocalAppColorScheme.current
    if (!LocalForceDarkText.current || appScheme == null) {
        content()
        return
    }
    val appIsDark = LocalAppIsDark.current
    MaterialExpressiveTheme(
        colorScheme = appScheme,
        content = {
            CompositionLocalProvider(
                LocalForceDarkText provides false,
                LocalSheetOverDarkScreen provides true,
                LocalIsDarkTheme provides appIsDark,
                LocalContentColor provides appScheme.onSurfaceVariant,
                LocalAppColors provides if (appIsDark) DarkAppColors else LightAppColors,
                content = content,
            )
        },
        typography = typo(appScheme, forceDark = false),
    )
}

@Composable
fun isDarkTheme(themeMode: String): Boolean =
    when (themeMode) {
        DataStoreManager.THEME_MODE_LIGHT -> false
        DataStoreManager.THEME_MODE_SYSTEM -> isSystemInDarkTheme()
        DataStoreManager.THEME_MODE_AMOLED -> true
        else -> true
    }