package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AlertVenueType
import com.example.data.model.AreaAlert
import com.example.data.model.FulfillmentOption
import com.example.data.model.LocationPrivacyChoice
import com.example.data.model.PersonalizedAlertMatch
import com.example.data.model.ScanWishlistMatch
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.HearthAmber
import com.example.ui.theme.OldPenmanshipFontFamily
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
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.rusticColors
import com.example.ui.theme.rusticFonts
import com.example.util.AreaHelper

@Composable
fun CollectorTopBar(
    memberCodeId: String,
    activeChatsCount: Int,
    wishlistsCount: Int,
    alertsCount: Int,
    onOpenProfile: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenChats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rusticColors = MaterialTheme.rusticColors
    val rusticFonts = MaterialTheme.rusticFonts
    val colorScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        color = rusticColors.shellBarColor.copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, colorScheme.primary.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = colorScheme.primaryContainer,
                border = BorderStroke(1.dp, colorScheme.primary.copy(alpha = 0.75f)),
                modifier = Modifier
                    .clickable { onOpenProfile() }
                    .testTag("btn_open_member_profile")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = "Member Code ID Profile",
                        tint = colorScheme.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Column {
                        Text(
                            text = memberCodeId,
                            color = colorScheme.primary,
                            fontSize = 11.sp,
                            fontFamily = rusticFonts.stampFont
                        )
                        Text(
                            text = "Profile • $alertsCount Area",
                            color = colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            fontFamily = rusticFonts.bodyFont
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (wishlistsCount > 0) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (wishlistsCount > 0) colorScheme.primary else colorScheme.outline),
                    modifier = Modifier
                        .clickable { onOpenWishlist() }
                        .testTag("btn_open_wishlist")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = "Open Wishlists",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (wishlistsCount > 0) "Tags ($wishlistsCount)" else "Wishlist",
                            color = colorScheme.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = rusticFonts.headlineFont
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (activeChatsCount > 0) colorScheme.primaryContainer else colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (activeChatsCount > 0) colorScheme.primary else colorScheme.outline),
                    modifier = Modifier
                        .clickable { onOpenChats() }
                        .testTag("btn_open_chats")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Open Negotiations",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (activeChatsCount > 0) "Deals ($activeChatsCount)" else "Deals",
                            color = colorScheme.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = rusticFonts.headlineFont
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WishlistScanMatchBanner(
    match: ScanWishlistMatch?,
    onOpenWishlist: () -> Unit,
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
                    .testTag("wishlist_scan_match_banner"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3A1B16)),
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
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = null,
                                tint = AntiqueBrass,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "WISHLIST PREFERENCE MATCH (${match.matchScore}%)",
                                color = AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                        IconButton(
                            onClick = { onDismiss(match.scanKey) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Match Alert",
                                tint = WarmParchmentGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = match.itemName,
                        color = AntiqueParchmentText,
                        fontSize = 18.sp,
                        fontFamily = OldPenmanshipFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Shelf $${String.format("%.2f", match.estimatedThriftPrice)} • Comps $${String.format("%.2f", match.estimatedMarketPrice)} • Score ${match.gripScore}pt",
                        color = AmberGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        match.matchedTags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RusticCharcoal,
                                border = BorderStroke(1.dp, AntiqueBrass)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(11.dp))
                                    Text(tag, color = AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onDismiss(match.scanKey) },
                            modifier = Modifier.weight(1f).height(38.dp),
                            border = BorderStroke(1.dp, RusticPewter),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Dismiss", color = AntiqueParchmentText, fontSize = 11.sp)
                        }
                        Button(
                            onClick = onOpenWishlist,
                            modifier = Modifier.weight(1.2f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("View Wishlist Tags", color = RusticEbony, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveMatchAlertBanner(
    match: PersonalizedAlertMatch?,
    onViewOnMap: (AreaAlert) -> Unit,
    onChatAndNegotiate: (AreaAlert) -> Unit,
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
            val alert = match.alert
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("live_match_alert_banner"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SaddleLeatherDark.copy(alpha = 0.96f)),
                border = BorderStroke(1.5.dp, if (alert.isForSale) AntiqueBrass else VintageWaxSeal)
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
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = if (alert.isForSale) AntiqueBrass else HearthAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (alert.isForSale) "FOR SALE AREA MATCH • $${alert.askingPrice.toInt()}" else "AREA SCAN MATCH (${match.matchScore}%)",
                                color = AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                        IconButton(
                            onClick = { onDismiss(alert.id) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Alert",
                                tint = WarmParchmentGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = alert.itemName,
                        color = AntiqueParchmentText,
                        fontSize = 18.sp,
                        fontFamily = OldPenmanshipFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${alert.finderCodeId} • ${alert.areaZoneLabel} • Est $${alert.estimatedPrice.toInt()}",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (match.matchReasons.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            match.matchReasons.forEach { reason ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = RusticCharcoal,
                                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = reason,
                                        color = AmberGold,
                                        fontSize = 10.sp,
                                        fontFamily = AntiqueSerifFontFamily,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onViewOnMap(alert) },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("btn_banner_view_map"),
                            border = BorderStroke(1.dp, RusticPewter),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Map, contentDescription = null, tint = AntiqueParchmentText, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Area Map", color = AntiqueParchmentText, fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
                        }

                        Button(
                            onClick = { onChatAndNegotiate(alert) },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(40.dp)
                                .testTag("btn_banner_chat_negotiate"),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Handshake, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chat & Negotiate", color = RusticEbony, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BroadcastAlertDialog(
    initialItemName: String,
    initialBrand: String,
    initialCategory: String,
    initialEstimatedPrice: Double,
    initialRarityScore: Double,
    initialDamageNotes: String,
    memberCodeId: String,
    defaultPrivacy: LocationPrivacyChoice,
    defaultZone: String,
    onDismiss: () -> Unit,
    onPublish: (
        itemName: String,
        brand: String,
        category: String,
        estimatedPrice: Double,
        askingPrice: Double,
        isForSale: Boolean,
        rarityScore: Double,
        venueType: AlertVenueType,
        venueName: String,
        locationPrivacy: LocationPrivacyChoice,
        areaZoneLabel: String,
        mapX: Double,
        mapY: Double,
        latitude: Double,
        longitude: Double,
        preExistingDamageNotes: String,
        linkedListingUrl: String,
        isPublicToArea: Boolean
    ) -> Unit
) {
    val context = LocalContext.current

    var itemName by remember { mutableStateOf(initialItemName) }
    var brand by remember { mutableStateOf(initialBrand) }
    var category by remember { mutableStateOf(initialCategory.ifBlank { "Vintage Curio" }) }
    var isForSale by remember { mutableStateOf(true) }
    var isPublicToArea by remember { mutableStateOf(true) }
    var askingPriceText by remember {
        mutableStateOf(
            if (initialEstimatedPrice > 0) initialEstimatedPrice.toInt().toString() else "45"
        )
    }
    var selectedVenueType by remember { mutableStateOf(AlertVenueType.LOCAL_SHOP) }
    var venueName by remember { mutableStateOf("") }
    var privacyChoice by remember { mutableStateOf(defaultPrivacy) }
    var areaZoneLabel by remember { mutableStateOf(defaultZone.ifBlank { "Northside Thrift District" }) }
    var mapX by remember { mutableStateOf(0.48) }
    var mapY by remember { mutableStateOf(0.46) }
    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var locationNotice by remember { mutableStateOf<String?>(null) }
    var damageNotes by remember { mutableStateOf(initialDamageNotes) }
    var linkedUrl by remember { mutableStateOf("") }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val est = AreaHelper.resolveCoarseZone(context)
            if (est != null) {
                areaZoneLabel = est.zoneLabel
                mapX = est.mapX
                mapY = est.mapY
                latitude = est.latitude
                longitude = est.longitude
                locationNotice = "Coarse district matched: ${est.zoneLabel}"
            }
        } else {
            locationNotice = "Coarse location declined — edit district label manually."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = AntiqueBrass)
                Column {
                    Text(
                        text = "Alert Area Members",
                        color = AntiqueBrass,
                        fontFamily = OldPenmanshipFontFamily,
                        fontSize = 26.sp
                    )
                    Text(
                        text = "Posted anonymously as $memberCodeId",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("Item Title", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_alert_item_name"),
                    colors = rusticFieldColors()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = rusticFieldColors()
                    )
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand/Maker", fontSize = 12.sp) },
                        modifier = Modifier.weight(1f),
                        colors = rusticFieldColors()
                    )
                }

                // Public broadcast & For Sale toggles
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RusticCharcoal,
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Broadcast to Area Members", color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Fires alerts for matching wishlists & tastes", color = WarmParchmentGrey, fontSize = 10.sp)
                            }
                            Switch(
                                checked = isPublicToArea,
                                onCheckedChange = { isPublicToArea = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Put Item Up For Sale", color = AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Enables offers, blind P.O. shipping & notary", color = WarmParchmentGrey, fontSize = 10.sp)
                            }
                            Switch(
                                checked = isForSale,
                                onCheckedChange = { isForSale = it },
                                modifier = Modifier.testTag("switch_alert_for_sale"),
                                colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                            )
                        }

                        if (isForSale) {
                            OutlinedTextField(
                                value = askingPriceText,
                                onValueChange = { askingPriceText = it },
                                label = { Text("Asking Price ($)", fontSize = 12.sp) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("input_alert_asking_price"),
                                colors = rusticFieldColors()
                            )
                        }
                    }
                }

                // Venue Type
                Text("Discovery Spot Type", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AlertVenueType.entries.forEach { venue ->
                        FilterChip(
                            selected = selectedVenueType == venue,
                            onClick = { selectedVenueType = venue },
                            label = { Text(venue.label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticCharcoal,
                                labelColor = AntiqueParchmentText
                            )
                        )
                    }
                }

                // Privacy Choice
                Text("Member-Choice Location Privacy", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LocationPrivacyChoice.entries.forEach { choice ->
                        val selected = privacyChoice == choice
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) SaddleLeatherDark else RusticCharcoal,
                            border = BorderStroke(1.dp, if (selected) AntiqueBrass else RusticPewter),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { privacyChoice = choice }
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(choice.displayLabel, color = if (selected) AntiqueBrass else AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(choice.summary, color = WarmParchmentGrey, fontSize = 10.sp)
                            }
                        }
                    }
                }

                if (privacyChoice != LocationPrivacyChoice.HIDDEN) {
                    OutlinedTextField(
                        value = areaZoneLabel,
                        onValueChange = { areaZoneLabel = it },
                        label = { Text("Neighborhood Zone / District", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = rusticFieldColors()
                    )

                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val est = AreaHelper.resolveCoarseZone(context)
                                if (est != null) {
                                    areaZoneLabel = est.zoneLabel
                                    mapX = est.mapX
                                    mapY = est.mapY
                                    latitude = est.latitude
                                    longitude = est.longitude
                                    locationNotice = "Coarse district matched: ${est.zoneLabel}"
                                }
                            } else {
                                coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use Approximate Neighborhood", color = AntiqueBrass, fontSize = 12.sp)
                    }

                    if (locationNotice != null) {
                        Text(locationNotice!!, color = AmberGold, fontSize = 10.sp)
                    }

                    if (privacyChoice == LocationPrivacyChoice.EXACT_VENUE) {
                        OutlinedTextField(
                            value = venueName,
                            onValueChange = { venueName = it },
                            label = { Text("Shop / Street Corner / Flea Booth", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = rusticFieldColors()
                        )
                    }
                }

                // Pre-existing damage notes
                OutlinedTextField(
                    value = damageNotes,
                    onValueChange = { damageNotes = it },
                    label = { Text("Pre-Existing Damage Baseline Notes", fontSize = 12.sp) },
                    placeholder = { Text("Required for insurance & buyer inspection...", fontSize = 11.sp) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )

                // Linked app URL + cross-post
                OutlinedTextField(
                    value = linkedUrl,
                    onValueChange = { linkedUrl = it },
                    label = { Text("Optional External Listing Link (eBay/Depop)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )

                OutlinedButton(
                    onClick = {
                        AreaHelper.shareCrossPostListing(
                            context = context,
                            itemTitle = itemName,
                            price = askingPriceText.toDoubleOrNull() ?: initialEstimatedPrice,
                            venueZone = if (privacyChoice == LocationPrivacyChoice.HIDDEN) "Blind P.O. Vault" else areaZoneLabel,
                            damageNotes = damageNotes,
                            memberCodeId = memberCodeId
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = AntiqueParchmentText, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cross-Post to Linked Apps", color = AntiqueParchmentText, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val asking = askingPriceText.toDoubleOrNull() ?: initialEstimatedPrice.coerceAtLeast(10.0)
                    onPublish(
                        itemName.ifBlank { initialItemName },
                        brand,
                        category,
                        initialEstimatedPrice,
                        asking,
                        isForSale,
                        initialRarityScore,
                        selectedVenueType,
                        venueName,
                        privacyChoice,
                        areaZoneLabel,
                        mapX,
                        mapY,
                        latitude,
                        longitude,
                        damageNotes,
                        linkedUrl,
                        isPublicToArea
                    )
                },
                modifier = Modifier.testTag("btn_confirm_broadcast_alert"),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
            ) {
                Text(
                    text = if (isForSale) "Post Sale & Alert Area" else "Log Area Scan",
                    color = RusticEbony,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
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
fun StartNegotiationDialog(
    alert: AreaAlert,
    buyerCodeId: String,
    onDismiss: () -> Unit,
    onConfirmStart: (
        initialOfferPrice: Double?,
        fulfillment: FulfillmentOption,
        insuranceRequested: Boolean,
        localShippingPartner: String,
        notaryRequested: Boolean,
        localNotaryPartner: String
    ) -> Unit
) {
    val defaultOffer = if (alert.isForSale && alert.askingPrice > 0) alert.askingPrice else alert.estimatedPrice
    var offerText by remember { mutableStateOf(if (defaultOffer > 0) defaultOffer.toInt().toString() else "50") }
    var fulfillment by remember { mutableStateOf(FulfillmentOption.BLIND_PO_SHIPPING) }
    var insuranceRequested by remember { mutableStateOf(true) }
    var shippingPartner by remember { mutableStateOf("ParcelGuard Local Relay") }
    var notaryRequested by remember { mutableStateOf(false) }
    var notaryPartner by remember { mutableStateOf("Alder Street Local Notary Guild") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Handshake, contentDescription = null, tint = AntiqueBrass)
                Column {
                    Text(
                        text = "Open Private Negotiation",
                        color = AntiqueBrass,
                        fontFamily = OldPenmanshipFontFamily,
                        fontSize = 25.sp
                    )
                    Text(
                        text = "$buyerCodeId ↔ ${alert.finderCodeId}",
                        color = WarmParchmentGrey,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = alert.itemName,
                    color = AntiqueParchmentText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )

                if (alert.preExistingDamageNotes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = RusticCharcoal,
                        border = BorderStroke(1.dp, SaddleLeatherDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AmberGold, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Baseline Flaws: ${alert.preExistingDamageNotes}",
                                color = AntiqueParchmentText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = offerText,
                    onValueChange = { offerText = it },
                    label = { Text("Opening Offer ($)", fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("input_opening_offer"),
                    colors = rusticFieldColors()
                )

                Text("Delivery & Address-Blind Mode", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FulfillmentOption.entries.forEach { opt ->
                    val selected = fulfillment == opt
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) SaddleLeatherDark else RusticCharcoal,
                        border = BorderStroke(1.dp, if (selected) AntiqueBrass else RusticPewter),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { fulfillment = opt }
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (opt == FulfillmentOption.LOCAL_PICKUP) Icons.Default.LocationOn else Icons.Default.LocalShipping,
                                contentDescription = null,
                                tint = if (selected) AntiqueBrass else WarmParchmentGrey,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(opt.label, color = if (selected) AntiqueBrass else AntiqueParchmentText, fontSize = 11.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Optional Transit Insurance", color = AntiqueParchmentText, fontSize = 12.sp)
                    Switch(
                        checked = insuranceRequested,
                        onCheckedChange = { insuranceRequested = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                    )
                }

                if (fulfillment != FulfillmentOption.LOCAL_PICKUP) {
                    OutlinedTextField(
                        value = shippingPartner,
                        onValueChange = { shippingPartner = it },
                        label = { Text("Local Shipping Partner", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = rusticFieldColors()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Optional Local Partner Notary", color = AntiqueParchmentText, fontSize = 12.sp)
                        Text("Bilateral signature & provenance witness", color = WarmParchmentGrey, fontSize = 10.sp)
                    }
                    Switch(
                        checked = notaryRequested,
                        onCheckedChange = { notaryRequested = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                    )
                }

                if (notaryRequested) {
                    OutlinedTextField(
                        value = notaryPartner,
                        onValueChange = { notaryPartner = it },
                        label = { Text("Local Notary Partner", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = rusticFieldColors()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmStart(
                        offerText.toDoubleOrNull(),
                        fulfillment,
                        insuranceRequested,
                        shippingPartner,
                        notaryRequested,
                        notaryPartner
                    )
                },
                modifier = Modifier.testTag("btn_confirm_start_negotiation"),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
            ) {
                Text("Start Encrypted Chat", color = RusticEbony, fontWeight = FontWeight.Bold)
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
internal fun rusticFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AntiqueBrass,
    unfocusedBorderColor = RusticPewter,
    focusedTextColor = AntiqueParchmentText,
    unfocusedTextColor = AntiqueParchmentText,
    focusedLabelColor = AntiqueBrass,
    unfocusedLabelColor = WarmParchmentGrey
)
