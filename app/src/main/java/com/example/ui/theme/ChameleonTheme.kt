package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

enum class ChameleonMood(val label: String, val customerBenefit: String) {
    AUTO("Chameleon Ledger 📜", "Adapts rustic tones to maximize buyer appraisal trust & perceived worth"),
    MIDAS_GOLD("Burnished Brass & Gold 🏆", "Deep walnut with burnished brass: elevates grail prestige"),
    VINTAGE_MOSS("Rustic Timber & Patina 🌲", "Aged oak with copper patina: inspires genuine heritage trust"),
    ELECTRIC_COBALT("Weathered Slate & Iron ⚡", "Charcoal & graphite grey shading: focuses clearance urgency"),
    RUBY_FLASH("Wax Seal & Burgundy 🔴", "Dark leather with wax seal crimson: spurs instant claims"),
    SUNSET_AMBER("Tobacco & Warm Hearth 🌅", "Roasted chestnut with hearth amber: warm yard sale bargaining")
}

data class ChameleonColors(
    val bgBottom: Color,
    val bgTop: Color,
    val surface: Color,
    val surfaceBorder: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val ambientGlow: Color
)

fun getChameleonPalette(mood: ChameleonMood, isDark: Boolean = true): ChameleonColors {
    if (!isDark) {
        return when (mood) {
            ChameleonMood.MIDAS_GOLD, ChameleonMood.AUTO -> ChameleonColors(
                bgBottom = Color(0xFFE7D9BE),
                bgTop = Color(0xFFF7EFE0),
                surface = Color(0xFFFBF6EB),
                surfaceBorder = Color(0xFF9C7A3C),
                primaryAccent = Color(0xFF6B4423),
                secondaryAccent = Color(0xFF4E2C1A),
                ambientGlow = Color(0xFFD4AF37).copy(alpha = 0.16f)
            )
            ChameleonMood.VINTAGE_MOSS -> ChameleonColors(
                bgBottom = Color(0xFFE1DEC9),
                bgTop = Color(0xFFF4F1E3),
                surface = Color(0xFFF9F7EE),
                surfaceBorder = Color(0xFF5B7462),
                primaryAccent = Color(0xFF3E5E49),
                secondaryAccent = Color(0xFF283A2E),
                ambientGlow = Color(0xFF5B8266).copy(alpha = 0.16f)
            )
            ChameleonMood.ELECTRIC_COBALT -> ChameleonColors(
                bgBottom = Color(0xFFE0DDD5),
                bgTop = Color(0xFFF3F0EA),
                surface = Color(0xFFFAF8F4),
                surfaceBorder = Color(0xFF6B7785),
                primaryAccent = Color(0xFF3D5064),
                secondaryAccent = Color(0xFF232F3D),
                ambientGlow = Color(0xFF5F758E).copy(alpha = 0.14f)
            )
            ChameleonMood.RUBY_FLASH -> ChameleonColors(
                bgBottom = Color(0xFFEAD7CE),
                bgTop = Color(0xFFF8EDE6),
                surface = Color(0xFFFDF6F2),
                surfaceBorder = Color(0xFF9E4446),
                primaryAccent = Color(0xFF8C2426),
                secondaryAccent = Color(0xFF4B1A1B),
                ambientGlow = Color(0xFF9E2A2B).copy(alpha = 0.14f)
            )
            ChameleonMood.SUNSET_AMBER -> ChameleonColors(
                bgBottom = Color(0xFFEAD8C0),
                bgTop = Color(0xFFF9EFE0),
                surface = Color(0xFFFDF7EE),
                surfaceBorder = Color(0xFFA66032),
                primaryAccent = Color(0xFF96441E),
                secondaryAccent = Color(0xFF4E2613),
                ambientGlow = Color(0xFFD97736).copy(alpha = 0.16f)
            )
        }
    }

    return when (mood) {
        ChameleonMood.MIDAS_GOLD -> ChameleonColors(
            bgBottom = Color(0xFF0E0B09),      // Deep roasted espresso
            bgTop = Color(0xFF281B11),         // Rich dark walnut brown
            surface = Color(0xFF1A1410),       // Rustic leather obsidian
            surfaceBorder = Color(0xFF574028), // Weathered brass border
            primaryAccent = Color(0xFFD4AF37), // Antique brass
            secondaryAccent = Color(0xFFF0DEB4),// Aged parchment gold
            ambientGlow = Color(0xFF9E782F).copy(alpha = 0.24f)
        )
        ChameleonMood.VINTAGE_MOSS -> ChameleonColors(
            bgBottom = Color(0xFF0D0F0C),      // Deep charcoal espresso
            bgTop = Color(0xFF1F241C),         // Worn woodland timber
            surface = Color(0xFF161914),       // Aged dark slate
            surfaceBorder = Color(0xFF3A453B), // Weathered pewter grey
            primaryAccent = Color(0xFF729B82), // Antique verdigris patina
            secondaryAccent = Color(0xFFD8E4DA),// Weathered paper grey
            ambientGlow = Color(0xFF42614B).copy(alpha = 0.22f)
        )
        ChameleonMood.ELECTRIC_COBALT -> ChameleonColors(
            bgBottom = Color(0xFF0C0E10),      // Cast iron black
            bgTop = Color(0xFF1D222A),         // Weathered slate grey
            surface = Color(0xFF151920),       // Dark pewter
            surfaceBorder = Color(0xFF394250), // Slate grey border
            primaryAccent = Color(0xFF8AA3BA), // Antique steel blue
            secondaryAccent = Color(0xFFDFE6ED),// Cool parchment grey
            ambientGlow = Color(0xFF45586E).copy(alpha = 0.22f)
        )
        ChameleonMood.RUBY_FLASH -> ChameleonColors(
            bgBottom = Color(0xFF110B0C),      // Deep mahogany black
            bgTop = Color(0xFF2D171A),         // Vintage cordovan leather
            surface = Color(0xFF1B1113),       // Worn leather surface
            surfaceBorder = Color(0xFF5A2C32), // Weathered seal border
            primaryAccent = Color(0xFFC2545E), // Vintage wax seal red
            secondaryAccent = Color(0xFFF2D5D8),// Dusty rose parchment
            ambientGlow = Color(0xFF8A2E38).copy(alpha = 0.24f)
        )
        ChameleonMood.SUNSET_AMBER -> ChameleonColors(
            bgBottom = Color(0xFF100B09),      // Charred oak black
            bgTop = Color(0xFF2B1D13),         // Roasted tobacco brown
            surface = Color(0xFF1A130E),       // Saddle leather surface
            surfaceBorder = Color(0xFF523926), // Aged copper border
            primaryAccent = Color(0xFFDB7C38), // Warm hearth amber
            secondaryAccent = Color(0xFFF3DEC8),// Warm antique parchment
            ambientGlow = Color(0xFFA65722).copy(alpha = 0.24f)
        )
        ChameleonMood.AUTO -> getChameleonPalette(ChameleonMood.MIDAS_GOLD, isDark = true)
    }
}

