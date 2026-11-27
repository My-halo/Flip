package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalPostOffice
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.rusticColors
import java.util.Locale

data class SafeDropInsuranceTier(
    val coverageAmount: Double,
    val title: String,
    val subtitle: String
) {
    fun premiumFee(): Double = (coverageAmount * 0.015).coerceAtLeast(8.0)
}

val SAFE_DROP_INSURANCE_TIERS = listOf(
    SafeDropInsuranceTier(500.0, "$500 Standard Vault Shield", "Zero deductible • Instant claim"),
    SafeDropInsuranceTier(1000.0, "$1,000 Collector Vault", "Zero deductible • Tamper-seal cover"),
    SafeDropInsuranceTier(2500.0, "$2,500 Grail Syndicate", "Full replacement surety protection")
)

@Composable
fun SafeDropWorkflowStepper(
    stageOneReady: Boolean,
    stageTwoReady: Boolean,
    hasActiveShipment: Boolean,
    modifier: Modifier = Modifier
) {
    val rustic = MaterialTheme.rusticColors
    val completedSteps = listOf(stageOneReady, stageTwoReady, hasActiveShipment).count { it }
    val progress by animateFloatAsState(
        targetValue = (completedSteps / 3f).coerceIn(0.15f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "safe_drop_step_progress"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("safe_drop_workflow_stepper"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, rustic.darkSaddleLeather)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BLIND ESCROW WORKFLOW",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$completedSteps / 3 Gates Verified",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (completedSteps >= 2) rustic.antiquePatina else rustic.parchmentGrey
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = rustic.darkSlateGrey
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WorkflowStepPill(
                    step = "1",
                    label = "Condition & Ins.",
                    done = stageOneReady,
                    icon = Icons.Default.VerifiedUser,
                    modifier = Modifier.weight(1f)
                )
                WorkflowStepPill(
                    step = "2",
                    label = "Local P.O. Seal",
                    done = stageTwoReady,
                    icon = Icons.Default.LocalPostOffice,
                    modifier = Modifier.weight(1f)
                )
                WorkflowStepPill(
                    step = "3",
                    label = "Barcode Release",
                    done = hasActiveShipment,
                    icon = Icons.Default.QrCode2,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun WorkflowStepPill(
    step: String,
    label: String,
    done: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val rustic = MaterialTheme.rusticColors
    Row(
        modifier = modifier.padding(horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(if (done) rustic.antiquePatina else rustic.slateGrey),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (done) Icons.Default.Check else icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$step. $label",
            fontSize = 10.sp,
            fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
            color = if (done) rustic.parchmentText else rustic.parchmentGrey,
            maxLines = 1
        )
    }
}

@Composable
fun LocalPostOfficePickupToggleCard(
    localPostOfficePickup: Boolean,
    onTogglePickup: (Boolean) -> Unit,
    senderPostOffice: String,
    onSenderPostOfficeChange: (String) -> Unit,
    receiverPostOffice: String,
    onReceiverPostOfficeChange: (String) -> Unit,
    receiverCustomerCode: String,
    onReceiverCustomerCodeChange: (String) -> Unit,
    previewBarcodeId: String,
    modifier: Modifier = Modifier
) {
    val rustic = MaterialTheme.rusticColors
    val borderColor = if (localPostOfficePickup) MaterialTheme.colorScheme.primary else rustic.pewterGrey

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Switch) { onTogglePickup(!localPostOfficePickup) }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (localPostOfficePickup) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    rustic.darkSlateGrey
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (localPostOfficePickup) Icons.Default.LocalPostOffice else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (localPostOfficePickup) MaterialTheme.colorScheme.primary else rustic.parchmentGrey,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.padding(end = 8.dp)) {
                        Text(
                            text = stringResource(R.string.safe_drop_po_toggle_title),
                            fontSize = 14.sp,
                            fontFamily = AntiqueSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (localPostOfficePickup) MaterialTheme.colorScheme.primary else rustic.parchmentText
                        )
                        Text(
                            text = stringResource(
                                if (localPostOfficePickup) R.string.safe_drop_po_toggle_on else R.string.safe_drop_po_toggle_off
                            ),
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = rustic.parchmentGrey
                        )
                    }
                }

                Switch(
                    checked = localPostOfficePickup,
                    onCheckedChange = onTogglePickup,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = rustic.ebonyBlack,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = rustic.parchmentGrey,
                        uncheckedTrackColor = rustic.darkSlateGrey
                    ),
                    modifier = Modifier.testTag("toggle_local_po_pickup")
                )
            }

            OutlinedTextField(
                value = senderPostOffice,
                onValueChange = onSenderPostOfficeChange,
                label = {
                    Text(
                        text = if (localPostOfficePickup) "Origin Drop-Off Post Office" else "Origin Dispatch Desk",
                        fontSize = 11.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_safe_drop_origin_po"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = rustic.darkSaddleLeather,
                    focusedTextColor = rustic.parchmentText,
                    unfocusedTextColor = rustic.parchmentText
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = receiverCustomerCode,
                    onValueChange = onReceiverCustomerCodeChange,
                    label = { Text("Buyer Code ID", fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_receiver_code"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = rustic.darkSaddleLeather,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )
                OutlinedTextField(
                    value = receiverPostOffice,
                    onValueChange = onReceiverPostOfficeChange,
                    label = {
                        Text(
                            text = if (localPostOfficePickup) "Pickup P.O. Lockbox" else "Delivery Counter / Hub",
                            fontSize = 11.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1.35f)
                        .testTag("input_receiver_po"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = rustic.darkSaddleLeather,
                        focusedTextColor = rustic.parchmentText,
                        unfocusedTextColor = rustic.parchmentText
                    )
                )
            }

            AnimatedVisibility(
                visible = localPostOfficePickup,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "ANONYMIZED BUYER PICKUP BARCODE PREVIEW",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SafeDropBarcodeStrip(
                        barcodeValue = previewBarcodeId,
                        modifier = Modifier.testTag("safe_drop_barcode_preview")
                    )
                }
            }
        }
    }
}

@Composable
fun ConditionAndInsuranceChecklistCard(
    conditionNotes: String,
    onConditionNotesChange: (String) -> Unit,
    conditionNotesAccurate: Boolean,
    onConditionNotesAccurateChange: (Boolean) -> Unit,
    conditionSealBaseline: Boolean,
    onConditionSealBaselineChange: (Boolean) -> Unit,
    conditionBilateralLock: Boolean,
    onConditionBilateralLockChange: (Boolean) -> Unit,
    insuranceSelected: Boolean,
    onInsuranceSelectedChange: (Boolean) -> Unit,
    insuranceWaived: Boolean,
    onInsuranceWaivedChange: (Boolean) -> Unit,
    selectedInsuranceTier: Double,
    onSelectInsuranceTier: (Double) -> Unit,
    companyProtectionAck: Boolean,
    onCompanyProtectionAckChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val rustic = MaterialTheme.rusticColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, rustic.darkSaddleLeather),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.safe_drop_checklist_title),
                    fontSize = 14.sp,
                    fontFamily = AntiqueSerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = conditionNotes,
                onValueChange = onConditionNotesChange,
                label = { Text("Item Condition Baseline Notes", fontSize = 11.sp) },
                placeholder = { Text("Log scratches, stitch wear, patina, or factory seals", fontSize = 11.sp) },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_damage_notes"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = rustic.darkSaddleLeather,
                    focusedTextColor = rustic.parchmentText,
                    unfocusedTextColor = rustic.parchmentText
                )
            )

            Text(
                text = "1. ITEM CONDITION NOTES CONFIRMATION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.secondary
            )

            SafeDropChecklistRow(
                checked = conditionNotesAccurate,
                onCheckedChange = onConditionNotesAccurateChange,
                title = "Confirm item condition notes are complete & accurate",
                subtitle = "Matches physical inspection prior to sealing",
                tag = "chk_condition_notes_accurate"
            )
            SafeDropChecklistRow(
                checked = conditionSealBaseline,
                onCheckedChange = onConditionSealBaselineChange,
                title = "Confirm drop-off Post Office clerk inspection & seal tag",
                subtitle = "Tamper-evident seal number logged at origin counter",
                tag = "chk_condition_seal_baseline"
            )
            SafeDropChecklistRow(
                checked = conditionBilateralLock,
                onCheckedChange = onConditionBilateralLockChange,
                title = "Accept bilateral condition baseline lock",
                subtitle = "Prevents false post-delivery condition disputes",
                tag = "chk_condition_bilateral_lock"
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = rustic.darkSlateGrey
            )

            Text(
                text = "2. INSURANCE SELECTION & COMPANY PROTECTION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.primary
            )

            SafeDropChecklistRow(
                checked = insuranceSelected,
                onCheckedChange = onInsuranceSelectedChange,
                title = "Select Transport Insurance Coverage",
                subtitle = "Zero-deductible coverage while item travels in Safe Drop relay",
                tag = "chk_insurance_include"
            )

            AnimatedVisibility(
                visible = insuranceSelected,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, top = 2.dp, bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SAFE_DROP_INSURANCE_TIERS.forEach { tier ->
                        val isTierChecked = selectedInsuranceTier == tier.coverageAmount
                        SafeDropChecklistRow(
                            checked = isTierChecked,
                            onCheckedChange = { checked ->
                                if (checked) onSelectInsuranceTier(tier.coverageAmount)
                            },
                            title = "${tier.title} — $${String.format(Locale.US, "%.2f", tier.premiumFee())}",
                            subtitle = tier.subtitle,
                            tag = "chk_insurance_tier_${tier.coverageAmount.toInt()}"
                        )
                    }
                }
            }

            SafeDropChecklistRow(
                checked = insuranceWaived,
                onCheckedChange = onInsuranceWaivedChange,
                title = "Waive optional transport insurance ($0.00 fee)",
                subtitle = "Proceed without additional transit policy",
                tag = "chk_insurance_waive"
            )

            SafeDropChecklistRow(
                checked = companyProtectionAck,
                onCheckedChange = onCompanyProtectionAckChange,
                title = "Confirm Barcode Scan + P.O. Photo ID pickup protection",
                subtitle = "Buyer must scan barcode as Received & Approve Condition at pickup",
                tag = "chk_company_protection_ack"
            )
        }
    }
}

