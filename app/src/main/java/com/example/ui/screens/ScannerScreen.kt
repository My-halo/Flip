package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.api.BufferCaptureRole
import com.example.data.api.CapturedImageBuffer
import com.example.data.api.ThriftScanResult
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectionScanMatch
import com.example.data.model.CollectorCollection
import com.example.data.model.LocationPrivacyChoice
import com.example.data.model.RefurbishShopListing
import com.example.data.model.ScanWishlistMatch
import com.example.ui.CommunityViewModel
import com.example.ui.MainViewModel
import com.example.ui.SampleRackItem
import com.example.ui.ScannerAnalysisUiState
import com.example.ui.UiState
import com.example.ui.components.AnalysisErrorCard
import com.example.ui.components.AnalyzingBufferBanner
import com.example.ui.components.AutoRadarValuePill
import com.example.ui.components.BroadcastAlertDialog
import com.example.ui.components.CameraExposureCapabilities
import com.example.ui.components.CameraFlashMode
import com.example.ui.components.CameraLightingFilter
import com.example.ui.components.CameraPermissionHandler
import com.example.ui.components.CameraPreviewView
import com.example.ui.components.ChameleonControlBar
import com.example.ui.components.ContextualRefurbishCalloutCard
import com.example.ui.components.PartnerSalesConnectorsCard
import com.example.ui.components.PinToCollectionDialog
import com.example.ui.components.PriceDropAlertSetupCard
import com.example.ui.components.PublicCompsComparisonCard
import com.example.ui.components.StagedTagShotBanner
import com.example.ui.components.TrendCatalystOutlookCard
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material.icons.filled.MenuBook
import com.example.ui.theme.VintageBookSerifFontFamily
import com.example.ui.theme.VintageTypewriterFontFamily
import java.io.InputStream
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    viewModel: MainViewModel,
    communityViewModel: CommunityViewModel,
    onNavigateToVault: () -> Unit = {},
    onOpenLocalLog: () -> Unit = {},
    onPreviewCollectionMatch: (CollectionScanMatch) -> Unit = {},
    onOpenRefurbishGuild: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val analysisUiState by viewModel.analysisUiState.collectAsStateWithLifecycle()
    val scanResult by viewModel.currentScanResult.collectAsStateWithLifecycle()
    val showResultSheet by viewModel.showResultSheet.collectAsStateWithLifecycle()
    val capturedBitmap by viewModel.capturedBitmap.collectAsStateWithLifecycle()
    val stagedPrimaryBuffer by viewModel.stagedPrimaryBuffer.collectAsStateWithLifecycle()
    val stagedPrimaryBitmap by viewModel.stagedPrimaryBitmap.collectAsStateWithLifecycle()
    val autoRadarEnabled by viewModel.autoRadarEnabled.collectAsStateWithLifecycle()
    val autoRadarPreview by viewModel.autoRadarPreview.collectAsStateWithLifecycle()
    val isAutoRadarAnalyzing by viewModel.isAutoRadarAnalyzing.collectAsStateWithLifecycle()
    val autoRadarError by viewModel.autoRadarError.collectAsStateWithLifecycle()
    val scannerCategoryMode by viewModel.scannerCategoryMode.collectAsStateWithLifecycle()
    val performanceBoostMode by viewModel.performanceBoostMode.collectAsStateWithLifecycle()
    val availableRamMb by viewModel.availableRamMb.collectAsStateWithLifecycle()
    val foundItems by viewModel.foundItemsHistory.collectAsStateWithLifecycle()

    val profileUi by communityViewModel.profileState.collectAsStateWithLifecycle()
    val collectionsUi by communityViewModel.collectionsState.collectAsStateWithLifecycle()
    val refurbishShopsUi by communityViewModel.refurbishShopsState.collectAsStateWithLifecycle()
    val memberProfile = (profileUi as? UiState.Success)?.data
    val collections = (collectionsUi as? UiState.Success)?.data ?: emptyList()
    val refurbishShops = (refurbishShopsUi as? UiState.Success)?.data ?: CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS
    val activeScanMatch by communityViewModel.activeScanWishlistMatch.collectAsStateWithLifecycle()
    var broadcastScanNotes by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(scanResult?.itemName, scanResult?.estimatedThriftPrice) {
        val current = scanResult
        if (current != null) {
            communityViewModel.evaluateScannedItem(current)
        }
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    viewModel.scanBitmap(bitmap)
                } else {
                    viewModel.reportCaptureError("Unable to decode the selected photo.")
                }
            } catch (e: Exception) {
                Log.e("ScannerScreen", "Failed to load picked image", e)
                viewModel.reportCaptureError(e.localizedMessage ?: "Failed to load selected photo.")
            }
        }
    }

    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    DisposableEffect(Unit) {
        onDispose {
            captureExecutor.shutdown()
        }
    }

    var isCameraGranted by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var scannerMode by remember { mutableStateOf("CAMERA") }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableStateOf(CameraFlashMode.OFF) }
    var lightingFilter by remember { mutableStateOf(CameraLightingFilter.STANDARD) }
    var exposureBiasRatio by remember { mutableFloatStateOf(0f) }
    var exposureCapabilities by remember { mutableStateOf(CameraExposureCapabilities()) }
    var showExposurePanel by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }

    val shouldAnimateSweep = !performanceBoostMode && !showResultSheet && (scannerMode != "CAMERA" || isCameraGranted)
    val sweepPosition = if (shouldAnimateSweep) {
        val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
        val anim by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sweepAnim"
        )
        anim
    } else {
        0.5f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Main view content: Permission-gated CameraX PreviewView OR Virtual Rack background
        if (scannerMode == "CAMERA") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(RusticEbony)
            ) {
                // Skip full-screen hero bitmap overdraw once CameraX feed is live
                if (!isCameraGranted) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rustic_antique_hero),
                        contentDescription = "Rustic Antique Desk & Treasures",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alpha = 0.45f
                    )
                }

                CameraPermissionHandler(
                    modifier = Modifier.fillMaxSize(),
                    onFallbackAction = { scannerMode = "RACK" },
                    onPermissionStateChanged = { isCameraGranted = it }
                ) {
                    CameraPreviewView(
                        modifier = Modifier.fillMaxSize(),
                        lensFacing = lensFacing,
                        flashMode = flashMode,
                        lightingFilter = lightingFilter,
                        exposureBiasRatio = exposureBiasRatio,
                        scaleType = PreviewView.ScaleType.FILL_CENTER,
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE,
                        enableImageCapture = true,
                        enableAutoRadarAnalysis = scannerMode == "CAMERA" &&
                            isCameraGranted &&
                            autoRadarEnabled &&
                            !showResultSheet &&
                            !isScanning,
                        autoRadarIntervalMs = if (performanceBoostMode) 9000L else 4500L,
                        onAutoRadarFrameBuffer = { buffer ->
                            viewModel.onAutoRadarFrameReceived(buffer)
                        },
                        onImageCaptureReady = { imageCapture = it },
                        onHasFlashUnitChanged = { hasFlashUnit = it },
                        onExposureCapabilitiesChanged = { exposureCapabilities = it }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(RusticEbony, Color(0xFF1B140E))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_rustic_antique_hero),
                    contentDescription = "Rustic Antique Desk & Treasures",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = 0.55f
                )
            }
        }

        // Dark HUD Vignette (skip while permission card is displayed so its buttons remain crisp)
        if (scannerMode != "CAMERA" || isCameraGranted) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.70f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        }

        // Top Status & Mode Selection Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App Brand Badge + Quick Local Log Jump
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = RusticCharcoal.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(if (isScanning) AmberGold else AntiqueBrass)
                            )
                            Text(
                                text = if (isScanning) "APPRAISING..." else "LOUPE LIVE",
                                color = AntiqueParchmentText,
                                fontSize = 10.sp,
                                fontFamily = VintageTypewriterFontFamily
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SaddleLeatherDark.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, AntiqueBrass),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .clickable(onClick = onOpenLocalLog)
                            .testTag("btn_open_local_scan_log")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Open Local Scan Log",
                                tint = AntiqueBrass,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Log (${foundItems.size})",
                                color = AntiqueBrass,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    }
                }

                // Camera vs Rack Test
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = scannerMode == "CAMERA",
                        onClick = { scannerMode = "CAMERA" },
                        label = { Text("Camera", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RadarGreen,
                            selectedLabelColor = Color.Black
                        )
                    )

                    FilterChip(
                        selected = scannerMode == "RACK",
                        onClick = { scannerMode = "RACK" },
                        label = { Text("Rack Test", fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGold,
                            selectedLabelColor = Color.Black
                        )
                    )
                }
            }

            // Category Store Switcher: Walk Thrift Shop vs Walk Grocery Store
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (scannerCategoryMode == "THRIFT") RadarGreen else DarkSurface.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, if (scannerCategoryMode == "THRIFT") RadarGreen else DarkSurfaceBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.setScannerCategoryMode("THRIFT") }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🛍️ Thrift / Vintage",
                            color = if (scannerCategoryMode == "THRIFT") Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (scannerCategoryMode == "GROCERY") AmberGold else DarkSurface.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, if (scannerCategoryMode == "GROCERY") AmberGold else DarkSurfaceBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.setScannerCategoryMode("GROCERY") }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🛒 Grocery & Arbitrage",
                            color = if (scannerCategoryMode == "GROCERY") Color.Black else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Chameleon Background Coded Psychology Control + Phone Speed Boost Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ChameleonControlBar(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (performanceBoostMode) RadarGreen.copy(alpha = 0.2f) else RusticCharcoal.copy(alpha = 0.90f),
                    border = BorderStroke(
                        1.dp,
                        if (performanceBoostMode) RadarGreen else RusticPewter
                    ),
                    modifier = Modifier
                        .clickable { viewModel.togglePerformanceBoost() }
                        .testTag("btn_perf_boost_toggle")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (performanceBoostMode) "⚡ LITE ON" else "⚡ BOOST",
                            color = if (performanceBoostMode) RadarGreen else AmberGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${availableRamMb}MB",
                            color = WarmParchmentGrey,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            if (scannerMode == "CAMERA" && isCameraGranted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active Lighting & Flash Mode Status Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RusticCharcoal.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, lightingFilter.accentColor.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(lightingFilter.accentColor)
                            )
                            val flashStatusLabel = when {
                                flashMode == CameraFlashMode.TORCH && !hasFlashUnit -> "FILL LIGHT"
                                else -> flashMode.label.uppercase()
                            }
                            Text(
                                text = "${lightingFilter.shortBadge} • $flashStatusLabel",
                                color = AntiqueParchmentText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Flash / Torch / Software Fill-Light Mode Cycler
                        Surface(
                            shape = CircleShape,
                            color = RusticCharcoal.copy(alpha = 0.88f),
                            border = BorderStroke(
                                1.dp,
                                if (flashMode != CameraFlashMode.OFF) AmberGold else RusticPewter
                            )
                        ) {
                            IconButton(
                                onClick = {
                                    flashMode = if (hasFlashUnit) {
                                        flashMode.next()
                                    } else {
                                        if (flashMode == CameraFlashMode.TORCH) CameraFlashMode.OFF else CameraFlashMode.TORCH
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_cycle_flash_mode")
                            ) {
                                val flashIcon = when (flashMode) {
                                    CameraFlashMode.OFF -> Icons.Default.FlashOff
                                    CameraFlashMode.AUTO -> Icons.Default.FlashAuto
                                    CameraFlashMode.ON -> Icons.Default.FlashOn
                                    CameraFlashMode.TORCH -> Icons.Default.Highlight
                                }
                                Icon(
                                    imageVector = flashIcon,
                                    contentDescription = "Cycle Flash Mode (${flashMode.label})",
                                    tint = if (flashMode != CameraFlashMode.OFF) AmberGold else AntiqueParchmentText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Lighting / Exposure EV Slider Toggle
                        Surface(
                            shape = CircleShape,
                            color = RusticCharcoal.copy(alpha = 0.88f),
                            border = BorderStroke(
                                1.dp,
                                if (showExposurePanel || kotlin.math.abs(exposureBiasRatio) > 0.05f) {
                                    lightingFilter.accentColor
                                } else {
                                    RusticPewter
                                }
                            )
                        ) {
                            IconButton(
                                onClick = { showExposurePanel = !showExposurePanel },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_toggle_exposure_panel")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BrightnessMedium,
                                    contentDescription = "Adjust Exposure and Lighting",
                                    tint = if (showExposurePanel) lightingFilter.accentColor else AntiqueParchmentText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Switch Front/Back Camera Lens
                        Surface(
                            shape = CircleShape,
                            color = RusticCharcoal.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, RusticPewter)
                        ) {
                            IconButton(
                                onClick = {
                                    flashMode = CameraFlashMode.OFF
                                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                        CameraSelector.LENS_FACING_FRONT
                                    } else {
                                        CameraSelector.LENS_FACING_BACK
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_switch_camera_lens")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cameraswitch,
                                    contentDescription = "Switch Camera Lens",
                                    tint = AntiqueParchmentText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Optical Lighting & Night Vision Filter Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CameraLightingFilter.entries) { filter ->
                        val isSelected = lightingFilter == filter
                        val chipIcon = when (filter) {
                            CameraLightingFilter.NIGHT_VISION -> Icons.Default.NightsStay
                            CameraLightingFilter.DAYLIGHT_BOOST,
                            CameraLightingFilter.LOW_LIGHT_AMBER -> Icons.Default.BrightnessMedium
                            CameraLightingFilter.UV_INSPECT,
                            CameraLightingFilter.STANDARD -> Icons.Default.AutoAwesome
                        }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                lightingFilter = filter
                                exposureBiasRatio = filter.defaultExposureRatio
                            },
                            label = {
                                Text(
                                    text = filter.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = chipIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RusticCharcoal.copy(alpha = 0.84f),
                                labelColor = WarmParchmentGrey,
                                iconColor = filter.accentColor,
                                selectedContainerColor = filter.accentColor,
                                selectedLabelColor = RusticEbony,
                                selectedLeadingIconColor = RusticEbony
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = RusticPewter,
                                selectedBorderColor = filter.accentColor
                            ),
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }

                // Collapsible Exposure Compensation / Lighting Gain Slider
                AnimatedVisibility(
                    visible = showExposurePanel,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RusticCharcoal.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, lightingFilter.accentColor.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val evText = if (exposureCapabilities.isSupported && exposureCapabilities.stepEv > 0f) {
                                    String.format("%+.1f EV", exposureCapabilities.currentIndex * exposureCapabilities.stepEv)
                                } else {
                                    String.format("%+d%% GAIN", (exposureBiasRatio * 100f).toInt())
                                }
                                Text(
                                    text = "LIGHTING EXPOSURE ($evText)",
                                    color = lightingFilter.accentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SaddleLeatherDark,
                                    border = BorderStroke(1.dp, RusticPewter),
                                    modifier = Modifier
                                        .clickable {
                                            lightingFilter = CameraLightingFilter.STANDARD
                                            exposureBiasRatio = 0f
                                        }
                                        .testTag("btn_reset_exposure")
                                ) {
                                    Text(
                                        text = "Reset",
                                        color = AntiqueParchmentText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Slider(
                                value = exposureBiasRatio,
                                onValueChange = { exposureBiasRatio = it },
                                valueRange = -1f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = lightingFilter.accentColor,
                                    activeTrackColor = lightingFilter.accentColor,
                                    inactiveTrackColor = RusticPewter
                                ),
                                modifier = Modifier.testTag("slider_camera_exposure")
                            )
                        }
                    }
                }
            }
        }

        // Center HUD Target Reticle (hidden when camera permission prompt card is displayed)
        if (scannerMode != "CAMERA" || isCameraGranted) {
            val reticleAccent = if (scannerMode == "CAMERA") {
                lightingFilter.accentColor
            } else if (scannerCategoryMode == "GROCERY") {
                AmberGold
            } else {
                RadarGreen
            }
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(280.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            BorderStroke(1.2.dp, reticleAccent.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(4.dp)
                        .border(
                            BorderStroke(0.6.dp, AntiqueBrass.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(6.dp)
                        )
                )

                // Scanning Laser Line (graphicsLayer avoids layout pass on every frame)
                val reticleTravelPx = with(LocalDensity.current) { 276.dp.toPx() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .graphicsLayer {
                            translationY = sweepPosition * reticleTravelPx
                        }
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    reticleAccent,
                                    Color.White,
                                    reticleAccent,
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Reticle center crosshair
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.Center)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.Center)
                            .background(reticleAccent.copy(alpha = 0.6f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(1.dp)
                            .align(Alignment.Center)
                            .background(reticleAccent.copy(alpha = 0.6f))
                    )
                }

                HudCornerBracket(Modifier.align(Alignment.TopStart))
                HudCornerBracket(Modifier.align(Alignment.TopEnd).rotate(90f))
                HudCornerBracket(Modifier.align(Alignment.BottomEnd).rotate(180f))
                HudCornerBracket(Modifier.align(Alignment.BottomStart).rotate(270f))

                // AI Status label inside target
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = reticleAccent, modifier = Modifier.size(12.dp))
                        Text(
                            text = when {
                                scannerMode == "CAMERA" && lightingFilter == CameraLightingFilter.NIGHT_VISION ->
                                    "NIGHT VISION AMPLIFICATION"
                                scannerCategoryMode == "GROCERY" -> "CLEARANCE & BARCODE RADAR"
                                else -> "TARGET ITEM / TAG / SLEEVE"
                            },
                            color = reticleAccent,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Bottom Controls: Live Overlays + Rack Simulator + Scan Trigger
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (scannerMode == "CAMERA" && isCameraGranted) {
                if (stagedPrimaryBuffer != null) {
                    StagedTagShotBanner(
                        stagedBitmap = stagedPrimaryBitmap,
                        onClear = { viewModel.clearStagedBuffer() }
                    )
                }

                if (autoRadarEnabled && analysisUiState !is ScannerAnalysisUiState.Analyzing) {
                    AutoRadarValuePill(
                        preview = autoRadarPreview,
                        isAnalyzing = isAutoRadarAnalyzing,
                        errorMessage = autoRadarError,
                        onAppraiseClick = { viewModel.promoteAutoRadarToFullAppraisal() }
                    )
                }
            }

            val currentAnalysisState = analysisUiState
            if (currentAnalysisState is ScannerAnalysisUiState.Analyzing) {
                AnalyzingBufferBanner(message = currentAnalysisState.message)
            } else if (currentAnalysisState is ScannerAnalysisUiState.Error) {
                AnalysisErrorCard(
                    message = currentAnalysisState.message,
                    canRetry = currentAnalysisState.canRetry,
                    onRetry = { viewModel.retryLastBufferAnalysis() },
                    onDismiss = { viewModel.dismissAnalysisError() }
                )
            }

            // Interactive Rack Simulator (hidden when permission card is open so card stays centered)
            if (scannerMode != "CAMERA" || isCameraGranted) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (scannerCategoryMode == "GROCERY") "GROCERY & CLEARANCE AISLE FINDS" else "VINTAGE RACK SIMULATOR (TAP TO SCAN)",
                            color = GrayText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Tap to Scan",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val filteredSamples = viewModel.sampleRackItems.filter {
                        if (scannerCategoryMode == "GROCERY") it.storeType == "Grocery" else it.storeType == "Thrift"
                    }

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredSamples) { sample ->
                            RackItemCard(
                                sample = sample,
                                onClick = { viewModel.scanSampleItem(sample) }
                            )
                        }
                    }
                }
            }

            // Bottom Scan Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Upload Photo
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(50.dp)
                        .background(DarkSurfaceVariant, CircleShape)
                        .border(1.dp, DarkSurfaceBorder, CircleShape)
                        .testTag("btn_pick_photo")
                ) {
                    Icon(Icons.Default.Collections, contentDescription = "Pick Photo", tint = Color.White)
                }

                // Multi-Shot "+ Tag Shot" Buffer Stager (Item + Tag/Hallmark)
                if (scannerMode == "CAMERA" && isCameraGranted) {
                    IconButton(
                        onClick = {
                            val activeCapture = imageCapture
                            if (activeCapture != null && !isScanning) {
                                activeCapture.takePicture(
                                    captureExecutor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            val capturedBuffer = try {
                                                CapturedImageBuffer.fromImageProxy(
                                                    image,
                                                    role = BufferCaptureRole.PRIMARY_ITEM
                                                )
                                            } finally {
                                                image.close()
                                            }
                                            ContextCompat.getMainExecutor(context).execute {
                                                if (capturedBuffer != null) {
                                                    viewModel.stagePrimaryBufferForTagShot(capturedBuffer)
                                                } else {
                                                    viewModel.reportCaptureError("Unable to stage primary item buffer.")
                                                }
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            Log.e("ScannerScreen", "Stage shot failed: ${exception.message}")
                                            ContextCompat.getMainExecutor(context).execute {
                                                viewModel.reportCaptureError(
                                                    exception.localizedMessage ?: "Failed to stage primary item shot."
                                                )
                                            }
                                        }
                                    }
                                )
                            } else if (activeCapture == null) {
                                viewModel.reportCaptureError("Camera capture is still initializing.")
                            }
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .background(
                                if (stagedPrimaryBuffer != null) AntiqueBrass.copy(alpha = 0.24f) else DarkSurfaceVariant,
                                CircleShape
                            )
                            .border(
                                1.dp,
                                if (stagedPrimaryBuffer != null) AntiqueBrass else DarkSurfaceBorder,
                                CircleShape
                            )
                            .testTag("btn_stage_tag_shot")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = "Capture item first, then tag or hallmark",
                            tint = if (stagedPrimaryBuffer != null) AntiqueBrass else Color.White
                        )
                    }
                }

                // PRIMARY GRIP SCAN BUTTON
                Box(contentAlignment = Alignment.Center) {
                    if (isScanning) {
                        CircularProgressIndicator(
                            color = RadarGreen,
                            modifier = Modifier.size(76.dp),
                            strokeWidth = 3.dp
                        )
                    }

                    Button(
                        onClick = {
                            if (isScanning) return@Button
                            if (scannerMode == "CAMERA" && isCameraGranted && imageCapture != null) {
                                imageCapture?.takePicture(
                                    captureExecutor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(image: ImageProxy) {
                                            val role = if (stagedPrimaryBuffer != null) {
                                                BufferCaptureRole.TAG_OR_HALLMARK
                                            } else {
                                                BufferCaptureRole.PRIMARY_ITEM
                                            }
                                            val capturedBuffer = try {
                                                CapturedImageBuffer.fromImageProxy(image, role = role)
                                            } finally {
                                                image.close()
                                            }
                                            ContextCompat.getMainExecutor(context).execute {
                                                if (capturedBuffer != null) {
                                                    val staged = stagedPrimaryBuffer
                                                    if (staged != null) {
                                                        viewModel.analyzeCapturedBuffer(
                                                            primaryBuffer = staged,
                                                            secondaryTagBuffer = capturedBuffer
                                                        )
                                                    } else {
                                                        viewModel.analyzeCapturedBuffer(primaryBuffer = capturedBuffer)
                                                    }
                                                } else {
                                                    viewModel.reportCaptureError("Unable to extract image buffer from camera capture.")
                                                }
                                            }
                                        }

                                        override fun onError(exception: ImageCaptureException) {
                                            Log.e("ScannerScreen", "Capture failed: ${exception.message}")
                                            ContextCompat.getMainExecutor(context).execute {
                                                viewModel.reportCaptureError(
                                                    exception.localizedMessage ?: "Camera frame capture failed. Please retry."
                                                )
                                            }
                                        }
                                    }
                                )
                            } else {
                                val filtered = viewModel.sampleRackItems.filter {
                                    if (scannerCategoryMode == "GROCERY") it.storeType == "Grocery" else it.storeType == "Thrift"
                                }
                                viewModel.scanSampleItem(filtered.random())
                            }
                        },
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("btn_capture_scan"),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isScanning) DarkSurfaceVariant else RadarGreen
                        ),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            Icons.Default.Bolt,
                            contentDescription = "Grip Scan",
                            tint = if (isScanning) RadarGreen else Color.Black,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                // Auto Radar Toggle
                IconButton(
                    onClick = { viewModel.toggleAutoRadar() },
                    modifier = Modifier
                        .size(50.dp)
                        .background(
                            if (autoRadarEnabled) RadarGreen.copy(alpha = 0.2f) else DarkSurfaceVariant,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (autoRadarEnabled) RadarGreen else DarkSurfaceBorder,
                            CircleShape
                        )
                        .testTag("btn_toggle_auto_radar")
                ) {
                    Icon(Icons.Default.Radar, contentDescription = "Auto Radar", tint = if (autoRadarEnabled) RadarGreen else Color.White)
                }
            }
        }

        // Full Appraisal Bottom Sheet
        if (showResultSheet && scanResult != null) {
            val currentScanResult = scanResult!!
            val sheetWishlistMatch = activeScanMatch?.takeIf { it.itemName == currentScanResult.itemName }
            val priceDropAlertsUi by communityViewModel.priceDropAlertsState.collectAsStateWithLifecycle()
            val alreadyArmedPriceDrop = (priceDropAlertsUi as? UiState.Success)?.data.orEmpty().any {
                it.itemName.equals(currentScanResult.itemName, ignoreCase = true) && it.enabled
            }
            GripResultBottomSheet(
                result = currentScanResult,
                capturedBitmap = capturedBitmap,
                wishlistMatch = sheetWishlistMatch,
                collections = collections,
                refurbishShops = refurbishShops,
                hasExistingPriceDropAlert = alreadyArmedPriceDrop,
                onDismiss = { viewModel.dismissResultSheet() },
                onAskingPriceChanged = { newAsk -> viewModel.updateStickerAskingPrice(newAsk) },
                onStash = { notes -> viewModel.stashCurrentResult(notes) },
                onAlertArea = { notes ->
                    broadcastScanNotes = notes
                },
                onArmPriceDropAlert = { thresholdPrice ->
                    communityViewModel.armPriceDropAlertFromScan(currentScanResult, thresholdPrice)
                },
                onSaveWishlistTags = { tags ->
                    communityViewModel.addWishlistRule(
                        keyword = tags.firstOrNull() ?: currentScanResult.brand.ifBlank { currentScanResult.itemName },
                        category = currentScanResult.category,
                        maxPrice = currentScanResult.estimatedThriftPrice.coerceAtLeast(25.0),
                        preferredFulfillment = "ANY",
                        tags = tags
                    )
                },
                onPreviewCollectionMatch = { match ->
                    onPreviewCollectionMatch(match)
                },
                onPinToCollection = { col, slot ->
                    communityViewModel.pinPieceToCollection(
                        collection = col,
                        piece = CollectionOwnedPiece(
                            slotLabel = slot,
                            title = currentScanResult.itemName,
                            imageUrl = foundItems.firstOrNull { it.name == currentScanResult.itemName }?.imageUrl ?: "",
                            sourceType = "SCAN_LOG",
                            sourceId = foundItems.firstOrNull { it.name == currentScanResult.itemName }?.id?.toString() ?: "",
                            estimatedValue = currentScanResult.estimatedMarketPrice,
                            buyCost = currentScanResult.estimatedThriftPrice
                        )
                    )
                },
                onOpenRefurbishGuild = {
                    viewModel.dismissResultSheet()
                    onOpenRefurbishGuild()
                },
                onInitiateEscrow = { name, price, damageNotes ->
                    viewModel.initiateEscrowForItem(name, price, damageNotes = damageNotes)
                    onNavigateToVault()
                }
            )
        }

        val currentScan = scanResult
        if (broadcastScanNotes != null && currentScan != null) {
            BroadcastAlertDialog(
                initialItemName = currentScan.itemName,
                initialBrand = currentScan.brand,
                initialCategory = currentScan.category,
                initialEstimatedPrice = currentScan.estimatedMarketPrice,
                initialRarityScore = currentScan.rarityScore.toDouble(),
                initialDamageNotes = broadcastScanNotes ?: "",
                memberCodeId = communityViewModel.currentMemberCodeId(),
                defaultPrivacy = LocationPrivacyChoice.fromWire(memberProfile?.locationPrivacyMode),
                defaultZone = memberProfile?.preferredZone ?: "Northside Thrift District",
                onDismiss = { broadcastScanNotes = null },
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
                    broadcastScanNotes = null
                }
            )
        }
    }
}

