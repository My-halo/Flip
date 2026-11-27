package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FulfillmentOption
import com.example.data.model.NegotiationMessage
import com.example.data.model.NegotiationThread
import com.example.ui.CommunityViewModel
import com.example.ui.UiState
import com.example.ui.components.rusticFieldColors
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiquePatina
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey

@Composable
fun NegotiationInboxScreen(
    communityViewModel: CommunityViewModel,
    onOpenThread: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val negotiationsState by communityViewModel.negotiationsState.collectAsStateWithLifecycle()
    val threads = (negotiationsState as? UiState.Success)?.data ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RusticEbony)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("btn_inbox_back")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AntiqueBrass)
            }
            Column {
                Text(
                    text = "Collector Negotiations",
                    fontFamily = OldPenmanshipFontFamily,
                    fontSize = 30.sp,
                    color = AntiqueBrass
                )
                Text(
                    text = "Anonymous Member Code ID deals & blind P.O. logistics",
                    fontFamily = AntiqueSerifFontFamily,
                    fontSize = 11.sp,
                    color = WarmParchmentGrey
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (threads.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                border = BorderStroke(1.dp, RusticPewter),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(36.dp))
                    Text(
                        text = "No Active Negotiations Yet",
                        color = AntiqueParchmentText,
                        fontSize = 18.sp,
                        fontFamily = OldPenmanshipFontFamily
                    )
                    Text(
                        text = "Tap any item pin on the Expedition Map or Area Alert banner to chat, negotiate offers, acknowledge pre-existing damage, and set blind P.O. or notary terms.",
                        color = WarmParchmentGrey,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(threads, key = { it.id }) { thread ->
                    val isSeller = thread.sellerUid == communityViewModel.currentUserId
                    val counterpartyCode = if (isSeller) thread.buyerCodeId else thread.sellerCodeId

                    Card(
                        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
                        border = BorderStroke(1.dp, if (thread.status == "AGREED") AntiqueBrass else RusticPewter),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                communityViewModel.openExistingThread(thread.id)
                                onOpenThread(thread.id)
                            }
                            .testTag("card_negotiation_${thread.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = counterpartyCode,
                                    color = AntiqueBrass,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                StatusPill(status = thread.status)
                            }

                            Text(
                                text = thread.itemTitle,
                                color = AntiqueParchmentText,
                                fontSize = 19.sp,
                                fontFamily = OldPenmanshipFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val priceShown = when {
                                    thread.agreedPrice > 0 -> "Agreed $${thread.agreedPrice.toInt()}"
                                    thread.currentOfferPrice > 0 -> "Offer $${thread.currentOfferPrice.toInt()}"
                                    thread.askingPrice > 0 -> "Ask $${thread.askingPrice.toInt()}"
                                    else -> "Open Chat"
                                }
                                Text(priceShown, color = AmberGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    text = FulfillmentOption.fromWire(thread.fulfillmentMethod).label,
                                    color = WarmParchmentGrey,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (thread.lastMessagePreview.isNotBlank()) {
                                Text(
                                    text = thread.lastMessagePreview,
                                    color = WarmParchmentGrey,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NegotiationChatScreen(
    communityViewModel: CommunityViewModel,
    onBack: () -> Unit,
    onPromoteToEscrow: (NegotiationThread) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        communityViewModel.closeNegotiationChat()
        onBack()
    }

    val thread by communityViewModel.activeThread.collectAsStateWithLifecycle()
    val messages by communityViewModel.activeMessages.collectAsStateWithLifecycle()
    val currentUid = communityViewModel.currentUserId

    var messageDraft by remember { mutableStateOf("") }
    var showLogisticsCard by remember { mutableStateOf(false) }
    var showOfferDialog by remember { mutableStateOf(false) }

    val activeThread = thread

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(RusticEbony)
    ) {
        // Header
        Surface(
            color = RusticObsidian,
            border = BorderStroke(1.dp, RusticPewter),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(onClick = {
                            communityViewModel.closeNegotiationChat()
                            onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AntiqueBrass)
                        }
                        Column {
                            Text(
                                text = activeThread?.itemTitle ?: "Negotiation Room",
                                color = AntiqueBrass,
                                fontFamily = OldPenmanshipFontFamily,
                                fontSize = 24.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeThread != null) {
                                Text(
                                    text = "Seller ${activeThread.sellerCodeId} • Buyer ${activeThread.buyerCodeId}",
                                    color = WarmParchmentGrey,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                    if (activeThread != null) {
                        StatusPill(status = activeThread.status)
                    }
                }

                if (activeThread != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showLogisticsCard = !showLogisticsCard },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val activeOffer = if (activeThread.agreedPrice > 0) activeThread.agreedPrice else activeThread.currentOfferPrice
                        Text(
                            text = "Ask $${activeThread.askingPrice.toInt()} • Offer $${activeOffer.toInt()} • ${if (activeThread.shippingInsuranceRequested) "Insured" else "Uninsured"}${if (activeThread.notaryRequested) " + Notary" else ""}",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (showLogisticsCard) "Hide Terms" else "Damage & Terms", color = AntiqueBrass, fontSize = 11.sp)
                            Icon(
                                imageVector = if (showLogisticsCard) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Logistics",
                                tint = AntiqueBrass,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Collapsible Logistics, Damage Baseline & Notary Panel
        if (showLogisticsCard && activeThread != null) {
            LogisticsTermsPanel(
                thread = activeThread,
                currentUid = currentUid,
                onSave = { opt, insured, shipPartner, notary, notaryPartner, ack ->
                    communityViewModel.updateNegotiationLogistics(
                        fulfillment = opt,
                        insuranceRequested = insured,
                        localShippingPartner = shipPartner,
                        notaryRequested = notary,
                        localNotaryPartner = notaryPartner,
                        acknowledgeDamage = ack
                    )
                    showLogisticsCard = false
                }
            )
        }

        // Chat Stream
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                MessageBubble(msg = msg, isMine = msg.senderUid == currentUid)
            }
        }

        // Deal Actions Bar
        if (activeThread != null) {
            Surface(
                color = RusticObsidian,
                border = BorderStroke(1.dp, RusticPewter),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeThread.status == "AGREED" || activeThread.status == "IN_ESCROW") {
                        Button(
                            onClick = {
                                communityViewModel.markActiveDealInEscrow { locked ->
                                    onPromoteToEscrow(locked)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_promote_to_escrow"),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                        ) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = RusticEbony)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lock in Legal Escrow & Blind P.O. Label ($${(if (activeThread.agreedPrice > 0) activeThread.agreedPrice else activeThread.currentOfferPrice).toInt()})",
                                color = RusticEbony,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else if (activeThread.status != "DECLINED") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showOfferDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("btn_make_offer"),
                                border = BorderStroke(1.dp, AntiqueBrass)
                            ) {
                                Icon(Icons.Default.AttachMoney, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                                Text("Offer / Counter", color = AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            val acceptTarget = if (activeThread.currentOfferPrice > 0) activeThread.currentOfferPrice else activeThread.askingPrice
                            Button(
                                onClick = { communityViewModel.acceptCurrentOffer() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("btn_accept_deal"),
                                colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Accept $${acceptTarget.toInt()}", color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = messageDraft,
                            onValueChange = { messageDraft = it },
                            placeholder = { Text("Message ${if (activeThread.sellerUid == currentUid) activeThread.buyerCodeId else activeThread.sellerCodeId}...", fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_chat_message"),
                            colors = rusticFieldColors(),
                            maxLines = 3
                        )
                        IconButton(
                            onClick = {
                                if (messageDraft.isNotBlank()) {
                                    communityViewModel.sendChatMessage(messageDraft)
                                    messageDraft = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(AntiqueBrass, RoundedCornerShape(10.dp))
                                .testTag("btn_send_chat_message")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message", tint = RusticEbony)
                        }
                    }
                }
            }
        }
    }

    if (showOfferDialog && activeThread != null) {
        var offerAmountText by remember {
            mutableStateOf(
                (if (activeThread.currentOfferPrice > 0) activeThread.currentOfferPrice else activeThread.askingPrice).toInt().toString()
            )
        }
        var offerNote by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showOfferDialog = false },
            containerColor = RusticObsidian,
            title = {
                Text("Submit Offer / Counter", color = AntiqueBrass, fontFamily = OldPenmanshipFontFamily, fontSize = 24.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = offerAmountText,
                        onValueChange = { offerAmountText = it },
                        label = { Text("Proposed Amount ($)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("input_counter_offer_amount"),
                        colors = rusticFieldColors()
                    )
                    OutlinedTextField(
                        value = offerNote,
                        onValueChange = { offerNote = it },
                        label = { Text("Condition or Pickup Note (Optional)", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = rusticFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = offerAmountText.toDoubleOrNull()
                        if (amt != null && amt > 0) {
                            communityViewModel.sendOfferOrCounter(amt, offerNote)
                            showOfferDialog = false
                        }
                    },
                    modifier = Modifier.testTag("btn_confirm_counter_offer"),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                ) {
                    Text("Send Offer", color = RusticEbony, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOfferDialog = false }) {
                    Text("Cancel", color = WarmParchmentGrey)
                }
            }
        )
    }
}

@Composable
private fun LogisticsTermsPanel(
    thread: NegotiationThread,
    currentUid: String,
    onSave: (FulfillmentOption, Boolean, String, Boolean, String, Boolean) -> Unit
) {
    var option by remember(thread.id) { mutableStateOf(FulfillmentOption.fromWire(thread.fulfillmentMethod)) }
    var insurance by remember(thread.id) { mutableStateOf(thread.shippingInsuranceRequested) }
    var shipPartner by remember(thread.id) { mutableStateOf(thread.localShippingPartner.ifBlank { "ParcelGuard Local Relay" }) }
    var notary by remember(thread.id) { mutableStateOf(thread.notaryRequested) }
    var notaryPartner by remember(thread.id) { mutableStateOf(thread.localNotaryPartner.ifBlank { "Alder Street Local Notary Guild" }) }
    val iAlreadyAck = if (thread.sellerUid == currentUid) thread.damageAcknowledgedBySeller else thread.damageAcknowledgedByBuyer
    var ackDamage by remember(thread.id, iAlreadyAck) { mutableStateOf(iAlreadyAck) }

    Surface(
        color = RusticCharcoal,
        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Security, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                Text("Damage Baseline & Blind Delivery Terms", color = AntiqueBrass, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            if (thread.preExistingDamageNotes.isNotBlank()) {
                Text("Baseline Flaws: ${thread.preExistingDamageNotes}", color = AntiqueParchmentText, fontSize = 11.sp)
            }
            Text(
                text = "Signatures — Seller: ${if (thread.damageAcknowledgedBySeller) "Signed" else "Pending"} • Buyer: ${if (thread.damageAcknowledgedByBuyer) "Signed" else "Pending"}",
                color = AmberGold,
                fontSize = 10.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("I inspect & acknowledge pre-existing flaws", color = AntiqueParchmentText, fontSize = 11.sp)
                Switch(
                    checked = ackDamage,
                    onCheckedChange = { ackDamage = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FulfillmentOption.entries.forEach { opt ->
                    val selected = option == opt
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) SaddleLeatherDark else RusticObsidian,
                        border = BorderStroke(1.dp, if (selected) AntiqueBrass else RusticPewter),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { option = opt }
                    ) {
                        Text(
                            text = when (opt) {
                                FulfillmentOption.LOCAL_PICKUP -> "Local Pickup"
                                FulfillmentOption.BLIND_PO_SHIPPING -> "Blind P.O."
                                FulfillmentOption.LOCAL_PARTNER_DELIVERY -> "Local Partner"
                            },
                            color = if (selected) AntiqueBrass else WarmParchmentGrey,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Shipping Insurance", color = AntiqueParchmentText, fontSize = 11.sp)
                Switch(
                    checked = insurance,
                    onCheckedChange = { insurance = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                )
                Text("Local Notary", color = AntiqueParchmentText, fontSize = 11.sp)
                Switch(
                    checked = notary,
                    onCheckedChange = { notary = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = RusticEbony, checkedTrackColor = AntiqueBrass)
                )
            }

            if (option != FulfillmentOption.LOCAL_PICKUP) {
                OutlinedTextField(
                    value = shipPartner,
                    onValueChange = { shipPartner = it },
                    label = { Text("Local Shipping Partner", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )
            }
            if (notary) {
                OutlinedTextField(
                    value = notaryPartner,
                    onValueChange = { notaryPartner = it },
                    label = { Text("Local Notary Partner", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = rusticFieldColors()
                )
            }

            Button(
                onClick = { onSave(option, insurance, shipPartner, notary, notaryPartner, ackDamage) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
            ) {
                Text("Sign & Update Logistics Terms", color = RusticEbony, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MessageBubble(
    msg: NegotiationMessage,
    isMine: Boolean
) {
    if (msg.type == "SYSTEM_AGREEMENT") {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = SaddleLeatherDark,
            border = BorderStroke(1.dp, AntiqueBrass),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(18.dp))
                Text(msg.text, color = AntiqueParchmentText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    val isOffer = msg.type == "OFFER" || msg.type == "COUNTER_OFFER"

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = when {
                isOffer -> SaddleLeatherDark
                isMine -> RusticCharcoal
                else -> RusticObsidian
            },
            border = BorderStroke(
                1.dp,
                when {
                    isOffer -> AntiqueBrass
                    isMine -> AntiqueBrass.copy(alpha = 0.5f)
                    else -> RusticPewter
                }
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "${msg.senderCodeId}${if (isOffer) " • OFFER $${msg.offerAmount.toInt()}" else ""}",
                    color = AntiqueBrass,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = msg.text,
                    color = AntiqueParchmentText,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val (bg, fg) = when (status) {
        "AGREED", "IN_ESCROW" -> AntiquePatina.copy(alpha = 0.25f) to AntiqueBrass
        "OFFER_PENDING" -> SaddleLeather to AmberGold
        "DECLINED" -> VintageWaxSeal.copy(alpha = 0.25f) to VintageWaxSeal
        else -> RusticCharcoal to AntiqueParchmentText
    }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.7f))
    ) {
        Text(
            text = status.replace('_', ' '),
            color = fg,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = AntiqueSerifFontFamily,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
