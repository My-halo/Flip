package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.testTag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.FoundItem
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.GrippedItem
import com.example.data.model.LocationPrivacyChoice
import com.example.ui.CommunityViewModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.BrassRuleDivider
import com.example.ui.components.BroadcastAlertDialog
import com.example.ui.components.LocalScanLogView
import com.example.ui.components.PinToCollectionDialog
import com.example.ui.components.RusticMercantileCard
import com.example.ui.components.WaxSealStampBadge
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Emerald80
import com.example.ui.theme.GrayText
import com.example.ui.theme.LightText
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.RusticSlateDark
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageBookSerifFontFamily
import com.example.ui.theme.VintageTypewriterFontFamily
import com.example.ui.theme.WarmParchmentGrey
import com.example.ui.theme.WeatheredStone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StashScreen(
    viewModel: MainViewModel,
    communityViewModel: CommunityViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToVault: () -> Unit = {},
    onOpenRefurbishGuild: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val items by viewModel.stashedItems.collectAsStateWithLifecycle()
    val foundItems by viewModel.foundItemsHistory.collectAsStateWithLifecycle()
    val openLocalLogRequested by viewModel.openLocalLogTabRequested.collectAsStateWithLifecycle()
    val profileUi by communityViewModel.profileState.collectAsStateWithLifecycle()
    val collectionsUi by communityViewModel.collectionsState.collectAsStateWithLifecycle()
    val refurbishShopsUi by communityViewModel.refurbishShopsState.collectAsStateWithLifecycle()
    val memberProfile = (profileUi as? UiState.Success)?.data
    val collections = (collectionsUi as? UiState.Success)?.data ?: emptyList()
    val refurbishShops = (refurbishShopsUi as? UiState.Success)?.data ?: CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS

    var ledgerViewMode by remember { mutableStateOf("INVENTORY") } // "INVENTORY" or "SCAN_LOG"
    LaunchedEffect(openLocalLogRequested) {
        if (openLocalLogRequested) {
            ledgerViewMode = "SCAN_LOG"
            viewModel.consumeOpenLocalScanLogRequest()
        }
    }
    var selectedStatus by remember { mutableStateOf("All") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showManualAddDialog by remember { mutableStateOf(false) }
    var editingFoundItem by remember { mutableStateOf<FoundItem?>(null) }
    var pinningPieceCandidate by remember { mutableStateOf<CollectionOwnedPiece?>(null) }
    var broadcastRequest by remember { mutableStateOf<List<Any>?>(null) } // [title, brand, category, estPrice, rarity, damageNotes]

    val filteredItems = items.filter { item ->
        val matchesStatus = selectedStatus == "All" || item.status.equals(selectedStatus, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || item.category.contains(selectedCategory, ignoreCase = true)
        matchesStatus && matchesCategory
    }

    // Metrics calculations
    val totalInvested = items.sumOf { it.buyPrice }
    val totalProjectedRevenue = items.sumOf { it.estResalePrice }
    val totalNetProfit = (totalProjectedRevenue - totalInvested).coerceAtLeast(0.0)
    val averageRoi = if (totalInvested > 0) ((totalNetProfit / totalInvested) * 100.0) else 0.0

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Curio Ledger & Vault",
                        color = AntiqueParchmentText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = OldPenmanshipFontFamily
                    )
                    Text(
                        text = "${items.size} stashed • ${foundItems.size} locally scanned entries",
                        color = WarmParchmentGrey,
                        fontSize = 13.sp,
                        fontFamily = VintageBookSerifFontFamily
                    )
                }

                WaxSealStampBadge(
                    text = "+$${String.format("%.0f", totalNetProfit)} NET",
                    isCrimsonSeal = false
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Haul Financial Summary Dashboard Card (Old Mercantile Frame)
            RusticMercantileCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = AntiqueBrass,
                containerTop = SaddleLeatherDark.copy(alpha = 0.55f),
                containerBottom = RusticCharcoal
            ) {
                Text(
                    text = "MERCANTILE APPRAISAL LEDGER",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )

                BrassRuleDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricItem(
                        label = "INVESTED",
                        value = "$${String.format("%.2f", totalInvested)}",
                        color = AntiqueParchmentText
                    )
                    MetricItem(
                        label = "APPRAISED",
                        value = "$${String.format("%.2f", totalProjectedRevenue)}",
                        color = AntiqueBrass
                    )
                    MetricItem(
                        label = "NET PROFIT",
                        value = "+$${String.format("%.2f", totalNetProfit)}",
                        color = AntiqueBrass
                    )
                    MetricItem(
                        label = "AVG ROI",
                        value = "+${String.format("%.0f", averageRoi)}%",
                        color = AmberGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Ledger Mode Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = ledgerViewMode == "INVENTORY",
                    onClick = { ledgerViewMode = "INVENTORY" },
                    label = { Text("Gripped Haul (${items.size})", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                    leadingIcon = { Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(13.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueBrass,
                        selectedLabelColor = RusticEbony,
                        containerColor = RusticObsidian,
                        labelColor = WarmParchmentGrey
                    ),
                    border = BorderStroke(1.dp, if (ledgerViewMode == "INVENTORY") AntiqueBrass else RusticPewter),
                    modifier = Modifier.testTag("tab_ledger_inventory")
                )

                FilterChip(
                    selected = ledgerViewMode == "SCAN_LOG",
                    onClick = { ledgerViewMode = "SCAN_LOG" },
                    label = { Text("Scanned Log (${foundItems.size})", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                    leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(13.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SaddleLeather,
                        selectedLabelColor = AntiqueParchmentText,
                        containerColor = RusticObsidian,
                        labelColor = WarmParchmentGrey
                    ),
                    border = BorderStroke(1.dp, if (ledgerViewMode == "SCAN_LOG") AntiqueBrass else RusticPewter),
                    modifier = Modifier.testTag("tab_local_scan_log")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (ledgerViewMode == "INVENTORY") {
                // Status Filter Tabs
                val statuses = listOf("All", "In Cart", "Gripped", "Listed", "Sold")
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(statuses) { status ->
                        FilterChip(
                            selected = selectedStatus == status,
                            onClick = { selectedStatus = status },
                            label = { Text(status, fontSize = 12.sp, fontFamily = AntiqueSerifFontFamily) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticObsidian,
                                labelColor = WarmParchmentGrey
                            ),
                            border = BorderStroke(1.dp, if (selectedStatus == status) AntiqueBrass else RusticPewter)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Items List or Empty State
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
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
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RusticPewter)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_rustic_parchment_banner),
                                    contentDescription = "Antique Ledger Parchment",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "No Curios Penned in '$selectedStatus'",
                                color = AntiqueParchmentText,
                                fontSize = 24.sp,
                                fontFamily = OldPenmanshipFontFamily
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Scan estate items, vintage racks, or garage curios with the live Appraisal tool to build your collector ledger.",
                                color = WarmParchmentGrey,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Serif,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = onNavigateToScan,
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("COMMENCE APPRAISAL 📜", color = RusticEbony, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredItems, key = { it.id }) { item ->
                            StashedItemRow(
                                item = item,
                                onStatusChange = { newStatus ->
                                    viewModel.updateItemStatus(item, newStatus)
                                },
                                onDelete = {
                                    viewModel.deleteItem(item)
                                },
                                onBroadcastAlert = {
                                    broadcastRequest = listOf(
                                        item.title,
                                        item.brand,
                                        item.category,
                                        item.estResalePrice,
                                        item.gripScore.toDouble(),
                                        item.notes
                                    )
                                },
                                onInitiateEscrow = {
                                    viewModel.initiateEscrowForItem(item.title, item.estResalePrice, item.category)
                                    onNavigateToVault()
                                },
                                onPinToCollection = {
                                    pinningPieceCandidate = CollectionOwnedPiece(
                                        slotLabel = item.title,
                                        title = item.title,
                                        imageUrl = item.imagePath,
                                        sourceType = "HAUL",
                                        sourceId = item.id.toString(),
                                        estimatedValue = item.estResalePrice,
                                        buyCost = item.buyPrice
                                    )
                                }
                            )
                        }
                    }
                }
            } else {
                // Local Room Scanned Item Log (Auto-Logged History + Damage Scrutiny + Search/Filter)
                LocalScanLogView(
                    foundItems = foundItems,
                    onEditDamage = { editingFoundItem = it },
                    onInspectFound = { found ->
                        viewModel.reopenLoggedScan(found)
                        onNavigateToScan()
                    },
                    onStashFound = { found ->
                        viewModel.stashFoundItemToHaul(found)
                    },
                    onBroadcastFound = { found ->
                        broadcastRequest = listOf(
                            found.name,
                            found.brand,
                            found.category.ifBlank { "Curated Treasure" },
                            found.estimatedPrice,
                            found.rarityScore,
                            found.preExistingDamageNotes
                        )
                    },
                    onInitiateEscrow = { found ->
                        viewModel.initiateEscrowForItem(
                            name = found.name,
                            price = found.estimatedPrice,
                            category = found.category.ifBlank { "Curated Treasure" },
                            damageNotes = found.preExistingDamageNotes
                        )
                        onNavigateToVault()
                    },
                    onDeleteFound = { found ->
                        viewModel.deleteFoundItem(found)
                    },
                    onClearAllFound = {
                        viewModel.clearFoundItemsLog()
                    },
                    onNavigateToScan = onNavigateToScan,
                    refurbishShops = refurbishShops,
                    onPinToCollection = { found ->
                        pinningPieceCandidate = CollectionOwnedPiece(
                            slotLabel = found.name,
                            title = found.name,
                            imageUrl = found.imageUrl,
                            sourceType = "SCAN_LOG",
                            sourceId = found.id.toString(),
                            estimatedValue = found.estimatedPrice,
                            buyCost = found.thriftPrice
                        )
                    },
                    onOpenRefurbishGuild = onOpenRefurbishGuild,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Floating Action Button to manually log a find
        FloatingActionButton(
            onClick = { showManualAddDialog = true },
            containerColor = RadarGreen,
            contentColor = Color.Black,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Manual Log")
        }

        if (showManualAddDialog) {
            ManualAddFindDialog(
                onDismiss = { showManualAddDialog = false },
                onAdd = { title, brand, category, buy, sell, score, platform, notes ->
                    viewModel.addManualFind(title, brand, category, buy, sell, score, platform, notes)
                    showManualAddDialog = false
                }
            )
        }

        editingFoundItem?.let { foundItem ->
            EditFoundItemDamageDialog(
                foundItem = foundItem,
                onSave = { updatedNotes ->
                    viewModel.recordFoundItemDamageNotes(foundItem.id, updatedNotes)
                    editingFoundItem = null
                },
                onDismiss = { editingFoundItem = null }
            )
        }

        val req = broadcastRequest
        if (req != null) {
            BroadcastAlertDialog(
                initialItemName = req[0] as String,
                initialBrand = req[1] as String,
                initialCategory = req[2] as String,
                initialEstimatedPrice = req[3] as Double,
                initialRarityScore = req[4] as Double,
                initialDamageNotes = req[5] as String,
                memberCodeId = communityViewModel.currentMemberCodeId(),
                defaultPrivacy = LocationPrivacyChoice.fromWire(memberProfile?.locationPrivacyMode),
                defaultZone = memberProfile?.preferredZone ?: "Northside Thrift District",
                onDismiss = { broadcastRequest = null },
                onPublish = { itemName, brand, category, estPrice, asking, isForSale, rarity, venueType, venueName, privacy, zone, mx, my, lat, lon, damage, linkedUrl, isPublic ->
                    communityViewModel.broadcastScanAlert(
                        itemName = itemName,
                        brand = brand,
                        category = category,
                        estimatedPrice = estPrice,
                        askingPrice = asking,
                        isForSale = isForSale,
                        rarityScore = rarity,
                        venueType = venueType,
                        venueName = venueName,
                        locationPrivacy = privacy,
                        areaZoneLabel = zone,
                        mapX = mx,
                        mapY = my,
                        latitude = lat,
                        longitude = lon,
                        preExistingDamageNotes = damage,
                        linkedListingUrl = linkedUrl,
                        isPublicToArea = isPublic
                    )
                    broadcastRequest = null
                }
            )
        }

        pinningPieceCandidate?.let { candidate ->
            PinToCollectionDialog(
                itemTitle = candidate.title,
                collections = collections,
                onDismiss = { pinningPieceCandidate = null },
                onSelectSlot = { col, slot ->
                    communityViewModel.pinPieceToCollection(
                        collection = col,
                        piece = candidate.copy(slotLabel = slot)
                    )
                    pinningPieceCandidate = null
                }
            )
        }
    }
}

@Composable
fun MetricItem(
    label: String,
    value: String,
    color: Color
) {
    Column {
        Text(text = label, color = GrayText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, color = color, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun StashedItemRow(
    item: GrippedItem,
    onStatusChange: (String) -> Unit,
    onDelete: () -> Unit,
    onBroadcastAlert: () -> Unit = {},
    onInitiateEscrow: () -> Unit = {},
    onPinToCollection: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, RusticPewter)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Pill & Era
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (item.status) {
                            "Sold" -> AmberGold.copy(alpha = 0.25f)
                            "Listed" -> Color(0xFF3B82F6).copy(alpha = 0.25f)
                            "Gripped" -> AntiqueBrass.copy(alpha = 0.25f)
                            else -> SaddleLeatherDark
                        },
                        border = BorderStroke(1.dp, when (item.status) {
                            "Sold" -> AmberGold
                            "Listed" -> Color(0xFF60A5FA)
                            "Gripped" -> AntiqueBrass
                            else -> RusticPewter
                        })
                    ) {
                        Text(
                            text = item.status.uppercase(),
                            color = when (item.status) {
                                "Sold" -> AmberGold
                                "Listed" -> Color(0xFF93C5FD)
                                "Gripped" -> AntiqueBrass
                                else -> WarmParchmentGrey
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Text(
                        text = item.era,
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif
                    )
                }

                // Menu & Grip Score
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.gripScore >= 80) AntiqueBrass else SaddleLeather,
                        border = BorderStroke(1.dp, AntiqueBrass)
                    ) {
                        Text(
                            text = "${item.gripScore}pt",
                            color = if (item.gripScore >= 80) RusticEbony else AntiqueParchmentText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = WarmParchmentGrey)
                        }

                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(RusticCharcoal)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Move to: In Cart", color = AntiqueParchmentText, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onStatusChange("In Cart"); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Move to: Gripped (Bought)", color = AntiqueParchmentText, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onStatusChange("Gripped"); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Move to: Listed", color = AntiqueParchmentText, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onStatusChange("Listed"); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Move to: Sold 🎉", color = AmberGold, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onStatusChange("Sold"); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Alert Area Members / Sell", color = AntiqueBrass, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onBroadcastAlert(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("🏛️ Ship via Blind Vault & Certify", color = AntiqueBrass, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onInitiateEscrow(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("📚 Link Piece to Collection Set", color = AmberGold, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onPinToCollection(); menuExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Find", color = AlertRed, fontFamily = AntiqueSerifFontFamily) },
                                onClick = { onDelete(); menuExpanded = false }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Title in Old Penmanship Letters
            Text(
                text = item.title,
                color = AntiqueParchmentText,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = OldPenmanshipFontFamily,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${item.brand} • ${item.category}",
                color = WarmParchmentGrey,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Profit & Pricing Spread
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RusticCharcoal, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Acquired: $${String.format("%.2f", item.buyPrice)}",
                    color = WarmParchmentGrey,
                    fontSize = 11.sp,
                    fontFamily = AntiqueSerifFontFamily
                )

                Text(
                    text = "Comps: $${String.format("%.2f", item.estResalePrice)}",
                    color = AmberGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )

                Text(
                    text = "+$${String.format("%.2f", item.estimatedProfit)} profit",
                    color = AntiqueBrass,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            if (item.keyDetails.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = item.keyDetails,
                    color = WeatheredStone,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Serif,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Appraiser's Note: ${item.notes}",
                    color = AntiqueBrass.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontFamily = OldPenmanshipFontFamily
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onInitiateEscrow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("btn_escrow_item_${item.id}"),
                border = BorderStroke(1.dp, SaddleLeather),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AntiqueBrass)
            ) {
                Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp), tint = AntiqueBrass)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Certify & Blind Ship with Dual Sign-Off", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
            }
        }
    }
}

@Composable
fun ManualAddFindDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, Double, Double, Int, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Vintage Clothing") }
    var buyPriceStr by remember { mutableStateOf("4.99") }
    var resalePriceStr by remember { mutableStateOf("45.00") }
    var gripScoreStr by remember { mutableStateOf("85") }
    var platform by remember { mutableStateOf("eBay") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Thrift Find", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand / Maker") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = buyPriceStr,
                        onValueChange = { buyPriceStr = it },
                        label = { Text("Buy Price ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = resalePriceStr,
                        onValueChange = { resalePriceStr = it },
                        label = { Text("Resale Comps ($)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = platform,
                    onValueChange = { platform = it },
                    label = { Text("Selling Platform (e.g. eBay, Depop)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Tags, Condition)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val buy = buyPriceStr.toDoubleOrNull() ?: 0.0
                    val resale = resalePriceStr.toDoubleOrNull() ?: 0.0
                    val score = gripScoreStr.toIntOrNull() ?: 75
                    if (title.isNotBlank()) {
                        onAdd(title, brand, category, buy, resale, score, platform, notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = RadarGreen)
            ) {
                Text("Stash Find", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = GrayText)
            }
        },
        containerColor = DarkSurface
    )
}



@Composable
fun EditFoundItemDamageDialog(
    foundItem: FoundItem,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var notesText by remember { mutableStateOf(foundItem.preExistingDamageNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = AntiqueBrass)
                Text(
                    text = "Damage Scrutiny Baseline",
                    fontFamily = AntiqueSerifFontFamily,
                    fontSize = 18.sp,
                    color = AntiqueBrass
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Item: ${foundItem.name}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AntiqueParchmentText
                )
                Text(
                    text = "Declared Value: $${String.format("%.2f", foundItem.estimatedPrice)} • AI Rarity: ${foundItem.rarityScore.toInt()}/100",
                    fontSize = 11.sp,
                    color = AmberGold
                )
                Text(
                    text = "Accurately record all baseline chips, micro-tears, vintage distress, or factory defects. Saving will generate an immutable timestamp for transport insurance tracking.",
                    fontSize = 11.sp,
                    color = WarmParchmentGrey
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Pre-Existing Damage Notes", color = WarmParchmentGrey) },
                    placeholder = { Text("e.g. 2mm pinhole on front collar; surface patina along base; zero hairline cracks.") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_edit_damage_notes"),
                    minLines = 3,
                    maxLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueBrass,
                        unfocusedBorderColor = SaddleLeatherDark,
                        focusedTextColor = AntiqueParchmentText,
                        unfocusedTextColor = AntiqueParchmentText
                    )
                )

                if (foundItem.damageLoggedTimestamp > 0L) {
                    Text(
                        text = "Last timestamp recorded: ${foundItem.formattedDamageLoggedDate()}",
                        fontSize = 10.sp,
                        color = AntiqueBrass
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(notesText) },
                colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather),
                modifier = Modifier.testTag("btn_save_damage_notes")
            ) {
                Text("Save & Timestamp Baseline", color = Color.White, fontFamily = AntiqueSerifFontFamily)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = GrayText)
            }
        },
        containerColor = RusticObsidian
    )
}

