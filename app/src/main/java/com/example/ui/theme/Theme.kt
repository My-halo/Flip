package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// =========================================================================
// SELECTABLE RUSTIC THEME SETTINGS (PALETTE • TEXTURE • TYPOGRAPHY)
// =========================================================================

enum class RusticPaletteMode(val label: String, val subtitle: String) {
    ESPRESSO_LEATHER(
        label = "Espresso & Leather",
        subtitle = "Deep roasted espresso, saddle brown & burnished brass"
    ),
    AGED_PARCHMENT(
        label = "Aged Parchment",
        subtitle = "Sun-warmed cream vellum, chestnut ink & copper accents"
    ),
    AUTO_SOLAR(
        label = "Auto Solar",
        subtitle = "Follows device light/dark mode with warm rustic tones"
    )
}

enum class RusticTextureMode(val label: String, val subtitle: String) {
    WOODGRAIN_AND_PARCHMENT(
        label = "Woodgrain + Parchment",
        subtitle = "Warm oak plank backdrop paired with aged parchment folio cards"
    ),
    TIMBER_AND_LEATHER(
        label = "Oak Timber + Leather",
        subtitle = "Dark weathered timber shell with stitched saddle-leather cards"
    )
}

@Immutable
data class RusticThemeSettings(
    val paletteMode: RusticPaletteMode = RusticPaletteMode.ESPRESSO_LEATHER,
    val textureMode: RusticTextureMode = RusticTextureMode.WOODGRAIN_AND_PARCHMENT,
    val typographyProfile: RusticTypographyProfile = RusticTypographyProfile.ANTIQUE_QUILL
)

val LocalRusticThemeSettings = staticCompositionLocalOf { RusticThemeSettings() }
val LocalLowMemoryMode = staticCompositionLocalOf { false }

// =========================================================================
// RUSTIC COLOR SCHEMES: DARK ESPRESSO LEATHER & LIGHT AGED PARCHMENT
// =========================================================================

private val RusticDarkColorScheme = darkColorScheme(
    primary = AntiqueBrass,
    onPrimary = RusticEbony,
    primaryContainer = SaddleLeatherDark,
    onPrimaryContainer = AntiqueParchmentText,
    secondary = HearthAmber,
    onSecondary = RusticEbony,
    secondaryContainer = WarmWalnut,
    onSecondaryContainer = AntiqueParchmentText,
    tertiary = AgedCopper,
    onTertiary = RusticEbony,
    tertiaryContainer = RusticPewter,
    onTertiaryContainer = AntiqueParchmentText,
    background = RusticEbony,
    onBackground = AntiqueParchmentText,
    surface = RusticObsidian,
    onSurface = AntiqueParchmentText,
    surfaceVariant = RusticCharcoal,
    onSurfaceVariant = WarmParchmentGrey,
    surfaceTint = AntiqueBrass,
    outline = RusticPewter,
    outlineVariant = RusticSlateDark,
    scrim = RusticEbony,
    error = VintageWaxSeal,
    onError = Color.White
)

private val RusticLightColorScheme = lightColorScheme(
    primary = SaddleLeather,
    onPrimary = VellumCreamSurface,
    primaryContainer = Color(0xFFE5D8C0),
    onPrimaryContainer = ChestnutInk,
    secondary = TerracottaRust,
    onSecondary = VellumCreamSurface,
    secondaryContainer = Color(0xFFEBDCCB),
    onSecondaryContainer = ChestnutInk,
    tertiary = TobaccoBrown,
    onTertiary = VellumCreamSurface,
    tertiaryContainer = Color(0xFFDFD3BF),
    onTertiaryContainer = ChestnutInk,
    background = AntiqueParchmentPaper,
    onBackground = ChestnutInk,
    surface = VellumCreamSurface,
    onSurface = ChestnutInk,
    surfaceVariant = AgedLinenVariant,
    onSurfaceVariant = ChestnutMutedInk,
    surfaceTint = SaddleLeather,
    outline = WeatheredStone,
    outlineVariant = Color(0xFFCBBBA4),
    scrim = RusticEbony,
    error = VintageWaxSeal,
    onError = Color.White
)

// =========================================================================
// CUSTOM RUSTIC PALETTE EXTENSION FOR FINE-GRAINED VINTAGE ACCENTS
// =========================================================================