@Composable
fun ChameleonAdaptiveBackground(
    mood: ChameleonMood,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val rusticColors = MaterialTheme.rusticColors
    val themeSettings = LocalRusticThemeSettings.current
    val lowMemoryMode = LocalLowMemoryMode.current
    val isDark = rusticColors.isDarkTheme
    val targetColors = getChameleonPalette(mood, isDark = isDark)

    val animatedBgBottom by animateColorAsState(
        targetValue = targetColors.bgBottom,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "chameleonBottom"
    )
    val animatedBgTop by animateColorAsState(
        targetValue = targetColors.bgTop,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "chameleonTop"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        animatedBgTop,
                        animatedBgBottom
                    )
                )
            )
    ) {
        // Tactile rustic texture overlay (skipped when Low-RAM Performance Boost is active)
        if (!lowMemoryMode) {
            val textureRes = when {
                !isDark && themeSettings.textureMode == RusticTextureMode.WOODGRAIN_AND_PARCHMENT ->
                    R.drawable.img_rustic_parchment_bg
                !isDark -> R.drawable.img_rustic_parchment_bg
                themeSettings.textureMode == RusticTextureMode.TIMBER_AND_LEATHER ->
                    R.drawable.img_rustic_woodgrain_bg
                else -> R.drawable.img_rustic_woodgrain_bg
            }
            val textureAlpha = when {
                !isDark -> 0.42f
                themeSettings.textureMode == RusticTextureMode.TIMBER_AND_LEATHER -> 0.24f
                else -> 0.18f
            }
            Image(
                painter = painterResource(id = textureRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = textureAlpha,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Warm hearth vignette + subtle woodgrain/ledger rules & outer folio border
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        targetColors.ambientGlow,
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.15f),
                    radius = size.maxDimension * 0.74f
                ),
                radius = size.maxDimension * 0.74f,
                center = Offset(size.width * 0.5f, size.height * 0.15f)
            )

            // Subtle organic timber/paper grain lines
            val grainColor = if (isDark) {
                targetColors.primaryAccent.copy(alpha = 0.045f)
            } else {
                targetColors.primaryAccent.copy(alpha = 0.06f)
            }
            for (i in 1..4) {
                val x = size.width * (0.18f * i)
                val path = Path().apply {
                    moveTo(x, 0f)
                    cubicTo(
                        x + 18f,
                        size.height * 0.32f,
                        x - 16f,
                        size.height * 0.68f,
                        x + 6f,
                        size.height
                    )
                }
                drawPath(path = path, color = grainColor, style = Stroke(width = 1.4f))
            }

            // Faint vertical margin rule like a bound merchant folio
            val marginX = size.width * 0.045f
            drawLine(
                color = targetColors.primaryAccent.copy(alpha = if (isDark) 0.07f else 0.12f),
                start = Offset(marginX, 0f),
                end = Offset(marginX, size.height),
                strokeWidth = 1.5f
            )

            // Faint outer folio frame hairline
            drawRect(
                color = targetColors.surfaceBorder.copy(alpha = 0.25f),
                style = Stroke(width = 2f)
            )
        }
        content()
    }
}
