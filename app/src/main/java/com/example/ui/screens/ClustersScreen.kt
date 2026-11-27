package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AlertVenueType
import com.example.data.model.AreaAlert
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.GarageCluster
import com.example.data.model.LocationPrivacyChoice
import com.example.data.model.PersonalizedAlertMatch
import com.example.ui.CommunityViewModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.BroadcastAlertDialog
import com.example.ui.components.PartnerShopSignupDialog
import com.example.ui.components.RefurbishShopAdCard
import com.example.ui.components.StartNegotiationDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GrayText
import com.example.ui.theme.HearthAmber
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import com.example.util.AreaHelper
import kotlin.math.hypot

private enum class MapFilter(val label: String) {
    ALL("All Pins"),
    FOR_SALE("For Sale"),
    MATCHES("My Matches"),
    LOCAL_SHOP("Local Shops"),
    REFURBISH("Refurbish Guild"),
    YARD_SALE("Yard Sales"),
    CURB_PICKUP("Curb Pickups"),
    FLEA_MARKET("Flea Markets")
}

private data class MapPinNode(
    val id: String,
    val title: String,
    val subtitle: String,
    val normX: Float,
    val normY: Float,
    val venueType: AlertVenueType,
    val isMatch: Boolean,
    val isForSale: Boolean,
    val privacy: LocationPrivacyChoice,
    val match: PersonalizedAlertMatch? = null,
    val cluster: GarageCluster? = null
)