@Composable
private fun SafeDropChecklistRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    tag: String
) {
    val rustic = MaterialTheme.rusticColors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) },
        shape = RoundedCornerShape(10.dp),
        color = if (checked) rustic.charcoalBlack else rustic.ebonyBlack,
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else rustic.darkSlateGrey
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = rustic.ebonyBlack,
                    uncheckedColor = rustic.parchmentGrey
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag(tag)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = if (checked) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (checked) rustic.parchmentText else rustic.parchmentGrey
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    color = rustic.agedAshGrey
                )
            }
            if (checked) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Confirmed",
                    tint = rustic.antiquePatina,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SafeDropBarcodeStrip(
    barcodeValue: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                val seedString = barcodeValue.ifBlank { "BAR-VAULT-0000" }
                val totalBars = 42
                val slotWidth = size.width / totalBars
                for (i in 0 until totalBars) {
                    val chCode = seedString[i % seedString.length].code
                    val isDark = (i == 0 || i == 1 || i == totalBars - 1 || i == totalBars - 2) ||
                        ((chCode + i * 7) % 3 != 0)
                    if (isDark) {
                        val barWidth = if ((chCode + i) % 2 == 0) slotWidth * 0.72f else slotWidth * 0.45f
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(i * slotWidth, 0f),
                            size = Size(barWidth, size.height)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = barcodeValue,
                color = Color.Black,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
