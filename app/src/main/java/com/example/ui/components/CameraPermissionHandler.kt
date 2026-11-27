package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeatherDark
import com.example.ui.theme.WarmParchmentGrey

/**
 * Stateful CameraX permission request handler that checks [Manifest.permission.CAMERA],
 * re-evaluates on [Lifecycle.Event.ON_RESUME] (for App Settings returns), displays a tailored
 * pre-prompt / rationale / Settings fallback UI, and mounts [content] only once granted.
 */
@Composable
fun CameraPermissionHandler(
    modifier: Modifier = Modifier,
    title: String = "Live Camera Appraisal Feed",
    rationaleDescription: String = "Grant camera access to stream the live CameraX viewfinder, enable flash or night vision lighting, and appraise finds in real time.",
    compactMode: Boolean = false,
    onFallbackAction: (() -> Unit)? = null,
    fallbackActionLabel: String = "Use Rack Simulator Instead",
    onPermissionStateChanged: (Boolean) -> Unit = {},
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val currentOnPermissionStateChanged by rememberUpdatedState(onPermissionStateChanged)

    var hasCameraPermission by remember {
        mutableStateOf(isCameraPermissionGranted(context))
    }
    var hasRequestedOnce by rememberSaveable { mutableStateOf(false) }
    var shouldShowRationale by remember {
        mutableStateOf(
            activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
        )
    }

    LaunchedEffect(hasCameraPermission) {
        currentOnPermissionStateChanged(hasCameraPermission)
    }

    val refreshPermissionState = remember(context, activity) {
        {
            val granted = isCameraPermissionGranted(context)
            hasCameraPermission = granted
            shouldShowRationale = if (!granted && activity != null) {
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            } else {
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, refreshPermissionState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissionState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasRequestedOnce = true
        hasCameraPermission = granted
        shouldShowRationale = if (!granted && activity != null) {
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
        } else {
            false
        }
    }

    if (hasCameraPermission) {
        Box(modifier = modifier.fillMaxSize()) {
            content()
        }
    } else {
        val isPermanentlyDenied = hasRequestedOnce && !shouldShowRationale && !hasCameraPermission
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            RusticEbony.copy(alpha = 0.72f),
                            RusticEbony.copy(alpha = 0.88f)
                        )
                    )
                )
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compactMode) 16.dp else 24.dp)
                    .testTag("camera_permission_card"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = RusticCharcoal.copy(alpha = 0.96f)),
                border = BorderStroke(
                    1.5.dp,
                    if (isPermanentlyDenied) AmberGold.copy(alpha = 0.8f) else AntiqueBrass.copy(alpha = 0.75f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(if (compactMode) 14.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SaddleLeatherDark,
                        border = BorderStroke(1.dp, AntiqueBrass),
                        modifier = Modifier.size(if (compactMode) 42.dp else 52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPermanentlyDenied) Icons.Default.Settings else Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = AntiqueBrass,
                                modifier = Modifier.size(if (compactMode) 20.dp else 26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (compactMode) 8.dp else 12.dp))

                    Text(
                        text = when {
                            isPermanentlyDenied -> "Camera Access Disabled in Settings"
                            shouldShowRationale -> "Camera Permission Needed"
                            else -> title
                        },
                        color = AntiqueParchmentText,
                        fontSize = if (compactMode) 14.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = AntiqueSerifFontFamily,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = when {
                            isPermanentlyDenied ->
                                "Camera access was previously denied. Open App Settings to enable the Camera permission, then return here."
                            shouldShowRationale ->
                                "Thrift & Grip only activates the camera while you are scanning items or hosting a live yard sale. Enable access to continue."
                            else -> rationaleDescription
                        },
                        color = WarmParchmentGrey,
                        fontSize = if (compactMode) 11.sp else 12.sp,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center,
                        lineHeight = if (compactMode) 15.sp else 17.sp
                    )

                    if (!compactMode) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "On-device viewfinder • No background recording",
                                color = AmberGold,
                                fontSize = 11.sp,
                                fontFamily = AntiqueSerifFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(if (compactMode) 10.dp else 14.dp))

                    if (isPermanentlyDenied) {
                        Button(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberGold,
                                contentColor = RusticEbony
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_open_camera_settings")
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open App Settings",
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    } else {
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueBrass,
                                contentColor = RusticEbony
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_enable_camera_permission")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (shouldShowRationale) "Allow Camera Access" else "Enable Live Camera",
                                fontWeight = FontWeight.Bold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    }

                    if (onFallbackAction != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onFallbackAction,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RusticPewter),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("btn_switch_to_rack_mode")
                        ) {
                            Text(
                                text = fallbackActionLabel,
                                color = WarmParchmentGrey,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = AntiqueSerifFontFamily
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun isCameraPermissionGranted(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
