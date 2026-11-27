package com.example.ui.components

import android.annotation.SuppressLint
import android.util.Size
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.core.UseCase
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.api.CapturedImageBuffer
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.RadarGreen
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.WarmParchmentGrey
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt

enum class CameraFlashMode(val label: String) {
    OFF("Flash Off"),
    AUTO("Flash Auto"),
    ON("Flash On"),
    TORCH("Torch Beam");

    fun next(): CameraFlashMode = entries[(ordinal + 1) % entries.size]

    fun toImageCaptureFlashMode(): Int = when (this) {
        OFF -> ImageCapture.FLASH_MODE_OFF
        AUTO -> ImageCapture.FLASH_MODE_AUTO
        ON, TORCH -> ImageCapture.FLASH_MODE_ON
    }
}

enum class CameraLightingFilter(
    val label: String,
    val shortBadge: String,
    val defaultExposureRatio: Float,
    val enableLowLightBoost: Boolean,
    val accentColor: Color
) {
    STANDARD(
        label = "Natural",
        shortBadge = "NATURAL",
        defaultExposureRatio = 0.0f,
        enableLowLightBoost = false,
        accentColor = Color(0xFFD4AF37)
    ),
    DAYLIGHT_BOOST(
        label = "Bright Booth",
        shortBadge = "BRIGHT +EV",
        defaultExposureRatio = 0.55f,
        enableLowLightBoost = false,
        accentColor = Color(0xFFFFF3D1)
    ),
    NIGHT_VISION(
        label = "Night Vision",
        shortBadge = "NVG ACTIVE",
        defaultExposureRatio = 0.85f,
        enableLowLightBoost = true,
        accentColor = Color(0xFF00E676)
    ),
    LOW_LIGHT_AMBER(
        label = "Amber Attic",
        shortBadge = "ATTIC GAIN",
        defaultExposureRatio = 0.65f,
        enableLowLightBoost = true,
        accentColor = Color(0xFFFFB300)
    ),
    UV_INSPECT(
        label = "Tag UV",
        shortBadge = "TAG UV",
        defaultExposureRatio = 0.25f,
        enableLowLightBoost = false,
        accentColor = Color(0xFF40C4FF)
    )
}

data class CameraExposureCapabilities(
    val isSupported: Boolean = false,
    val minIndex: Int = 0,
    val maxIndex: Int = 0,
    val currentIndex: Int = 0,
    val stepEv: Float = 0f,
    val lowLightBoostSupported: Boolean = false
)

