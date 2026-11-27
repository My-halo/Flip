package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalPostOffice
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.LegalAuthenticationCertificate
import com.example.data.model.SponsorAuthenticator
import com.example.data.model.SovereignVaultShipment
import com.example.ui.MainViewModel
import com.example.ui.PendingEscrowItem
import com.example.ui.components.ConditionAndInsuranceChecklistCard
import com.example.ui.components.LocalPostOfficePickupToggleCard
import com.example.ui.components.SAFE_DROP_INSURANCE_TIERS
import com.example.ui.components.SafeDropBarcodeStrip
import com.example.ui.components.SafeDropWorkflowStepper
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.rusticColors
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SafeDropScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val shipments by viewModel.vaultShipments.collectAsStateWithLifecycle()
    val authenticators = viewModel.sponsorAuthenticators
    val pendingItem by viewModel.pendingEscrowItem.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedCertificateToView by remember { mutableStateOf<LegalAuthenticationCertificate?>(null) }
    var shipmentForReceiverSigning by remember { mutableStateOf<SovereignVaultShipment?>(null) }
    val rustic = MaterialTheme.rusticColors

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Atmospheric Safe Drop Hero Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_legal_vault_seal),
                contentDescription = "Safe Drop Blind Escrow Seal",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.safe_drop_title),
                        fontSize = 24.sp,
                        fontFamily = OldPenmanshipFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = stringResource(R.string.safe_drop_subtitle),
                    fontSize = 11.sp,
                    fontFamily = AntiqueSerifFontFamily,
                    color = rustic.parchmentGrey
                )
            }
        }

        // Compact Escrow Value & Active Drop Metrics Banner
        val totalProtected = shipments.sumOf { it.declaredValue }
        val platformCutEarned = shipments.sumOf { it.platformEarnedCut }
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, rustic.darkSaddleLeather)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SAFE DROP ESCROW",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = rustic.parchmentGrey
                    )
                    Text(
                        text = NumberFormat.getCurrencyInstance(Locale.US).format(totalProtected),
                        fontSize = 16.sp,
                        fontFamily = AntiqueSerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Box(
                    modifier = Modifier
                        .height(28.dp)
                        .width(1.dp)
                        .background(rustic.pewterGrey)
                )

                Column {
                    Text(
                        text = "PLATFORM 15% CUT",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = NumberFormat.getCurrencyInstance(Locale.US).format(platformCutEarned),
                        fontSize = 16.sp,
                        fontFamily = AntiqueSerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = rustic.burnishedGold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = rustic.vintageWaxSeal.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, rustic.vintageWaxSeal)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = rustic.parchmentText,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Barcode Blind",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = rustic.parchmentText
                        )
                    }
                }
            }
        }

        // Safe Drop Navigation Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                label = { Text("Safe Drop Setup", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                leadingIcon = { Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = rustic.darkSaddleLeather,
                    selectedLabelColor = rustic.parchmentText,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = rustic.parchmentGrey
                ),
                border = BorderStroke(1.dp, if (selectedTab == 0) MaterialTheme.colorScheme.primary else rustic.pewterGrey),
                modifier = Modifier.testTag("tab_safe_drop_setup")
            )

            FilterChip(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                label = { Text("Active (${shipments.size})", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                leadingIcon = { Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = rustic.darkSaddleLeather,
                    selectedLabelColor = rustic.parchmentText,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = rustic.parchmentGrey
                ),
                border = BorderStroke(1.dp, if (selectedTab == 1) MaterialTheme.colorScheme.primary else rustic.pewterGrey),
                modifier = Modifier.testTag("tab_active_transits")
            )

            FilterChip(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                label = { Text("Appraisers", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily) },
                leadingIcon = { Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(14.dp)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = rustic.darkSaddleLeather,
                    selectedLabelColor = rustic.parchmentText,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = rustic.parchmentGrey
                ),
                border = BorderStroke(1.dp, if (selectedTab == 2) MaterialTheme.colorScheme.primary else rustic.pewterGrey),
                modifier = Modifier.testTag("tab_appraisers")
            )
        }

        when (selectedTab) {
            0 -> SafeDropSetupWorkflow(
                viewModel = viewModel,
                authenticators = authenticators,
                pendingItem = pendingItem,
                hasExistingShipments = shipments.isNotEmpty(),
                onShipmentCreated = { selectedTab = 1 }
            )
            1 -> ActiveSafeDropsList(
                shipments = shipments,
                onViewCertificate = { cert -> selectedCertificateToView = cert },
                onSignReceiver = { ship -> shipmentForReceiverSigning = ship }
            )
            2 -> AppraiserGuildsList(authenticators = authenticators)
        }
    }

    selectedCertificateToView?.let { cert ->
        LegalCertificateDialog(
            certificate = cert,
            onDismiss = { selectedCertificateToView = null }
        )
    }

    shipmentForReceiverSigning?.let { ship ->
        ReceiverSignOffDialog(
            shipment = ship,
            onConfirmSign = { receiverName, destOfficerName, scannedBarcode, idVerified, conditionApproved ->
                viewModel.signOffReceiver(
                    shipmentId = ship.id,
                    receiverName = receiverName,
                    destinationPoOfficerName = destOfficerName,
                    scannedBarcode = scannedBarcode,
                    idVerified = idVerified,
                    conditionApproved = conditionApproved
                )
                shipmentForReceiverSigning = null
            },
            onDismiss = { shipmentForReceiverSigning = null }
        )
    }
}