@Immutable
data class RusticCustomColors(
    val isDarkTheme: Boolean = true,
    val textureMode: RusticTextureMode = RusticTextureMode.WOODGRAIN_AND_PARCHMENT,
    val ebonyBlack: Color = RusticEbony,
    val obsidianBlack: Color = RusticObsidian,
    val charcoalBlack: Color = RusticCharcoal,
    val castIron: Color = RusticIron,
    val darkSaddleLeather: Color = SaddleLeatherDark,
    val saddleLeather: Color = SaddleLeather,
    val warmWalnut: Color = WarmWalnut,
    val tobaccoBrown: Color = TobaccoBrown,
    val rawUmber: Color = VintageRawUmber,
    val darkSlateGrey: Color = RusticSlateDark,
    val slateGrey: Color = RusticSlateMedium,
    val pewterGrey: Color = RusticPewter,
    val weatheredStoneGrey: Color = WeatheredStone,
    val agedAshGrey: Color = AgedAshGrey,
    val parchmentGrey: Color = WarmParchmentGrey,
    val parchmentText: Color = AntiqueParchmentText,
    val parchmentPaper: Color = AntiqueParchmentPaper,
    val antiqueBrass: Color = AntiqueBrass,
    val burnishedGold: Color = BurnishedGold,
    val agedCopper: Color = AgedCopper,
    val hearthAmber: Color = HearthAmber,
    val vintageWaxSeal: Color = VintageWaxSeal,
    val antiquePatina: Color = AntiquePatina,
    // Adaptive tokens resolving cleanly for both Espresso Dark and Aged Parchment Light
    val cardTop: Color = RusticCharcoal,
    val cardBottom: Color = RusticObsidian,
    val cardInk: Color = AntiqueParchmentText,
    val cardMutedInk: Color = WarmParchmentGrey,
    val cardBorder: Color = AntiqueBrass,
    val stitchColor: Color = RusticPewter,
    val shellBarColor: Color = RusticObsidian
)

fun createRusticCustomColors(
    isDark: Boolean,
    textureMode: RusticTextureMode
): RusticCustomColors {
    return if (isDark) {
        when (textureMode) {
            RusticTextureMode.WOODGRAIN_AND_PARCHMENT -> RusticCustomColors(
                isDarkTheme = true,
                textureMode = textureMode,
                cardTop = Color(0xFF2B2118),       // Warm dark parchment-umber top
                cardBottom = Color(0xFF1A140F),    // Espresso parchment base
                cardInk = AntiqueParchmentText,
                cardMutedInk = WarmParchmentGrey,
                cardBorder = AntiqueBrass,
                stitchColor = AgedAshGrey,
                shellBarColor = RusticObsidian
            )
            RusticTextureMode.TIMBER_AND_LEATHER -> RusticCustomColors(
                isDarkTheme = true,
                textureMode = textureMode,
                cardTop = SaddleLeatherDark,       // Rich saddle-leather sheen
                cardBottom = Color(0xFF17110D),    // Stitched dark hide base
                cardInk = AntiqueParchmentText,
                cardMutedInk = WarmParchmentGrey,
                cardBorder = AgedCopper,
                stitchColor = BurnishedGold.copy(alpha = 0.65f),
                shellBarColor = RusticEbony
            )
        }
    } else {
        when (textureMode) {
            RusticTextureMode.WOODGRAIN_AND_PARCHMENT -> RusticCustomColors(
                isDarkTheme = false,
                textureMode = textureMode,
                cardTop = VellumCreamSurface,
                cardBottom = AntiqueParchmentPaper,
                cardInk = ChestnutInk,
                cardMutedInk = ChestnutMutedInk,
                cardBorder = SaddleLeather,
                stitchColor = WeatheredStone,
                shellBarColor = Color(0xFFF3E8D3)
            )
            RusticTextureMode.TIMBER_AND_LEATHER -> RusticCustomColors(
                isDarkTheme = false,
                textureMode = textureMode,
                cardTop = Color(0xFFEDE0CA),       // Warm rawhide / buff leather tint
                cardBottom = Color(0xFFE1D0B4),
                cardInk = ChestnutInk,
                cardMutedInk = SaddleLeatherDark,
                cardBorder = TerracottaRust,
                stitchColor = SaddleLeather,
                shellBarColor = Color(0xFFE8D8BE)
            )
        }
    }
}

val LocalRusticCustomColors = staticCompositionLocalOf { RusticCustomColors() }

/**
 * Accessor for the project's rustic palette tokens directly from MaterialTheme.
 */
val MaterialTheme.rusticColors: RusticCustomColors
    @Composable
    @ReadOnlyComposable
    get() = LocalRusticCustomColors.current

// =========================================================================
// APPLICATION THEME COMPOSABLES
// =========================================================================

val RusticShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun MyApplicationTheme(
    settings: RusticThemeSettings = RusticThemeSettings(),
    darkTheme: Boolean = when (settings.paletteMode) {
        RusticPaletteMode.ESPRESSO_LEATHER -> true
        RusticPaletteMode.AGED_PARCHMENT -> false
        RusticPaletteMode.AUTO_SOLAR -> isSystemInDarkTheme()
    },
    lowMemoryMode: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RusticDarkColorScheme else RusticLightColorScheme
    val typography = createRusticTypography(
        profile = settings.typographyProfile,
        isDark = darkTheme
    )
    val fontSet = fontSetForProfile(settings.typographyProfile)
    val rusticCustomColors = createRusticCustomColors(
        isDark = darkTheme,
        textureMode = settings.textureMode
    )

    CompositionLocalProvider(
        LocalRusticCustomColors provides rusticCustomColors,
        LocalRusticFontSet provides fontSet,
        LocalRusticThemeSettings provides settings,
        LocalLowMemoryMode provides lowMemoryMode
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = RusticShapes,
            content = content
        )
    }
}

/**
 * Descriptive alias for [MyApplicationTheme] emphasizing the vintage aesthetic.
 */
@Composable
fun RusticVintageTheme(
    settings: RusticThemeSettings = RusticThemeSettings(),
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MyApplicationTheme(settings = settings, darkTheme = darkTheme, content = content)
}
