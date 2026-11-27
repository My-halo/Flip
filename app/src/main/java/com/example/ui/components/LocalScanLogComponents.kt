package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.FoundItem
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.RefurbishShopListing
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.GrayText
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.RusticSlateDark
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageBookSerifFontFamily
import com.example.ui.theme.VintageTypewriterFontFamily
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.rusticColors
import com.example.ui.theme.rusticFonts
import java.io.File

enum class LocalScanLogFilter(val label: String) {
    ALL("All Entries"),
    TOP_GRIPS("80+ Grails"),
    DAMAGE_NOTES("Flaws Noted"),
    STASHED("In Haul")
}

@Composable
fun LocalScanLogView(
    foundItems: List<FoundItem>,
    onEditDamage: (FoundItem) -> Unit,
    onInspectFound: (FoundItem) -> Unit,
    onStashFound: (FoundItem) -> Unit,
    onBroadcastFound: (FoundItem) -> Unit,
    onInitiateEscrow: (FoundItem) -> Unit,
    onDeleteFound: (FoundItem) -> Unit,
    onClearAllFound: () -> Unit,
    onNavigateToScan: () -> Unit,
    refurbishShops: List<RefurbishShopListing> = emptyList(),
    onPinToCollection: ((FoundItem) -> Unit)? = null,
    onOpenRefurbishGuild: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(LocalScanLogFilter.ALL) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val filteredItems = remember(foundItems, searchQuery, activeFilter) {
        val trimmed = searchQuery.trim()
        foundItems.filter { item ->
            val matchesQuery = trimmed.isEmpty() ||
                item.name.contains(trimmed, ignoreCase = true) ||
                item.brand.contains(trimmed, ignoreCase = true) ||
                item.category.contains(trimmed, ignoreCase = true) ||
                item.aiDescription.contains(trimmed, ignoreCase = true) ||
                item.preExistingDamageNotes.contains(trimmed, ignoreCase = true)

            val matchesFilter = when (activeFilter) {
                LocalScanLogFilter.ALL -> true
                LocalScanLogFilter.TOP_GRIPS -> item.effectiveGripScore >= 80
                LocalScanLogFilter.DAMAGE_NOTES -> item.hasPreExistingDamage
                LocalScanLogFilter.STASHED -> item.isStashed
            }
            matchesQuery && matchesFilter
        }
    }

    if (foundItems.isEmpty()) {
        EmptyLocalScanLogView(onNavigateToScan = onNavigateToScan, modifier = modifier)
        return
    }

    val totalAppraisedValue = remember(foundItems) { foundItems.sumOf { it.estimatedPrice } }
    val topGrailsCount = remember(foundItems) { foundItems.count { it.effectiveGripScore >= 80 } }
    val baselinedCount = remember(foundItems) { foundItems.count { it.hasPreExistingDamage } }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val rusticColors = MaterialTheme.rusticColors
        val rusticFonts = MaterialTheme.rusticFonts
        val colorScheme = MaterialTheme.colorScheme

        // Antique Mercantile Field Book Header Card
        RusticMercantileCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = colorScheme.primary,
            containerTop = colorScheme.primaryContainer,
            containerBottom = rusticColors.cardBottom
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = "Local Scan Log",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "OFFLINE APPRAISAL LOGBOOK",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = rusticFonts.headlineFont,
                            color = colorScheme.primary
                        )
                        Text(
                            text = "Auto-records timestamp & AI description in device Room SQLite",
                            fontSize = 11.sp,
                            fontFamily = rusticFonts.bodyFont,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                TextButton(
                    onClick = { showClearConfirmDialog = true },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_clear_local_scan_log")
                ) {
                    Text(
                        text = "Clear",
                        color = colorScheme.error,
                        fontSize = 11.sp,
                        fontFamily = rusticFonts.stampFont
                    )
                }
            }

            BrassRuleDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LogMetricColumn("ENTRIES", "${foundItems.size}", colorScheme.onSurface)
                LogMetricColumn("EST. SUM", "$${String.format("%.0f", totalAppraisedValue)}", colorScheme.primary)
                LogMetricColumn("80+ GRAILS", "$topGrailsCount", colorScheme.secondary)
                LogMetricColumn("BASELINED", "$baselinedCount", AntiquePatina)
            }
        }

        // Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "Search scanned items, AI descriptions, notes...",
                    color = colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontFamily = rusticFonts.bodyFont
                )
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search Local Log", tint = colorScheme.primary)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Search", tint = colorScheme.onSurfaceVariant)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(6.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colorScheme.surface,
                unfocusedContainerColor = colorScheme.surface,
                focusedBorderColor = colorScheme.primary,
                unfocusedBorderColor = colorScheme.outline,
                focusedTextColor = colorScheme.onSurface,
                unfocusedTextColor = colorScheme.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_local_log_search")
        )

        // Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(LocalScanLogFilter.entries) { filter ->
                FilterChip(
                    selected = activeFilter == filter,
                    onClick = { activeFilter = filter },
                    label = {
                        Text(
                            filter.label,
                            fontSize = 11.sp,
                            fontFamily = rusticFonts.headlineFont
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.primaryContainer,
                        selectedLabelColor = colorScheme.onPrimaryContainer,
                        containerColor = colorScheme.surface,
                        labelColor = colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (activeFilter == filter) colorScheme.primary else colorScheme.outline
                    ),
                    modifier = Modifier.testTag("chip_log_filter_${filter.name.lowercase()}")
                )
            }
        }

        if (filteredItems.isEmpty()) {
            RusticMercantileCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "No matching ledger entries",
                        fontSize = 16.sp,
                        fontFamily = rusticFonts.headlineFont,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "Adjust your search phrase or filter chip to view earlier scans.",
                        fontSize = 12.sp,
                        fontFamily = rusticFonts.bodyFont,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 84.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(filteredItems, key = { it.id }) { found ->
                    val matchedShop = remember(refurbishShops, found.name, found.category, found.preExistingDamageNotes) {
                        if (found.hasPreExistingDamage && refurbishShops.isNotEmpty()) {
                            CollectionMatcherEngine.recommendRefurbishShops(
                                shops = refurbishShops,
                                itemName = found.name,
                                category = found.category,
                                damageNotes = found.preExistingDamageNotes
                            ).firstOrNull()
                        } else {
                            null
                        }
                    }
                    LocalScannedItemCard(
                        item = found,
                        recommendedShop = matchedShop,
                        onInspect = { onInspectFound(found) },
                        onStash = { onStashFound(found) },
                        onEditDamage = { onEditDamage(found) },
                        onBroadcastFound = { onBroadcastFound(found) },
                        onInitiateEscrow = { onInitiateEscrow(found) },
                        onPinToCollection = onPinToCollection?.let { cb -> { cb(found) } },
                        onOpenRefurbishGuild = onOpenRefurbishGuild,
                        onDelete = { onDeleteFound(found) }
                    )
                }
            }
        }
    }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = RusticObsidian,
            title = {
                Text(
                    "Purge Local Scan Book?",
                    color = AntiqueBrass,
                    fontFamily = AntiqueSerifFontFamily,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    "This clears all ${foundItems.size} scanned items and local thumbnails from device storage. Items already moved to your Gripped Haul stay intact.",
                    color = AntiqueParchmentText,
                    fontFamily = VintageBookSerifFontFamily,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllFound()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VintageWaxSeal),
                    modifier = Modifier.testTag("btn_confirm_clear_scan_log")
                ) {
                    Text("Purge Log", color = Color.White, fontFamily = AntiqueSerifFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text("Keep Records", color = WarmParchmentGrey)
                }
            }
        )
    }
}