@Composable
private fun SafeDropSetupWorkflow(
    viewModel: MainViewModel,
    authenticators: List<SponsorAuthenticator>,
    pendingItem: PendingEscrowItem?,
    hasExistingShipments: Boolean,
    onShipmentCreated: () -> Unit
) {
    val rustic = MaterialTheme.rusticColors

    var itemName by remember(pendingItem) {
        mutableStateOf(pendingItem?.itemName ?: "Rare Vintage Collectible")
    }
    var declaredPriceText by remember(pendingItem) {
        mutableStateOf(pendingItem?.declaredValue?.toString() ?: "450.00")
    }
    var selectedAuthIndex by rememberSaveable { mutableIntStateOf(0) }
    var conditionNotes by remember(pendingItem) {
        mutableStateOf(
            pendingItem?.preExistingDamageNotes?.takeIf { it.isNotBlank() }
                ?: "Minor vintage surface patina; factory stitching intact. Zero structural cracks."
        )
    }
    var senderSignatureName by rememberSaveable { mutableStateOf("E. Vance (Vault Member)") }
    var intakeOfficerName by rememberSaveable { mutableStateOf("Clerk D. Sterling") }
    var senderPostOffice by rememberSaveable { mutableStateOf("USPS Station #97201 - Downtown Drop Desk") }
    var receiverCustomerCode by remember(pendingItem) {
        mutableStateOf(
            pendingItem?.counterpartyCodeId?.takeIf { it.isNotBlank() } ?: "CUST-VAULT-4029-NY"
        )
    }
    var receiverPostOffice by rememberSaveable { mutableStateOf("USPS Grand Central Lockbox #10017") }

    // Toggle for Local Post-Office Pick-Up (blind address shield)
    var localPostOfficePickup by rememberSaveable { mutableStateOf(true) }

    // Structured Checkbox List: Item Condition Notes + Insurance Selection
    var conditionNotesAccurate by rememberSaveable { mutableStateOf(false) }
    var conditionSealBaseline by rememberSaveable { mutableStateOf(false) }
    var conditionBilateralLock by rememberSaveable { mutableStateOf(false) }
    var insuranceSelected by rememberSaveable { mutableStateOf(true) }
    var insuranceWaived by rememberSaveable { mutableStateOf(false) }
    var selectedInsuranceTier by rememberSaveable { mutableStateOf(1000.0) }
    var companyProtectionAck by rememberSaveable { mutableStateOf(false) }

    val selectedAuth = authenticators.getOrElse(selectedAuthIndex) { authenticators.first() }
    val declaredValue = declaredPriceText.toDoubleOrNull() ?: 100.0
    val effectiveCoverage = if (insuranceSelected && !insuranceWaived) selectedInsuranceTier else 0.0
    val insurancePremium = if (insuranceSelected && !insuranceWaived) {
        SAFE_DROP_INSURANCE_TIERS.firstOrNull { it.coverageAmount == selectedInsuranceTier }?.premiumFee()
            ?: (effectiveCoverage * 0.015).coerceAtLeast(8.0)
    } else {
        0.0
    }
    val shippingFee = if (localPostOfficePickup) 24.00 else 19.00
    val totalSafeDropFee = selectedAuth.baseFee + insurancePremium + shippingFee
    val platformEarnedCut = selectedAuth.platformFee

    val codeSuffix = receiverCustomerCode.filter { it.isLetterOrDigit() }.takeLast(4).ifBlank { "BARC" }
    val previewBarcode = "BAR-$codeSuffix-DROP"

    val conditionChecklistDone = conditionNotes.isNotBlank() &&
        conditionNotesAccurate &&
        conditionSealBaseline &&
        conditionBilateralLock
    val insuranceChecklistDone = (insuranceSelected xor insuranceWaived) && companyProtectionAck
    val routingReady = itemName.isNotBlank() &&
        senderSignatureName.isNotBlank() &&
        intakeOfficerName.isNotBlank() &&
        senderPostOffice.isNotBlank() &&
        receiverCustomerCode.isNotBlank() &&
        receiverPostOffice.isNotBlank()

    val remainingChecks = listOf(
        conditionNotesAccurate,
        conditionSealBaseline,
        conditionBilateralLock,
        (insuranceSelected xor insuranceWaived),
        companyProtectionAck
    ).count { !it }
    val canSubmitSafeDrop = conditionChecklistDone && insuranceChecklistDone && routingReady

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SafeDropWorkflowStepper(
                stageOneReady = conditionChecklistDone && insuranceChecklistDone,
                stageTwoReady = routingReady,
                hasActiveShipment = hasExistingShipments
            )

            // Item & Escrow Value
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, rustic.darkSaddleLeather)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Escrow Item & Guild Appraisal",
                        fontSize = 14.sp,
                        fontFamily = AntiqueSerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = itemName,
                        onValueChange = { itemName = it },
                        label = { Text("Item Name & Provenance", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_item_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = rustic.darkSaddleLeather,
                            focusedTextColor = rustic.parchmentText,
                            unfocusedTextColor = rustic.parchmentText
                        )
                    )

                    OutlinedTextField(
                        value = declaredPriceText,
                        onValueChange = { declaredPriceText = it },
                        label = { Text("Declared Escrow Value ($)", fontSize = 11.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_declared_value"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = rustic.darkSaddleLeather,
                            focusedTextColor = rustic.parchmentText,
                            unfocusedTextColor = rustic.parchmentText
                        )
                    )

                    authenticators.forEachIndexed { index, auth ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { selectedAuthIndex = index }
                                .testTag("auth_select_$index"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedAuthIndex == index) rustic.darkSaddleLeather else rustic.ebonyBlack,
                            border = BorderStroke(
                                1.dp,
                                if (selectedAuthIndex == index) MaterialTheme.colorScheme.primary else rustic.pewterGrey
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = auth.name,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = rustic.parchmentText
                                    )
                                    Text(
                                        text = "Base Fee: $${auth.baseFee.toInt()} • \$100k Surety Bond",
                                        fontSize = 10.sp,
                                        color = rustic.burnishedGold
                                    )
                                }
                                if (selectedAuthIndex == index) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected Guild",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Toggle for Local Post-Office Pick-Up
            LocalPostOfficePickupToggleCard(
                localPostOfficePickup = localPostOfficePickup,
                onTogglePickup = { localPostOfficePickup = it },
                senderPostOffice = senderPostOffice,
                onSenderPostOfficeChange = { senderPostOffice = it },
                receiverPostOffice = receiverPostOffice,
                onReceiverPostOfficeChange = { receiverPostOffice = it },
                receiverCustomerCode = receiverCustomerCode,
                onReceiverCustomerCodeChange = { receiverCustomerCode = it },
                previewBarcodeId = previewBarcode
            )

            // Checkbox list for confirming Item Condition Notes and Insurance Selection
            ConditionAndInsuranceChecklistCard(
                conditionNotes = conditionNotes,
                onConditionNotesChange = { conditionNotes = it },
                conditionNotesAccurate = conditionNotesAccurate,
                onConditionNotesAccurateChange = { conditionNotesAccurate = it },
                conditionSealBaseline = conditionSealBaseline,
                onConditionSealBaselineChange = { conditionSealBaseline = it },
                conditionBilateralLock = conditionBilateralLock,
                onConditionBilateralLockChange = { conditionBilateralLock = it },
                insuranceSelected = insuranceSelected,
                onInsuranceSelectedChange = { checked ->
                    insuranceSelected = checked
                    if (checked) insuranceWaived = false
                },
                insuranceWaived = insuranceWaived,
                onInsuranceWaivedChange = { checked ->
                    insuranceWaived = checked
                    if (checked) insuranceSelected = false
                },
                selectedInsuranceTier = selectedInsuranceTier,
                onSelectInsuranceTier = { tier ->
                    selectedInsuranceTier = tier
                    insuranceSelected = true
                    insuranceWaived = false
                },
                companyProtectionAck = companyProtectionAck,
                onCompanyProtectionAckChange = { companyProtectionAck = it }
            )

            // Dual Sign-Off Identities
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = senderSignatureName,
                    onValueChange = { senderSignatureName = it },
                    label = { Text("Sender Sign-off", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_sender_signature"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = rustic.darkSaddleLeather,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )
                OutlinedTextField(
                    value = intakeOfficerName,
                    onValueChange = { intakeOfficerName = it },
                    label = { Text("P.O. Clerk Intake", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_intake_officer"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = rustic.darkSaddleLeather,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )
            }

            // Live Fee Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, rustic.saddleLeather)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "SAFE DROP FEE & COVERAGE BREAKDOWN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FeeLine("Appraiser (${selectedAuth.name})", "$${selectedAuth.baseFee.toInt()}.00", rustic.parchmentGrey, rustic.parchmentText)
                    FeeLine("Platform 15% Commission", "$${String.format(Locale.US, "%.2f", platformEarnedCut)}", rustic.burnishedGold, rustic.burnishedGold)
                    FeeLine(
                        if (insuranceSelected && !insuranceWaived) "Insurance ($${selectedInsuranceTier.toInt()} Tier)" else "Insurance (Waived)",
                        "$${String.format(Locale.US, "%.2f", insurancePremium)}",
                        rustic.parchmentGrey,
                        rustic.parchmentText
                    )
                    FeeLine(
                        if (localPostOfficePickup) "Local P.O. Blind Relay Freight" else "Standard Counter Freight",
                        "$${shippingFee.toInt()}.00",
                        rustic.parchmentGrey,
                        rustic.parchmentText
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = rustic.darkSlateGrey)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Safe Drop Package", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "$${String.format(Locale.US, "%.2f", totalSafeDropFee)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("txt_safe_drop_total_fee")
                        )
                    }
                }
            }

            if (remainingChecks > 0) {
                Text(
                    text = "Confirm $remainingChecks remaining checklist item(s) above to lock Safe Drop.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("txt_remaining_checks_hint")
                )
            }

            Button(
                onClick = {
                    viewModel.createVaultShipment(
                        itemName = itemName,
                        declaredValue = declaredValue,
                        authenticator = selectedAuth,
                        preExistingDamageNotes = conditionNotes,
                        senderSignature = senderSignatureName,
                        intakeOfficerName = intakeOfficerName,
                        intakeBadge = "USPS-SAFE-DROP",
                        senderPostOffice = senderPostOffice,
                        receiverCustomerCode = receiverCustomerCode,
                        receiverPostOffice = receiverPostOffice,
                        insuranceCoverage = effectiveCoverage,
                        privacyProtectionEnabled = localPostOfficePickup,
                        insuranceEnabled = insuranceSelected && !insuranceWaived
                    )
                    onShipmentCreated()
                },
                enabled = canSubmitSafeDrop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("btn_submit_safe_drop"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = rustic.saddleLeather,
                    disabledContainerColor = rustic.darkSlateGrey
                )
            ) {
                Icon(
                    imageVector = if (localPostOfficePickup) Icons.Default.LocalPostOffice else Icons.Default.Shield,
                    contentDescription = null,
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (localPostOfficePickup) {
                        "Lock Safe Drop & Issue P.O. Barcode"
                    } else {
                        "Confirm Safe Drop Dispatch"
                    },
                    fontSize = 14.sp,
                    fontFamily = AntiqueSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeeLine(label: String, amount: String, labelColor: Color, amountColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = labelColor)
        Text(amount, fontSize = 12.sp, color = amountColor, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ActiveSafeDropsList(
    shipments: List<SovereignVaultShipment>,
    onViewCertificate: (LegalAuthenticationCertificate) -> Unit,
    onSignReceiver: (SovereignVaultShipment) -> Unit
) {
    val rustic = MaterialTheme.rusticColors
    if (shipments.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No active Safe Drop dispatches yet. Complete the Safe Drop Setup checklist to issue a blind Post-Office barcode.",
                color = rustic.parchmentGrey,
                fontFamily = AntiqueSerifFontFamily,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(shipments, key = { it.id }) { shipment ->
                SafeDropShipmentCard(
                    shipment = shipment,
                    onViewCertificate = { onViewCertificate(shipment.certificate) },
                    onSignReceiver = { onSignReceiver(shipment) }
                )
            }
        }
    }
}

@Composable
private fun SafeDropShipmentCard(
    shipment: SovereignVaultShipment,
    onViewCertificate: () -> Unit,
    onSignReceiver: () -> Unit
) {
    val rustic = MaterialTheme.rusticColors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shipment_card_${shipment.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, rustic.saddleLeather)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = shipment.trackingNumber,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(shipment.status.badgeColorHex).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(shipment.status.badgeColorHex))
                ) {
                    Text(
                        text = shipment.status.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(shipment.status.badgeColorHex)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = shipment.itemName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AntiqueSerifFontFamily,
                color = rustic.parchmentText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Value: ${shipment.formattedDeclaredValue()}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = if (shipment.insurance.insuranceEnabled) {
                        "Insured: $${shipment.insurance.coverageAmount.toInt()} ($0 Ded.)"
                    } else {
                        "Insurance: Waived ($0)"
                    },
                    fontSize = 11.sp,
                    color = rustic.parchmentGrey
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = rustic.darkSlateGrey)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = rustic.charcoalBlack,
                border = BorderStroke(1.dp, rustic.pewterGrey)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (shipment.routing.privacyProtectionEnabled) {
                                "LOCAL P.O. PICK-UP ON • BUYER IS BARCODE ONLY"
                            } else {
                                "STANDARD COUNTER DELIVERY"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text("Drop-Off P.O.: ${shipment.routing.senderLocalPostOffice}", fontSize = 11.sp, color = rustic.parchmentText)
                    Text("Pickup P.O.: ${shipment.routing.receiverLocalPostOffice}", fontSize = 11.sp, color = rustic.parchmentText)
                    SafeDropBarcodeStrip(
                        barcodeValue = shipment.routing.buyerPickupBarcodeId,
                        modifier = Modifier.testTag("barcode_buyer_pickup_${shipment.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, rustic.darkSaddleLeather)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Draw, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                        Text("CONFIRMED CONDITION & DUAL SIGN-OFF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Text("Condition Notes: ${shipment.damageRecord.preExistingDamageNotes}", fontSize = 11.sp, color = rustic.parchmentGrey)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SafeDropBadge("Sender", shipment.damageRecord.senderSigned, shipment.damageRecord.senderSignatureName)
                        SafeDropBadge("P.O. Clerk", shipment.damageRecord.intakeOfficerSigned, shipment.damageRecord.intakeOfficerName)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SafeDropBadge("Dest P.O.", shipment.damageRecord.destinationPoOfficerSigned, shipment.damageRecord.destinationPoOfficerName.ifBlank { "Awaiting" })
                        SafeDropBadge(
                            "Barcode & ID",
                            shipment.damageRecord.barcodeScannedReceived && shipment.damageRecord.conditionApprovedForCompanyProtection,
                            if (shipment.damageRecord.conditionApprovedForCompanyProtection) "Approved" else "Pending"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewCertificate,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_view_certificate_${shipment.id}"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Legal COA", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily)
                }

                if (!shipment.damageRecord.receiverSigned) {
                    Button(
                        onClick = onSignReceiver,
                        modifier = Modifier
                            .weight(1.45f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("btn_scan_buyer_barcode_${shipment.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = rustic.saddleLeather),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ID & Barcode Release", fontSize = 11.sp, fontFamily = AntiqueSerifFontFamily, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SafeDropBadge(label: String, signed: Boolean, name: String) {
    val rustic = MaterialTheme.rusticColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (signed) Icons.Default.Check else Icons.Default.Security,
            contentDescription = null,
            tint = if (signed) rustic.antiquePatina else rustic.agedAshGrey,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "$label: ${if (signed) name.take(15) else "Pending"}",
            fontSize = 10.sp,
            color = if (signed) rustic.parchmentText else rustic.agedAshGrey
        )
    }
}
