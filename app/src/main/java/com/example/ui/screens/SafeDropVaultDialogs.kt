package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LegalAuthenticationCertificate
import com.example.data.model.SponsorAuthenticator
import com.example.data.model.SovereignVaultShipment
import com.example.ui.components.SafeDropBarcodeStrip
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.rusticColors

@Composable
fun AppraiserGuildsList(authenticators: List<SponsorAuthenticator>) {
    val rustic = MaterialTheme.rusticColors
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(authenticators, key = { it.id }) { auth ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, rustic.darkSaddleLeather)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = auth.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = auth.guildTitle,
                                fontSize = 11.sp,
                                color = rustic.parchmentGrey
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = rustic.vintageWaxSeal.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, rustic.vintageWaxSeal)
                        ) {
                            Text(
                                text = auth.badgeLabel,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = rustic.parchmentText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Lead Appraiser: ${auth.certifierName} (${auth.notaryLicenseId})",
                        fontSize = 11.sp,
                        color = rustic.parchmentText
                    )
                    Text(
                        text = "Specialties: ${auth.specialties.joinToString(" • ")}",
                        fontSize = 11.sp,
                        color = rustic.agedCopper
                    )
                    Text(
                        text = auth.legalBondSummary,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Standard Fee: $${auth.baseFee.toInt()} (Platform Cut: 15%)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = rustic.burnishedGold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = rustic.burnishedGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = " ${auth.rating} (${auth.totalCertifiedCount} items)",
                                fontSize = 11.sp,
                                color = rustic.parchmentGrey
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LegalCertificateDialog(
    certificate: LegalAuthenticationCertificate,
    onDismiss: () -> Unit
) {
    val rustic = MaterialTheme.rusticColors
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = rustic.saddleLeather),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Dismiss Certificate", color = Color.White, fontFamily = AntiqueSerifFontFamily)
            }
        },
        containerColor = rustic.charcoalBlack,
        shape = RoundedCornerShape(12.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Official Notarized Certificate",
                    fontFamily = OldPenmanshipFontFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = rustic.parchmentPaper,
                    border = BorderStroke(2.dp, rustic.darkSaddleLeather)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "CERTIFICATE OF AUTHENTICITY & SAFE DROP APPRAISAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily,
                            color = rustic.darkSaddleLeather,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Certificate Serial: ${certificate.certificateNumber}",
                            fontSize = 10.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "Item: ${certificate.itemName}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "Appraised Replacement Value: $${certificate.estimatedReplacementValue.toInt()}.00",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = rustic.darkSaddleLeather
                        )
                        Text(
                            text = "Condition Grade: ${certificate.conditionGrade}",
                            fontSize = 10.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Notary Hash: ${certificate.notarySealHash.take(28)}...",
                            fontSize = 9.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        certificate.notarizedClauses.forEach { clause ->
                            Text(
                                text = "• $clause",
                                fontSize = 9.sp,
                                color = Color.Black
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Signed by ${certificate.authenticator.certifierName} under \$100,000 professional surety bond.",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = rustic.darkSaddleLeather
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun ReceiverSignOffDialog(
    shipment: SovereignVaultShipment,
    onConfirmSign: (
        receiverName: String,
        destOfficerName: String,
        scannedBarcode: String,
        idVerified: Boolean,
        conditionApproved: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val rustic = MaterialTheme.rusticColors
    var receiverName by remember { mutableStateOf("Buyer Pickup (ID: ${shipment.routing.receiverCustomerCodeId})") }
    var destOfficerName by remember { mutableStateOf("P.O. Clerk M. Alvarez") }
    var scannedBarcode by remember { mutableStateOf("") }
    var idVerified by remember { mutableStateOf(false) }
    var conditionApproved by remember { mutableStateOf(false) }

    val expectedBarcode = shipment.routing.buyerPickupBarcodeId
    val barcodeMatches = scannedBarcode.trim().equals(expectedBarcode, ignoreCase = true)
    val canConfirm = receiverName.isNotBlank() &&
        destOfficerName.isNotBlank() &&
        barcodeMatches &&
        idVerified &&
        conditionApproved

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Safe Drop P.O. Barcode Release",
                    fontFamily = AntiqueSerifFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 17.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Pickup Station: ${shipment.routing.receiverLocalPostOffice}",
                    fontSize = 11.sp,
                    color = rustic.parchmentText,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Logged Condition Notes: ${shipment.damageRecord.preExistingDamageNotes}",
                    fontSize = 11.sp,
                    color = rustic.parchmentGrey
                )

                SafeDropBarcodeStrip(barcodeValue = expectedBarcode)

                OutlinedButton(
                    onClick = { scannedBarcode = expectedBarcode },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_tap_scan_barcode")
                ) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Scan Buyer Barcode ($expectedBarcode)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = scannedBarcode,
                    onValueChange = { scannedBarcode = it },
                    label = { Text("Scanned Buyer Barcode ID", fontSize = 11.sp) },
                    isError = scannedBarcode.isNotBlank() && !barcodeMatches,
                    supportingText = if (barcodeMatches) {
                        { Text("Barcode verified — Ready for Received & Condition sign-off", fontSize = 10.sp) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_scan_buyer_barcode"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )

                OutlinedTextField(
                    value = destOfficerName,
                    onValueChange = { destOfficerName = it },
                    label = { Text("Destination Post Office Clerk Cosign", fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_dest_po_officer"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )

                OutlinedTextField(
                    value = receiverName,
                    onValueChange = { receiverName = it },
                    label = { Text("Buyer Signature (Matched to Photo ID)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { idVerified = !idVerified },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = idVerified,
                        onCheckedChange = { idVerified = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("chk_buyer_id_verified")
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            Icons.Default.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Buyer government Photo ID checked at Post Office counter",
                            fontSize = 11.sp,
                            color = rustic.parchmentText
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { conditionApproved = !conditionApproved },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = conditionApproved,
                        onCheckedChange = { conditionApproved = it },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("chk_approve_condition_protection")
                    )
                    Text(
                        text = "Scan Barcode: Received & Approve Condition (activates Company & Seller Protection)",
                        fontSize = 11.sp,
                        color = rustic.parchmentText
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmSign(
                        receiverName,
                        destOfficerName,
                        scannedBarcode,
                        idVerified,
                        conditionApproved
                    )
                },
                enabled = canConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = rustic.saddleLeather),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_confirm_barcode_release")
            ) {
                Text("Approve & Release", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = rustic.parchmentGrey)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}
