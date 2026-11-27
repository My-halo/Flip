package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.GeminiThriftScanner
import com.example.ui.MainViewModel
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Emerald80
import com.example.ui.theme.GrayText
import com.example.ui.theme.RadarGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val thriftPriceStr by viewModel.calcThriftPrice.collectAsState()
    val resalePriceStr by viewModel.calcResalePrice.collectAsState()
    val shippingStr by viewModel.calcShipping.collectAsState()
    val feePercentStr by viewModel.calcFeePercent.collectAsState()

    val minProfit by viewModel.minProfitAlert.collectAsState()
    val minGripScore by viewModel.minGripScoreAlert.collectAsState()
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val vibrationEnabled by viewModel.vibrationEnabled.collectAsState()

    // Calculations
    val thriftPrice = thriftPriceStr.toDoubleOrNull() ?: 0.0
    val resalePrice = resalePriceStr.toDoubleOrNull() ?: 0.0
    val shipping = shippingStr.toDoubleOrNull() ?: 0.0
    val feePercent = feePercentStr.toDoubleOrNull() ?: 13.0

    val platformFeeAmount = resalePrice * (feePercent / 100.0)
    val totalCost = thriftPrice + shipping + platformFeeAmount
    val netProfit = (resalePrice - totalCost).coerceAtLeast(-thriftPrice)
    val marginPercent = if (resalePrice > 0) (netProfit / resalePrice) * 100.0 else 0.0
    val roiPercent = if (thriftPrice > 0) (netProfit / thriftPrice) * 100.0 else 0.0

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen Header
        Text(
            text = "FLIP CALC & RADAR 🧮",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Calculate net take-home profit & tune Grip Radar triggers",
            color = GrayText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Flip Calculator Card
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
                    Text(
                        text = "NET FLIP CALCULATOR",
                        color = GrayText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            netProfit >= 30 -> RadarGreen
                            netProfit >= 15 -> AmberGold
                            else -> AlertRed
                        }
                    ) {
                        Text(
                            text = when {
                                netProfit >= 30 -> "INSTANT GRIP 🔥"
                                netProfit >= 15 -> "SOLID FLIP 💰"
                                netProfit > 0 -> "DECENT ⚖️"
                                else -> "PASS 🛑"
                            },
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input rows
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = thriftPriceStr,
                        onValueChange = { viewModel.updateCalcThriftPrice(it) },
                        label = { Text("Thrift Tag ($)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = calculatorTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = resalePriceStr,
                        onValueChange = { viewModel.updateCalcResalePrice(it) },
                        label = { Text("Resale Comps ($)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = calculatorTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = shippingStr,
                        onValueChange = { viewModel.updateCalcShipping(it) },
                        label = { Text("Shipping Out ($)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = calculatorTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = feePercentStr,
                        onValueChange = { viewModel.updateCalcFeePercent(it) },
                        label = { Text("Platform Fee %", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = calculatorTextFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Platform fee presets
                Text(
                    text = "Quick Platform Fee Presets:",
                    color = GrayText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FeePresetChip("eBay (13%)", "13.0", feePercentStr) { viewModel.updateCalcFeePercent(it) }
                    FeePresetChip("Depop (10%)", "10.0", feePercentStr) { viewModel.updateCalcFeePercent(it) }
                    FeePresetChip("Grailed (9%)", "9.0", feePercentStr) { viewModel.updateCalcFeePercent(it) }
                    FeePresetChip("Poshmark (20%)", "20.0", feePercentStr) { viewModel.updateCalcFeePercent(it) }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Net Profit Output Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant,
                    border = BorderStroke(1.dp, DarkSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("NET PROFIT", color = GrayText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (netProfit >= 0) "+$${String.format("%.2f", netProfit)}" else "-$${String.format("%.2f", -netProfit)}",
                                color = if (netProfit >= 0) RadarGreen else AlertRed,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("ROI SPREAD", color = GrayText, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "+${String.format("%.0f", roiPercent)}%",
                                color = AmberGold,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Fee: $${String.format("%.2f", platformFeeAmount)}",
                                color = GrayText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grip Radar Alert Triggers Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Radar, contentDescription = null, tint = RadarGreen)
                    Text(
                        text = "LIVE GRIP RADAR SENSITIVITY",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Min Profit Trigger Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Trigger Alert if Profit >", color = GrayText, fontSize = 12.sp)
                    Text("$$${minProfit.toInt()}", color = RadarGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Slider(
                    value = minProfit.toFloat(),
                    onValueChange = { viewModel.updateMinProfitAlert(it.toDouble()) },
                    valueRange = 10f..100f,
                    steps = 17,
                    colors = SliderDefaults.colors(
                        thumbColor = RadarGreen,
                        activeTrackColor = RadarGreen,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Min Grip Score Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Trigger Alert if Grip Score >", color = GrayText, fontSize = 12.sp)
                    Text("${minGripScore}pt", color = AmberGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Slider(
                    value = minGripScore.toFloat(),
                    onValueChange = { viewModel.updateMinGripScoreAlert(it.toInt()) },
                    valueRange = 50f..95f,
                    steps = 8,
                    colors = SliderDefaults.colors(
                        thumbColor = AmberGold,
                        activeTrackColor = AmberGold,
                        inactiveTrackColor = DarkSurfaceVariant
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Sound & Vibration Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Chime on High Value Find", color = Color.White, fontSize = 13.sp)
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { viewModel.toggleSound() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = RadarGreen,
                            checkedTrackColor = RadarGreen.copy(alpha = 0.3f)
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Vibration, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("Haptic Pulse on Instant Grip", color = Color.White, fontSize = 13.sp)
                    }
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = { viewModel.toggleVibration() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AmberGold,
                            checkedTrackColor = AmberGold.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Vision Appraisal Status Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DarkSurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = RadarGreen
                    )
                    Text(
                        text = "FIREBASE AI LOGIC (GEMINI 3.8 FLASH)",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Multimodal buffer appraisal is linked to Gemini 3.8 Flash with live Google Search Grounding and App Check security—comparing secondary-market comps, store promo flyers, and cultural trend catalysts.",
                    color = GrayText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun FeePresetChip(
    label: String,
    value: String,
    currentValue: String,
    onSelect: (String) -> Unit
) {
    FilterChip(
        selected = currentValue == value,
        onClick = { onSelect(value) },
        label = { Text(label, fontSize = 10.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = RadarGreen,
            selectedLabelColor = Color.Black
        )
    )
}

@Composable
fun calculatorTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DarkSurfaceVariant,
    unfocusedContainerColor = DarkSurfaceVariant,
    focusedBorderColor = RadarGreen,
    unfocusedBorderColor = DarkSurfaceBorder,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
