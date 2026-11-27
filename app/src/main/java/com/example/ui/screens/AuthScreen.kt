package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.GoogleSignInManager
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.AntiqueParchmentText
import com.example.ui.theme.AntiqueSerifFontFamily
import com.example.ui.theme.OldPenmanshipFontFamily
import com.example.ui.theme.RusticCharcoal
import com.example.ui.theme.RusticEbony
import com.example.ui.theme.RusticObsidian
import com.example.ui.theme.RusticPewter
import com.example.ui.theme.SaddleLeather
import com.example.ui.theme.SaddleLeatherDark
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.ChameleonAdaptiveBackground
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.VintageWaxSeal
import com.example.ui.theme.WarmParchmentGrey
import com.example.ui.theme.rusticFonts

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        GoogleSignInManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = coroutineScope
        )
    }

    ChameleonAdaptiveBackground(
        mood = ChameleonMood.MIDAS_GOLD,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, AntiqueBrass.copy(alpha = 0.7f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rustic_antique_hero),
                            contentDescription = "Thrift & Grip Vintage Collector Desk",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, RusticEbony.copy(alpha = 0.92f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "Thrift & Grip",
                                fontFamily = MaterialTheme.rusticFonts.displayFont,
                                fontSize = 40.sp,
                                color = AntiqueBrass
                            )
                            Text(
                                text = "PRIVATE COLLECTOR GUILD & AREA RADAR",
                                fontFamily = MaterialTheme.rusticFonts.headlineFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AntiqueParchmentText,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Sign in to receive live area treasure dispatches, customize wishlists & negotiate blindly under your Member Code ID.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    fontFamily = MaterialTheme.rusticFonts.bodyFont,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RusticCharcoal.copy(alpha = 0.92f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RusticPewter)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AuthFeatureLine(
                            icon = Icons.Default.Radar,
                            title = "Live Area Scan Alerts",
                            subtitle = "Matches nearby scans & for-sale finds against your wishlist and learned interests."
                        )
                        AuthFeatureLine(
                            icon = Icons.Default.Map,
                            title = "Interactive Expedition Map",
                            subtitle = "Browse local shops, yard sales, curb pickups & flea markets with member-chosen privacy."
                        )
                        AuthFeatureLine(
                            icon = Icons.Default.Handshake,
                            title = "Anonymous Chat & Negotiation",
                            subtitle = "Offer, counter-offer, baseline pre-existing flaws & lock blind P.O. or notary delivery."
                        )
                        AuthFeatureLine(
                            icon = Icons.Default.Badge,
                            title = "Member Code ID Privacy",
                            subtitle = "Default TG-ID identity keeps your personal address off labels & maps."
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VintageWaxSeal.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, VintageWaxSeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = AntiqueParchmentText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        GoogleSignInManager.onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = coroutineScope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading && !isCheckingSession,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueBrass,
                        contentColor = RusticEbony,
                        disabledContainerColor = SaddleLeatherDark
                    )
                ) {
                    if (isLoading || isCheckingSession) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = RusticEbony,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isCheckingSession) "Restoring Guild Pass..." else "Verifying Credentials...",
                            fontFamily = AntiqueSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = RusticEbony
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Google Sign-In",
                            tint = RusticEbony,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Google",
                            fontFamily = AntiqueSerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = RusticEbony
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Encrypted Google identity • Blind P.O. & local notary ready",
                    color = AmberGold.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontFamily = AntiqueSerifFontFamily
                )
            }
        }
    }
    }
}

@Composable
private fun AuthFeatureLine(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = SaddleLeatherDark,
            border = BorderStroke(1.dp, AntiqueBrass.copy(alpha = 0.5f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = AntiqueBrass,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AntiqueParchmentText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = AntiqueSerifFontFamily
            )
            Text(
                text = subtitle,
                color = WarmParchmentGrey,
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif,
                lineHeight = 15.sp
            )
        }
    }
}
