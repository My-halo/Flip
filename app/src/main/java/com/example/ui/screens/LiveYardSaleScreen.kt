package com.example.ui.screens

import androidx.camera.core.CameraSelector
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LiveYardSaleStream
import com.example.ui.MainViewModel
import com.example.ui.components.CameraFlashMode
import com.example.ui.components.CameraLightingFilter
import com.example.ui.components.CameraPermissionHandler
import com.example.ui.components.CameraPreviewView
import com.example.ui.components.ChameleonControlBar
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.Emerald80
import com.example.ui.theme.GrayText
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.WarmParchmentGrey
import com.example.ui.theme.WeatheredStone

@Composable
fun LiveYardSaleScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val liveStreams by viewModel.liveStreams.collectAsState()
    var isBroadcastingLive by remember { mutableStateOf(false) }
    var isLiveCameraGranted by remember { mutableStateOf(false) }
    var liveFlashMode by remember { mutableStateOf(CameraFlashMode.OFF) }
    var liveLightingFilter by remember { mutableStateOf(CameraLightingFilter.STANDARD) }
    var currentItemIndex by remember { mutableStateOf(0) }
    var claimedNotification by remember { mutableStateOf<String?>(null) }

    val liveBroadcastItems = listOf(
        Pair("1980s Vintage Brass Desk Lamp", 25.0),
        Pair("Super Nintendo Console + 2 Controllers", 65.0),
        Pair("Stack of 12 Classic Rock Vinyl Records", 30.0),
        Pair("Vintage Leather Bomber Jacket (Size L)", 45.0)
    )

    val currentShowcase = liveBroadcastItems[currentItemIndex % liveBroadcastItems.size]

    val infiniteTransition = rememberInfiniteTransition(label = "LivePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveIndicator"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Live Vault & Auctions",
                    color = AntiqueParchmentText,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = OldPenmanshipFontFamily
                )
                Text(
                    text = "Virtual estate sales: stream your curated curios to collectors live",
                    color = WarmParchmentGrey,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chameleon Buyer Psychology Bar
        ChameleonControlBar(viewModel = viewModel)

        Spacer(modifier = Modifier.height(14.dp))

        // If User is Currently Broadcasting Live:
        if (isBroadcastingLive) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLiveCameraGranted) 300.dp else 330.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, AntiqueBrass)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vintage_curio),
                        contentDescription = "Live Broadcast Backdrop",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f
                    )

                    CameraPermissionHandler(
                        modifier = Modifier.fillMaxSize(),
                        title = "Live Broadcast Camera",
                        rationaleDescription = "Allow camera access to stream your yard sale items with flash or night vision.",
                        compactMode = true,
                        onFallbackAction = { isBroadcastingLive = false },
                        fallbackActionLabel = "Close Broadcast",
                        onPermissionStateChanged = { isLiveCameraGranted = it }
                    ) {
                        CameraPreviewView(
                            modifier = Modifier.fillMaxSize(),
                            lensFacing = CameraSelector.LENS_FACING_BACK,
                            flashMode = liveFlashMode,
                            lightingFilter = liveLightingFilter,
                            scaleType = PreviewView.ScaleType.FILL_CENTER,
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE,
                            enableImageCapture = false
                        )
                    }

                    if (isLiveCameraGranted) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.65f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.9f)
                                        )
                                    )
                                )
                        )

                        // Top Bar inside Broadcast: Live badge + Lighting/NVG + Viewer Count + End Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AlertRed
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = pulseAlpha))
                                    )
                                    Text(
                                        "LIVE SALE",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        liveFlashMode = if (liveFlashMode == CameraFlashMode.TORCH) {
                                            CameraFlashMode.OFF
                                        } else {
                                            CameraFlashMode.TORCH
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_live_toggle_torch")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (liveFlashMode == CameraFlashMode.TORCH) AmberGold else DarkSurface.copy(alpha = 0.85f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (liveFlashMode == CameraFlashMode.TORCH) Icons.Default.Highlight else Icons.Default.FlashOff,
                                            contentDescription = "Toggle Live Torch Light",
                                            tint = if (liveFlashMode == CameraFlashMode.TORCH) Color.Black else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        liveLightingFilter = if (liveLightingFilter == CameraLightingFilter.NIGHT_VISION) {
                                            CameraLightingFilter.STANDARD
                                        } else {
                                            CameraLightingFilter.NIGHT_VISION
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_live_night_vision")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (liveLightingFilter == CameraLightingFilter.NIGHT_VISION) RadarGreen else DarkSurface.copy(alpha = 0.85f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NightsStay,
                                            contentDescription = "Toggle Night Vision",
                                            tint = if (liveLightingFilter == CameraLightingFilter.NIGHT_VISION) Color.Black else Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = DarkSurface.copy(alpha = 0.8f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                                        Text("54", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                IconButton(
                                    onClick = { isBroadcastingLive = false },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_live_end_broadcast")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(DarkSurface, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "End Stream", tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        // Bottom Showcase Item Overlay
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                        ) {
                        // Simulated Live Claim Alert Banner
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AmberGold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("⚡ CLAIMED! Neighbor Sarah M. reserved for $${currentShowcase.second.toInt()}", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface.copy(alpha = 0.95f),
                            border = BorderStroke(1.dp, DarkSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SHOWCASING NOW (Item ${currentItemIndex + 1}/4)", color = RadarGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text(currentShowcase.first, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Quick Porch Pickup Code: #4829", color = GrayText, fontSize = 11.sp)
                                }

                                Button(
                                    onClick = { currentItemIndex++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = RadarGreen),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Next Item ➔", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        }
                    }
                }
            }
        } else {
            // "Go Live" Hero Launch Card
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
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = RadarGreen.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "THE NEW WAY TO YARD SALE",
                                color = RadarGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = AmberGold)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Broadcast Your Garage or Attic Live",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Skip 7 hours sweating in the driveway. Hold up items from your couch or garage. Local neighbors watch, bid, claim in seconds, and grab from your porch!",
                        color = GrayText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { isBroadcastingLive = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_start_live_yard_sale"),
                        colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("START MY LIVE YARD SALE 🔴", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Community Active Streams Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "NEIGHBORHOOD YARD SALES LIVE NOW",
                color = GrayText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "${liveStreams.size} Active",
                color = RadarGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Streams List
        LazyColumn(
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(liveStreams) { stream ->
                LiveStreamCard(
                    stream = stream,
                    onClaimItem = {
                        claimedNotification = "Claimed ${stream.currentItemTitle} for $${stream.currentItemPrice.toInt()}! Porch pickup address sent."
                    }
                )
            }
        }
    }
}

@Composable
fun LiveStreamCard(
    stream: LiveYardSaleStream,
    onClaimItem: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DarkSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Host & Distance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AlertRed)
                    )
                    Text("LIVE NOW", color = AlertRed, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                    Text("• ${stream.hostName}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = DarkSurfaceVariant
                ) {
                    Text("${stream.distanceMiles} mi away", color = GrayText, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stream.saleTitle,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Currently Featured Item Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = DarkSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ON CAMERA RIGHT NOW:", color = AmberGold, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        Text(stream.currentItemTitle, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Recent chat: \"${stream.recentChatSnippet}\"", color = GrayText, fontSize = 10.sp)
                    }

                    Button(
                        onClick = onClaimItem,
                        colors = ButtonDefaults.buttonColors(containerColor = RadarGreen),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("CLAIM $${stream.currentItemPrice.toInt()} ⚡", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
