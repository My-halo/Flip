package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.data.model.PriceDropAlert
import com.example.data.model.PriceDropAlertStatus
import com.example.data.model.PriceDropPushMessage
import com.example.ui.theme.AlertRed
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
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import kotlin.math.roundToInt

@Composable
fun PriceDropAlertSetupCard(
    itemName: String,
    currentMarketValue: Double,
    alreadyArmed: Boolean,
    onArmAlert: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val baseline = if (currentMarketValue > 0.0) currentMarketValue else 40.0
    val defaultThreshold = ((baseline * 0.85).coerceAtLeast(1.0)).roundToInt().toDouble()

    var thresholdText by remember(itemName, baseline) {
        mutableStateOf(String.format("%.0f", defaultThreshold))
    }
    var sliderRatio by remember(itemName, baseline) { mutableFloatStateOf(0.85f) }
    var armedNow by remember(itemName) { mutableStateOf(alreadyArmed) }

    var notifGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_price_drop_setup"),
        colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
        border = BorderStroke(1.dp, if (armedNow) RadarGreen else AntiqueBrass.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(14.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TrendingDown,
                        contentDescription = null,
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "PRICE DROP ALERT (FCM PUSH)",
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (armedNow) RadarGreen.copy(alpha = 0.2f) else SaddleLeatherDark,
                    border = BorderStroke(1.dp, if (armedNow) RadarGreen else AntiqueBrass.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (armedNow) "ARMED" else "LIVE MONITOR",
                        color = if (armedNow) RadarGreen else AmberGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = "Current Fair Value: $${String.format("%.2f", baseline)} • Notify via Firebase Cloud Messaging when valuation hits target:",
                color = WarmParchmentGrey,
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif
            )

            // Preset drop percentage chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0.90f to "-10%", 0.85f to "-15%", 0.80f to "-20%", 0.70f to "-30%").forEach { (ratio, label) ->
                    val target = (baseline * ratio).coerceAtLeast(1.0).roundToInt()
                    val selected = kotlin.math.abs(sliderRatio - ratio) < 0.025f
                    FilterChip(
                        selected = selected,
                        onClick = {
                            sliderRatio = ratio
                            thresholdText = target.toString()
                        },
                        label = { Text("$label ($$target)", fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueBrass,
                            selectedLabelColor = RusticEbony,
                            containerColor = RusticObsidian,
                            labelColor = AntiqueParchmentText
                        )
                    )
                }
            }

            Slider(
                value = sliderRatio,
                onValueChange = { nextRatio ->
                    sliderRatio = nextRatio
                    val valRounded = (baseline * nextRatio).coerceAtLeast(1.0).roundToInt()
                    thresholdText = valRounded.toString()
                },
                valueRange = 0.40f..0.98f,
                colors = SliderDefaults.colors(
                    thumbColor = AntiqueBrass,
                    activeTrackColor = AntiqueBrass,
                    inactiveTrackColor = RusticObsidian
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = thresholdText,
                    onValueChange = { raw ->
                        val clean = raw.filter { it.isDigit() || it == '.' }
                        thresholdText = clean
                        val parsed = clean.toDoubleOrNull()
                        if (parsed != null && baseline > 0.0) {
                            sliderRatio = (parsed / baseline).toFloat().coerceIn(0.40f, 0.98f)
                        }
                    },
                    label = { Text("Alert Threshold ($ USD)", fontSize = 11.sp) },
                    prefix = { Text("$", color = AntiqueBrass, fontWeight = FontWeight.Bold) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_price_drop_threshold"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueBrass,
                        unfocusedBorderColor = SaddleLeatherDark,
                        focusedTextColor = AntiqueParchmentText,
                        unfocusedTextColor = AntiqueParchmentText
                    )
                )

                Button(
                    onClick = {
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        val target = thresholdText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: defaultThreshold
                        onArmAlert(target)
                        armedNow = true
                    },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("btn_arm_price_drop_alert"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (armedNow) RadarGreen else AntiqueBrass
                    )
                ) {
                    Icon(
                        imageVector = if (armedNow) Icons.Default.Check else Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = RusticEbony,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (armedNow) "ARMED" else "ARM ALERT",
                        color = RusticEbony,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }
            }
        }
    }
}