/**
 * Reusable CameraX [PreviewView] composable with lifecycle-aware binding, [ImageCapture] flash modes,
 * continuous torch / software fill-light, hardware Exposure Compensation & Low-Light Boost,
 * Night Vision / optical lighting filters, throttled [ImageAnalysis] Auto-Radar buffer streaming,
 * lens switching, and tap-to-focus metering.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    flashMode: CameraFlashMode = CameraFlashMode.OFF,
    lightingFilter: CameraLightingFilter = CameraLightingFilter.STANDARD,
    exposureBiasRatio: Float = lightingFilter.defaultExposureRatio,
    scaleType: PreviewView.ScaleType = PreviewView.ScaleType.FILL_CENTER,
    implementationMode: PreviewView.ImplementationMode = PreviewView.ImplementationMode.COMPATIBLE,
    enableImageCapture: Boolean = true,
    enableAutoRadarAnalysis: Boolean = false,
    autoRadarIntervalMs: Long = 4500L,
    onAutoRadarFrameBuffer: (CapturedImageBuffer) -> Unit = {},
    onImageCaptureReady: (ImageCapture?) -> Unit = {},
    onHasFlashUnitChanged: (Boolean) -> Unit = {},
    onExposureCapabilitiesChanged: (CameraExposureCapabilities) -> Unit = {},
    onCameraError: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    val currentOnImageCaptureReady by rememberUpdatedState(onImageCaptureReady)
    val currentOnHasFlashUnitChanged by rememberUpdatedState(onHasFlashUnitChanged)
    val currentOnExposureCapabilitiesChanged by rememberUpdatedState(onExposureCapabilitiesChanged)
    val currentOnAutoRadarFrameBuffer by rememberUpdatedState(onAutoRadarFrameBuffer)
    val currentOnCameraError by rememberUpdatedState(onCameraError)

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val lastAnalysisTimestampMs = remember { AtomicLong(0L) }

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var boundImageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var hasHardwareFlash by remember { mutableStateOf(false) }
    var isBinding by remember { mutableStateOf(true) }
    var bindError by remember { mutableStateOf<String?>(null) }
    var retryNonce by remember { mutableIntStateOf(0) }
    var focusTapOffset by remember { mutableStateOf<Offset?>(null) }

    val previewView = remember(context) {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            this.scaleType = scaleType
            this.implementationMode = implementationMode
        }
    }

    LaunchedEffect(scaleType, implementationMode) {
        previewView.scaleType = scaleType
        previewView.implementationMode = implementationMode
    }

    LaunchedEffect(focusTapOffset) {
        if (focusTapOffset != null) {
            delay(950)
            focusTapOffset = null
        }
    }

    LaunchedEffect(boundCamera) {
        previewView.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                val activeCamera = boundCamera
                if (activeCamera != null) {
                    focusTapOffset = Offset(event.x, event.y)
                    val meteringPoint = previewView.meteringPointFactory.createPoint(event.x, event.y)
                    val action = FocusMeteringAction.Builder(
                        meteringPoint,
                        FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB
                    )
                        .setAutoCancelDuration(3, TimeUnit.SECONDS)
                        .build()
                    activeCamera.cameraControl.startFocusAndMetering(action)
                }
            }
            true
        }
    }

    LaunchedEffect(lifecycleOwner, lensFacing, enableImageCapture, enableAutoRadarAnalysis, retryNonce) {
        isBinding = true
        bindError = null
        try {
            val provider = ProcessCameraProvider.getInstance(context).awaitResult(context)
            cameraProvider = provider

            val selector = resolveAvailableCameraSelector(provider, lensFacing)
            if (selector == null) {
                val msg = "No camera hardware available on this device."
                bindError = msg
                boundCamera = null
                boundImageCapture = null
                hasHardwareFlash = false
                currentOnImageCaptureReady(null)
                currentOnHasFlashUnitChanged(false)
                currentOnExposureCapabilitiesChanged(CameraExposureCapabilities())
                currentOnCameraError(msg)
                isBinding = false
                return@LaunchedEffect
            }

            val preview = Preview.Builder().build().apply {
                surfaceProvider = previewView.surfaceProvider
            }

            val useCases = mutableListOf<UseCase>(preview)
            val capture = if (enableImageCapture) {
                ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .setFlashMode(flashMode.toImageCaptureFlashMode())
                    .build()
                    .also { useCases.add(it) }
            } else {
                null
            }

            if (enableAutoRadarAnalysis) {
                @Suppress("DEPRECATION")
                val analysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(960, 720))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    try {
                        val now = System.currentTimeMillis()
                        val prev = lastAnalysisTimestampMs.get()
                        if (now - prev >= autoRadarIntervalMs &&
                            lastAnalysisTimestampMs.compareAndSet(prev, now)
                        ) {
                            val buffer = CapturedImageBuffer.fromImageProxy(imageProxy)
                            if (buffer != null) {
                                ContextCompat.getMainExecutor(context).execute {
                                    currentOnAutoRadarFrameBuffer(buffer)
                                }
                            }
                        }
                    } finally {
                        imageProxy.close()
                    }
                }
                useCases.add(analysis)
            }

            provider.unbindAll()
            val camera = provider.bindToLifecycle(
                lifecycleOwner,
                selector,
                *useCases.toTypedArray()
            )
            boundCamera = camera
            boundImageCapture = capture
            val flashAvailable = camera.cameraInfo.hasFlashUnit()
            hasHardwareFlash = flashAvailable
            val expState = camera.cameraInfo.exposureState
            val range = expState.exposureCompensationRange
            val llbSupported = try {
                camera.cameraInfo.isLowLightBoostSupported
            } catch (_: Throwable) {
                false
            }
            currentOnImageCaptureReady(capture)
            currentOnHasFlashUnitChanged(flashAvailable)
            currentOnExposureCapabilitiesChanged(
                CameraExposureCapabilities(
                    isSupported = expState.isExposureCompensationSupported,
                    minIndex = range.lower,
                    maxIndex = range.upper,
                    currentIndex = expState.exposureCompensationIndex,
                    stepEv = expState.exposureCompensationStep.toFloat(),
                    lowLightBoostSupported = llbSupported
                )
            )
            isBinding = false
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: "Unable to start CameraX preview."
            bindError = msg
            boundCamera = null
            boundImageCapture = null
            hasHardwareFlash = false
            currentOnImageCaptureReady(null)
            currentOnHasFlashUnitChanged(false)
            currentOnExposureCapabilitiesChanged(CameraExposureCapabilities())
            currentOnCameraError(msg)
            isBinding = false
        }
    }

    // Apply Flash & Torch state whenever bound camera or flashMode changes
    LaunchedEffect(boundCamera, boundImageCapture, flashMode) {
        val activeCamera = boundCamera ?: return@LaunchedEffect
        boundImageCapture?.flashMode = flashMode.toImageCaptureFlashMode()
        if (activeCamera.cameraInfo.hasFlashUnit()) {
            activeCamera.cameraControl.enableTorch(flashMode == CameraFlashMode.TORCH)
        }
    }

    // Apply Exposure Compensation & CameraX Low-Light Boost whenever filter or EV slider changes
    LaunchedEffect(boundCamera, lightingFilter, exposureBiasRatio) {
        val activeCamera = boundCamera ?: return@LaunchedEffect

        // Toggle hardware Low-Light Boost when supported (CameraX 1.4+)
        try {
            if (activeCamera.cameraInfo.isLowLightBoostSupported) {
                activeCamera.cameraControl.enableLowLightBoostAsync(lightingFilter.enableLowLightBoost)
            }
        } catch (_: Throwable) {
        }

        val expState = activeCamera.cameraInfo.exposureState
        if (expState.isExposureCompensationSupported) {
            val range = expState.exposureCompensationRange
            val clampedRatio = exposureBiasRatio.coerceIn(-1f, 1f)
            val targetIndex = if (clampedRatio >= 0f) {
                (range.upper * clampedRatio).roundToInt()
            } else {
                (range.lower * -clampedRatio).roundToInt()
            }.coerceIn(range.lower, range.upper)

            activeCamera.cameraControl.setExposureCompensationIndex(targetIndex)
            currentOnExposureCapabilitiesChanged(
                CameraExposureCapabilities(
                    isSupported = true,
                    minIndex = range.lower,
                    maxIndex = range.upper,
                    currentIndex = targetIndex,
                    stepEv = expState.exposureCompensationStep.toFloat(),
                    lowLightBoostSupported = try {
                        activeCamera.cameraInfo.isLowLightBoostSupported
                    } catch (_: Throwable) {
                        false
                    }
                )
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                cameraProvider?.unbindAll()
            } catch (_: Exception) {
            }
            analysisExecutor.shutdown()
            boundCamera = null
            boundImageCapture = null
            currentOnImageCaptureReady(null)
            currentOnHasFlashUnitChanged(false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RusticEbony)
            .testTag("camerax_preview_container")
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("camerax_preview_view")
        )

        // Real-time optical lighting & night-vision filter overlay
        CameraLightingOverlay(
            lightingFilter = lightingFilter,
            exposureBiasRatio = exposureBiasRatio,
            softwareFillLightActive = flashMode == CameraFlashMode.TORCH && !hasHardwareFlash
        )

        // Tap-to-focus visual ring
        val tapPos = focusTapOffset
        AnimatedVisibility(
            visible = tapPos != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (tapPos != null) {
                val ringPx = with(density) { 56.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (tapPos.x - ringPx / 2f).roundToInt(),
                                (tapPos.y - ringPx / 2f).roundToInt()
                            )
                        }
                        .size(56.dp)
                        .border(BorderStroke(2.dp, lightingFilter.accentColor), CircleShape)
                )
            }
        }

        if (isBinding) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RusticCharcoal.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, RusticPewter),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        color = AntiqueBrass,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Initializing CameraX Feed...",
                        color = AntiqueParchmentText,
                        fontSize = 12.sp,
                        fontFamily = AntiqueSerifFontFamily,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        val error = bindError
        if (error != null && !isBinding) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = RusticCharcoal.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.7f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = AntiqueBrass,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Camera Feed Unavailable",
                        color = AntiqueParchmentText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = error,
                        color = WarmParchmentGrey,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { retryNonce++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueBrass,
                            contentColor = RusticEbony
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("btn_retry_camera")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Retry Camera",
                            fontWeight = FontWeight.Bold,
                            fontFamily = AntiqueSerifFontFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraLightingOverlay(
    lightingFilter: CameraLightingFilter,
    exposureBiasRatio: Float,
    softwareFillLightActive: Boolean
) {
    // Software exposure brightness/dimming adjustment layer
    val extraBrightnessAlpha = (exposureBiasRatio * 0.14f).coerceIn(0f, 0.16f)
    val dimAlpha = ((-exposureBiasRatio) * 0.28f).coerceIn(0f, 0.30f)

    Box(modifier = Modifier.fillMaxSize()) {
        if (extraBrightnessAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = extraBrightnessAlpha))
            )
        }
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        if (softwareFillLightActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(BorderStroke(14.dp, Color(0xFFFFF8E1).copy(alpha = 0.72f)))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color(0xFFFFF8E1).copy(alpha = 0.26f)
                            )
                        )
                    )
            )
        }

        when (lightingFilter) {
            CameraLightingFilter.STANDARD -> Unit

            CameraLightingFilter.DAYLIGHT_BOOST -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFFF8E1).copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            CameraLightingFilter.NIGHT_VISION -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("overlay_night_vision")
                        .drawWithCache {
                            val scopeBrush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF69F0AE).copy(alpha = 0.12f),
                                    Color(0xFF002912).copy(alpha = 0.56f)
                                ),
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.maxDimension * 0.62f
                            )
                            val nvgWash = Color(0xFF00E676).copy(alpha = 0.24f)
                            val scanlineColor = Color(0xFF00E676).copy(alpha = 0.08f)
                            onDrawBehind {
                                drawRect(color = nvgWash, blendMode = BlendMode.Screen)
                                drawRect(brush = scopeBrush)
                                val stepPx = 18f
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(
                                        color = scanlineColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = 1.2f
                                    )
                                    y += stepPx
                                }
                            }
                        }
                )
            }

            CameraLightingFilter.LOW_LIGHT_AMBER -> {
                val amberBrush = remember {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFFB300).copy(alpha = 0.18f),
                            Color(0xFF2B1600).copy(alpha = 0.42f)
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(amberBrush)
                        .testTag("overlay_amber_attic")
                )
            }

            CameraLightingFilter.UV_INSPECT -> {
                val uvBrush = remember {
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF40C4FF).copy(alpha = 0.16f),
                            Color(0xFF1A0B3D).copy(alpha = 0.36f)
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(uvBrush)
                        .testTag("overlay_uv_inspect")
                )
            }
        }
    }
}

private fun resolveAvailableCameraSelector(
    provider: ProcessCameraProvider,
    preferredLensFacing: Int
): CameraSelector? {
    val preferred = CameraSelector.Builder()
        .requireLensFacing(preferredLensFacing)
        .build()
    if (provider.hasCamera(preferred)) return preferred

    val fallbackFacing = if (preferredLensFacing == CameraSelector.LENS_FACING_BACK) {
        CameraSelector.LENS_FACING_FRONT
    } else {
        CameraSelector.LENS_FACING_BACK
    }
    val fallback = CameraSelector.Builder()
        .requireLensFacing(fallbackFacing)
        .build()
    if (provider.hasCamera(fallback)) return fallback

    return if (provider.availableCameraInfos.isNotEmpty()) {
        CameraSelector.DEFAULT_BACK_CAMERA
    } else {
        null
    }
}

private suspend fun <T> ListenableFuture<T>.awaitResult(context: android.content.Context): T =
    suspendCancellableCoroutine { continuation ->
        addListener(
            {
                try {
                    continuation.resume(get())
                } catch (e: Exception) {
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }
