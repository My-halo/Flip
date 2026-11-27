package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticTextureMode
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.rusticColors
import com.example.ui.theme.rusticFonts

/**
 * Framed antique mercantile folio card that adapts to the active Rustic texture mode:
 * - Woodgrain + Parchment: fine double-rule ledger framing & warm aged paper fiber sheen
 * - Oak Timber + Leather: stitched saddle-leather dashed seam & burnished brass corner rivets
 */
@Composable
fun RusticMercantileCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.rusticColors.cardBorder,
    containerTop: Color = MaterialTheme.rusticColors.cardTop,
    containerBottom: Color = MaterialTheme.rusticColors.cardBottom,
    cornerRadius: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val rusticColors = MaterialTheme.rusticColors
    val isTimberLeather = rusticColors.textureMode == RusticTextureMode.TIMBER_AND_LEATHER
    val contentInk = rusticColors.cardInk

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerBottom,
        border = BorderStroke(if (isTimberLeather) 1.5.dp else 1.2.dp, accentColor.copy(alpha = 0.65f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(containerTop, containerBottom)
                    )
                )
                .padding(3.dp)
                .border(
                    width = 0.8.dp,
                    color = rusticColors.stitchColor.copy(alpha = if (isTimberLeather) 0.45f else 0.55f),
                    shape = RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(2.dp))
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val inset = 8.dp.toPx()
                val rivetRadius = 2.1.dp.toPx()
                val studColor = accentColor.copy(alpha = 0.52f)

                // Corner brass hardware rivets
                drawCircle(studColor, rivetRadius, Offset(inset, inset))
                drawCircle(studColor, rivetRadius, Offset(size.width - inset, inset))
                drawCircle(studColor, rivetRadius, Offset(inset, size.height - inset))
                drawCircle(studColor, rivetRadius, Offset(size.width - inset, size.height - inset))

                if (isTimberLeather) {
                    // Saddle-stitch leather perimeter dash
                    val stitchInset = 5.dp.toPx()
                    drawRoundRect(
                        color = rusticColors.stitchColor.copy(alpha = 0.35f),
                        topLeft = Offset(stitchInset, stitchInset),
                        size = Size(
                            width = (size.width - stitchInset * 2).coerceAtLeast(0f),
                            height = (size.height - stitchInset * 2).coerceAtLeast(0f)
                        ),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(
                            width = 1.1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
                        )
                    )
                } else {
                    // Subtle aged parchment ruled grain lines
                    val fiberColor = accentColor.copy(alpha = if (rusticColors.isDarkTheme) 0.045f else 0.08f)
                    val step = 28.dp.toPx()
                    var y = step
                    while (y < size.height - 12f) {
                        drawLine(
                            color = fiberColor,
                            start = Offset(inset, y),
                            end = Offset(size.width - inset, y),
                            strokeWidth = 1f
                        )
                        y += step
                    }
                }
            }

            CompositionLocalProvider(LocalContentColor provides contentInk) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    content = content
                )
            }
        }
    }
}

/**
 * Double-ruled antique brass horizontal divider with diamond filigree center.
 */
@Composable
fun BrassRuleDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.rusticColors.cardBorder.copy(alpha = 0.55f)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
        Text(
            text = "✦",
            color = color,
            fontSize = 10.sp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(color)
        )
    }
}

/**
 * Vintage wax-seal or brass foundry stamp badge.
 */
@Composable
fun WaxSealStampBadge(
    text: String,
    isCrimsonSeal: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bg = if (isCrimsonSeal) VintageWaxSeal else SaddleLeatherDark
    val border = if (isCrimsonSeal) Color(0xFFD98880) else AntiqueBrass
    val ink = if (isCrimsonSeal) AntiqueParchmentText else AntiqueBrass

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = bg,
        border = BorderStroke(1.dp, border.copy(alpha = 0.8f))
    ) {
        Text(
            text = text.uppercase(),
            color = ink,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MaterialTheme.rusticFonts.stampFont,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

/**
 * Small engraved brass header plaque label.
 */
@Composable
fun AntiquePlaqueLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(4.dp),
        color = RusticEbony,
        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.65f))
    ) {
        Text(
            text = text,
            color = AntiqueBrass,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MaterialTheme.rusticFonts.headlineFont,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
