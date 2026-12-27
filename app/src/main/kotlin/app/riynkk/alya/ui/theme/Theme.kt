/**
 * Alya Project (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package app.riynkk.alya.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

// Alya's default brand palette. DefaultThemeColor remains the sentinel for
// the optional Android system Dynamic Color palette; it is not the brand color.
val DefaultThemeColor = Color(0xFFED5564)
val AlyaThemeColor = Color(0xFF800020)
val AlyaGradientEnd = Color(0xFFA52A45)

// Used once to migrate the previously saved Amber default without changing
// Dynamic Color or custom palettes selected by the user.
internal val PreviousDefaultThemeColor = Color(0xFFFFA726)

// Compatibility aliases for existing Alya call sites.
val BlazeThemeColor = AlyaThemeColor
val BlazeGradientEnd = AlyaGradientEnd
val rymThemeColor = AlyaThemeColor
val rymGradientEnd = AlyaGradientEnd

/** Cards and sheets in pure-black dark. */
val BlazeBlackSurface = Color(0xFF141414)

/** A step above a card: search fields, chips, anything resting on one. */
val BlazeBlackSurfaceHigh = Color(0xFF1F1F1F)

// Compatibility aliases for existing Alya call sites.
val rymBlackSurface = BlazeBlackSurface
val rymBlackSurfaceHigh = BlazeBlackSurfaceHigh

@Composable
fun AlyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = AlyaThemeColor,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // Android 12+ uses the system wallpaper palette when Dynamic Color is selected.
    // Older Android versions fall back to Alya's maroon brand palette.
    val useSystemDynamicColor =
        themeColor == DefaultThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val seedColor = if (themeColor == DefaultThemeColor) AlyaThemeColor else themeColor

    // MaterialKolor derives paired foreground roles (onPrimary, onSurface, etc.)
    // from the active seed and appearance, keeping text contrast theme-aware.
    val baseColorScheme = if (useSystemDynamicColor) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        rememberDynamicColorScheme(
            seedColor = seedColor,
            isDark = darkTheme,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            style = PaletteStyle.TonalSpot
        )
    }

    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme) {
        if (darkTheme && pureBlack) baseColorScheme.pureBlack(true) else baseColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}

fun Bitmap.extractThemeColor(): Color {
    val colorsToPopulation = Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .swatches
        .associate { it.rgb to it.population }
    val rankedColors = Score.score(colorsToPopulation)
    return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
    val extractedColors = Palette.from(this)
        .maximumColorCount(64)
        .generate()
        .swatches
        .associate { it.rgb to it.population }

    val orderedColors = Score.score(extractedColors, 2, 0xff4285f4.toInt(), true)
        .sortedByDescending { Color(it).luminance() }

    return if (orderedColors.size >= 2)
        listOf(Color(orderedColors[0]), Color(orderedColors[1]))
    else
        listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

/** The pure-black dark scheme, matched to Blazify. */
fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = BlazeBlackSurface,
        surfaceContainer = BlazeBlackSurface,
        surfaceContainerHigh = BlazeBlackSurfaceHigh,
        surfaceContainerHighest = BlazeBlackSurfaceHigh,
        surfaceBright = BlazeBlackSurfaceHigh,
        surfaceVariant = BlazeBlackSurfaceHigh,
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