@Composable
fun PriceDropTriggeredBanner(
    alert: PriceDropAlert?,
    pushMessage: PriceDropPushMessage?,
    onViewAlerts: () -> Unit,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visible = alert != null || pushMessage != null
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val alertId = alert?.id ?: pushMessage?.alertId ?: return@AnimatedVisibility
        val itemName = alert?.itemName ?: pushMessage?.itemName ?: "Tracked Item"
        val currentVal = alert?.currentMarketValue ?: pushMessage?.currentValuation ?: 0.0
        val threshold = alert?.targetThresholdPrice ?: pushMessage?.targetThreshold ?: 0.0

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .testTag("price_drop_triggered_banner"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2820)),
            border = BorderStroke(1.5.dp, RadarGreen)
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
                            imageVector = Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = RadarGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (pushMessage?.viaFcmRemote == true) {
                                "FCM PUSH: PRICE DROP THRESHOLD HIT"
                            } else {
                                "PRICE DROP ALERT TRIGGERED"
                            },
                            color = RadarGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                    IconButton(
                        onClick = { onDismiss(alertId) },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("btn_dismiss_price_drop_banner")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss Price Drop Banner",
                            tint = WarmParchmentGrey,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = itemName,
                    color = AntiqueParchmentText,
                    fontSize = 18.sp,
                    fontFamily = OldPenmanshipFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Valuation $${String.format("%.2f", currentVal)} crossed your ≤ $${String.format("%.2f", threshold)} target",
                    color = AmberGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onViewAlerts,
                        colors = ButtonDefaults.buttonColors(containerColor = RadarGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("btn_view_price_drop_alerts")
                    ) {
                        Text(
                            text = "Manage Alerts",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FcmRegistrationStatusCard(
    fcmToken: String?,
    topicSubscribed: Boolean,
    isChecking: Boolean,
    hasActiveAlerts: Boolean,
    onRecheckLive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = RusticObsidian,
        border = BorderStroke(1.dp, if (topicSubscribed || !fcmToken.isNullOrBlank()) AntiquePatina else AntiqueBrass),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = if (topicSubscribed) RadarGreen else AntiqueBrass,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (!fcmToken.isNullOrBlank()) {
                                "Firebase Cloud Messaging Armed"
                            } else {
                                "FCM Local & Foreground Monitor Ready"
                            },
                            color = AntiqueParchmentText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = buildString {
                                append(if (topicSubscribed) "Topic subscribed" else "Topic pending Play Services")
                                if (!fcmToken.isNullOrBlank()) {
                                    append(" • Token ${fcmToken.take(10)}…")
                                }
                            },
                            color = WarmParchmentGrey,
                            fontSize = 10.sp
                        )
                    }
                }

                Button(
                    onClick = onRecheckLive,
                    enabled = !isChecking && hasActiveAlerts,
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_recheck_price_drops")
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = RusticEbony,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check Comps", color = RusticEbony, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "Monitors valuations on every scan & manual re-check. Remote pushes while the app is closed require an FCM backend trigger configured in Firebase Console.",
                color = WarmParchmentGrey,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun PriceDropAlertMonitorCard(
    alert: PriceDropAlert,
    onToggleEnabled: (Boolean) -> Unit,
    onUpdateThreshold: (Double) -> Unit,
    onTestThresholdDrop: (Double) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusEnum = PriceDropAlertStatus.fromWire(alert.status)
    var thresholdDraft by remember(alert.id, alert.targetThresholdPrice) {
        mutableStateOf(String.format("%.0f", alert.targetThresholdPrice))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = RusticObsidian),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                alert.triggered && alert.enabled -> RadarGreen
                alert.enabled -> AntiqueBrass
                else -> RusticPewter
            }
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_price_drop_alert_${alert.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (statusEnum) {
                                PriceDropAlertStatus.THRESHOLD_HIT -> RadarGreen.copy(alpha = 0.2f)
                                PriceDropAlertStatus.MONITORING -> SaddleLeatherDark
                                PriceDropAlertStatus.PAUSED -> RusticCharcoal
                            },
                            border = BorderStroke(
                                1.dp,
                                when (statusEnum) {
                                    PriceDropAlertStatus.THRESHOLD_HIT -> RadarGreen
                                    PriceDropAlertStatus.MONITORING -> AntiqueBrass
                                    PriceDropAlertStatus.PAUSED -> RusticPewter
                                }
                            )
                        ) {
                            Text(
                                text = statusEnum.label.uppercase(),
                                color = when (statusEnum) {
                                    PriceDropAlertStatus.THRESHOLD_HIT -> RadarGreen
                                    PriceDropAlertStatus.MONITORING -> AntiqueBrass
                                    PriceDropAlertStatus.PAUSED -> WarmParchmentGrey
                                },
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = alert.category,
                            color = WarmParchmentGrey,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = alert.itemName,
                        color = AntiqueParchmentText,
                        fontSize = 18.sp,
                        fontFamily = OldPenmanshipFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = alert.enabled,
                        onCheckedChange = onToggleEnabled,
                        modifier = Modifier.testTag("switch_price_drop_${alert.id}"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RusticEbony,
                            checkedTrackColor = AntiqueBrass
                        )
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("btn_delete_price_drop_${alert.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Price Drop Alert",
                            tint = VintageWaxSeal
                        )
                    }
                }
            }

            // Valuation Metrics Row
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = RusticCharcoal,
                border = BorderStroke(1.dp, SaddleLeatherDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("BASELINE", color = WarmParchmentGrey, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("$${String.format("%.2f", alert.baselineMarketValue)}", color = AntiqueParchmentText, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                    }
                    Column {
                        Text("CURRENT", color = WarmParchmentGrey, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$${String.format("%.2f", alert.currentMarketValue)}",
                            color = if (alert.currentMarketValue <= alert.targetThresholdPrice) RadarGreen else AmberGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Column {
                        Text("THRESHOLD", color = WarmParchmentGrey, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text("≤ $${String.format("%.2f", alert.targetThresholdPrice)}", color = AntiqueBrass, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // Threshold Edit + Instant Drop Verification
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = thresholdDraft,
                    onValueChange = { raw -> thresholdDraft = raw.filter { it.isDigit() || it == '.' } },
                    label = { Text("Target ($)", fontSize = 10.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                    colors = rusticFieldColors()
                )
                OutlinedButton(
                    onClick = {
                        thresholdDraft.toDoubleOrNull()?.let { onUpdateThreshold(it) }
                    },
                    border = BorderStroke(1.dp, AntiqueBrass),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Set", color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val dropValue = (alert.targetThresholdPrice * 0.92).coerceAtLeast(1.0)
                        onTestThresholdDrop(dropValue)
                    },
                    border = BorderStroke(1.dp, RadarGreen),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("btn_test_price_drop_${alert.id}")
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = RadarGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Test Push", color = RadarGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (alert.triggeredCount > 0) {
                Text(
                    text = "Push alert triggered ${alert.triggeredCount} time(s) on topic ${alert.fcmTopic}",
                    color = RadarGreen,
                    fontSize = 10.sp
                )
            }
        }
    }
}
