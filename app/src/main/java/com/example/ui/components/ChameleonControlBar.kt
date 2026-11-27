package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.AntiqueParchmentPaper
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticPaletteMode
import com.example.ui.theme.RusticTextureMode
import com.example.ui.theme.RusticThemeSettings
import com.example.ui.theme.RusticTypographyProfile
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.fontSetForProfile
import com.example.ui.theme.getChameleonPalette
import com.example.ui.theme.rusticColors
import com.example.ui.theme.rusticFonts

@Composable
fun ChameleonControlBar(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMood by viewModel.selectedChameleonMood.collectAsState()
    val rusticSettings by viewModel.rusticThemeSettings.collectAsState()
    val rusticColors = MaterialTheme.rusticColors
    val rusticFonts = MaterialTheme.rusticFonts
    val effectiveMood = viewModel.getEffectiveChameleonMood()
    val palette = getChameleonPalette(effectiveMood, isDark = rusticColors.isDarkTheme)

    var showSelectorDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = palette.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, palette.surfaceBorder),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable { showSelectorDialog = true }
            .testTag("btn_open_rustic_studio")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Default.Palette,
                    contentDescription = "Rustic Theme Studio",
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${rusticSettings.paletteMode.label} • ${rusticSettings.typographyProfile.label}",
                            color = palette.primaryAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = rusticFonts.headlineFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${rusticSettings.textureMode.label} • ${effectiveMood.label}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp,
                        fontFamily = rusticFonts.bodyFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = palette.primaryAccent
            ) {
                Text(
                    text = "STUDIO",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = rusticFonts.headlineFont,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    if (showSelectorDialog) {
        RusticStudioDialog(
            settings = rusticSettings,
            currentMood = selectedMood,
            onSelectPalette = viewModel::setRusticPaletteMode,
            onSelectTexture = viewModel::setRusticTextureMode,
            onSelectTypography = viewModel::setRusticTypographyProfile,
            onSelectMood = viewModel::setChameleonMood,
            onDismiss = { showSelectorDialog = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RusticStudioDialog(
    settings: RusticThemeSettings,
    currentMood: ChameleonMood,
    onSelectPalette: (RusticPaletteMode) -> Unit,
    onSelectTexture: (RusticTextureMode) -> Unit,
    onSelectTypography: (RusticTypographyProfile) -> Unit,
    onSelectMood: (ChameleonMood) -> Unit,
    onDismiss: () -> Unit
) {
    val rusticColors = MaterialTheme.rusticColors
    val rusticFonts = MaterialTheme.rusticFonts
    val colorScheme = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colorScheme.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colorScheme.primary)
                Column {
                    Text(
                        text = "Rustic Aesthetic Studio",
                        color = colorScheme.onSurface,
                        fontFamily = rusticFonts.headlineFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Preview warm palettes, textured backdrops & vintage fonts",
                        color = colorScheme.onSurfaceVariant,
                        fontFamily = rusticFonts.bodyFont,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Warm Color Direction
                StudioSectionHeader("1. WARM COLOR PALETTE")
                RusticPaletteMode.entries.forEach { mode ->
                    val isSelected = settings.paletteMode == mode
                    val swatchColors = when (mode) {
                        RusticPaletteMode.ESPRESSO_LEATHER -> listOf(RusticEbony, SaddleLeather, colorScheme.primary)
                        RusticPaletteMode.AGED_PARCHMENT -> listOf(AntiqueParchmentPaper, Color(0xFF9E472A), SaddleLeather)
                        RusticPaletteMode.AUTO_SOLAR -> listOf(RusticEbony, AntiqueParchmentPaper, colorScheme.secondary)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) colorScheme.primary else colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectPalette(mode) }
                            .testTag("option_palette_${mode.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                swatchColors.forEach { swatch ->
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.label,
                                    color = colorScheme.onSurface,
                                    fontFamily = rusticFonts.headlineFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = mode.subtitle,
                                    color = colorScheme.onSurfaceVariant,
                                    fontFamily = rusticFonts.bodyFont,
                                    fontSize = 11.sp
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // 2. Textured Background Style
                StudioSectionHeader("2. TEXTURED BACKDROP & CARDS")
                RusticTextureMode.entries.forEach { texture ->
                    val isSelected = settings.textureMode == texture
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) colorScheme.primary else colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectTexture(texture) }
                            .testTag("option_texture_${texture.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = texture.label,
                                    color = colorScheme.onSurface,
                                    fontFamily = rusticFonts.headlineFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = texture.subtitle,
                                    color = colorScheme.onSurfaceVariant,
                                    fontFamily = rusticFonts.bodyFont,
                                    fontSize = 11.sp
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // 3. Vintage Typography Profile
                StudioSectionHeader("3. VINTAGE TYPOGRAPHY")
                RusticTypographyProfile.entries.forEach { profile ->
                    val isSelected = settings.typographyProfile == profile
                    val previewFonts = fontSetForProfile(profile)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) colorScheme.primary else colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onSelectTypography(profile) }
                            .testTag("option_typography_${profile.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.label,
                                    color = colorScheme.onSurface,
                                    fontFamily = previewFonts.headlineFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = profile.subtitle,
                                    color = colorScheme.onSurfaceVariant,
                                    fontFamily = previewFonts.bodyFont,
                                    fontSize = 11.sp
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", tint = colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // 4. Chameleon Accent Tone
                StudioSectionHeader("4. CHAMELEON ACCENT TONE")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ChameleonMood.entries.forEach { mood ->
                        val isSelected = currentMood == mood
                        val moodPalette = getChameleonPalette(mood, isDark = rusticColors.isDarkTheme)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isSelected) moodPalette.primaryAccent.copy(alpha = 0.22f) else colorScheme.surfaceVariant,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) moodPalette.primaryAccent else colorScheme.outline
                            ),
                            modifier = Modifier
                                .clickable { onSelectMood(mood) }
                                .testTag("option_mood_${mood.name.lowercase()}")
                        ) {
                            Text(
                                text = mood.label,
                                color = if (isSelected) moodPalette.primaryAccent else colorScheme.onSurface,
                                fontFamily = rusticFonts.stampFont,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("btn_close_rustic_studio")
            ) {
                Text(
                    text = "Done",
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = rusticFonts.headlineFont
                )
            }
        }
    )
}

@Composable
private fun StudioSectionHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.primary,
        fontFamily = MaterialTheme.rusticFonts.stampFont,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.7.sp
    )
}
