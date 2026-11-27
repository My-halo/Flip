package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// =========================================================================
// BUNDLED LOCAL VINTAGE FONT FAMILIES
// =========================================================================

// Old Penmanship Calligraphy Font (Cursive quill penmanship for vintage letters & flourishes)
val OldPenmanshipFontFamily = FontFamily(
    Font(R.font.pinyon_script, FontWeight.Normal)
)

// Antique Engraved Serif Font (For sturdy vintage headlines, numerals, stamps and badges)
val AntiqueSerifFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Bold)
)

// Classic Old-School Book Serif (EB Garamond for readable ledger entries and catalog notes)
val VintageBookSerifFontFamily = FontFamily(
    Font(R.font.eb_garamond, FontWeight.Normal),
    Font(R.font.eb_garamond, FontWeight.SemiBold),
    Font(R.font.eb_garamond, FontWeight.Bold)
)

// Vintage Typewriter Ink Font (Special Elite for appraisal stamps, dates, prices & serial codes)
val VintageTypewriterFontFamily = FontFamily(
    Font(R.font.special_elite, FontWeight.Normal)
)

// Heritage Broadsheet Editorial Serif (Playfair Display)
val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Bold)
)

// Classic Warm Book Serif (Lora)
val LoraFontFamily = FontFamily(
    Font(R.font.lora, FontWeight.Normal),
    Font(R.font.lora, FontWeight.SemiBold),
    Font(R.font.lora, FontWeight.Bold)
)

// Homestead Mercantile Woodblock Display (Rye)
val RyeWoodblockFontFamily = FontFamily(
    Font(R.font.rye, FontWeight.Normal)
)

// =========================================================================
// SELECTABLE VINTAGE TYPOGRAPHY PROFILES
// =========================================================================

enum class RusticTypographyProfile(val label: String, val subtitle: String) {
    ANTIQUE_QUILL(
        label = "Antique Quill",
        subtitle = "Pinyon calligraphy, Cinzel engraved headers & EB Garamond"
    ),
    HERITAGE_BROADSHEET(
        label = "Heritage Broadsheet",
        subtitle = "Playfair Display editorial titles & warm Lora serif body"
    ),
    HOMESTEAD_WOODBLOCK(
        label = "Homestead Woodblock",
        subtitle = "Rye mercantile woodblock headlines & crisp Lora copy"
    )
}

@Immutable
data class RusticFontSet(
    val profile: RusticTypographyProfile = RusticTypographyProfile.ANTIQUE_QUILL,
    val displayFont: FontFamily = OldPenmanshipFontFamily,
    val headlineFont: FontFamily = AntiqueSerifFontFamily,
    val bodyFont: FontFamily = VintageBookSerifFontFamily,
    val stampFont: FontFamily = VintageTypewriterFontFamily
)

fun fontSetForProfile(profile: RusticTypographyProfile): RusticFontSet {
    return when (profile) {
        RusticTypographyProfile.ANTIQUE_QUILL -> RusticFontSet(
            profile = profile,
            displayFont = OldPenmanshipFontFamily,
            headlineFont = AntiqueSerifFontFamily,
            bodyFont = VintageBookSerifFontFamily,
            stampFont = VintageTypewriterFontFamily
        )
        RusticTypographyProfile.HERITAGE_BROADSHEET -> RusticFontSet(
            profile = profile,
            displayFont = PlayfairDisplayFontFamily,
            headlineFont = PlayfairDisplayFontFamily,
            bodyFont = LoraFontFamily,
            stampFont = VintageTypewriterFontFamily
        )
        RusticTypographyProfile.HOMESTEAD_WOODBLOCK -> RusticFontSet(
            profile = profile,
            displayFont = RyeWoodblockFontFamily,
            headlineFont = RyeWoodblockFontFamily,
            bodyFont = LoraFontFamily,
            stampFont = VintageTypewriterFontFamily
        )
    }
}

val LocalRusticFontSet = staticCompositionLocalOf { RusticFontSet() }

val MaterialTheme.rusticFonts: RusticFontSet
    @Composable
    @ReadOnlyComposable
    get() = LocalRusticFontSet.current

