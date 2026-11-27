package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.FoundItem
import com.example.data.api.GeminiThriftScanner
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectorCollection
import com.example.data.model.GrippedItem
import com.example.data.model.RefurbishCraftSpecialty
import com.example.data.model.ScanWishlistMatch
import com.example.data.model.WishlistRule
import com.example.ui.CommunityViewModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.BrassRuleDivider
import com.example.ui.components.CreateCollectionDialog
import com.example.ui.components.FcmRegistrationStatusCard
import com.example.ui.components.PartnerShopSignupDialog
import com.example.ui.components.PriceDropAlertMonitorCard
import com.example.ui.components.RefurbishShopAdCard
import com.example.ui.components.RusticMercantileCard
import com.example.ui.components.SetCompletionStudioSheet
import com.example.ui.components.rusticFieldColors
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

const val WISHLIST_TAB_TAGS = 0
const val WISHLIST_TAB_PRICE_DROPS = 1
const val WISHLIST_TAB_COLLECTIONS = 2
const val WISHLIST_TAB_GUILD = 3

private val PRESET_WISHLIST_CATEGORIES = listOf(
    "All Categories",
    "Vintage Clothing",
    "Ceramics & Glass",
    "Retro Gaming",
    "Watches & Jewelry",
    "Vinyl & Audio",
    "Collectibles"
)

private val SUGGESTED_COLLECTOR_TAGS = listOf(
    "Pyrex",
    "Game Boy",
    "Single Stitch",
    "Omega",
    "Mid-Century",
    "Sterling 925",
    "Polaroid",
    "Nike",
    "Cast Iron",
    "Carhartt"
)

