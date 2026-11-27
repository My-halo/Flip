package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RefurbishCraftSpecialty
import com.example.data.model.RefurbishPartnerTier
import com.example.data.model.RefurbishShopListing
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
import com.example.util.AreaHelper

@Composable
fun ContextualRefurbishCalloutCard(
    shop: RefurbishShopListing,
    hasDamageNotes: Boolean,
    onOpenPartnerGuild: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    RusticMercantileCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_contextual_refurbish_ad"),
        accentColor = if (hasDamageNotes) AmberGold else AntiqueBrass,
        containerTop = SaddleLeatherDark.copy(alpha = 0.65f),
        containerBottom = RusticCharcoal
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Build, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(15.dp))
                Text(
                    text = if (hasDamageNotes) {
                        "SPONSORED LOCAL RESTORATION FOR THIS FLAW"
                    } else {
                        "LOCAL REFURBISH PARTNER AD"
                    },
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = RusticObsidian,
                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "From $${shop.startingRateUsd.toInt()}",
                    color = AmberGold,
                    fontSize = 10.sp,
                    fontFamily = VintageTypewriterFontFamily,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = shop.shopName,
            color = AntiqueParchmentText,
            fontSize = 18.sp,
            fontFamily = OldPenmanshipFontFamily
        )
        Text(
            text = "${shop.craftSpecialties.joinToString(" • ")} — ${shop.serviceZone} (${shop.turnaroundDays}d turnaround)",
            color = WarmParchmentGrey,
            fontSize = 11.sp,
            fontFamily = VintageBookSerifFontFamily
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onOpenPartnerGuild,
                border = BorderStroke(1.dp, RusticPewter),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Browse Guild", color = AntiqueParchmentText, fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
            }
            Button(
                onClick = { AreaHelper.openExternalListingUrl(context, shop.contactHandle) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_contextual_refurbish_quote")
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Partner Quote", color = RusticEbony, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RefurbishShopAdCard(
    shop: RefurbishShopListing,
    currentUid: String,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isFeatured = shop.partnerTier == RefurbishPartnerTier.FEATURED_PARTNER.wireValue
    val isOwnListing = shop.ownerUid == currentUid

    RusticMercantileCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_refurbish_shop_${shop.id}"),
        accentColor = if (isFeatured) AntiqueBrass else RusticPewter,
        containerTop = if (isFeatured) SaddleLeatherDark.copy(alpha = 0.72f) else RusticObsidian,
        containerBottom = RusticCharcoal
    ) {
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
                    imageVector = if (shop.verifiedPartner) Icons.Default.Verified else Icons.Default.Storefront,
                    contentDescription = null,
                    tint = if (isFeatured) AntiqueBrass else AmberGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        shop.verifiedPartner -> "FOUNDING GUILD PARTNER AD"
                        isFeatured -> "FEATURED PARTNER • ${shop.partnerCommissionPercent.toInt()}% REF SPLIT"
                        else -> "LOCAL REFURBISH PARTNER"
                    },
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            if (isOwnListing && onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp).testTag("btn_delete_shop_${shop.id}")
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove Workshop Listing", tint = VintageWaxSeal)
                }
            }
        }

        Text(
            text = shop.shopName,
            color = AntiqueParchmentText,
            fontSize = 23.sp,
            fontFamily = OldPenmanshipFontFamily
        )

        if (shop.headlinePitch.isNotBlank()) {
            Text(
                text = shop.headlinePitch,
                color = WarmParchmentGrey,
                fontSize = 12.sp,
                fontFamily = VintageBookSerifFontFamily,
                lineHeight = 17.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            shop.craftSpecialties.forEach { spec ->
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RusticEbony,
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = spec,
                        color = AntiqueParchmentText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        BrassRuleDivider(modifier = Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                Text(shop.serviceZone, color = AntiqueParchmentText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                Text("${shop.turnaroundDays}d • From $${shop.startingRateUsd.toInt()}", color = AmberGold, fontSize = 11.sp, fontFamily = VintageTypewriterFontFamily)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { AreaHelper.openExternalListingUrl(context, shop.contactHandle) },
            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_connect_shop_${shop.id}")
        ) {
            Icon(Icons.Default.Handshake, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Connect & Request Restoration (${shop.contactHandle})",
                color = RusticEbony,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerShopSignupDialog(
    onDismiss: () -> Unit,
    onPublish: (
        shopName: String,
        headlinePitch: String,
        contactHandle: String,
        craftSpecialties: List<String>,
        serviceZone: String,
        startingRateUsd: Double,
        turnaroundDays: Int,
        partnerCommissionPercent: Double,
        partnerTier: RefurbishPartnerTier,
        partnerAgreementAccepted: Boolean
    ) -> Unit
) {
    var shopName by remember { mutableStateOf("") }
    var headlinePitch by remember { mutableStateOf("") }
    var contactHandle by remember { mutableStateOf("") }
    var serviceZone by remember { mutableStateOf("Northside Thrift District") }
    var startingRateText by remember { mutableStateOf("45") }
    var turnaroundText by remember { mutableStateOf("5") }
    var selectedTier by remember { mutableStateOf(RefurbishPartnerTier.FEATURED_PARTNER) }
    var commissionPercent by remember { mutableStateOf(15.0) }
    var agreementChecked by remember { mutableStateOf(true) }
    val selectedSpecialties = remember {
        mutableStateListOf(RefurbishCraftSpecialty.WOODWORK.label)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RusticObsidian,
        title = {
            Column {
                Text(
                    text = "Partner Your Refurbish Shop",
                    fontFamily = OldPenmanshipFontFamily,
                    fontSize = 26.sp,
                    color = AntiqueBrass
                )
                Text(
                    text = "Advertise your restoration shop & collaborate on collector referrals",
                    color = WarmParchmentGrey,
                    fontSize = 11.sp,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 470.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it },
                    label = { Text("Workshop / Business Name *", fontSize = 12.sp) },
                    placeholder = { Text("e.g., Old Mill Brass & Wood Restoration", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_partner_shop_name"),
                    colors = rusticFieldColors()
                )

                OutlinedTextField(
                    value = contactHandle,
                    onValueChange = { contactHandle = it },
                    label = { Text("Website, Booking URL, or Contact Handle *", fontSize = 12.sp) },
                    placeholder = { Text("e.g., oldmillrestoration.com", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_partner_shop_contact"),
                    colors = rusticFieldColors()
                )

                OutlinedTextField(
                    value = headlinePitch,
                    onValueChange = { headlinePitch = it },
                    label = { Text("Services & Collector Offer Pitch", fontSize = 12.sp) },
                    placeholder = { Text("e.g., Same-week veneer repair, brass polishing & lamp rewiring", fontSize = 11.sp) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )

                OutlinedTextField(
                    value = serviceZone,
                    onValueChange = { serviceZone = it },
                    label = { Text("Local Service Zone / Corridor", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )

                Text("Restoration Craft Specialties:", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RefurbishCraftSpecialty.entries.forEach { spec ->
                        val active = spec.label in selectedSpecialties
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active && selectedSpecialties.size > 1) {
                                    selectedSpecialties.remove(spec.label)
                                } else if (!active) {
                                    selectedSpecialties.add(spec.label)
                                }
                            },
                            label = { Text(spec.label, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticCharcoal,
                                labelColor = AntiqueParchmentText
                            )
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startingRateText,
                        onValueChange = { startingRateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Starting Rate ($)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = rusticFieldColors()
                    )
                    OutlinedTextField(
                        value = turnaroundText,
                        onValueChange = { turnaroundText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Turnaround (Days)", fontSize = 11.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        colors = rusticFieldColors()
                    )
                }

                Text("Partnership & Business Collaboration Tier:", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                RefurbishPartnerTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = { Text(tier.displayLabel, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaddleLeather,
                            selectedLabelColor = AntiqueBrass,
                            containerColor = RusticCharcoal,
                            labelColor = AntiqueParchmentText
                        )
                    )
                }

                Text("Referral Commission Split Offered to App Partner:", color = WarmParchmentGrey, fontSize = 11.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(10.0, 15.0, 20.0, 25.0).forEach { pct ->
                        FilterChip(
                            selected = commissionPercent == pct,
                            onClick = { commissionPercent = pct },
                            label = { Text("${pct.toInt()}% Split", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueBrass,
                                selectedLabelColor = RusticEbony,
                                containerColor = RusticCharcoal,
                                labelColor = AntiqueParchmentText
                            )
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { agreementChecked = !agreementChecked }
                ) {
                    Checkbox(
                        checked = agreementChecked,
                        onCheckedChange = { agreementChecked = it },
                        colors = CheckboxDefaults.colors(checkedColor = AntiqueBrass, checkmarkColor = RusticEbony)
                    )
                    Text(
                        text = "I partner with Thrift & Grip to honor listed rates and referral commission terms on collector jobs.",
                        color = AntiqueParchmentText,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPublish(
                        shopName,
                        headlinePitch,
                        contactHandle,
                        selectedSpecialties.toList(),
                        serviceZone,
                        startingRateText.toDoubleOrNull() ?: 45.0,
                        (turnaroundText.toIntOrNull() ?: 5).coerceIn(1, 365),
                        commissionPercent,
                        selectedTier,
                        agreementChecked
                    )
                },
                enabled = shopName.isNotBlank() && contactHandle.isNotBlank() && selectedSpecialties.isNotEmpty() && agreementChecked,
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                modifier = Modifier.testTag("btn_publish_partner_shop")
            ) {
                Text("Publish Partner Ad", color = RusticEbony, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = WarmParchmentGrey)
            }
        }
    )
}