fun createRusticTypography(
    profile: RusticTypographyProfile = RusticTypographyProfile.ANTIQUE_QUILL,
    isDark: Boolean = true
): Typography {
    val fonts = fontSetForProfile(profile)
    val inkPrimary = if (isDark) AntiqueParchmentText else ChestnutInk
    val inkSecondary = if (isDark) WarmParchmentGrey else ChestnutMutedInk
    val inkMuted = if (isDark) AgedAshGrey else WeatheredStone
    val accent = if (isDark) AntiqueBrass else SaddleLeather

    val isWoodblock = profile == RusticTypographyProfile.HOMESTEAD_WOODBLOCK
    val isBroadsheet = profile == RusticTypographyProfile.HERITAGE_BROADSHEET

    return Typography(
        displayLarge = TextStyle(
            fontFamily = fonts.displayFont,
            fontWeight = if (isBroadsheet) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (isWoodblock) 34.sp else if (isBroadsheet) 38.sp else 44.sp,
            lineHeight = if (isWoodblock) 40.sp else if (isBroadsheet) 44.sp else 50.sp,
            letterSpacing = if (isWoodblock) 0.8.sp else 0.5.sp,
            color = inkPrimary
        ),
        displayMedium = TextStyle(
            fontFamily = fonts.displayFont,
            fontWeight = if (isBroadsheet) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (isWoodblock) 28.sp else if (isBroadsheet) 32.sp else 36.sp,
            lineHeight = if (isWoodblock) 34.sp else if (isBroadsheet) 38.sp else 42.sp,
            letterSpacing = 0.4.sp,
            color = inkPrimary
        ),
        displaySmall = TextStyle(
            fontFamily = fonts.displayFont,
            fontWeight = FontWeight.Normal,
            fontSize = if (isWoodblock) 24.sp else 30.sp,
            lineHeight = if (isWoodblock) 30.sp else 36.sp,
            letterSpacing = 0.2.sp,
            color = inkPrimary
        ),
        headlineLarge = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.Bold,
            fontSize = if (isWoodblock) 22.sp else 24.sp,
            lineHeight = 30.sp,
            letterSpacing = if (isWoodblock) 0.6.sp else 0.9.sp,
            color = inkPrimary
        ),
        headlineMedium = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.Bold,
            fontSize = if (isWoodblock) 18.sp else 20.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.7.sp,
            color = inkPrimary
        ),
        headlineSmall = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp,
            color = inkPrimary
        ),
        titleLarge = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.4.sp,
            color = inkPrimary
        ),
        titleMedium = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.35.sp,
            color = inkPrimary
        ),
        titleSmall = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.2.sp,
            color = inkSecondary
        ),
        bodyLarge = TextStyle(
            fontFamily = fonts.bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            letterSpacing = 0.2.sp,
            color = inkPrimary
        ),
        bodyMedium = TextStyle(
            fontFamily = fonts.bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.15.sp,
            color = inkSecondary
        ),
        bodySmall = TextStyle(
            fontFamily = fonts.bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            letterSpacing = 0.15.sp,
            color = inkMuted
        ),
        labelLarge = TextStyle(
            fontFamily = fonts.headlineFont,
            fontWeight = if (isWoodblock) FontWeight.Normal else FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.7.sp,
            color = accent
        ),
        labelMedium = TextStyle(
            fontFamily = fonts.stampFont,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp,
            color = inkSecondary
        ),
        labelSmall = TextStyle(
            fontFamily = fonts.stampFont,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.3.sp,
            color = inkMuted
        )
    )
}

// Default Rustic Theme Typography (preserves backward compatibility)
val Typography = createRusticTypography(
    profile = RusticTypographyProfile.ANTIQUE_QUILL,
    isDark = true
)

// =========================================================================
// CONVENIENCE OLD PENMANSHIP & VINTAGE STYLES
// =========================================================================

val OldPenmanshipHeadline = TextStyle(
    fontFamily = OldPenmanshipFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 32.sp,
    lineHeight = 38.sp,
    letterSpacing = 0.5.sp,
    color = AntiqueParchmentText
)

val OldPenmanshipSubheading = TextStyle(
    fontFamily = OldPenmanshipFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 24.sp,
    lineHeight = 30.sp,
    letterSpacing = 0.5.sp,
    color = AntiqueBrass
)

val OldPenmanshipBody = TextStyle(
    fontFamily = OldPenmanshipFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 20.sp,
    lineHeight = 26.sp,
    letterSpacing = 0.25.sp,
    color = AntiqueParchmentText
)
