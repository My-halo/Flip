package com.example.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.ThemePreferencesRepository
import com.example.ui.components.RusticStudioDialog
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RusticPaletteMode
import com.example.ui.theme.RusticTextureMode
import com.example.ui.theme.RusticThemeSettings
import com.example.ui.theme.RusticTypographyProfile
import com.example.ui.theme.createRusticCustomColors
import com.example.ui.theme.createRusticTypography
import com.example.ui.theme.fontSetForProfile
import com.example.ui.theme.getChameleonPalette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class RusticThemeTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun allVintageTypographyProfiles_generateDistinctFontFamilies() {
        val quill = fontSetForProfile(RusticTypographyProfile.ANTIQUE_QUILL)
        val broadsheet = fontSetForProfile(RusticTypographyProfile.HERITAGE_BROADSHEET)
        val woodblock = fontSetForProfile(RusticTypographyProfile.HOMESTEAD_WOODBLOCK)

        assertNotEquals(quill.displayFont, broadsheet.displayFont)
        assertNotEquals(broadsheet.displayFont, woodblock.displayFont)
        assertNotEquals(quill.bodyFont, broadsheet.bodyFont)

        RusticTypographyProfile.entries.forEach { profile ->
            val darkType = createRusticTypography(profile = profile, isDark = true)
            val lightType = createRusticTypography(profile = profile, isDark = false)
            assertNotEquals(darkType.bodyLarge.color, lightType.bodyLarge.color)
        }
    }

    @Test
    fun allWarmPalettesAndTextureModes_produceDistinctSurfaceTokens() {
        val darkParchment = createRusticCustomColors(
            isDark = true,
            textureMode = RusticTextureMode.WOODGRAIN_AND_PARCHMENT
        )
        val darkLeather = createRusticCustomColors(
            isDark = true,
            textureMode = RusticTextureMode.TIMBER_AND_LEATHER
        )
        val lightParchment = createRusticCustomColors(
            isDark = false,
            textureMode = RusticTextureMode.WOODGRAIN_AND_PARCHMENT
        )

        assertTrue(darkParchment.isDarkTheme)
        assertFalse(lightParchment.isDarkTheme)
        assertNotEquals(darkParchment.cardTop, darkLeather.cardTop)
        assertNotEquals(darkParchment.cardBottom, lightParchment.cardBottom)

        val darkChameleon = getChameleonPalette(ChameleonMood.MIDAS_GOLD, isDark = true)
        val lightChameleon = getChameleonPalette(ChameleonMood.MIDAS_GOLD, isDark = false)
        assertNotEquals(darkChameleon.bgTop, lightChameleon.bgTop)
    }

    @Test
    fun themePreferencesRepository_persistsPaletteTextureTypographyAndMood() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ThemePreferencesRepository(app)

        repo.setPaletteMode(RusticPaletteMode.AGED_PARCHMENT)
        repo.setTextureMode(RusticTextureMode.TIMBER_AND_LEATHER)
        repo.setTypographyProfile(RusticTypographyProfile.HOMESTEAD_WOODBLOCK)
        repo.setChameleonMood(ChameleonMood.SUNSET_AMBER)

        val savedSettings = repo.themeSettingsFlow.first()
        val savedMood = repo.chameleonMoodFlow.first()

        assertEquals(RusticPaletteMode.AGED_PARCHMENT, savedSettings.paletteMode)
        assertEquals(RusticTextureMode.TIMBER_AND_LEATHER, savedSettings.textureMode)
        assertEquals(RusticTypographyProfile.HOMESTEAD_WOODBLOCK, savedSettings.typographyProfile)
        assertEquals(ChameleonMood.SUNSET_AMBER, savedMood)
    }

    @Test
    fun rusticStudioDialog_switchesPaletteTextureAndTypographyLive() {
        var selectedPalette: RusticPaletteMode? = null
        var selectedTexture: RusticTextureMode? = null
        var selectedTypography: RusticTypographyProfile? = null

        val initialSettings = RusticThemeSettings(
            paletteMode = RusticPaletteMode.ESPRESSO_LEATHER,
            textureMode = RusticTextureMode.WOODGRAIN_AND_PARCHMENT,
            typographyProfile = RusticTypographyProfile.ANTIQUE_QUILL
        )

        composeRule.setContent {
            MyApplicationTheme(settings = initialSettings) {
                RusticStudioDialog(
                    settings = initialSettings,
                    currentMood = ChameleonMood.AUTO,
                    onSelectPalette = { selectedPalette = it },
                    onSelectTexture = { selectedTexture = it },
                    onSelectTypography = { selectedTypography = it },
                    onSelectMood = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithTag("option_palette_aged_parchment")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertEquals(RusticPaletteMode.AGED_PARCHMENT, selectedPalette)

        composeRule.onNodeWithTag("option_texture_timber_and_leather")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertEquals(RusticTextureMode.TIMBER_AND_LEATHER, selectedTexture)

        composeRule.onNodeWithTag("option_typography_heritage_broadsheet")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertEquals(RusticTypographyProfile.HERITAGE_BROADSHEET, selectedTypography)
    }
}
