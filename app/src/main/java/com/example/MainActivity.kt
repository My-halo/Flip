package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.configureAppCheck
import com.example.data.model.AreaAlert
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectionScanMatch
import com.example.data.repository.CommunityRepository
import com.example.data.repository.ThemePreferencesRepository
import com.example.ui.CommunityViewModel
import com.example.ui.MainViewModel
import com.example.ui.UiState
import com.example.ui.components.CollectionMatchAlertBanner
import com.example.ui.components.CollectorTopBar
import com.example.ui.components.LiveMatchAlertBanner
import com.example.ui.components.PriceDropTriggeredBanner
import com.example.ui.components.SetCompletionStudioSheet
import com.example.ui.components.StartNegotiationDialog
import com.example.ui.components.WishlistScanMatchBanner
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClustersScreen
import com.example.ui.screens.LiveYardSaleScreen
import com.example.ui.screens.MemberProfileScreen
import com.example.ui.screens.NegotiationChatScreen
import com.example.ui.screens.NegotiationInboxScreen
import com.example.ui.screens.SafeDropScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.StashScreen
import com.example.ui.screens.WISHLIST_TAB_COLLECTIONS
import com.example.ui.screens.WISHLIST_TAB_GUILD
import com.example.ui.screens.WISHLIST_TAB_PRICE_DROPS
import com.example.ui.screens.WISHLIST_TAB_TAGS
import com.example.ui.screens.WishlistScreen
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.ChameleonAdaptiveBackground
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RusticThemeSettings
import com.example.ui.theme.getChameleonPalette
import com.example.ui.theme.rusticColors
import com.example.ui.theme.rusticFonts
import com.example.util.AreaHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class AppScreen(val title: String) {
    SCANNER("Appraisal"),
    CLUSTERS("Expeditions"),
    LIVE("Live Vault 🔴"),
    STASH("Ledger"),
    VAULT("Safe Drop")
}

private enum class OverlayRoute {
    NONE,
    PROFILE,
    WISHLIST,
    INBOX,
    CHAT
}

private fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val auth = Firebase.auth
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val themeRepo = remember { ThemePreferencesRepository(applicationContext) }
            val rootThemeSettings by themeRepo.themeSettingsFlow.collectAsStateWithLifecycle(
                initialValue = RusticThemeSettings()
            )
            MyApplicationTheme(settings = rootThemeSettings) {
                val authFlow = remember { authStateFlow() }
                val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

                if (currentUser == null) {
                    AuthScreen(onAuthSuccess = {})
                } else {
                    key(currentUser!!.uid) {
                        AuthenticatedThriftShell(
                            uid = currentUser!!.uid,
                            rootThemeSettings = rootThemeSettings
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedThriftShell(
    uid: String,
    rootThemeSettings: RusticThemeSettings = RusticThemeSettings()
) {
    val context = LocalContext.current
    val mainViewModel: MainViewModel = viewModel()
    val communityViewModel: CommunityViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                CommunityViewModel(CommunityRepository(db), uid)
            }
        }
    )

    var currentScreen by rememberSaveable { mutableStateOf(AppScreen.SCANNER) }
    var overlayRoute by rememberSaveable { mutableStateOf(OverlayRoute.NONE) }
    var wishlistInitialTab by rememberSaveable { mutableStateOf(0) }
    var bannerChatAlert by remember { mutableStateOf<AreaAlert?>(null) }
    var studioMatchTarget by remember { mutableStateOf<CollectionScanMatch?>(null) }

    LaunchedEffect(uid) {
        communityViewModel.syncFcmRegistration(context)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val statusMessage by communityViewModel.actionStatusMessage.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            communityViewModel.clearStatusMessage()
        }
    }

    // Reactive community radar, wishlist & negotiation streams
    val profileUi by communityViewModel.profileState.collectAsStateWithLifecycle()
    val wishlistsUi by communityViewModel.wishlistsState.collectAsStateWithLifecycle()
    val alertsUi by communityViewModel.areaAlertsState.collectAsStateWithLifecycle()
    val negotiationsUi by communityViewModel.negotiationsState.collectAsStateWithLifecycle()
    val priceDropAlertsUi by communityViewModel.priceDropAlertsState.collectAsStateWithLifecycle()
    val collectionsUi by communityViewModel.collectionsState.collectAsStateWithLifecycle()
    val activeBanner by communityViewModel.activeMatchBanner.collectAsStateWithLifecycle()
    val activeScanMatch by communityViewModel.activeScanWishlistMatch.collectAsStateWithLifecycle()
    val activePriceDropBanner by communityViewModel.activePriceDropBanner.collectAsStateWithLifecycle()
    val activeCollectionMatch by communityViewModel.activeCollectionMatchBanner.collectAsStateWithLifecycle()
    val showcaseState by communityViewModel.showcaseUiState.collectAsStateWithLifecycle()
    val setAppraisalState by communityViewModel.setAppraisalUiState.collectAsStateWithLifecycle()
    val latestFcmPushMessage by communityViewModel.latestFcmPushMessage.collectAsStateWithLifecycle()

    val memberCodeId = (profileUi as? UiState.Success)?.data?.memberCodeId
        ?: communityViewModel.currentMemberCodeId()
    val wishlistsCount = (wishlistsUi as? UiState.Success)?.data?.size ?: 0
    val priceDropCount = (priceDropAlertsUi as? UiState.Success)?.data?.size ?: 0
    val collectionsList = (collectionsUi as? UiState.Success)?.data ?: emptyList()
    val collectionsCount = collectionsList.size
    val areaAlertsCount = (alertsUi as? UiState.Success)?.data?.size ?: 0
    val activeChatsCount = (negotiationsUi as? UiState.Success)?.data?.size ?: 0

    // Trigger system notification once per newly surfaced area match
    var lastNotifiedAlertId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(activeBanner?.alert?.id) {
        val match = activeBanner
        if (match != null && match.alert.id != lastNotifiedAlertId && match.alert.finderUid != uid) {
            lastNotifiedAlertId = match.alert.id
            AreaHelper.fireAreaMatchNotification(
                context = context,
                title = "Thrift & Grip Match: ${match.alert.itemName}",
                body = "${match.matchReasons.joinToString(", ")} • ${match.alert.areaZoneLabel} • ${match.alert.finderCodeId}"
            )
        }
    }

    // Trigger high-priority system notification once per newly matched scanned item
    var lastNotifiedScanKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(activeScanMatch?.scanKey) {
        val scanMatch = activeScanMatch
        if (scanMatch != null && scanMatch.scanKey != lastNotifiedScanKey) {
            lastNotifiedScanKey = scanMatch.scanKey
            AreaHelper.fireWishlistScanNotification(
                context = context,
                itemTitle = scanMatch.itemName,
                matchedTags = scanMatch.matchedTags,
                thriftPrice = scanMatch.estimatedThriftPrice,
                gripScore = scanMatch.gripScore
            )
        }
    }

    // Trigger high-priority Price Drop push notification once per threshold trigger event
    var lastNotifiedPriceDropKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(activePriceDropBanner?.id, activePriceDropBanner?.triggeredCount) {
        val pdAlert = activePriceDropBanner
        if (pdAlert != null) {
            val eventKey = "${pdAlert.id}:${pdAlert.triggeredCount}"
            if (eventKey != lastNotifiedPriceDropKey) {
                lastNotifiedPriceDropKey = eventKey
                AreaHelper.firePriceDropPushNotification(
                    context = context,
                    alertId = pdAlert.id,
                    itemName = pdAlert.itemName,
                    currentValuation = pdAlert.currentMarketValue,
                    targetThreshold = pdAlert.targetThresholdPrice,
                    viaFcmRemote = false
                )
            }
        }
    }

    // Trigger high-priority notification once per newly surfaced Collection Set match
    var lastNotifiedCollectionMatchKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(activeCollectionMatch?.matchKey) {
        val colMatch = activeCollectionMatch
        if (colMatch != null && colMatch.matchKey != lastNotifiedCollectionMatchKey) {
            lastNotifiedCollectionMatchKey = colMatch.matchKey
            AreaHelper.fireCollectionMatchNotification(
                context = context,
                collectionName = colMatch.collection.collectionName,
                matchedSlot = colMatch.matchedSlotLabel,
                candidateTitle = colMatch.candidateItemName,
                upliftDollars = colMatch.estimatedUpliftDollars,
                willCompleteSet = colMatch.willCompleteSet
            )
        }
    }

    // Observe Chameleon mood & Rustic theme triggers cleanly without redundant root reads
    val selectedMood by mainViewModel.selectedChameleonMood.collectAsStateWithLifecycle()
    val currentScanResult by mainViewModel.currentScanResult.collectAsStateWithLifecycle()
    val capturedBitmap by mainViewModel.capturedBitmap.collectAsStateWithLifecycle()
    val scannerCategoryMode by mainViewModel.scannerCategoryMode.collectAsStateWithLifecycle()
    val activeScreenName by mainViewModel.activeScreenName.collectAsStateWithLifecycle()
    val performanceBoostMode by mainViewModel.performanceBoostMode.collectAsStateWithLifecycle()
    val themeSettings by mainViewModel.rusticThemeSettings.collectAsStateWithLifecycle()

    val effectiveMood = remember(selectedMood, currentScanResult, scannerCategoryMode, activeScreenName) {
        mainViewModel.getEffectiveChameleonMood()
    }

    if (overlayRoute == OverlayRoute.NONE && currentScreen != AppScreen.SCANNER) {
        BackHandler {
            currentScreen = AppScreen.SCANNER
            mainViewModel.setActiveScreenName(AppScreen.SCANNER.name)
        }
    }

    MyApplicationTheme(
        settings = themeSettings,
        lowMemoryMode = performanceBoostMode
    ) {
        val rusticColors = MaterialTheme.rusticColors
        val rusticFonts = MaterialTheme.rusticFonts
        val palette = remember(effectiveMood, rusticColors.isDarkTheme) {
            getChameleonPalette(effectiveMood, isDark = rusticColors.isDarkTheme)
        }

        ChameleonAdaptiveBackground(mood = effectiveMood) {
        when (overlayRoute) {
            OverlayRoute.PROFILE -> {
                MemberProfileScreen(
                    communityViewModel = communityViewModel,
                    onBack = { overlayRoute = OverlayRoute.NONE },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            OverlayRoute.WISHLIST -> {
                WishlistScreen(
                    communityViewModel = communityViewModel,
                    mainViewModel = mainViewModel,
                    initialTab = wishlistInitialTab,
                    onBack = { overlayRoute = OverlayRoute.NONE },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            OverlayRoute.INBOX -> {
                NegotiationInboxScreen(
                    communityViewModel = communityViewModel,
                    onOpenThread = { threadId ->
                        communityViewModel.openExistingThread(threadId)
                        overlayRoute = OverlayRoute.CHAT
                    },
                    onBack = { overlayRoute = OverlayRoute.NONE },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            OverlayRoute.CHAT -> {
                NegotiationChatScreen(
                    communityViewModel = communityViewModel,
                    onBack = { overlayRoute = OverlayRoute.INBOX },
                    onPromoteToEscrow = { lockedThread ->
                        val agreedValue = if (lockedThread.agreedPrice > 0) {
                            lockedThread.agreedPrice
                        } else {
                            lockedThread.currentOfferPrice
                        }
                        val counterpartyCode = if (lockedThread.sellerUid == uid) {
                            lockedThread.buyerCodeId
                        } else {
                            lockedThread.sellerCodeId
                        }
                        mainViewModel.initiateEscrowForItem(
                            name = lockedThread.itemTitle,
                            price = agreedValue,
                            category = "Verified Member Negotiation",
                            damageNotes = lockedThread.preExistingDamageNotes,
                            counterpartyCodeId = counterpartyCode
                        )
                        communityViewModel.closeNegotiationChat()
                        overlayRoute = OverlayRoute.NONE
                        currentScreen = AppScreen.VAULT
                        mainViewModel.setActiveScreenName(AppScreen.VAULT.name)
                    },
                    modifier = Modifier.statusBarsPadding()
                )
            }

            OverlayRoute.NONE -> {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                        ) {
                            CollectorTopBar(
                                memberCodeId = memberCodeId,
                                activeChatsCount = activeChatsCount,
                                wishlistsCount = wishlistsCount + priceDropCount + collectionsCount,
                                alertsCount = areaAlertsCount,
                                onOpenProfile = { overlayRoute = OverlayRoute.PROFILE },
                                onOpenWishlist = {
                                    wishlistInitialTab = when {
                                        collectionsCount > 0 && wishlistsCount == 0 && priceDropCount == 0 -> WISHLIST_TAB_COLLECTIONS
                                        priceDropCount > 0 && wishlistsCount == 0 -> WISHLIST_TAB_PRICE_DROPS
                                        else -> WISHLIST_TAB_TAGS
                                    }
                                    overlayRoute = OverlayRoute.WISHLIST
                                },
                                onOpenChats = { overlayRoute = OverlayRoute.INBOX }
                            )
                            CollectionMatchAlertBanner(
                                match = activeCollectionMatch,
                                onOpenStudio = { match ->
                                    communityViewModel.resetShowcasePreview()
                                    studioMatchTarget = match
                                },
                                onDismiss = { matchKey ->
                                    communityViewModel.dismissCollectionMatch(matchKey)
                                }
                            )
                            PriceDropTriggeredBanner(
                                alert = activePriceDropBanner,
                                pushMessage = latestFcmPushMessage,
                                onViewAlerts = {
                                    wishlistInitialTab = WISHLIST_TAB_PRICE_DROPS
                                    overlayRoute = OverlayRoute.WISHLIST
                                },
                                onDismiss = { alertId ->
                                    communityViewModel.dismissPriceDropBanner(alertId)
                                }
                            )
                            WishlistScanMatchBanner(
                                match = activeScanMatch,
                                onOpenWishlist = {
                                    wishlistInitialTab = WISHLIST_TAB_TAGS
                                    overlayRoute = OverlayRoute.WISHLIST
                                },
                                onDismiss = { scanKey ->
                                    communityViewModel.dismissScanMatchAlert(scanKey)
                                }
                            )
                            LiveMatchAlertBanner(
                                match = activeBanner,
                                onViewOnMap = {
                                    currentScreen = AppScreen.CLUSTERS
                                    mainViewModel.setActiveScreenName(AppScreen.CLUSTERS.name)
                                },
                                onChatAndNegotiate = { alert ->
                                    if (alert.finderUid == uid) {
                                        overlayRoute = OverlayRoute.INBOX
                                    } else {
                                        bannerChatAlert = alert
                                    }
                                },
                                onDismiss = { alertId ->
                                    communityViewModel.dismissMatchBanner(alertId)
                                }
                            )
                        }
                    },
                    bottomBar = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.5.dp)
                                    .background(palette.primaryAccent.copy(alpha = 0.55f))
                            )
                            NavigationBar(
                                containerColor = palette.surface.copy(alpha = 0.97f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = palette.primaryAccent,
                                indicatorColor = palette.primaryAccent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.SCANNER,
                                onClick = {
                                    currentScreen = AppScreen.SCANNER
                                    mainViewModel.setActiveScreenName(AppScreen.SCANNER.name)
                                },
                                icon = { Icon(Icons.Default.Radar, contentDescription = "Grip Radar") },
                                label = {
                                    Text(
                                        AppScreen.SCANNER.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = rusticFonts.headlineFont
                                    )
                                },
                                colors = navColors
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.CLUSTERS,
                                onClick = {
                                    currentScreen = AppScreen.CLUSTERS
                                    mainViewModel.setActiveScreenName(AppScreen.CLUSTERS.name)
                                },
                                icon = { Icon(Icons.Default.Map, contentDescription = "Garage Clusters") },
                                label = {
                                    Text(
                                        AppScreen.CLUSTERS.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = rusticFonts.headlineFont
                                    )
                                },
                                colors = navColors
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.LIVE,
                                onClick = {
                                    currentScreen = AppScreen.LIVE
                                    mainViewModel.setActiveScreenName(AppScreen.LIVE.name)
                                },
                                icon = { Icon(Icons.Default.Videocam, contentDescription = "Go Live") },
                                label = {
                                    Text(
                                        AppScreen.LIVE.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = rusticFonts.headlineFont
                                    )
                                },
                                colors = navColors
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.STASH,
                                onClick = {
                                    currentScreen = AppScreen.STASH
                                    mainViewModel.setActiveScreenName(AppScreen.STASH.name)
                                },
                                icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Grip Stash") },
                                label = {
                                    Text(
                                        AppScreen.STASH.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = rusticFonts.headlineFont
                                    )
                                },
                                colors = navColors
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.VAULT,
                                onClick = {
                                    currentScreen = AppScreen.VAULT
                                    mainViewModel.setActiveScreenName(AppScreen.VAULT.name)
                                },
                                icon = { Icon(Icons.Default.Shield, contentDescription = "Safe Drop") },
                                label = {
                                    Text(
                                        AppScreen.VAULT.title,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = rusticFonts.headlineFont
                                    )
                                },
                                colors = navColors
                            )
                        }
                        }
                    }
                ) { innerPadding ->
                    when (currentScreen) {
                        AppScreen.SCANNER -> ScannerScreen(
                            viewModel = mainViewModel,
                            communityViewModel = communityViewModel,
                            onNavigateToVault = {
                                currentScreen = AppScreen.VAULT
                                mainViewModel.setActiveScreenName(AppScreen.VAULT.name)
                            },
                            onOpenLocalLog = {
                                mainViewModel.requestOpenLocalScanLog()
                                currentScreen = AppScreen.STASH
                                mainViewModel.setActiveScreenName(AppScreen.STASH.name)
                            },
                            onPreviewCollectionMatch = { match ->
                                communityViewModel.resetShowcasePreview()
                                studioMatchTarget = match
                            },
                            onOpenRefurbishGuild = {
                                wishlistInitialTab = WISHLIST_TAB_GUILD
                                overlayRoute = OverlayRoute.WISHLIST
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.CLUSTERS -> ClustersScreen(
                            viewModel = mainViewModel,
                            communityViewModel = communityViewModel,
                            onNavigateToLive = {
                                currentScreen = AppScreen.LIVE
                                mainViewModel.setActiveScreenName(AppScreen.LIVE.name)
                            },
                            onOpenThread = { threadId ->
                                communityViewModel.openExistingThread(threadId)
                                overlayRoute = OverlayRoute.CHAT
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.LIVE -> LiveYardSaleScreen(
                            viewModel = mainViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.STASH -> StashScreen(
                            viewModel = mainViewModel,
                            communityViewModel = communityViewModel,
                            onNavigateToScan = {
                                currentScreen = AppScreen.SCANNER
                                mainViewModel.setActiveScreenName(AppScreen.SCANNER.name)
                            },
                            onNavigateToVault = {
                                currentScreen = AppScreen.VAULT
                                mainViewModel.setActiveScreenName(AppScreen.VAULT.name)
                            },
                            onOpenRefurbishGuild = {
                                wishlistInitialTab = WISHLIST_TAB_GUILD
                                overlayRoute = OverlayRoute.WISHLIST
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                        AppScreen.VAULT -> SafeDropScreen(
                            viewModel = mainViewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
        }
    }

    bannerChatAlert?.let { target ->
        StartNegotiationDialog(
            alert = target,
            buyerCodeId = memberCodeId,
            onDismiss = { bannerChatAlert = null },
            onConfirmStart = { offer, fulfillment, insurance, shipPartner, notary, notaryPartner ->
                communityViewModel.startNegotiationForAlert(
                    alert = target,
                    initialOfferPrice = offer,
                    fulfillment = fulfillment,
                    insuranceRequested = insurance,
                    localShippingPartner = shipPartner,
                    notaryRequested = notary,
                    localNotaryPartner = notaryPartner,
                    onOpened = { threadId ->
                        bannerChatAlert = null
                        communityViewModel.openExistingThread(threadId)
                        overlayRoute = OverlayRoute.CHAT
                    }
                )
            }
        )
    }

    studioMatchTarget?.let { target ->
        val liveCol = collectionsList.firstOrNull { it.id == target.collection.id } ?: target.collection
        val matchingBitmap = if (currentScanResult?.itemName == target.candidateItemName) capturedBitmap else null
        SetCompletionStudioSheet(
            collection = liveCol,
            candidateName = target.candidateItemName,
            candidateSlotLabel = target.matchedSlotLabel,
            candidateBitmap = matchingBitmap,
            candidateImageUrl = target.candidateImageUrl,
            candidateBuyPrice = target.candidateBuyPrice,
            candidateMarketPrice = target.candidateMarketPrice,
            showcaseState = showcaseState,
            setAppraisalState = setAppraisalState,
            onGenerateShowcase = { style ->
                communityViewModel.generateShowcaseAndSetAppraisal(
                    context = context,
                    collection = liveCol,
                    candidateName = target.candidateItemName,
                    candidateBitmap = matchingBitmap,
                    candidateBuyPrice = target.candidateBuyPrice,
                    candidateMarketPrice = target.candidateMarketPrice,
                    stagingStyle = style
                )
            },
            onRefreshAppraisal = {
                communityViewModel.refreshSetAppraisalOnly(
                    collection = liveCol,
                    candidateName = target.candidateItemName,
                    candidateBuyPrice = target.candidateBuyPrice,
                    candidateMarketPrice = target.candidateMarketPrice
                )
            },
            onPinCandidateToSet = {
                communityViewModel.pinPieceToCollection(
                    collection = liveCol,
                    piece = CollectionOwnedPiece(
                        slotLabel = target.matchedSlotLabel,
                        title = target.candidateItemName,
                        imageUrl = target.candidateImageUrl,
                        sourceType = "SCAN_LOG",
                        sourceId = "",
                        estimatedValue = target.candidateMarketPrice,
                        buyCost = target.candidateBuyPrice
                    )
                )
            },
            onDismiss = {
                studioMatchTarget = null
                communityViewModel.resetShowcasePreview()
            }
        )
    }
}