@Composable
fun RackItemCard(
    sample: SampleRackItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(142.dp)
            .height(95.dp),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = RusticObsidian.copy(alpha = 0.96f)),
        border = BorderStroke(1.2.dp, AntiqueBrass.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = SaddleLeather.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = sample.previewPriceTag,
                        color = AntiqueBrass,
                        fontSize = 11.sp,
                        fontFamily = VintageTypewriterFontFamily,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${sample.scanResult.gripScore}pt",
                    color = if (sample.scanResult.gripScore >= 80) AntiqueBrass else WeatheredStone,
                    fontSize = 11.sp,
                    fontFamily = VintageTypewriterFontFamily
                )
            }

            Text(
                text = sample.title,
                color = AntiqueParchmentText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = VintageBookSerifFontFamily,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = sample.category, color = WarmParchmentGrey, fontSize = 9.sp)
                Text(text = "⚡${sample.scanResult.localBuyersNearCount} buyers", color = AntiqueBrass, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GripResultBottomSheet(
    result: ThriftScanResult,
    capturedBitmap: Bitmap?,
    wishlistMatch: ScanWishlistMatch? = null,
    collections: List<CollectorCollection> = emptyList(),
    refurbishShops: List<RefurbishShopListing> = emptyList(),
    hasExistingPriceDropAlert: Boolean = false,
    onDismiss: () -> Unit,
    onAskingPriceChanged: (Double) -> Unit = {},
    onStash: (String) -> Unit,
    onAlertArea: (String) -> Unit = {},
    onArmPriceDropAlert: ((Double) -> Unit)? = null,
    onSaveWishlistTags: ((List<String>) -> Unit)? = null,
    onPreviewCollectionMatch: ((CollectionScanMatch) -> Unit)? = null,
    onPinToCollection: ((CollectorCollection, String) -> Unit)? = null,
    onOpenRefurbishGuild: (() -> Unit)? = null,
    onInitiateEscrow: ((String, Double, String) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var liveDamageNotes by remember { mutableStateOf("") }
    var wishlistTagsSaved by remember(result.itemName) { mutableStateOf(false) }
    var showPinCollectionDialog by remember { mutableStateOf(false) }
    var stickerInputText by remember(result.itemName) {
        mutableStateOf(String.format("%.2f", result.estimatedThriftPrice))
    }
    val collectionMatch = remember(result.itemName, result.brand, result.category, collections) {
        CollectionMatcherEngine.matchScanToCollections(
            scan = result,
            collections = collections,
            scanKey = "sheet_${result.itemName.hashCode()}"
        )
    }
    val recommendedRefurbishShop = remember(refurbishShops, result.itemName, result.category, liveDamageNotes) {
        CollectionMatcherEngine.recommendRefurbishShops(
            shops = refurbishShops,
            itemName = result.itemName,
            category = result.category,
            damageNotes = liveDamageNotes
        ).firstOrNull()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RusticObsidian,
        contentColor = AntiqueParchmentText
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Antique Curio Header Illustration Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, RusticPewter)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vintage_curio),
                        contentDescription = "Antique Curio Relics",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, RusticEbony.copy(alpha = 0.88f))
                                )
                            )
                    )
                    Text(
                        text = "Official Appraisal Record",
                        fontFamily = OldPenmanshipFontFamily,
                        fontSize = 28.sp,
                        color = AntiqueBrass,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(10.dp)
                    )
                }
            }

            // Header: Verdict Banner & Grip Score Gauge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = result.verdict,
                        color = when {
                            result.gripScore >= 85 -> AntiqueBrass
                            result.gripScore >= 70 -> AmberGold
                            else -> AlertRed
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                    Text(
                        text = "${result.brand} • ${result.storeType}",
                        color = WarmParchmentGrey,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(
                        2.dp,
                        when {
                            result.gripScore >= 85 -> AntiqueBrass
                            result.gripScore >= 70 -> AmberGold
                            else -> AlertRed
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${result.gripScore}",
                            color = AntiqueBrass,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                        Text(
                            text = "APPRAISAL",
                            color = WarmParchmentGrey,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }
            }

            // Title in Old Penmanship Letters
            Text(
                text = result.itemName,
                color = AntiqueParchmentText,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = OldPenmanshipFontFamily,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Authenticity & Rarity Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(14.dp))
                        Text(result.authenticityRating, color = AntiqueBrass, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = RusticCharcoal,
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                        Text("Rarity: ${result.rarityTier}", color = AmberGold, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Confidence + Captured Frame Preview Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (capturedBitmap != null && !capturedBitmap.isRecycled) {
                    Image(
                        bitmap = capturedBitmap.asImageBitmap(),
                        contentDescription = "Captured appraisal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, AntiqueBrass.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = RusticCharcoal,
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Confidence: ${result.confidenceLevel}",
                        color = AntiqueParchmentText,
                        fontSize = 11.sp,
                        fontFamily = VintageTypewriterFontFamily,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SaddleLeatherDark,
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "✓ Logged Offline",
                        color = AntiqueBrass,
                        fontSize = 10.sp,
                        fontFamily = VintageTypewriterFontFamily,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Financial Breakdown Card (Range + Editable Sticker Asking Price + Live Profit / ROI)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = RusticCharcoal),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RusticPewter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("STORE PRICE", color = WarmParchmentGrey, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                            Text(
                                text = "$${String.format("%.2f", result.estimatedThriftPrice)}",
                                color = AntiqueParchmentText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }

                        Icon(
                            Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = null,
                            tint = AntiqueBrass,
                            modifier = Modifier.size(24.dp)
                        )

                        Column {
                            Text("FAIR MARKET", color = WarmParchmentGrey, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                            Text(
                                text = "$${String.format("%.2f", result.estimatedMarketPrice)}",
                                color = AntiqueBrass,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (result.estimatedProfit > 0) AntiqueBrass else AlertRed
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (result.estimatedProfit > 0) "+$${String.format("%.0f", result.estimatedProfit)}" else "$0",
                                    color = RusticEbony,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = AntiqueSerifFontFamily
                                )
                                Text(
                                    text = "NET • ${result.roiPercent.toInt()}% ROI",
                                    color = RusticEbony.copy(alpha = 0.85f),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = AntiqueSerifFontFamily
                                )
                            }
                        }
                    }

                    // Low / Fair / High Estimated Range Strip
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = RusticObsidian,
                        border = BorderStroke(1.dp, SaddleLeatherDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Low: $${String.format("%.0f", result.estimatedValueLow)}",
                                color = WarmParchmentGrey,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Fair: $${String.format("%.0f", result.estimatedMarketPrice)}",
                                color = AntiqueBrass,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "High: $${String.format("%.0f", result.estimatedValueHigh)}",
                                color = RadarGreen,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Interactive Store Tag / Asking Price Override
                    OutlinedTextField(
                        value = stickerInputText,
                        onValueChange = { raw ->
                            val filtered = raw.filter { it.isDigit() || it == '.' }
                            stickerInputText = filtered
                            filtered.toDoubleOrNull()?.let { parsed ->
                                onAskingPriceChanged(parsed)
                            }
                        },
                        label = {
                            Text(
                                text = "Sticker / Asking Price ($ USD) — edit for live ROI",
                                fontSize = 11.sp,
                                color = WarmParchmentGrey
                            )
                        },
                        prefix = { Text("$", color = AntiqueBrass, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_sticker_asking_price"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueBrass,
                            unfocusedBorderColor = SaddleLeatherDark,
                            focusedTextColor = AntiqueParchmentText,
                            unfocusedTextColor = AntiqueParchmentText
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PublicCompsComparisonCard(result = result)

            Spacer(modifier = Modifier.height(12.dp))

            TrendCatalystOutlookCard(result = result)

            Spacer(modifier = Modifier.height(12.dp))

            PartnerSalesConnectorsCard(result = result)

            if (onArmPriceDropAlert != null) {
                Spacer(modifier = Modifier.height(12.dp))
                PriceDropAlertSetupCard(
                    itemName = result.itemName,
                    currentMarketValue = result.estimatedMarketPrice,
                    alreadyArmed = hasExistingPriceDropAlert,
                    onArmAlert = onArmPriceDropAlert
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (wishlistMatch != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("card_scan_wishlist_match"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2A1A)),
                    border = BorderStroke(1.5.dp, RadarGreen),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = RadarGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "WISHLIST PREFERENCE MATCH",
                                    color = RadarGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = AntiqueSerifFontFamily
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RadarGreen.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, RadarGreen)
                            ) {
                                Text(
                                    text = "${wishlistMatch.matchScore}% FIT",
                                    color = RadarGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Matched tags: ${wishlistMatch.matchedTags.joinToString(" • ")}",
                            color = AntiqueParchmentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        wishlistMatch.matchReasons.forEach { reason ->
                            Text(
                                text = "• $reason",
                                color = WarmParchmentGrey,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }

            if (collectionMatch != null && onPreviewCollectionMatch != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("card_scan_collection_match"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1C12)),
                    border = BorderStroke(1.5.dp, AntiqueBrass),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (collectionMatch.willCompleteSet) {
                                "COMPLETES COLLECTION SET! (${collectionMatch.matchScore}% FIT)"
                            } else {
                                "ASSISTS COLLECTION SET (${collectionMatch.matchScore}% FIT)"
                            },
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                        Text(
                            text = "${collectionMatch.collection.collectionName} -> ${collectionMatch.matchedSlotLabel}",
                            color = AntiqueParchmentText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Complete Set Est: $${String.format("%.0f", collectionMatch.estimatedCompleteSetValueAfterAdd)} (+$${String.format("%.0f", collectionMatch.estimatedUpliftDollars)} Set Boost)",
                            color = AntiqueBrass,
                            fontSize = 11.sp
                        )
                        Button(
                            onClick = { onPreviewCollectionMatch(collectionMatch) },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_sheet_open_collection_studio")
                        ) {
                            Icon(Icons.Default.Collections, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Preview With My Pieces & AI Showcase",
                                color = RusticEbony,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // LOCAL BUYER INSTANT MATCH BANNER
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SaddleLeatherDark.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Handshake, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                            Text("LOCAL BUYER DEMAND READY", color = AntiqueBrass, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                        }
                        Text(
                            text = "${result.localBuyersNearCount} verified collectors want this!",
                            color = AntiqueParchmentText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "Top cash offer: $${result.localTopCashOffer.toInt()} for pickup",
                            color = AmberGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Serif
                        )
                    }

                    Button(
                        onClick = { onStash("Sell to local buyer for $${result.localTopCashOffer.toInt()}") },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Connect 🤝", color = RusticEbony, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, fontFamily = AntiqueSerifFontFamily)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Reason / Verdict explanation
            Text(
                text = result.verdictReason,
                color = Color(0xFFD1D5DB),
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Key Value Details
            Text(
                text = "AUTHENTICITY & VALUE SIGNALS",
                color = AntiqueBrass,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AntiqueSerifFontFamily,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                result.keyDetails.forEach { detail ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                        Text(text = detail, color = AntiqueParchmentText, fontSize = 13.sp, fontFamily = FontFamily.Serif)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pre-Existing Damage Scrutiny Box (Transport Insurance Baseline)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = RusticCharcoal,
                border = BorderStroke(1.dp, SaddleLeatherDark)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = AntiqueBrass,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "PRE-EXISTING DAMAGE NOTES (INSURANCE BASELINE)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = AntiqueBrass
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = liveDamageNotes,
                        onValueChange = { liveDamageNotes = it },
                        placeholder = {
                            Text(
                                "Describe existing flaws, fading, patina, chips, or micro-tears...",
                                fontSize = 11.sp,
                                color = WarmParchmentGrey
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_scan_damage_notes"),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiqueBrass,
                            unfocusedBorderColor = SaddleLeatherDark,
                            focusedTextColor = AntiqueParchmentText,
                            unfocusedTextColor = AntiqueParchmentText
                        )
                    )
                }
            }

            if (recommendedRefurbishShop != null && onOpenRefurbishGuild != null) {
                Spacer(modifier = Modifier.height(10.dp))
                ContextualRefurbishCalloutCard(
                    shop = recommendedRefurbishShop,
                    hasDamageNotes = liveDamageNotes.isNotBlank(),
                    onOpenPartnerGuild = onOpenRefurbishGuild
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Text("PASS 🛑", color = WarmParchmentGrey, fontWeight = FontWeight.Bold, fontFamily = AntiqueSerifFontFamily)
                }

                Button(
                    onClick = { onStash(liveDamageNotes) },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("btn_secure_in_ledger"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueBrass)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = RusticEbony, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SECURE IN LEDGER", color = RusticEbony, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = AntiqueSerifFontFamily)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { onAlertArea(liveDamageNotes) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_scan_alert_area"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SaddleLeather)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ALERT AREA MEMBERS / LIST FOR SALE",
                    color = AntiqueParchmentText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    onInitiateEscrow?.invoke(result.itemName, result.estimatedMarketPrice, liveDamageNotes)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_scan_legal_escrow"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AntiqueBrass),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AntiqueBrass)
            ) {
                Icon(Icons.Default.Gavel, contentDescription = null, tint = AntiqueBrass, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LEGAL APPRAISAL & BLIND ESCROW",
                    color = AntiqueBrass,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = AntiqueSerifFontFamily
                )
            }

            if (onSaveWishlistTags != null) {
                Spacer(modifier = Modifier.height(10.dp))

                val suggestedTags = remember(result.itemName, result.brand, result.era) {
                    (listOf(result.brand, result.era) + result.itemName.split(" "))
                        .map { it.trim().replace(Regex("[^a-zA-Z0-9\\-]"), "") }
                        .filter { it.length >= 3 }
                        .distinct()
                        .take(4)
                }

                OutlinedButton(
                    onClick = {
                        if (!wishlistTagsSaved && suggestedTags.isNotEmpty()) {
                            onSaveWishlistTags(suggestedTags)
                            wishlistTagsSaved = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_add_scan_to_wishlist"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (wishlistTagsSaved) RadarGreen else RusticPewter
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (wishlistTagsSaved) RadarGreen else AntiqueParchmentText
                    )
                ) {
                    Icon(
                        imageVector = if (wishlistTagsSaved) Icons.Default.Check else Icons.Default.LocalOffer,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (wishlistTagsSaved) {
                            "WATCHING TAGS: ${suggestedTags.joinToString(", ")}"
                        } else {
                            "+ WATCH TAGS (${suggestedTags.joinToString(", ")})"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = AntiqueSerifFontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (collections.isNotEmpty() && onPinToCollection != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showPinCollectionDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_pin_scan_to_collection"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AntiqueBrass)
                ) {
                    Icon(Icons.Default.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PIN SCAN TO NAMED COLLECTION",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        fontFamily = AntiqueSerifFontFamily
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPinCollectionDialog && onPinToCollection != null) {
        PinToCollectionDialog(
            itemTitle = result.itemName,
            collections = collections,
            onDismiss = { showPinCollectionDialog = false },
            onSelectSlot = { col, slot ->
                onPinToCollection(col, slot)
                showPinCollectionDialog = false
            }
        )
    }
}

@Composable
fun HudCornerBracket(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .padding(2.dp)
    ) {
        Box(
            modifier = Modifier
                .width(16.dp)
                .height(3.dp)
                .background(RadarGreen)
        )
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .background(RadarGreen)
        )
    }
}
