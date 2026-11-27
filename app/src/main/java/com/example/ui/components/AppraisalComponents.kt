package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.AutoRadarPreview
import com.example.data.api.PartnerConnectorType
import com.example.data.api.PriceTrajectoryPoint
import com.example.data.api.ThriftScanResult
import com.example.data.api.TrendDirection
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.WarmParchmentGrey

@Composable
fun StagedTagShotBanner(
    stagedBitmap: Bitmap?,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RusticCharcoal.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, AntiqueBrass),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("banner_staged_tag_shot")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (stagedBitmap != null && !stagedBitmap.isRecycled) {
                Image(
                    bitmap = stagedBitmap.asImageBitmap(),
                    contentDescription = "Staged primary item buffer",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SaddleLeatherDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        tint = AntiqueBrass,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "1/2 ITEM CAPTURED • SNAP TAG/HALLMARK NEXT",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
                Text(
                    text = "Press the scan bolt on the label or stamp for a combined Gemini appraisal.",
                    color = WarmParchmentGrey,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onClear,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("btn_clear_staged_buffer")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear staged item photo",
                    tint = AntiqueParchmentText
                )
            }
        }
    }
}

@Composable
fun AutoRadarValuePill(
    preview: AutoRadarPreview?,
    isAnalyzing: Boolean,
    errorMessage: String?,
    onAppraiseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = RusticCharcoal.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, RadarGreen.copy(alpha = 0.85f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("pill_auto_radar_value")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isAnalyzing) {
                CircularProgressIndicator(
                    color = RadarGreen,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Radar,
                    contentDescription = null,
                    tint = RadarGreen,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                if (preview != null) {
                    Text(
                        text = preview.itemName,
                        color = AntiqueParchmentText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Est. $${preview.estimatedLow.toInt()}–$${preview.estimatedHigh.toInt()} • ${preview.trendDirection.label}",
                        color = RadarGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (preview.trendCue.isNotBlank()) {
                        Text(
                            text = preview.trendCue,
                            color = WarmParchmentGrey,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = "AUTO-RADAR PAUSED",
                        color = AmberGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = errorMessage,
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "AUTO-RADAR SCANNING FRAME...",
                        color = RadarGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Hold steady over any item or tag for live value estimates",
                        color = WarmParchmentGrey,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (preview != null) {
                Button(
                    onClick = onAppraiseClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RadarGreen,
                        contentColor = RusticEbony
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_appraise_auto_radar")
                ) {
                    Text(
                        text = "Appraise",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyzingBufferBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = RusticCharcoal.copy(alpha = 0.95f),
        border = BorderStroke(1.5.dp, AntiqueBrass),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("banner_analyzing_buffer")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CircularProgressIndicator(
                color = AntiqueBrass,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "GEMINI GROUNDED APPRAISAL",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
                Text(
                    text = message,
                    color = AntiqueParchmentText,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AnalysisErrorCard(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = RusticCharcoal.copy(alpha = 0.96f)),
        border = BorderStroke(1.5.dp, AlertRed),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("card_analysis_error")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = AlertRed,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "APPRAISAL ERROR",
                    color = AlertRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
            Text(
                text = message,
                color = AntiqueParchmentText,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, RusticPewter),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_dismiss_analysis_error")
                ) {
                    Text(
                        text = "Dismiss",
                        color = WarmParchmentGrey,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (canRetry) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueBrass,
                            contentColor = RusticEbony
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_retry_buffer_analysis")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Retry Analysis",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PublicCompsComparisonCard(
    result: ThriftScanResult,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val compsText = result.publicCompsSummary.ifBlank {
        "Estimated from comparable sold and active listings ($${String.format("%.0f", result.estimatedValueLow)}–$${String.format("%.0f", result.estimatedValueHigh)} range)."
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_comps_promo_comparison"),
        colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, RusticPewter)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Public,
                    contentDescription = null,
                    tint = AntiqueBrass,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "PUBLIC COMPS & AD / SALES LETTER CHECK",
                    color = AntiqueBrass,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            Text(
                text = compsText,
                color = AntiqueParchmentText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontFamily = FontFamily.Serif
            )

            if (result.promoSalesComparison.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SaddleLeatherDark.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "RETAIL & PROMO CIRCULAR COMPARISON",
                            color = AmberGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                        Text(
                            text = result.promoSalesComparison,
                            color = WarmParchmentGrey,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontFamily = FontFamily.Serif
                        )
                    }
                }
            }

            if (result.groundingSources.isNotEmpty()) {
                Text(
                    text = "VERIFIED WEB SOURCES",
                    color = WarmParchmentGrey,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    result.groundingSources.forEachIndexed { index, source ->
                        val isSafeWebUrl = source.url.startsWith("https://", ignoreCase = true) ||
                            source.url.startsWith("http://", ignoreCase = true)
                        OutlinedButton(
                            onClick = {
                                if (isSafeWebUrl) {
                                    runCatching { uriHandler.openUri(source.url) }
                                }
                            },
                            enabled = isSafeWebUrl,
                            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("chip_grounding_source_$index")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = AntiqueBrass,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = source.title,
                                color = AntiqueParchmentText,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (result.webSearchQueries.isNotEmpty()) {
                Text(
                    text = "Search queries: ${result.webSearchQueries.take(3).joinToString(" • ")}",
                    color = WarmParchmentGrey,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TrendCatalystOutlookCard(
    result: ThriftScanResult,
    modifier: Modifier = Modifier
) {
    val badgeColor = when {
        result.isPriceDropping -> AlertRed
        result.trendDirection == TrendDirection.RISING -> RadarGreen
        result.trendDirection == TrendDirection.SEASONAL -> AmberGold
        else -> AntiqueBrass
    }
    val catalystText = result.trendCatalystSummary.ifBlank {
        "No sudden throwback revival, creator news, or upcoming media tie-in flagged; pricing reflects current collector demand."
    }
    val trajectoryPoints = remember(
        result.itemName,
        result.trendDirection,
        result.estimatedMarketPrice,
        result.priceTrajectoryPoints
    ) {
        result.resolvedPriceTrajectory()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_trend_outlook"),
        colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (result.isPriceDropping) {
                            Icons.AutoMirrored.Filled.TrendingDown
                        } else {
                            Icons.AutoMirrored.Filled.TrendingUp
                        },
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PRICE TRAJECTORY & CATALYSTS",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, badgeColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                        )
                        Text(
                            text = if (result.isPriceDropping) "Price Dropping" else result.trendDirection.label,
                            color = badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            if (result.isPriceDropping) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AlertRed.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("banner_price_dropping_alert")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = "Price dropping alert",
                            tint = AlertRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = result.sellUrgencyNote.ifBlank {
                                "Market curve is softening — consider selling soon through partner sales apps or Warner/media promo connectors below for extra profit."
                            },
                            color = AntiqueParchmentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            PriceTrajectoryChart(
                points = trajectoryPoints,
                isDropping = result.isPriceDropping,
                accentColor = badgeColor
            )

            Text(
                text = catalystText,
                color = AntiqueParchmentText,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                fontFamily = FontFamily.Serif
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF2B2110),
                border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Not guaranteed trend estimate notice",
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = result.trendDisclaimer.ifBlank { ThriftScanResult.DEFAULT_TREND_DISCLAIMER },
                        color = AmberGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun PriceTrajectoryChart(
    points: List<PriceTrajectoryPoint>,
    isDropping: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    if (points.size < 2) return
    val minPrice = points.minOf { it.price }
    val maxPrice = points.maxOf { it.price }
    val priceSpan = (maxPrice - minPrice).coerceAtLeast(1.0)
    val startPrice = points.first().price
    val endPrice = points.last().price
    val projectionColor = if (isDropping) AlertRed else accentColor

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = RusticObsidian,
        border = BorderStroke(1.dp, SaddleLeatherDark),
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_price_trajectory")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "90D HISTORY → +60D ESTIMATE",
                    color = WarmParchmentGrey,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Range $${minPrice.toInt()}–$${maxPrice.toInt()} • End Est. $${endPrice.toInt()}",
                    color = if (endPrice < startPrice) AlertRed else RadarGreen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
            ) {
                val padX = 12f
                val padY = 12f
                val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
                val usableH = (size.height - padY * 2f).coerceAtLeast(1f)

                // Subtle horizontal baseline grid
                for (i in 0..2) {
                    val y = padY + (usableH / 2f) * i
                    drawLine(
                        color = RusticPewter.copy(alpha = 0.35f),
                        start = Offset(padX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = 1f
                    )
                }

                val coords = points.mapIndexed { idx, pt ->
                    val x = padX + (idx.toFloat() / (points.size - 1)) * usableW
                    val normY = ((pt.price - minPrice) / priceSpan).toFloat()
                    val y = padY + (1f - normY) * usableH
                    Offset(x, y) to pt
                }

                val historyPath = Path()
                val projectedPath = Path()
                var startedHistory = false
                var startedProjected = false
                var lastHistoryOffset: Offset? = null

                coords.forEach { (ptOffset, point) ->
                    if (!point.isProjected) {
                        if (!startedHistory) {
                            historyPath.moveTo(ptOffset.x, ptOffset.y)
                            startedHistory = true
                        } else {
                            historyPath.lineTo(ptOffset.x, ptOffset.y)
                        }
                        lastHistoryOffset = ptOffset
                    } else {
                        if (!startedProjected) {
                            val anchor = lastHistoryOffset ?: ptOffset
                            projectedPath.moveTo(anchor.x, anchor.y)
                            startedProjected = true
                        }
                        projectedPath.lineTo(ptOffset.x, ptOffset.y)
                    }
                }

                if (startedHistory) {
                    drawPath(
                        path = historyPath,
                        color = AntiqueBrass,
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                    )
                }
                if (startedProjected) {
                    drawPath(
                        path = projectedPath,
                        color = projectionColor,
                        style = Stroke(
                            width = 4.5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    )
                }

                coords.forEach { (ptOffset, point) ->
                    val dotColor = if (point.isProjected) projectionColor else AntiqueBrass
                    drawCircle(
                        color = RusticObsidian,
                        radius = 7f,
                        center = ptOffset
                    )
                    drawCircle(
                        color = dotColor,
                        radius = 4.5f,
                        center = ptOffset
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = pt.label,
                            color = if (pt.isProjected) projectionColor else WarmParchmentGrey,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (pt.label == "Now") FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            text = "$${pt.price.toInt()}",
                            color = if (pt.isProjected) projectionColor else AntiqueParchmentText,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerSalesConnectorsCard(
    result: ThriftScanResult,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current
    var copiedConnectorId by remember(result.itemName) { mutableStateOf<String?>(null) }
    val connectors = remember(result.itemName, result.estimatedMarketPrice, result.trendDirection) {
        result.recommendedPartnerConnectors()
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_partner_sales_connectors"),
        colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            if (result.isPriceDropping) AlertRed.copy(alpha = 0.7f) else AntiqueBrass.copy(alpha = 0.65f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = null,
                    tint = AntiqueBrass,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "SALES APP & WARNER PROMO CONNECTORS",
                    color = AntiqueBrass,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            Text(
                text = if (result.isPriceDropping) {
                    "Price forecast shows a downward curve. Route this listing through partner sales apps or Warner/media promo spotlight channels now to capture extra profit."
                } else {
                    "Connect this find to partner marketplaces or promotional studio spotlight campaigns for higher net margin."
                },
                color = WarmParchmentGrey,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = FontFamily.Serif
            )

            connectors.forEachIndexed { index, connector ->
                val isWarner = connector.connectorType == PartnerConnectorType.WARNER_PROMO
                val highlight = if (isWarner) AmberGold else AntiqueBrass

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isWarner) SaddleLeatherDark.copy(alpha = 0.8f) else RusticObsidian,
                    border = BorderStroke(1.dp, highlight.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isWarner) Icons.Default.AutoAwesome else Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = highlight,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = connector.appName,
                                        color = AntiqueParchmentText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = AntiqueSerifFontFamily
                                    )
                                }
                                Text(
                                    text = "${connector.connectorType.badgeLabel} • +${connector.promoBoostPercent.toInt()}% Promo Lift",
                                    color = highlight,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = RadarGreen.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, RadarGreen.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "Est. $${String.format("%.2f", connector.estimatedNetPayout)} Net",
                                    color = RadarGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = connector.pitchHeadline,
                            color = WarmParchmentGrey,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontFamily = FontFamily.Serif
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val copyText = "${result.itemName} (${result.era}) — Est. Market $${String.format("%.0f", result.estimatedMarketPrice)}. ${connector.pitchHeadline} ${result.keyDetails.take(3).joinToString(" • ")}"
                                    clipboardManager.setText(AnnotatedString(copyText))
                                    copiedConnectorId = connector.id
                                },
                                border = BorderStroke(1.dp, highlight.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_copy_connector_pitch_$index")
                            ) {
                                Icon(
                                    imageVector = if (copiedConnectorId == connector.id) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    tint = highlight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (copiedConnectorId == connector.id) "Pitch Copied" else "Copy Pitch",
                                    color = AntiqueParchmentText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = {
                                    runCatching { uriHandler.openUri(connector.deepLinkUrl) }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = highlight,
                                    contentColor = RusticEbony
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("btn_open_connector_$index")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Open Channel",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AntiqueSerifFontFamily
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
