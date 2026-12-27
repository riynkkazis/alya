/**
 * Alya Project (C) 2026
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See NOTICE for contributors
 */

package app.riynkk.alya.ui.theme

import android.graphics.Bitmap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

val DefaultThemeColor = Color(0xFF800020)

// Fixed Alya brand accents. User-selected theme palettes remain independent.
val rymThemeColor = Color(0xFF800020)
val rymGradientEnd = Color(0xFFB34A5F)

/**
 * Cards and sheets in pure-black dark.
 *
 * The iPhone uses #0A0A0A here, but it reaches that colour from a #000000 page
 * only when someone has deliberately turned pure black on — its own dark mode
 * is a tonal one that starts the page at 4% and the card at 9%, so the card is
 * more than twice the brightness of what it sits on. Copying the iPhone's
 * pure-black number onto a page that is genuinely #000000 left a 4% card that
 * did not read as a card at all. These keep the true-black page and restore
 * the step up to it.
 */
val rymBlackSurface = Color(0xFF141414)

/** A step above a card: search fields, chips, anything resting on one. */
val rymBlackSurfaceHigh = Color(0xFF1F1F1F)

@Composable
fun AlyaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    content: @Composable () -> Unit,
) {
    // Use the selected Alya palette consistently instead of allowing wallpaper
    // dynamic colors to replace the brand maroon on Android 12+.
    val generatedScheme = rememberDynamicColorScheme(
        seedColor = themeColor,
        isDark = darkTheme,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
        style = PaletteStyle.TonalSpot
    )
    // Alya brand buttons use white foreground on the maroon primary.
    val baseColorScheme = if (themeColor == DefaultThemeColor) {
        generatedScheme.copy(
            primary = rymThemeColor,
            onPrimary = Color.White,
            secondary = rymThemeColor,
            onSecondary = Color.White,
            tertiary = rymThemeColor,
            onTertiary = Color.White,
            primaryContainer = rymThemeColor,
            onPrimaryContainer = Color.White,
            secondaryContainer = rymThemeColor,
            onSecondaryContainer = Color.White,
            tertiaryContainer = rymThemeColor,
            onTertiaryContainer = Color.White,
            inversePrimary = rymThemeColor
        )
    } else {
        generatedScheme
    }

    // Apply pureBlack modification if needed, similar to original logic
    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme) {
        if (darkTheme && pureBlack) {
            baseColorScheme.pureBlack(true)
        } else {
            baseColorScheme
        }
    }

    // Use standard MaterialTheme instead of MaterialExpressiveTheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography, // Use the defined AppTypography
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

/**
 * The pure-black dark scheme, matched to the iPhone build.
 *
 * Material generates every surface tone from the seed colour, so with a saturated
 * seed a "black" theme can still draw its cards in a tinted grey, and album-art
 * theming moved them about as the artwork changed. Blacking out `surface` and
 * `background` alone left every container role behind, which is most of what a
 * settings page is made of.
 *
 * These are the three steps the iPhone uses — black page, #0A0A0A card,
 * #121212 for anything sitting on a card — applied across the whole ramp so a
 * card is the same colour whatever is playing.
 */
fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceDim = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = rymBlackSurface,
        surfaceContainer = rymBlackSurface,
        surfaceContainerHigh = rymBlackSurfaceHigh,
        surfaceContainerHighest = rymBlackSurfaceHigh,
        surfaceBright = rymBlackSurfaceHigh,
        surfaceVariant = rymBlackSurfaceHigh,
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