@Composable
fun ClustersScreen(
    viewModel: MainViewModel,
    communityViewModel: CommunityViewModel,
    onNavigateToLive: () -> Unit,
    onOpenThread: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clusters by viewModel.garageClusters.collectAsState()
    val matches by communityViewModel.personalizedMatches.collectAsStateWithLifecycle()
    val profileUi by communityViewModel.profileState.collectAsStateWithLifecycle()
    val refurbishShopsUi by communityViewModel.refurbishShopsState.collectAsStateWithLifecycle()
    val profile = (profileUi as? UiState.Success)?.data
    val refurbishShops = (refurbishShopsUi as? UiState.Success)?.data ?: CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS

    var selectedFilter by remember { mutableStateOf(MapFilter.ALL) }
    var selectedCluster by remember { mutableStateOf<GarageCluster?>(null) }
    var activeRouteStarted by remember { mutableStateOf(false) }

    var selectedAlertMatch by remember { mutableStateOf<PersonalizedAlertMatch?>(null) }
    var alertForNegotiation by remember { mutableStateOf<AreaAlert?>(null) }
    var showLogSpotDialog by remember { mutableStateOf(false) }
    var showPartnerShopDialog by remember { mutableStateOf(false) }

    var mapScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val filteredMatches = remember(matches, selectedFilter) {
        matches.filter { m ->
            when (selectedFilter) {
                MapFilter.ALL -> true
                MapFilter.FOR_SALE -> m.alert.isForSale
                MapFilter.MATCHES -> m.matchScore >= 25
                MapFilter.LOCAL_SHOP -> m.alert.venueType == AlertVenueType.LOCAL_SHOP.wireValue
                MapFilter.REFURBISH -> false
                MapFilter.YARD_SALE -> m.alert.venueType == AlertVenueType.YARD_SALE.wireValue
                MapFilter.CURB_PICKUP -> m.alert.venueType == AlertVenueType.CURB_PICKUP.wireValue
                MapFilter.FLEA_MARKET -> m.alert.venueType == AlertVenueType.FLEA_MARKET.wireValue
            }
        }
    }

    val mappablePins = remember(filteredMatches, clusters, selectedFilter) {
        val alertNodes = filteredMatches
            .filter { it.alert.locationPrivacyMode != LocationPrivacyChoice.HIDDEN.wireValue }
            .map { m ->
                MapPinNode(
                    id = "alert_${m.alert.id}",
                    title = m.alert.itemName,
                    subtitle = if (m.alert.isForSale) "$${m.alert.askingPrice.toInt()} • ${m.alert.finderCodeId}" else m.alert.areaZoneLabel,
                    normX = m.alert.mapX.toFloat().coerceIn(0.08f, 0.92f),
                    normY = m.alert.mapY.toFloat().coerceIn(0.10f, 0.90f),
                    venueType = AlertVenueType.fromWire(m.alert.venueType),
                    isMatch = m.matchScore >= 35,
                    isForSale = m.alert.isForSale,
                    privacy = LocationPrivacyChoice.fromWire(m.alert.locationPrivacyMode),
                    match = m
                )
            }

        val clusterNodes = if (selectedFilter == MapFilter.ALL || selectedFilter == MapFilter.YARD_SALE) {
            clusters.mapIndexed { idx, c ->
                MapPinNode(
                    id = "cluster_${c.id}",
                    title = c.neighborhoodName,
                    subtitle = "${c.activeHomesCount} Homes • ${c.distanceMiles} mi",
                    normX = (0.18f + (idx * 0.21f)).coerceIn(0.12f, 0.88f),
                    normY = (0.24f + ((idx % 2) * 0.42f)).coerceIn(0.14f, 0.86f),
                    venueType = AlertVenueType.YARD_SALE,
                    isMatch = false,
                    isForSale = false,
                    privacy = LocationPrivacyChoice.EXACT_VENUE,
                    cluster = c
                )
            }
        } else {
            emptyList()
        }

        alertNodes + clusterNodes
    }

    val blindMailAlerts = remember(filteredMatches) {
        filteredMatches.filter { it.alert.locationPrivacyMode == LocationPrivacyChoice.HIDDEN.wireValue }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Treasure Map & Expeditions",
                        color = AntiqueParchmentText,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Normal,
                        fontFamily = OldPenmanshipFontFamily
                    )
                    Text(
                        text = "Local shops, yard sales, curb pickups, flea markets & member scans",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(1.dp, AntiqueBrass)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(AntiqueBrass)
                        )
                        Text(
                            text = "${mappablePins.size} PINS",
                            color = AntiqueBrass,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }
            }
        }

        // Venue / Discovery Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MapFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label, fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                        modifier = Modifier.testTag("map_filter_${filter.name.lowercase()}"),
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

        // Interactive Pan-Zoom-Tap Rustic Parchment Treasure Map
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .testTag("interactive_area_map_canvas"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.7f)),
                colors = CardDefaults.cardColors(containerColor = RusticObsidian)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rustic_parchment_banner),
                        contentDescription = "Antique Treasure Map Canvas",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f
                    )

                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    panOffset = Offset(
                                        x = (panOffset.x + dragAmount.x).coerceIn(-220f, 220f),
                                        y = (panOffset.y + dragAmount.y).coerceIn(-160f, 160f)
                                    )
                                }
                            }
                            .pointerInput(mappablePins, mapScale, panOffset) {
                                detectTapGestures { tapPos ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val cx = w / 2f
                                    val cy = h / 2f
                                    val tapped = mappablePins.minByOrNull { pin ->
                                        val px = cx + (pin.normX * w - cx) * mapScale + panOffset.x
                                        val py = cy + (pin.normY * h - cy) * mapScale + panOffset.y
                                        hypot(tapPos.x - px, tapPos.y - py)
                                    }
                                    if (tapped != null) {
                                        val px = cx + (tapped.normX * w - cx) * mapScale + panOffset.x
                                        val py = cy + (tapped.normY * h - cy) * mapScale + panOffset.y
                                        if (hypot(tapPos.x - px, tapPos.y - py) <= 56f) {
                                            if (tapped.match != null) {
                                                selectedAlertMatch = tapped.match
                                                selectedCluster = null
                                            } else if (tapped.cluster != null) {
                                                selectedCluster = tapped.cluster
                                                selectedAlertMatch = null
                                            }
                                        }
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val cx = w / 2f
                        val cy = h / 2f

                        // Vintage map survey grid
                        val gridColor = AntiqueBrass.copy(alpha = 0.16f)
                        for (i in 1..4) {
                            val gx = (w / 5f) * i
                            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                            val gy = (h / 5f) * i
                            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                        }

                        // Dashed district boundary ring
                        drawCircle(
                            color = AntiqueBrass.copy(alpha = 0.25f),
                            radius = (minOf(w, h) * 0.36f) * mapScale,
                            center = Offset(cx + panOffset.x * 0.4f, cy + panOffset.y * 0.4f),
                            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                        )

                        // Draw pins
                        mappablePins.forEach { pin ->
                            val px = cx + (pin.normX * w - cx) * mapScale + panOffset.x
                            val py = cy + (pin.normY * h - cy) * mapScale + panOffset.y
                            val center = Offset(px, py)

                            // Zone-only privacy aura
                            if (pin.privacy == LocationPrivacyChoice.ZONE_ONLY) {
                                drawCircle(
                                    color = HearthAmber.copy(alpha = 0.16f),
                                    radius = 30f * mapScale,
                                    center = center
                                )
                                drawCircle(
                                    color = HearthAmber.copy(alpha = 0.55f),
                                    radius = 30f * mapScale,
                                    center = center,
                                    style = Stroke(width = 1.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)))
                                )
                            }

                            // Wishlist / Learned Interest match halo
                            if (pin.isMatch) {
                                drawCircle(
                                    color = AntiqueBrass.copy(alpha = 0.35f),
                                    radius = 22f * mapScale,
                                    center = center
                                )
                            }

                            val pinFill = when {
                                pin.isForSale -> VintageWaxSeal
                                pin.venueType == AlertVenueType.CURB_PICKUP -> AntiquePatina
                                pin.venueType == AlertVenueType.FLEA_MARKET -> HearthAmber
                                pin.cluster != null -> AmberGold
                                else -> AntiqueBrass
                            }

                            drawCircle(
                                color = RusticEbony,
                                radius = 12f,
                                center = center
                            )
                            drawCircle(
                                color = pinFill,
                                radius = 9.5f,
                                center = center
                            )
                            drawCircle(
                                color = AntiqueParchmentText,
                                radius = 3f,
                                center = center
                            )
                        }
                    }

                    // Map Legend overlay top-left
                    Surface(
                        color = RusticEbony.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, RusticPewter),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Tap any pin • Drag to pan",
                            color = AntiqueParchmentText,
                            fontSize = 10.sp,
                            fontFamily = AntiqueSerifFontFamily,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Zoom & Reset Controls bottom-right
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = RusticEbony.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, RusticPewter)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { mapScale = (mapScale - 0.25f).coerceAtLeast(0.8f) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { mapScale = (mapScale + 0.25f).coerceAtMost(2.2f) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Selected Area Alert Pin Dossier Card
        if (selectedAlertMatch != null) {
            item {
                val m = selectedAlertMatch!!
                AreaAlertPinDossierCard(
                    match = m,
                    onLike = {
                        communityViewModel.recordInteractionInterest(
                            m.alert.category,
                            listOf(m.alert.brand, m.alert.itemName.split(" ").firstOrNull() ?: "")
                        )
                    },
                    onOpenExternalMaps = {
                        val queryLabel = if (m.alert.locationPrivacyMode == LocationPrivacyChoice.EXACT_VENUE.wireValue && m.alert.venueName.isNotBlank()) {
                            m.alert.venueName
                        } else {
                            m.alert.areaZoneLabel
                        }
                        AreaHelper.openExternalMap(context, m.alert.latitude, m.alert.longitude, queryLabel)
                    },
                    onOpenExternalApp = {
                        if (m.alert.linkedListingUrl.isNotBlank()) {
                            AreaHelper.openExternalListingUrl(context, m.alert.linkedListingUrl)
                        }
                    },
                    onStartNegotiation = { alertForNegotiation = m.alert },
                    onDismiss = { selectedAlertMatch = null }
                )
            }
        }

        // Action Buttons Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showLogSpotDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("btn_post_area_spot"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AntiqueBrass)
                ) {
                    Icon(Icons.Default.AddLocation, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Post Spot / Curb / Sale", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNavigateToLive,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RadarGreen)
                ) {
                    Text("🔴 Go Live Yard Sale", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Active Route Notification if engaged
        if (activeRouteStarted && selectedCluster != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF132A1D)),
                    border = BorderStroke(1.dp, RadarGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ACTIVE ROUTE ENGAGED", color = RadarGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            Text(selectedCluster!!.neighborhoodName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${selectedCluster!!.activeHomesCount} homes • ${selectedCluster!!.walkRouteEstimatedMins} min walking loop", color = GrayText, fontSize = 11.sp)
                        }

                        Button(
                            onClick = { activeRouteStarted = false },
                            colors = ButtonDefaults.buttonColors(containerColor = RadarGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("End Loop", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Live Member Area Feed (incl. Blind Mail Hidden-Location Items)
        if (filteredMatches.isNotEmpty()) {
            item {
                Text(
                    text = "NEARBY SCANNED FINDS & MEMBER LISTINGS",
                    color = AntiqueBrass,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
            items(filteredMatches, key = { "feed_${it.alert.id}" }) { m ->
                AreaAlertFeedCard(
                    match = m,
                    onSelect = { selectedAlertMatch = m },
                    onChat = { alertForNegotiation = m.alert }
                )
            }
        }

        if (blindMailAlerts.isNotEmpty()) {
            item {
                Text(
                    text = "BLIND P.O. MAIL ONLY LISTINGS (${blindMailAlerts.size})",
                    color = WarmParchmentGrey,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
        }

        // Local Refurbish & Restoration Partner Ads
        if (selectedFilter == MapFilter.ALL || selectedFilter == MapFilter.REFURBISH || selectedFilter == MapFilter.LOCAL_SHOP) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LOCAL REFURBISH & RESTORATION PARTNERS",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                    OutlinedButton(
                        onClick = { showPartnerShopDialog = true },
                        border = BorderStroke(1.dp, AntiqueBrass),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("btn_clusters_partner_shop")
                    ) {
                        Text("+ Partner Your Shop", color = AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(refurbishShops, key = { "guild_${it.id}" }) { shop ->
                RefurbishShopAdCard(
                    shop = shop,
                    currentUid = communityViewModel.currentUserId,
                    onDelete = { communityViewModel.deleteRefurbishShop(shop.id) }
                )
            }
        }

        // Multi-Home Estate Yard Sale Clusters
        item {
            Text(
                text = "ESTATE CLUSTERS & WALKING LOOPS",
                color = AntiqueBrass,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AntiqueSerifFontFamily
            )
        }

        items(clusters, key = { it.id }) { cluster ->
            GarageClusterCard(
                cluster = cluster,
                onStartRoute = {
                    selectedCluster = cluster
                    activeRouteStarted = true
                }
            )
        }
    }

    if (showLogSpotDialog) {
        BroadcastAlertDialog(
            initialItemName = "",
            initialBrand = "",
            initialCategory = "Yard Sale / Curb Find",
            initialEstimatedPrice = 35.0,
            initialRarityScore = 70.0,
            initialDamageNotes = "",
            memberCodeId = communityViewModel.currentMemberCodeId(),
            defaultPrivacy = LocationPrivacyChoice.fromWire(profile?.locationPrivacyMode),
            defaultZone = profile?.preferredZone ?: "Northside Thrift District",
            onDismiss = { showLogSpotDialog = false },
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
                showLogSpotDialog = false
            }
        )
    }

    alertForNegotiation?.let { targetAlert ->
        StartNegotiationDialog(
            alert = targetAlert,
            buyerCodeId = communityViewModel.currentMemberCodeId(),
            onDismiss = { alertForNegotiation = null },
            onConfirmStart = { offer, fulfillment, insurance, shipPartner, notary, notaryPartner ->
                communityViewModel.startNegotiationForAlert(
                    alert = targetAlert,
                    initialOfferPrice = offer,
                    fulfillment = fulfillment,
                    insuranceRequested = insurance,
                    localShippingPartner = shipPartner,
                    notaryRequested = notary,
                    localNotaryPartner = notaryPartner,
                    onOpened = { threadId ->
                        alertForNegotiation = null
                        onOpenThread(threadId)
                    }
                )
            }
        )
    }

    if (showPartnerShopDialog) {
        PartnerShopSignupDialog(
            onDismiss = { showPartnerShopDialog = false },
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
                showPartnerShopDialog = false
            }
        )
    }
}

@Composable
private fun AreaAlertPinDossierCard(
    match: PersonalizedAlertMatch,
    onLike: () -> Unit,
    onOpenExternalMaps: () -> Unit,
    onOpenExternalApp: () -> Unit,
    onStartNegotiation: () -> Unit,
    onDismiss: () -> Unit
) {
    val alert = match.alert
    val privacy = LocationPrivacyChoice.fromWire(alert.locationPrivacyMode)

    Card(
        colors = CardDefaults.cardColors(containerColor = SaddleLeatherDark),
        border = BorderStroke(1.5.dp, AntiqueBrass),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(6.dp), color = RusticCharcoal, border = BorderStroke(1.dp, AntiqueBrass)) {
                        Text(
                            text = AlertVenueType.fromWire(alert.venueType).shortBadge.uppercase(),
                            color = AntiqueBrass,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(alert.finderCodeId, color = AmberGold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Dossier", tint = WarmParchmentGrey, modifier = Modifier.size(16.dp))
                }
            }

            Text(
                text = alert.itemName,
                color = AntiqueParchmentText,
                fontSize = 22.sp,
                fontFamily = OldPenmanshipFontFamily
            )

            Text(
                text = "${privacy.displayLabel} • ${alert.areaZoneLabel}${if (alert.venueName.isNotBlank()) " (${alert.venueName})" else ""}",
                color = WarmParchmentGrey,
                fontSize = 11.sp
            )

            if (match.matchReasons.isNotEmpty()) {
                Text(
                    text = "Match Signals: ${match.matchReasons.joinToString(" • ")}",
                    color = AmberGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (alert.preExistingDamageNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RusticCharcoal,
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                        Text("Pre-existing flaws: ${alert.preExistingDamageNotes}", color = AntiqueParchmentText, fontSize = 11.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onLike,
                    border = BorderStroke(1.dp, RusticPewter),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = "Like Category", tint = VintageWaxSeal, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Like", color = AntiqueParchmentText, fontSize = 11.sp)
                }

                if (privacy != LocationPrivacyChoice.HIDDEN) {
                    OutlinedButton(
                        onClick = onOpenExternalMaps,
                        border = BorderStroke(1.dp, RusticPewter),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = "Open in Maps", tint = AntiqueBrass, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Maps", color = AntiqueParchmentText, fontSize = 11.sp)
                    }
                }

                if (alert.linkedListingUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = onOpenExternalApp,
                        border = BorderStroke(1.dp, RusticPewter),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open App Link", tint = AntiqueBrass, modifier = Modifier.size(15.dp))
                    }
                }

                Button(
                    onClick = onStartNegotiation,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Handshake, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Chat & Deal", color = RusticEbony, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AreaAlertFeedCard(
    match: PersonalizedAlertMatch,
    onSelect: () -> Unit,
    onChat: () -> Unit
) {
    val alert = match.alert
    val isBlindMail = alert.locationPrivacyMode == LocationPrivacyChoice.HIDDEN.wireValue

    Card(
        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
        border = BorderStroke(1.dp, if (match.matchScore >= 35) AntiqueBrass else RusticPewter),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = AlertVenueType.fromWire(alert.venueType).label.uppercase(),
                        color = AntiqueBrass,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (isBlindMail) {
                        Icon(Icons.Default.LocalShipping, contentDescription = "Blind P.O. Mail Only", tint = AmberGold, modifier = Modifier.size(12.dp))
                    }
                    if (match.matchScore >= 35) {
                        Text("• ${match.matchScore}% MATCH", color = AmberGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = alert.itemName,
                    color = AntiqueParchmentText,
                    fontSize = 17.sp,
                    fontFamily = OldPenmanshipFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${alert.finderCodeId} • ${alert.areaZoneLabel} • ${alert.formattedLoggedTime()}",
                    color = WarmParchmentGrey,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (alert.isForSale) "$${alert.askingPrice.toInt()}" else "Est $${alert.estimatedPrice.toInt()}",
                    color = AntiqueBrass,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
                Button(
                    onClick = onChat,
                    colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Negotiate", color = AntiqueParchmentText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GarageClusterCard(
    cluster: GarageCluster,
    onStartRoute: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RadarGreen.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, RadarGreen)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${cluster.activeHomesCount} HOMES CLUSTER",
                                color = RadarGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    if (cluster.isVerifiedCluster) {
                        Icon(Icons.Default.Verified, contentDescription = "Verified", tint = AmberGold, modifier = Modifier.size(18.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DarkSurfaceVariant
                ) {
                    Text(
                        text = "${cluster.distanceMiles} mi away",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = cluster.neighborhoodName,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = cluster.addressSummary,
                color = GrayText,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = GrayText, modifier = Modifier.size(14.dp))
                    Text(text = cluster.timeWindow, color = GrayText, fontSize = 11.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                    Text(text = "~${cluster.walkRouteEstimatedMins}m walk loop", color = AmberGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "⭐ Highlight: ${cluster.specialHighlight}",
                    color = Color(0xFFE2E8F0),
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cluster.topCategories.take(3).forEach { cat ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF1E2822)
                    ) {
                        Text(
                            text = cat,
                            color = Color(0xFFA7F3D0),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onStartRoute,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = RadarGreen),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.NearMe, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Cluster Walking Route", color = Color.Black, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