@Composable
private fun LogMetricColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = VintageTypewriterFontFamily
        )
        Text(
            text = label,
            color = WarmParchmentGrey,
            fontSize = 9.sp,
            fontFamily = AntiqueSerifFontFamily
        )
    }
}

@Composable
private fun EmptyLocalScanLogView(
    onNavigateToScan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(130.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.6f))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_rustic_parchment_banner),
                    contentDescription = "Empty Collector Appraisal Book",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Appraisal Book is Blank",
                color = AntiqueParchmentText,
                fontSize = 26.sp,
                fontFamily = OldPenmanshipFontFamily
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Every item you capture with the Rangefinder Camera, Photo Picker, or Rack Test is automatically saved in this offline Room database with its timestamp, photo, and AI-generated description.",
                color = WarmParchmentGrey,
                fontSize = 13.sp,
                fontFamily = VintageBookSerifFontFamily,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToScan,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_start_scanning_from_log")
            ) {
                Text(
                    "OPEN APPRAISAL LOUPE 🔍",
                    color = RusticEbony,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
        }
    }
}

@Composable
fun LocalScannedItemCard(
    item: FoundItem,
    onInspect: () -> Unit,
    onStash: () -> Unit,
    onEditDamage: () -> Unit,
    onBroadcastFound: () -> Unit,
    onInitiateEscrow: () -> Unit,
    onDelete: () -> Unit,
    recommendedShop: RefurbishShopListing? = null,
    onPinToCollection: (() -> Unit)? = null,
    onOpenRefurbishGuild: (() -> Unit)? = null
) {
    val rusticColors = MaterialTheme.rusticColors
    val rusticFonts = MaterialTheme.rusticFonts
    val colorScheme = MaterialTheme.colorScheme

    RusticMercantileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("found_item_damage_card_${item.id}"),
        accentColor = if (item.hasPreExistingDamage || item.effectiveGripScore >= 80) colorScheme.primary else colorScheme.outline,
        containerTop = rusticColors.cardTop,
        containerBottom = rusticColors.cardBottom
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Vintage Framed Local Thumbnail
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colorScheme.background)
                    .border(1.5.dp, colorScheme.primary.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                    .clickable(onClick = onInspect)
            ) {
                val imageModel = remember(item.imageUrl) {
                    when {
                        item.imageUrl.startsWith("/") -> File(item.imageUrl).takeIf { it.exists() }
                        item.imageUrl.isNotBlank() -> item.imageUrl
                        else -> null
                    }
                }
                if (imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = "Logged photo of ${item.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_vintage_curio),
                        contentDescription = "Catalog thumbnail for ${item.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.name,
                        color = rusticColors.cardInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = rusticFonts.headlineFont,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    WaxSealStampBadge(
                        text = "$${String.format("%.2f", item.estimatedPrice)}",
                        isCrimsonSeal = false
                    )
                }

                val subtitleParts = listOfNotNull(
                    item.brand.takeIf { it.isNotBlank() },
                    item.category.takeIf { it.isNotBlank() },
                    item.era.takeIf { it.isNotBlank() }
                )
                if (subtitleParts.isNotEmpty()) {
                    Text(
                        text = subtitleParts.joinToString(" • "),
                        color = rusticColors.cardMutedInk,
                        fontSize = 12.sp,
                        fontFamily = rusticFonts.bodyFont,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AntiquePlaqueLabel(
                        text = "GRIP ${item.effectiveGripScore}/100"
                    )
                    if (item.thriftPrice > 0.0) {
                        Text(
                            text = "Tag $${String.format("%.2f", item.thriftPrice)} • Net +$${String.format("%.0f", item.estimatedProfit)}",
                            color = colorScheme.secondary,
                            fontSize = 11.sp,
                            fontFamily = rusticFonts.stampFont
                        )
                    } else {
                        Text(
                            text = "Rarity ${item.rarityScore.toInt()}/100",
                            color = colorScheme.secondary,
                            fontSize = 11.sp,
                            fontFamily = rusticFonts.stampFont
                        )
                    }
                }

                Text(
                    text = "Logged ${item.formattedScanDate()} • ${item.storeType}",
                    color = rusticColors.cardMutedInk.copy(alpha = 0.85f),
                    fontSize = 10.sp,
                    fontFamily = rusticFonts.stampFont
                )
            }
        }

        BrassRuleDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (item.effectiveAiDescription.isNotBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(6.dp),
                color = colorScheme.surface.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = if (item.isAiGenerated) "AI ITEM DESCRIPTION" else "ITEM FIELD DESCRIPTION",
                        fontSize = 10.sp,
                        fontFamily = rusticFonts.stampFont,
                        color = colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.effectiveAiDescription,
                        fontSize = 12.sp,
                        color = colorScheme.onSurface,
                        fontFamily = rusticFonts.bodyFont,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("text_ai_description_${item.id}")
                    )
                }
            }
        }

        // Condition / Transport Insurance Notes Box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(6.dp),
            color = colorScheme.background.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, if (item.hasPreExistingDamage) colorScheme.secondary else colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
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
                            imageVector = if (item.hasPreExistingDamage) Icons.Default.Check else Icons.Default.Security,
                            contentDescription = null,
                            tint = if (item.hasPreExistingDamage) colorScheme.secondary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (item.hasPreExistingDamage) "CONDITION BASELINE STAMPED" else "NO CONDITION NOTES LOGGED",
                            fontSize = 10.sp,
                            fontFamily = rusticFonts.stampFont,
                            color = if (item.hasPreExistingDamage) colorScheme.secondary else colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onEditDamage,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_edit_damage_${item.id}")
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Damage Notes",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (item.hasPreExistingDamage) {
                    Text(
                        text = item.preExistingDamageNotes,
                        fontSize = 13.sp,
                        color = colorScheme.onSurface,
                        fontFamily = rusticFonts.bodyFont
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Timestamp: ${item.formattedDamageLoggedDate()}",
                        fontSize = 10.sp,
                        fontFamily = rusticFonts.stampFont,
                        color = colorScheme.primary
                    )
                } else {
                    Text(
                        text = item.flipTip.ifBlank { "Tap the quill icon to baseline wear, chips, or tags before Safe Drop shipment." },
                        fontSize = 12.sp,
                        fontFamily = rusticFonts.bodyFont,
                        color = colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Primary Row: Open Appraisal Sheet / Move to Haul / Delete
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onInspect,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_inspect_logged_${item.id}"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.onSurface),
                border = BorderStroke(1.dp, colorScheme.outline),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Appraisal", fontSize = 11.sp, fontFamily = rusticFonts.headlineFont)
            }

            if (item.isStashed) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = AntiquePatina.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, AntiquePatina)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = colorScheme.onSurface, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("In Haul ✓", fontSize = 11.sp, color = colorScheme.onSurface, fontFamily = rusticFonts.headlineFont)
                    }
                }
            } else {
                Button(
                    onClick = onStash,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_stash_logged_${item.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary, contentColor = colorScheme.onPrimary),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Text("Stash", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = rusticFonts.headlineFont)
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(48.dp)
                    .border(1.dp, RusticPewter, RoundedCornerShape(6.dp))
                    .testTag("btn_delete_logged_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete ${item.name} from local log",
                    tint = Color(0xFFE08E79),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Secondary Mercantile Row: Alert Area / Safe Drop Escrow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBroadcastFound,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_broadcast_found_${item.id}"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text("Sell / Alert", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
            }

            Button(
                onClick = onInitiateEscrow,
                modifier = Modifier
                    .weight(1.1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_escrow_found_${item.id}"),
                colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = AntiqueParchmentText, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Safe Drop", color = AntiqueParchmentText, fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
            }
        }

        if (onPinToCollection != null || (recommendedShop != null && onOpenRefurbishGuild != null)) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onPinToCollection != null) {
                    OutlinedButton(
                        onClick = onPinToCollection,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_pin_found_${item.id}"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AntiqueBrass),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.CollectionsBookmark, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pin to Set", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
                    }
                }

                if (recommendedShop != null && onOpenRefurbishGuild != null) {
                    OutlinedButton(
                        onClick = onOpenRefurbishGuild,
                        modifier = Modifier
                            .weight(1.2f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_refurbish_found_${item.id}"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberGold),
                        border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Fix: ${recommendedShop.shopName}",
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
