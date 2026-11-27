package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoundItem
import com.example.data.api.StagingBackdropStyle
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectionScanMatch
import com.example.data.model.CollectorCollection
import com.example.data.model.GrippedItem
import com.example.ui.SetAppraisalUiState
import com.example.ui.ShowcaseGenUiState
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageBookSerifFontFamily
import com.example.ui.theme.VintageTypewriterFontFamily
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import com.example.util.LocalScanLogStorage

@Composable
fun CollectionMatchAlertBanner(
    match: CollectionScanMatch?,
    onOpenStudio: (CollectionScanMatch) -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = match != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        if (match != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("collection_match_banner"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1C12)),
                border = BorderStroke(1.5.dp, AntiqueBrass)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CollectionsBookmark,
                                contentDescription = "Collection Match",
                                tint = AntiqueBrass,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (match.willCompleteSet) {
                                    "COMPLETES YOUR COLLECTION! (${match.matchScore}% FIT)"
                                } else {
                                    "ASSISTS COLLECTION SET (${match.matchScore}% FIT)"
                                },
                                color = if (match.willCompleteSet) AmberGold else AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                        IconButton(
                            onClick = { onDismiss(match.matchKey) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss collection match",
                                tint = WarmParchmentGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = "${match.collection.collectionName} -> ${match.matchedSlotLabel}",
                        color = AntiqueParchmentText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Found: ${match.candidateItemName} • +$${String.format("%.0f", match.estimatedUpliftDollars)} Set Boost • Est. Set Value $${String.format("%.0f", match.estimatedCompleteSetValueAfterAdd)}",
                        color = AmberGold,
                        fontSize = 11.sp,
                        fontFamily = VintageBookSerifFontFamily,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { onOpenStudio(match) },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_banner_open_collection_studio")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = RusticEbony,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Preview With My Pieces, AI Showcase & ROI",
                            color = RusticEbony,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetCompletionStudioSheet(
    collection: CollectorCollection,
    candidateName: String,
    candidateSlotLabel: String,
    candidateBitmap: Bitmap?,
    candidateImageUrl: String,
    candidateBuyPrice: Double,
    candidateMarketPrice: Double,
    showcaseState: ShowcaseGenUiState,
    setAppraisalState: SetAppraisalUiState,
    onGenerateShowcase: (StagingBackdropStyle) -> Unit,
    onRefreshAppraisal: () -> Unit,
    onPinCandidateToSet: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedBackdrop by remember { mutableStateOf(StagingBackdropStyle.FARMHOUSE_HUTCH) }
    var candidateAdded by remember(collection.id, candidateName) { mutableStateOf(false) }

    // Async load bitmaps for owned Haul/Scan Log pieces
    val ownedBitmaps = remember(collection.id, collection.ownedPieces.size) {
        mutableStateListOf<Pair<CollectionOwnedPiece, Bitmap?>>()
    }
    LaunchedEffect(collection.id, collection.ownedPieces) {
        ownedBitmaps.clear()
        collection.ownedPieces.forEach { piece ->
            val bmp = LocalScanLogStorage.loadScanThumbnail(piece.imageUrl)
            ownedBitmaps.add(piece to bmp)
        }
    }

    var loadedCandidateBitmap by remember(candidateImageUrl, candidateBitmap) {
        mutableStateOf(candidateBitmap)
    }
    LaunchedEffect(candidateImageUrl, candidateBitmap) {
        if (loadedCandidateBitmap == null && candidateImageUrl.isNotBlank()) {
            loadedCandidateBitmap = LocalScanLogStorage.loadScanThumbnail(candidateImageUrl)
        }
    }

    val baselinePartsSum = (collection.ownedPieces.sumOf { it.estimatedValue } + candidateMarketPrice)
        .coerceAtLeast(10.0)
    val baselineCost = (collection.ownedPieces.sumOf { it.buyCost } + candidateBuyPrice)
        .coerceAtLeast(1.0)
    val willComplete = collection.missingSlotLabels().size <= 1
    val fallbackSetVal = maxOf(
        collection.estimatedCompleteSetValue,
        baselinePartsSum * if (willComplete) 1.28 else 1.15
    )

    val aiAppraisal = (setAppraisalState as? SetAppraisalUiState.Success)
        ?.takeIf { it.collectionId == collection.id }
        ?.appraisal

    val dispPartsSum = aiAppraisal?.individualSumUsd ?: baselinePartsSum
    val dispSetVal = aiAppraisal?.completeSetValueUsd ?: fallbackSetVal
    val dispUplift = aiAppraisal?.upliftDollars ?: (dispSetVal - dispPartsSum).coerceAtLeast(0.0)
    val dispUpliftPct = aiAppraisal?.upliftPercent ?: ((dispUplift / dispPartsSum) * 100.0)
    val dispNetReturn = aiAppraisal?.projectedNetReturnUsd ?: (dispSetVal - baselineCost).coerceAtLeast(0.0)
    val dispRoiPct = aiAppraisal?.projectedRoiPercent ?: (((dispSetVal - baselineCost) / baselineCost) * 100.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RusticObsidian,
        contentColor = AntiqueParchmentText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("sheet_set_completion_studio"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Set Progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = collection.collectionName,
                        fontFamily = OldPenmanshipFontFamily,
                        fontSize = 28.sp,
                        color = AntiqueBrass
                    )
                    Text(
                        text = "${collection.category} • Slot: $candidateSlotLabel",
                        fontFamily = AntiqueSerifFontFamily,
                        fontSize = 12.sp,
                        color = WarmParchmentGrey
                    )
                }
                WaxSealStampBadge(
                    text = if (willComplete) "COMPLETES SET" else "${collection.ownedCount + 1}/${collection.totalSlotsCount} SET",
                    isCrimsonSeal = willComplete
                )
            }

            LinearProgressIndicator(
                progress = {
                    ((collection.ownedCount + 1).toFloat() / collection.totalSlotsCount.toFloat()).coerceIn(0f, 1f)
                },
                color = AntiqueBrass,
                trackColor = RusticCharcoal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            // 1. Complete-Set Value Uplift & Possible Return Card
            RusticMercantileCard(
                modifier = Modifier.fillMaxWidth().testTag("card_set_uplift_roi"),
                accentColor = AntiqueBrass,
                containerTop = SaddleLeatherDark.copy(alpha = 0.72f),
                containerBottom = RusticCharcoal
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (aiAppraisal != null) "AI COMPLETE-SET VALUE & ROI" else "ESTIMATED SET UPLIFT & RETURN",
                            color = AntiqueBrass,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                    TextButton(
                        onClick = onRefreshAppraisal,
                        enabled = setAppraisalState !is SetAppraisalUiState.Loading
                    ) {
                        Text(
                            text = if (setAppraisalState is SetAppraisalUiState.Loading) "Appraising..." else "AI Re-Appraise",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                BrassRuleDivider(modifier = Modifier.padding(vertical = 6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StudioMetricColumn("PARTS SUM", "$${String.format("%.0f", dispPartsSum)}", AntiqueParchmentText)
                    StudioMetricColumn("SET VALUE", "$${String.format("%.0f", dispSetVal)}", AntiqueBrass)
                    StudioMetricColumn("SET BOOST", "+$${String.format("%.0f", dispUplift)} (+${dispUpliftPct.toInt()}%)", RadarGreen)
                    StudioMetricColumn("NET ROI", "+$${String.format("%.0f", dispNetReturn)} (${dispRoiPct.toInt()}%)", AmberGold)
                }

                if (aiAppraisal != null && aiAppraisal.collectorRationale.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = aiAppraisal.collectorRationale,
                        color = AntiqueParchmentText,
                        fontSize = 12.sp,
                        fontFamily = VintageBookSerifFontFamily
                    )
                } else if (setAppraisalState is SetAppraisalUiState.Error) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AI set appraisal note: ${setAppraisalState.message}",
                        color = AlertRed,
                        fontSize = 11.sp
                    )
                }
            }

            // 2. Collector Photo Board (Side-by-side real owned pieces + candidate)
            Card(
                colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
                border = BorderStroke(1.dp, RusticPewter),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("card_collection_photo_board")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                        Text(
                            text = "COLLECTOR PHOTO BOARD (${ownedBitmaps.size} OWNED + CANDIDATE)",
                            color = AntiqueBrass,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ownedBitmaps.forEach { (piece, bmp) ->
                            PhotoBoardPieceTile(
                                badge = "OWNED • ${piece.sourceType}",
                                badgeColor = AntiquePatina,
                                title = piece.title,
                                slotLabel = piece.slotLabel,
                                valueLabel = "Est $${piece.estimatedValue.toInt()}",
                                bitmap = bmp
                            )
                        }
                        PhotoBoardPieceTile(
                            badge = "CANDIDATE MATCH",
                            badgeColor = AntiqueBrass,
                            title = candidateName,
                            slotLabel = candidateSlotLabel,
                            valueLabel = "Ask $${candidateBuyPrice.toInt()} -> $${candidateMarketPrice.toInt()}",
                            bitmap = loadedCandidateBitmap
                        )
                    }
                }
            }

            // 3. AI-Generated Staged Showcase Composite
            Card(
                colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
                border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("card_ai_staged_showcase")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                        Text(
                            text = "AI STAGED SHOWCASE COMPOSITE",
                            color = AntiqueBrass,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }

                    Text(
                        text = "Choose a rustic display setting to render your owned pieces staged alongside $candidateName:",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = VintageBookSerifFontFamily
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StagingBackdropStyle.entries.forEach { style ->
                            FilterChip(
                                selected = selectedBackdrop == style,
                                onClick = { selectedBackdrop = style },
                                label = { Text(style.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AntiqueBrass,
                                    selectedLabelColor = RusticEbony,
                                    containerColor = RusticObsidian,
                                    labelColor = AntiqueParchmentText
                                )
                            )
                        }
                    }

                    when (val state = showcaseState) {
                        is ShowcaseGenUiState.Idle -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RusticObsidian,
                                border = BorderStroke(1.dp, RusticPewter),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Tap Generate Staged Preview below to see all pieces styled together on a ${selectedBackdrop.label}.",
                                    color = WarmParchmentGrey,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Serif,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        is ShowcaseGenUiState.Loading -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = SaddleLeatherDark.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, AntiqueBrass),
                                modifier = Modifier.fillMaxWidth().height(170.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(color = AntiqueBrass)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Staging your collection on ${selectedBackdrop.label} (30-60s)...",
                                        color = AntiqueParchmentText,
                                        fontSize = 12.sp,
                                        fontFamily = AntiqueSerifFontFamily
                                    )
                                }
                            }
                        }
                        is ShowcaseGenUiState.Success -> {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Image(
                                    bitmap = state.bitmap.asImageBitmap(),
                                    contentDescription = "AI Staged Collection Showcase",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.5.dp, AntiqueBrass, RoundedCornerShape(10.dp))
                                )
                                Text(
                                    text = "Staged on ${state.style.label} • Generated with Firebase AI Logic",
                                    color = AmberGold,
                                    fontSize = 10.sp,
                                    fontFamily = VintageTypewriterFontFamily
                                )
                            }
                        }
                        is ShowcaseGenUiState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF311515),
                                border = BorderStroke(1.dp, AlertRed),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = AlertRed)
                                    Text(
                                        text = state.message,
                                        color = AntiqueParchmentText,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onGenerateShowcase(selectedBackdrop) },
                        enabled = showcaseState !is ShowcaseGenUiState.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_generate_ai_showcase")
                    ) {
                        Icon(
                            imageVector = if (showcaseState is ShowcaseGenUiState.Success) Icons.Default.Refresh else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AntiqueBrass,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (showcaseState is ShowcaseGenUiState.Success) {
                                "Re-Stage Showcase (${selectedBackdrop.label})"
                            } else {
                                "Generate Staged Showcase"
                            },
                            color = AntiqueBrass,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, RusticPewter),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Close", color = WarmParchmentGrey, fontFamily = AntiqueSerifFontFamily)
                }
                Button(
                    onClick = {
                        if (!candidateAdded) {
                            onPinCandidateToSet()
                            candidateAdded = true
                        }
                    },
                    enabled = !candidateAdded,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (candidateAdded) RadarGreen else AntiqueBrass
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_pin_candidate_to_set")
                ) {
                    Icon(
                        imageVector = if (candidateAdded) Icons.Default.Check else Icons.Default.Add,
                        contentDescription = null,
                        tint = RusticEbony,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (candidateAdded) "Added to Collection" else "Pin Piece Into Set",
                        color = RusticEbony,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun StudioMetricColumn(label: String, value: String, color: Color) {
    Column {
        Text(label, color = WarmParchmentGrey, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, fontFamily = VintageTypewriterFontFamily)
    }
}

@Composable
private fun PhotoBoardPieceTile(
    badge: String,
    badgeColor: Color,
    title: String,
    slotLabel: String,
    valueLabel: String,
    bitmap: Bitmap?
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = RusticObsidian,
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.8f)),
        modifier = Modifier.width(136.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = badgeColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = badge,
                    color = badgeColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            if (bitmap != null && !bitmap.isRecycled) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SaddleLeatherDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CollectionsBookmark,
                        contentDescription = null,
                        tint = AntiqueBrass,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Text(
                text = title,
                color = AntiqueParchmentText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = slotLabel,
                color = WarmParchmentGrey,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = valueLabel,
                color = AmberGold,
                fontSize = 10.sp,
                fontFamily = VintageTypewriterFontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateCollectionDialog(
    haulItems: List<GrippedItem>,
    foundItems: List<FoundItem>,
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        category: String,
        eraOrMaker: String,
        slots: List<String>,
        ownedPieces: List<CollectionOwnedPiece>,
        syncMissingToWishlist: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Ceramics & Glass") }
    var eraOrMaker by remember { mutableStateOf("") }
    var slotsText by remember { mutableStateOf("") }
    var syncWishlist by remember { mutableStateOf(true) }

    val selectedHaulIds = remember { mutableStateListOf<Long>() }
    val selectedFoundIds = remember { mutableStateListOf<Long>() }

    val categories = listOf("Ceramics & Glass", "Collectibles", "Vintage Clothing", "Watches & Jewelry", "Vinyl & Audio", "Retro Gaming")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        titleContentColor = AntiqueBrass,
        title = {
            Text(
                text = "New Named Collector Set",
                fontFamily = OldPenmanshipFontFamily,
                fontSize = 26.sp,
                color = AntiqueBrass
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Quick Collector Set Presets:", color = WarmParchmentGrey, fontSize = 11.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CollectionMatcherEngine.PRESET_TEMPLATES.forEach { preset ->
                        FilterChip(
                            selected = name == preset.name,
                            onClick = {
                                name = preset.name
                                category = preset.category
                                eraOrMaker = preset.eraOrMaker
                                slotsText = preset.slots.joinToString(", ")
                            },
                            label = { Text(preset.name, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticCharcoal,
                                labelColor = AntiqueParchmentText
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Collection Name", fontSize = 12.sp) },
                    placeholder = { Text("e.g., Pyrex Butterprint 4-Pc Set", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_collection_name"),
                    colors = rusticFieldColors()
                )

                OutlinedTextField(
                    value = eraOrMaker,
                    onValueChange = { eraOrMaker = it },
                    label = { Text("Maker / Era (Optional)", fontSize = 12.sp) },
                    placeholder = { Text("e.g., Pyrex 1957 or Mid-Century Brass", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )

                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaddleLeather,
                                selectedLabelColor = AntiqueBrass,
                                containerColor = RusticCharcoal,
                                labelColor = WarmParchmentGrey
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = slotsText,
                    onValueChange = { slotsText = it },
                    label = { Text("Target Pieces / Slots (comma-separated)", fontSize = 12.sp) },
                    placeholder = { Text("e.g., 401 Small Bowl, 402 Medium Bowl, 403 Large Bowl", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_collection_slots"),
                    colors = rusticFieldColors()
                )

                if (haulItems.isNotEmpty() || foundItems.isNotEmpty()) {
                    Text(
                        text = "Link Owned Pieces from Haul & Scan Log:",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    haulItems.take(5).forEach { item ->
                        val checked = item.id in selectedHaulIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedHaulIds.remove(item.id) else selectedHaulIds.add(item.id)
                                }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedHaulIds.add(item.id) else selectedHaulIds.remove(item.id)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = AntiqueBrass, checkmarkColor = RusticEbony)
                            )
                            Text(
                                text = "[Haul] ${item.title} ($${item.estResalePrice.toInt()})",
                                color = AntiqueParchmentText,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    foundItems.take(5).forEach { found ->
                        val checked = found.id in selectedFoundIds
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedFoundIds.remove(found.id) else selectedFoundIds.add(found.id)
                                }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) selectedFoundIds.add(found.id) else selectedFoundIds.remove(found.id)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = AntiqueBrass, checkmarkColor = RusticEbony)
                            )
                            Text(
                                text = "[Log] ${found.name} ($${found.estimatedPrice.toInt()})",
                                color = AntiqueParchmentText,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sync missing slots to Wishlist Alerts",
                        color = AntiqueParchmentText,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = syncWishlist,
                        onCheckedChange = { syncWishlist = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val slots = slotsText.split(",", ";").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                    if (name.isNotBlank() && slots.isNotEmpty()) {
                        val linked = mutableListOf<CollectionOwnedPiece>()
                        selectedHaulIds.forEachIndexed { idx, id ->
                            haulItems.firstOrNull { it.id == id }?.let { item ->
                                val assignedSlot = slots.getOrElse(linked.size) { item.title }
                                linked.add(
                                    CollectionOwnedPiece(
                                        slotLabel = assignedSlot,
                                        title = item.title,
                                        imageUrl = item.imagePath,
                                        sourceType = "HAUL",
                                        sourceId = item.id.toString(),
                                        estimatedValue = item.estResalePrice,
                                        buyCost = item.buyPrice
                                    )
                                )
                            }
                        }
                        selectedFoundIds.forEach { id ->
                            foundItems.firstOrNull { it.id == id }?.let { found ->
                                val assignedSlot = slots.getOrElse(linked.size) { found.name }
                                linked.add(
                                    CollectionOwnedPiece(
                                        slotLabel = assignedSlot,
                                        title = found.name,
                                        imageUrl = found.imageUrl,
                                        sourceType = "SCAN_LOG",
                                        sourceId = found.id.toString(),
                                        estimatedValue = found.estimatedPrice,
                                        buyCost = found.thriftPrice
                                    )
                                )
                            }
                        }
                        onCreate(name, category, eraOrMaker, slots, linked, syncWishlist)
                    }
                },
                enabled = name.isNotBlank() && slotsText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                modifier = Modifier.testTag("btn_confirm_create_collection")
            ) {
                Text("Create Set", color = RusticEbony, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = WarmParchmentGrey)
            }
        }
    )
}

@Composable
fun PinToCollectionDialog(
    itemTitle: String,
    collections: List<CollectorCollection>,
    onDismiss: () -> Unit,
    onSelectSlot: (CollectorCollection, String) -> Unit
) {
    var selectedCollection by remember(collections) { mutableStateOf(collections.firstOrNull()) }
    val availableSlots = remember(selectedCollection) {
        selectedCollection?.missingSlotLabels()?.ifEmpty { selectedCollection?.targetSlotLabels } ?: emptyList()
    }
    var selectedSlot by remember(availableSlots) { mutableStateOf(availableSlots.firstOrNull() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        title = {
            Text(
                text = "Link to Collection",
                fontFamily = OldPenmanshipFontFamily,
                fontSize = 24.sp,
                color = AntiqueBrass
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pinning: $itemTitle",
                    color = AntiqueParchmentText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                if (collections.isEmpty()) {
                    Text(
                        text = "No named collections created yet. Open Wishlist / Sets to create your first collector set.",
                        color = WarmParchmentGrey,
                        fontSize = 12.sp
                    )
                } else {
                    Text("Select Collection:", color = WarmParchmentGrey, fontSize = 11.sp)
                    collections.forEach { col ->
                        FilterChip(
                            selected = selectedCollection?.id == col.id,
                            onClick = { selectedCollection = col },
                            label = { Text("${col.collectionName} (${col.ownedCount}/${col.totalSlotsCount})", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticCharcoal,
                                labelColor = AntiqueParchmentText
                            )
                        )
                    }
                    if (availableSlots.isNotEmpty()) {
                        Text("Assign to Slot:", color = WarmParchmentGrey, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableSlots.forEach { slot ->
                                FilterChip(
                                    selected = selectedSlot == slot,
                                    onClick = { selectedSlot = slot },
                                    label = { Text(slot, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SaddleLeather,
                                        selectedLabelColor = AntiqueBrass,
                                        containerColor = RusticCharcoal,
                                        labelColor = AntiqueParchmentText
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val targetCol = selectedCollection
            Button(
                onClick = {
                    if (targetCol != null && selectedSlot.isNotBlank()) {
                        onSelectSlot(targetCol, selectedSlot)
                    }
                },
                enabled = targetCol != null && selectedSlot.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
            ) {
                Text("Link Piece", color = RusticEbony, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = WarmParchmentGrey)
            }
        }
    )
}