private data class StudioTargetRequest(
    val collection: CollectorCollection,
    val slotLabel: String,
    val candidateTitle: String,
    val candidateImageUrl: String,
    val candidateBuyPrice: Double,
    val candidateMarketPrice: Double
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WishlistScreen(
    communityViewModel: CommunityViewModel,
    mainViewModel: MainViewModel,
    onBack: () -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val wishlistsUi by communityViewModel.wishlistsState.collectAsStateWithLifecycle()
    val priceDropAlertsUi by communityViewModel.priceDropAlertsState.collectAsStateWithLifecycle()
    val collectionsUi by communityViewModel.collectionsState.collectAsStateWithLifecycle()
    val refurbishShopsUi by communityViewModel.refurbishShopsState.collectAsStateWithLifecycle()
    val showcaseState by communityViewModel.showcaseUiState.collectAsStateWithLifecycle()
    val setAppraisalState by communityViewModel.setAppraisalUiState.collectAsStateWithLifecycle()
    val fcmToken by communityViewModel.fcmTokenState.collectAsStateWithLifecycle()
    val topicSubscribed by communityViewModel.fcmTopicSubscribed.collectAsStateWithLifecycle()
    val isCheckingPriceDrops by communityViewModel.isCheckingPriceDrops.collectAsStateWithLifecycle()
    val recentScanMatches by communityViewModel.recentScanMatches.collectAsStateWithLifecycle()

    val stashedItems by mainViewModel.stashedItems.collectAsStateWithLifecycle()
    val foundItems by mainViewModel.foundItemsHistory.collectAsStateWithLifecycle()

    val wishlists = (wishlistsUi as? UiState.Success)?.data ?: emptyList()
    val priceDropAlerts = (priceDropAlertsUi as? UiState.Success)?.data ?: emptyList()
    val collections = (collectionsUi as? UiState.Success)?.data ?: emptyList()
    val refurbishShops = (refurbishShopsUi as? UiState.Success)?.data ?: CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS

    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 3)) }
    var tagDraft by remember { mutableStateOf("") }
    val pendingTags = remember { mutableStateListOf<String>() }
    var selectedCategory by remember { mutableStateOf("All Categories") }
    var maxBudgetText by remember { mutableStateOf("150") }

    var showCreateCollectionDialog by remember { mutableStateOf(false) }
    var showPartnerSignupDialog by remember { mutableStateOf(false) }
    var activeStudioRequest by remember { mutableStateOf<StudioTargetRequest?>(null) }
    var pickLedgerItemForCollection by remember { mutableStateOf<CollectorCollection?>(null) }
    var selectedGuildSpecialty by remember { mutableStateOf("All Crafts") }

    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(RusticEbony)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("btn_wishlist_back")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AntiqueBrass)
                    }
                    Column {
                        Text(
                            text = when (selectedTab) {
                                WISHLIST_TAB_PRICE_DROPS -> "Price Drop Alerts"
                                WISHLIST_TAB_COLLECTIONS -> "Collector Sets & Showcase"
                                WISHLIST_TAB_GUILD -> "Local Refurbish Guild"
                                else -> "Desired Item Wishlist"
                            },
                            fontFamily = OldPenmanshipFontFamily,
                            fontSize = 28.sp,
                            color = AntiqueBrass
                        )
                        Text(
                            text = when (selectedTab) {
                                WISHLIST_TAB_PRICE_DROPS -> "FCM push threshold monitors for scanned collectibles"
                                WISHLIST_TAB_COLLECTIONS -> "Track sets from your Haul & Scan Log with AI showcase & uplift ROI"
                                WISHLIST_TAB_GUILD -> "Local restoration partners & business referral collaboration"
                                else -> "Store item tags to fire UI alerts & push notifications on matching scans"
                            },
                            fontFamily = AntiqueSerifFontFamily,
                            fontSize = 11.sp,
                            color = WarmParchmentGrey
                        )
                    }
                }
            }
        }

        // Scrollable 4-Tab Switcher
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == WISHLIST_TAB_TAGS,
                    onClick = { selectedTab = WISHLIST_TAB_TAGS },
                    label = { Text("Wishlist (${wishlists.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tab_wishlist_tags"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueBrass,
                        selectedLabelColor = RusticEbony,
                        containerColor = RusticObsidian,
                        labelColor = AntiqueParchmentText
                    )
                )
                FilterChip(
                    selected = selectedTab == WISHLIST_TAB_COLLECTIONS,
                    onClick = { selectedTab = WISHLIST_TAB_COLLECTIONS },
                    label = { Text("Collections (${collections.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tab_collections"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueBrass,
                        selectedLabelColor = RusticEbony,
                        containerColor = RusticObsidian,
                        labelColor = AntiqueParchmentText
                    )
                )
                FilterChip(
                    selected = selectedTab == WISHLIST_TAB_GUILD,
                    onClick = { selectedTab = WISHLIST_TAB_GUILD },
                    label = { Text("Refurbish Guild (${refurbishShops.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tab_refurbish_guild"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueBrass,
                        selectedLabelColor = RusticEbony,
                        containerColor = RusticObsidian,
                        labelColor = AntiqueParchmentText
                    )
                )
                FilterChip(
                    selected = selectedTab == WISHLIST_TAB_PRICE_DROPS,
                    onClick = { selectedTab = WISHLIST_TAB_PRICE_DROPS },
                    label = { Text("Price Drops (${priceDropAlerts.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tab_price_drop_alerts"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AntiqueBrass,
                        selectedLabelColor = RusticEbony,
                        containerColor = RusticObsidian,
                        labelColor = AntiqueParchmentText
                    )
                )
            }
        }

        // Notification readiness banner (on Wishlist, Collections & Price Drops tabs)
        if (selectedTab != WISHLIST_TAB_GUILD) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (notifGranted) SaddleLeatherDark else RusticObsidian,
                    border = BorderStroke(1.dp, if (notifGranted) AntiquePatina else AntiqueBrass),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (notifGranted) Icons.Default.CheckCircle else Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (notifGranted) AntiqueBrass else AmberGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = if (notifGranted) "OS Push & In-App Alerts Armed" else "In-App Alerts Active (Enable OS Push)",
                                    color = AntiqueParchmentText,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (notifGranted) {
                                        "Live scans, collection completions & price drops alert immediately."
                                    } else {
                                        "Allow notification permission for FCM & collection match tray alerts."
                                    },
                                    color = WarmParchmentGrey,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                border = BorderStroke(1.dp, AntiqueBrass),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Enable Push", color = AntiqueBrass, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            WISHLIST_TAB_PRICE_DROPS -> {
                item {
                    FcmRegistrationStatusCard(
                        fcmToken = fcmToken,
                        topicSubscribed = topicSubscribed,
                        isChecking = isCheckingPriceDrops,
                        hasActiveAlerts = priceDropAlerts.any { it.enabled },
                        onRecheckLive = { communityViewModel.recheckAllPriceDropAlerts(GeminiThriftScanner) }
                    )
                }

                if (priceDropAlerts.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                            border = BorderStroke(1.dp, RusticPewter),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No Price Drop Alerts armed yet. Scan an item in the Appraisal tab and tap ARM ALERT inside the appraisal sheet to monitor market valuation drops via Firebase Cloud Messaging.",
                                color = WarmParchmentGrey,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(priceDropAlerts, key = { it.id }) { alert ->
                        PriceDropAlertMonitorCard(
                            alert = alert,
                            onToggleEnabled = { enabled ->
                                communityViewModel.togglePriceDropAlert(alert, enabled)
                            },
                            onUpdateThreshold = { newThreshold ->
                                communityViewModel.updatePriceDropThreshold(alert, newThreshold)
                            },
                            onTestThresholdDrop = { simulatedVal ->
                                communityViewModel.applyValuationUpdateForAlert(alert, simulatedVal)
                            },
                            onDelete = {
                                communityViewModel.deletePriceDropAlert(alert.id)
                            }
                        )
                    }
                }
            }

            WISHLIST_TAB_COLLECTIONS -> {
                item {
                    RusticMercantileCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = AntiqueBrass,
                        containerTop = SaddleLeatherDark.copy(alpha = 0.72f),
                        containerBottom = RusticObsidian
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "NAMED SETS & COMPLETION RADAR",
                                    color = AntiqueBrass,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = AntiqueSerifFontFamily
                                )
                                Text(
                                    text = "Link pieces from your Haul (${stashedItems.size}) or Scan Log (${foundItems.size}). Live scans matching a missing slot alert you with Photo Board + AI Showcase previews & set uplift ROI.",
                                    color = WarmParchmentGrey,
                                    fontSize = 11.sp,
                                    fontFamily = VintageBookSerifFontFamily
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showCreateCollectionDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_new_collection_set")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "New Named Collector Set",
                                color = RusticEbony,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    }
                }

                if (collections.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                            border = BorderStroke(1.dp, RusticPewter),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No collector sets tracked yet. Create a set (e.g., Pyrex Butterprint 4-Pc, Brass Candlestick Trio, or 90s Tour Capsule) to link owned Haul/Scan Log pieces and preview how missing finds complete your collection.",
                                color = WarmParchmentGrey,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(collections, key = { it.id }) { collection ->
                        val suggestedMatches = remember(collection, stashedItems, foundItems) {
                            CollectionMatcherEngine.suggestOwnedMatchesForCollection(
                                collection = collection,
                                haulItems = stashedItems,
                                foundItems = foundItems
                            )
                        }
                        CollectorCollectionCard(
                            collection = collection,
                            suggestedPieces = suggestedMatches,
                            onPinSuggested = { piece ->
                                communityViewModel.pinPieceToCollection(collection, piece)
                            },
                            onRemovePiece = { slotLabel ->
                                communityViewModel.removePieceFromCollection(collection, slotLabel)
                            },
                            onOpenPinDialog = {
                                pickLedgerItemForCollection = collection
                            },
                            onOpenStudio = {
                                val nextSlot = collection.missingSlotLabels().firstOrNull()
                                    ?: collection.targetSlotLabels.lastOrNull()
                                    ?: "Completing Piece"
                                val lastOwned = collection.ownedPieces.lastOrNull()
                                val estCandidatePrice = if (collection.ownedPieces.isNotEmpty()) {
                                    (collection.ownedPieces.sumOf { it.estimatedValue } / collection.ownedPieces.size).coerceAtLeast(25.0)
                                } else {
                                    45.0
                                }
                                communityViewModel.resetShowcasePreview()
                                activeStudioRequest = StudioTargetRequest(
                                    collection = collection,
                                    slotLabel = nextSlot,
                                    candidateTitle = if (collection.missingSlotLabels().isNotEmpty()) nextSlot else (lastOwned?.title ?: nextSlot),
                                    candidateImageUrl = if (collection.missingSlotLabels().isEmpty()) (lastOwned?.imageUrl ?: "") else "",
                                    candidateBuyPrice = estCandidatePrice * 0.45,
                                    candidateMarketPrice = estCandidatePrice
                                )
                            },
                            onDelete = {
                                communityViewModel.deleteCollectionSet(collection.id)
                            }
                        )
                    }
                }
            }

            WISHLIST_TAB_GUILD -> {
                item {
                    RusticMercantileCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentColor = AntiqueBrass,
                        containerTop = SaddleLeatherDark.copy(alpha = 0.78f),
                        containerBottom = RusticObsidian
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Handshake, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(18.dp))
                            Text(
                                text = "PARTNER YOUR LOCAL REFURBISH SHOP",
                                color = AntiqueBrass,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Own a furniture, brass, porcelain, leather, or vintage electronics repair bench? Sign up to advertise directly to collectors scanning damaged finds nearby and collaborate on referral commissions.",
                            color = AntiqueParchmentText,
                            fontSize = 12.sp,
                            fontFamily = VintageBookSerifFontFamily
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { showPartnerSignupDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("btn_open_partner_signup")
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Register & Partner Your Workshop",
                                color = RusticEbony,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    }
                }

                // Craft specialty filters
                item {
                    val craftChips = listOf("All Crafts") + RefurbishCraftSpecialty.entries.map { it.label }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        craftChips.forEach { craft ->
                            FilterChip(
                                selected = selectedGuildSpecialty == craft,
                                onClick = { selectedGuildSpecialty = craft },
                                label = { Text(craft, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SaddleLeather,
                                    selectedLabelColor = AntiqueBrass,
                                    containerColor = RusticCharcoal,
                                    labelColor = WarmParchmentGrey
                                )
                            )
                        }
                    }
                }

                val filteredShops = refurbishShops.filter { shop ->
                    selectedGuildSpecialty == "All Crafts" ||
                        shop.craftSpecialties.any { it.equals(selectedGuildSpecialty, ignoreCase = true) }
                }

                items(filteredShops, key = { it.id }) { shop ->
                    RefurbishShopAdCard(
                        shop = shop,
                        currentUid = communityViewModel.currentUserId,
                        onDelete = { communityViewModel.deleteRefurbishShop(shop.id) }
                    )
                }
            }

            else -> {
                // WISHLIST_TAB_TAGS (0)
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.BookmarkAdd, contentDescription = null, tint = AntiqueBrass)
                                Text("Add Desired Item Tags", color = AntiqueBrass, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = tagDraft,
                                    onValueChange = { tagDraft = it },
                                    label = { Text("Enter desired tag(s), comma-separated", fontSize = 12.sp) },
                                    placeholder = { Text("e.g., Pyrex, Butterprint, Game Boy", fontSize = 11.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_wishlist_tag_draft"),
                                    colors = rusticFieldColors()
                                )
                                Button(
                                    onClick = {
                                        val parsed = tagDraft.split(",", ";")
                                            .map { it.trim() }
                                            .filter { it.isNotEmpty() }
                                        parsed.forEach { t ->
                                            if (!pendingTags.any { it.equals(t, ignoreCase = true) }) {
                                                pendingTags.add(t)
                                            }
                                        }
                                        tagDraft = ""
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("btn_stage_wishlist_tag"),
                                    colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Stage Tag", tint = AntiqueBrass)
                                }
                            }

                            if (pendingTags.isNotEmpty()) {
                                Text("Staged Tags:", color = AmberGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    pendingTags.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = SaddleLeatherDark,
                                            border = BorderStroke(1.dp, AntiqueBrass),
                                            modifier = Modifier.clickable { pendingTags.remove(tag) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.LocalOffer, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(12.dp))
                                                Text(tag, color = AntiqueParchmentText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                Icon(Icons.Default.Close, contentDescription = "Remove Tag", tint = WarmParchmentGrey, modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Text("Quick-Add Popular Collector Tags:", color = WarmParchmentGrey, fontSize = 11.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SUGGESTED_COLLECTOR_TAGS.forEach { suggestion ->
                                    val isSelected = pendingTags.any { it.equals(suggestion, ignoreCase = true) }
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) {
                                                pendingTags.removeAll { it.equals(suggestion, ignoreCase = true) }
                                            } else {
                                                pendingTags.add(suggestion)
                                            }
                                        },
                                        label = { Text(suggestion, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AntiqueBrass,
                                            selectedLabelColor = RusticEbony,
                                            containerColor = RusticCharcoal,
                                            labelColor = AntiqueParchmentText
                                        )
                                    )
                                }
                            }

                            Text("Category Scope:", color = WarmParchmentGrey, fontSize = 11.sp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PRESET_WISHLIST_CATEGORIES.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat, fontSize = 11.sp) },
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
                                value = maxBudgetText,
                                onValueChange = { maxBudgetText = it },
                                label = { Text("Max Target Price ($) (0 = No Limit)", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("input_wishlist_budget"),
                                colors = rusticFieldColors()
                            )

                            Button(
                                onClick = {
                                    val combined = (pendingTags.toList() + tagDraft.split(",", ";")
                                        .map { it.trim() }
                                        .filter { it.isNotEmpty() })
                                        .distinct()
                                    if (combined.isNotEmpty()) {
                                        communityViewModel.addWishlistRule(
                                            keyword = combined.first(),
                                            category = selectedCategory,
                                            maxPrice = maxBudgetText.toDoubleOrNull() ?: 250.0,
                                            preferredFulfillment = "ANY",
                                            tags = combined
                                        )
                                        pendingTags.clear()
                                        tagDraft = ""
                                    }
                                },
                                enabled = pendingTags.isNotEmpty() || tagDraft.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_save_wishlist_tags"),
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = RusticEbony)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Store Wishlist Tags", color = RusticEbony, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                            }
                        }
                    }
                }

                // Stored Wishlist Preferences List
                item {
                    Text(
                        text = "STORED WISHLIST TAG WATCHES (${wishlists.size})",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }

                if (wishlists.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                            border = BorderStroke(1.dp, RusticPewter),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No wishlist tags saved yet. Add tags above (like Pyrex, Game Boy, or Single Stitch) and scan items in the Appraisal tab to see instant match alerts.",
                                color = WarmParchmentGrey,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(wishlists, key = { it.id }) { rule ->
                        WishlistRuleCard(
                            rule = rule,
                            onToggleNotify = { enabled -> communityViewModel.toggleWishlistNotify(rule.id, enabled) },
                            onDelete = { communityViewModel.deleteWishlistRule(rule.id) }
                        )
                    }
                }

                // Triggered Scan Match History
                if (recentScanMatches.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "RECENT SCANNED ITEM MATCHES (${recentScanMatches.size})",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                    items(recentScanMatches, key = { it.scanKey }) { match ->
                        RecentScanMatchCard(match = match)
                    }
                }
            }
        }
    }

    if (showCreateCollectionDialog) {
        CreateCollectionDialog(
            haulItems = stashedItems,
            foundItems = foundItems,
            onDismiss = { showCreateCollectionDialog = false },
            onCreate = { name, cat, eraOrMaker, slots, ownedPieces, syncWishlist ->
                communityViewModel.createCollectionSet(
                    name = name,
                    category = cat,
                    eraOrMaker = eraOrMaker,
                    targetSlots = slots,
                    initialOwnedPieces = ownedPieces,
                    syncMissingToWishlist = syncWishlist
                )
                showCreateCollectionDialog = false
            }
        )
    }

    if (showPartnerSignupDialog) {
        PartnerShopSignupDialog(
            onDismiss = { showPartnerSignupDialog = false },
            onPublish = { shopName, pitch, contact, specialties, zone, rate, days, commission, tier, agreed ->
                communityViewModel.registerRefurbishShop(
                    shopName = shopName,
                    headlinePitch = pitch,
                    contactHandle = contact,
                    craftSpecialties = specialties,
                    serviceZone = zone,
                    startingRateUsd = rate,
                    turnaroundDays = days,
                    partnerCommissionPercent = commission,
                    partnerTier = tier,
                    partnerAgreementAccepted = agreed
                )
                showPartnerSignupDialog = false
            }
        )
    }

    pickLedgerItemForCollection?.let { targetCollection ->
        PickOwnedPieceForCollectionDialog(
            collection = targetCollection,
            haulItems = stashedItems,
            foundItems = foundItems,
            onDismiss = { pickLedgerItemForCollection = null },
            onConfirmPiece = { piece ->
                communityViewModel.pinPieceToCollection(targetCollection, piece)
                pickLedgerItemForCollection = null
            }
        )
    }

    activeStudioRequest?.let { req ->
        val liveCol = collections.firstOrNull { it.id == req.collection.id } ?: req.collection
        SetCompletionStudioSheet(
            collection = liveCol,
            candidateName = req.candidateTitle,
            candidateSlotLabel = req.slotLabel,
            candidateBitmap = null,
            candidateImageUrl = req.candidateImageUrl,
            candidateBuyPrice = req.candidateBuyPrice,
            candidateMarketPrice = req.candidateMarketPrice,
            showcaseState = showcaseState,
            setAppraisalState = setAppraisalState,
            onGenerateShowcase = { style ->
                communityViewModel.generateShowcaseAndSetAppraisal(
                    context = context,
                    collection = liveCol,
                    candidateName = req.candidateTitle,
                    candidateBitmap = null,
                    candidateBuyPrice = req.candidateBuyPrice,
                    candidateMarketPrice = req.candidateMarketPrice,
                    stagingStyle = style
                )
            },
            onRefreshAppraisal = {
                communityViewModel.refreshSetAppraisalOnly(
                    collection = liveCol,
                    candidateName = req.candidateTitle,
                    candidateBuyPrice = req.candidateBuyPrice,
                    candidateMarketPrice = req.candidateMarketPrice
                )
            },
            onPinCandidateToSet = {
                communityViewModel.pinPieceToCollection(
                    collection = liveCol,
                    piece = CollectionOwnedPiece(
                        slotLabel = req.slotLabel,
                        title = req.candidateTitle,
                        imageUrl = req.candidateImageUrl,
                        sourceType = "WISHLIST_TARGET",
                        sourceId = "",
                        estimatedValue = req.candidateMarketPrice,
                        buyCost = req.candidateBuyPrice
                    )
                )
            },
            onDismiss = {
                activeStudioRequest = null
                communityViewModel.resetShowcasePreview()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CollectorCollectionCard(
    collection: CollectorCollection,
    suggestedPieces: List<CollectionOwnedPiece>,
    onPinSuggested: (CollectionOwnedPiece) -> Unit,
    onRemovePiece: (String) -> Unit,
    onOpenPinDialog: () -> Unit,
    onOpenStudio: () -> Unit,
    onDelete: () -> Unit
) {
    val missing = collection.missingSlotLabels()
    val partsSum = collection.ownedPieces.sumOf { it.estimatedValue }.takeIf { it > 0.0 }
        ?: collection.estimatedSumOfParts
    val completeVal = maxOf(collection.estimatedCompleteSetValue, partsSum * if (missing.size <= 1) 1.28 else 1.15)
    val uplift = (completeVal - partsSum).coerceAtLeast(0.0)

    RusticMercantileCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_collection_${collection.id}"),
        accentColor = if (collection.isComplete) RadarGreen else AntiqueBrass,
        containerTop = RusticCharcoal,
        containerBottom = RusticObsidian
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${collection.category}${if (collection.eraOrMaker.isNotBlank()) " • ${collection.eraOrMaker}" else ""}",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
                Text(
                    text = collection.collectionName,
                    color = AntiqueParchmentText,
                    fontSize = 22.sp,
                    fontFamily = OldPenmanshipFontFamily
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(1.dp, AntiqueBrass)
                ) {
                    Text(
                        text = "${collection.ownedCount}/${collection.totalSlotsCount}",
                        color = AmberGold,
                        fontSize = 11.sp,
                        fontFamily = VintageTypewriterFontFamily,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp).testTag("btn_delete_collection_${collection.id}")
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Collection", tint = VintageWaxSeal)
                }
            }
        }

        LinearProgressIndicator(
            progress = { collection.completionFraction },
            color = if (collection.isComplete) RadarGreen else AntiqueBrass,
            trackColor = RusticEbony,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Owned Parts: $${String.format("%.0f", partsSum)}",
                color = WarmParchmentGrey,
                fontSize = 11.sp,
                fontFamily = VintageTypewriterFontFamily
            )
            Text(
                text = "Complete Set: $${String.format("%.0f", completeVal)} (+$${String.format("%.0f", uplift)})",
                color = AmberGold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = VintageTypewriterFontFamily
            )
        }

        BrassRuleDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (collection.ownedPieces.isNotEmpty()) {
            Text("Owned Pieces (Linked Haul & Scan Log):", color = AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                collection.ownedPieces.forEach { piece ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SaddleLeatherDark,
                        border = BorderStroke(1.dp, AntiquePatina),
                        modifier = Modifier.clickable { onRemovePiece(piece.slotLabel) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "✓ ${piece.slotLabel}: ${piece.title}",
                                color = AntiqueParchmentText,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Default.Close, contentDescription = "Unlink piece", tint = WarmParchmentGrey, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (missing.isNotEmpty()) {
            Text("Still Hunting (${missing.size}):", color = WarmParchmentGrey, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                missing.forEach { slot ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticEbony,
                        border = BorderStroke(1.dp, RusticPewter)
                    ) {
                        Text(
                            text = "○ $slot",
                            color = WarmParchmentGrey,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        if (suggestedPieces.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Auto-Matched in Your Haul / Scan Log (Tap to Link):", color = AmberGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestedPieces.forEach { sug ->
                    OutlinedButton(
                        onClick = { onPinSuggested(sug) },
                        border = BorderStroke(1.dp, AmberGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Text(
                            text = "+ ${sug.title} -> ${sug.slotLabel}",
                            color = AmberGold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPinDialog,
                border = BorderStroke(1.dp, RusticPewter),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(0.9f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_pin_owned_${collection.id}")
            ) {
                Text("+ Pin Owned", color = AntiqueParchmentText, fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
            }
            Button(
                onClick = onOpenStudio,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.4f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_open_studio_${collection.id}")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Photo Board & AI Showcase",
                    color = RusticEbony,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PickOwnedPieceForCollectionDialog(
    collection: CollectorCollection,
    haulItems: List<GrippedItem>,
    foundItems: List<FoundItem>,
    onDismiss: () -> Unit,
    onConfirmPiece: (CollectionOwnedPiece) -> Unit
) {
    val slots = remember(collection) {
        collection.missingSlotLabels().ifEmpty { collection.targetSlotLabels }
    }
    var selectedSlot by remember(slots) { mutableStateOf(slots.firstOrNull() ?: "Set Piece") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        title = {
            Text(
                text = "Link Piece to ${collection.collectionName}",
                fontFamily = OldPenmanshipFontFamily,
                fontSize = 24.sp,
                color = AntiqueBrass
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (slots.isNotEmpty()) {
                    Text("Target Slot:", color = WarmParchmentGrey, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        slots.forEach { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text(slot, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AntiqueBrass,
                                    selectedLabelColor = RusticEbony,
                                    containerColor = RusticCharcoal,
                                    labelColor = AntiqueParchmentText
                                )
                            )
                        }
                    }
                }

                if (haulItems.isEmpty() && foundItems.isEmpty()) {
                    Text(
                        text = "No Haul or Scan Log items saved on this device yet. Scan an item first to link it here.",
                        color = WarmParchmentGrey,
                        fontSize = 12.sp
                    )
                } else {
                    if (haulItems.isNotEmpty()) {
                        Text("From Gripped Haul:", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        haulItems.take(8).forEach { item ->
                            OutlinedButton(
                                onClick = {
                                    onConfirmPiece(
                                        CollectionOwnedPiece(
                                            slotLabel = selectedSlot,
                                            title = item.title,
                                            imageUrl = item.imagePath,
                                            sourceType = "HAUL",
                                            sourceId = item.id.toString(),
                                            estimatedValue = item.estResalePrice,
                                            buyCost = item.buyPrice
                                        )
                                    )
                                },
                                border = BorderStroke(1.dp, RusticPewter),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${item.title} ($${item.estResalePrice.toInt()})",
                                    color = AntiqueParchmentText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (foundItems.isNotEmpty()) {
                        Text("From Local Scan Log:", color = AmberGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        foundItems.take(8).forEach { found ->
                            OutlinedButton(
                                onClick = {
                                    onConfirmPiece(
                                        CollectionOwnedPiece(
                                            slotLabel = selectedSlot,
                                            title = found.name,
                                            imageUrl = found.imageUrl,
                                            sourceType = "SCAN_LOG",
                                            sourceId = found.id.toString(),
                                            estimatedValue = found.estimatedPrice,
                                            buyCost = found.thriftPrice
                                        )
                                    )
                                },
                                border = BorderStroke(1.dp, RusticPewter),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${found.name} ($${found.estimatedPrice.toInt()})",
                                    color = AntiqueParchmentText,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = AntiqueBrass)
            }
        }
    )
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WishlistRuleCard(
    rule: WishlistRule,
    onToggleNotify: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val tags = rule.effectiveTags()
    Card(
        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
        border = BorderStroke(1.dp, if (rule.notifyEnabled) AntiqueBrass else RusticPewter),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_wishlist_rule_${rule.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rule.category,
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                    Text(
                        text = if (rule.maxPrice > 0) "Max Price: $${rule.maxPrice.toInt()}" else "Any Price",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = rule.notifyEnabled,
                        onCheckedChange = onToggleNotify,
                        colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("btn_delete_wishlist_${rule.id}")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Wishlist Watch", tint = VintageWaxSeal)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SaddleLeatherDark,
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(12.dp))
                            Text(tag, color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentScanMatchCard(match: ScanWishlistMatch) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SaddleLeatherDark),
        border = BorderStroke(1.dp, AntiqueBrass),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MATCH SCORE ${match.matchScore}%",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Shelf $${match.estimatedThriftPrice.toInt()} • Est $${match.estimatedMarketPrice.toInt()}",
                    color = AmberGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = match.itemName,
                color = AntiqueParchmentText,
                fontSize = 18.sp,
                fontFamily = OldPenmanshipFontFamily
            )
            Text(
                text = "Matched Tags: ${match.matchedTags.joinToString(", ")}",
                color = AntiqueParchmentText,
                fontSize = 11.sp
            )
        }
    }
}
