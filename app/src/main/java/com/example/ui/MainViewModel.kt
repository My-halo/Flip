package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.api.AutoRadarPreview
import com.example.data.api.CapturedImageBuffer
import com.example.data.api.GeminiThriftScanner
import com.example.data.api.ThriftScanResult
import com.example.data.database.ThriftDatabase
import com.example.data.FoundItem
import com.example.data.model.GarageCluster
import com.example.data.model.GrippedItem
import com.example.data.model.LiveYardSaleStream
import com.example.data.model.LocalBuyerBounty
import com.example.data.model.SponsorAuthenticator
import com.example.data.model.SovereignVaultShipment
import com.example.data.repository.FoundItemRepository
import com.example.data.repository.GrippedItemRepository
import com.example.data.repository.SovereignEscrowRepository
import com.example.data.repository.ThemePreferencesRepository
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.RusticPaletteMode
import com.example.ui.theme.RusticTextureMode
import com.example.ui.theme.RusticThemeSettings
import com.example.ui.theme.RusticTypographyProfile
import com.example.util.LocalScanLogStorage
import com.example.util.PerformanceOptimizer
import com.example.util.SoundHapticHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ScannerAnalysisUiState {
    data object Idle : ScannerAnalysisUiState
    data class Analyzing(val message: String = "Analyzing buffer & live market comps...") : ScannerAnalysisUiState
    data class Success(val result: ThriftScanResult) : ScannerAnalysisUiState
    data class Error(val message: String, val canRetry: Boolean = true) : ScannerAnalysisUiState
}

data class PendingEscrowItem(
    val itemName: String,
    val declaredValue: Double,
    val category: String = "Vintage / Collectible",
    val preExistingDamageNotes: String = "",
    val counterpartyCodeId: String = ""
)

data class SampleRackItem(
    val title: String,
    val category: String,
    val previewPriceTag: String,
    val drawableRes: Int,
    val scanResult: ThriftScanResult,
    val storeType: String = "Thrift"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GrippedItemRepository
    private val foundItemRepository: FoundItemRepository
    private val themePreferencesRepository = ThemePreferencesRepository(application)
    private val escrowRepository = SovereignEscrowRepository()
    private val soundHapticHelper = SoundHapticHelper(application)

    init {
        val db = ThriftDatabase.getDatabase(application)
        repository = GrippedItemRepository(db.grippedItemDao())
        foundItemRepository = FoundItemRepository(db.foundItemDao())
        viewModelScope.launch {
            themePreferencesRepository.chameleonMoodFlow.collect { savedMood ->
                _selectedChameleonMood.value = savedMood
            }
        }
    }

    val rusticThemeSettings: StateFlow<RusticThemeSettings> =
        themePreferencesRepository.themeSettingsFlow
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = RusticThemeSettings()
            )

    val sponsorAuthenticators: List<SponsorAuthenticator> = escrowRepository.sponsorAuthenticators
    val vaultShipments: StateFlow<List<SovereignVaultShipment>> = escrowRepository.shipments

    private val _pendingEscrowItem = MutableStateFlow<PendingEscrowItem?>(null)
    val pendingEscrowItem: StateFlow<PendingEscrowItem?> = _pendingEscrowItem.asStateFlow()

    val stashedItems: StateFlow<List<GrippedItem>> = repository.allItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val foundItemsHistory: StateFlow<List<FoundItem>> = foundItemRepository.allFoundItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Scanner UI states
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _analysisUiState = MutableStateFlow<ScannerAnalysisUiState>(ScannerAnalysisUiState.Idle)
    val analysisUiState: StateFlow<ScannerAnalysisUiState> = _analysisUiState.asStateFlow()

    private val _currentScanResult = MutableStateFlow<ThriftScanResult?>(null)
    val currentScanResult: StateFlow<ThriftScanResult?> = _currentScanResult.asStateFlow()

    private val _showResultSheet = MutableStateFlow(false)
    val showResultSheet: StateFlow<Boolean> = _showResultSheet.asStateFlow()

    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _stagedPrimaryBuffer = MutableStateFlow<CapturedImageBuffer?>(null)
    val stagedPrimaryBuffer: StateFlow<CapturedImageBuffer?> = _stagedPrimaryBuffer.asStateFlow()

    private val _stagedPrimaryBitmap = MutableStateFlow<Bitmap?>(null)
    val stagedPrimaryBitmap: StateFlow<Bitmap?> = _stagedPrimaryBitmap.asStateFlow()

    private val _autoRadarEnabled = MutableStateFlow(false)
    val autoRadarEnabled: StateFlow<Boolean> = _autoRadarEnabled.asStateFlow()

    private val _autoRadarPreview = MutableStateFlow<AutoRadarPreview?>(null)
    val autoRadarPreview: StateFlow<AutoRadarPreview?> = _autoRadarPreview.asStateFlow()

    private val _isAutoRadarAnalyzing = MutableStateFlow(false)
    val isAutoRadarAnalyzing: StateFlow<Boolean> = _isAutoRadarAnalyzing.asStateFlow()

    private val _autoRadarError = MutableStateFlow<String?>(null)
    val autoRadarError: StateFlow<String?> = _autoRadarError.asStateFlow()

    // Phone Speed / Low-RAM Optimizer state
    private val _performanceBoostMode = MutableStateFlow(PerformanceOptimizer.isDeviceLowMemory(application))
    val performanceBoostMode: StateFlow<Boolean> = _performanceBoostMode.asStateFlow()

    private val _availableRamMb = MutableStateFlow(PerformanceOptimizer.formatAvailableRamMb(application))
    val availableRamMb: StateFlow<Int> = _availableRamMb.asStateFlow()

    private val _activeLoggedFoundItemId = MutableStateFlow<Long?>(null)
    val activeLoggedFoundItemId: StateFlow<Long?> = _activeLoggedFoundItemId.asStateFlow()

    private val _activeLoggedImagePath = MutableStateFlow("")

    private val _openLocalLogTabRequested = MutableStateFlow(false)
    val openLocalLogTabRequested: StateFlow<Boolean> = _openLocalLogTabRequested.asStateFlow()

    private var lastAnalyzedBuffers: Pair<CapturedImageBuffer, CapturedImageBuffer?>? = null
    private var lastAskingPriceOverride: Double? = null
    private var autoRadarJob: Job? = null

    // Mode: "THRIFT" or "GROCERY"
    private val _scannerCategoryMode = MutableStateFlow("THRIFT")
    val scannerCategoryMode: StateFlow<String> = _scannerCategoryMode.asStateFlow()

    // Chameleon Background & Buyer Psychology state
    private val _selectedChameleonMood = MutableStateFlow(ChameleonMood.AUTO)
    val selectedChameleonMood: StateFlow<ChameleonMood> = _selectedChameleonMood.asStateFlow()

    private val _activeScreenName = MutableStateFlow("SCANNER")
    val activeScreenName: StateFlow<String> = _activeScreenName.asStateFlow()

    fun setActiveScreenName(name: String) {
        _activeScreenName.value = name
    }

    fun setChameleonMood(mood: ChameleonMood) {
        _selectedChameleonMood.value = mood
        viewModelScope.launch {
            themePreferencesRepository.setChameleonMood(mood)
        }
    }

    fun cycleChameleonMood() {
        val all = ChameleonMood.values()
        val nextIndex = (all.indexOf(_selectedChameleonMood.value) + 1) % all.size
        setChameleonMood(all[nextIndex])
    }

    fun setRusticPaletteMode(mode: RusticPaletteMode) {
        viewModelScope.launch {
            themePreferencesRepository.setPaletteMode(mode)
        }
    }

    fun setRusticTextureMode(mode: RusticTextureMode) {
        viewModelScope.launch {
            themePreferencesRepository.setTextureMode(mode)
        }
    }

    fun setRusticTypographyProfile(profile: RusticTypographyProfile) {
        viewModelScope.launch {
            themePreferencesRepository.setTypographyProfile(profile)
        }
    }

    fun getEffectiveChameleonMood(): ChameleonMood {
        val selected = _selectedChameleonMood.value
        if (selected != ChameleonMood.AUTO) return selected

        val scan = _currentScanResult.value
        if (scan != null) {
            return when {
                scan.gripScore >= 85 || scan.rarityTier.contains("Grail", ignoreCase = true) -> ChameleonMood.MIDAS_GOLD
                scan.storeType.contains("Grocery", ignoreCase = true) || _scannerCategoryMode.value == "GROCERY" -> ChameleonMood.ELECTRIC_COBALT
                scan.verdict.contains("PASS", ignoreCase = true) -> ChameleonMood.RUBY_FLASH
                else -> ChameleonMood.VINTAGE_MOSS
            }
        }

        return when (_activeScreenName.value) {
            "LIVE" -> ChameleonMood.RUBY_FLASH
            "CLUSTERS" -> ChameleonMood.SUNSET_AMBER
            else -> if (_scannerCategoryMode.value == "GROCERY") ChameleonMood.ELECTRIC_COBALT else ChameleonMood.VINTAGE_MOSS
        }
    }

    // Membership state
    private val _currentMembershipTier = MutableStateFlow("Pack Rat Pro")
    val currentMembershipTier: StateFlow<String> = _currentMembershipTier.asStateFlow()

    // Alert settings
    private val _minProfitAlert = MutableStateFlow(25.0)
    val minProfitAlert: StateFlow<Double> = _minProfitAlert.asStateFlow()

    private val _minGripScoreAlert = MutableStateFlow(75)
    val minGripScoreAlert: StateFlow<Int> = _minGripScoreAlert.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(true)
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    // Calculator state
    private val _calcThriftPrice = MutableStateFlow("5.99")
    val calcThriftPrice: StateFlow<String> = _calcThriftPrice.asStateFlow()

    private val _calcResalePrice = MutableStateFlow("65.00")
    val calcResalePrice: StateFlow<String> = _calcResalePrice.asStateFlow()

    private val _calcShipping = MutableStateFlow("6.00")
    val calcShipping: StateFlow<String> = _calcShipping.asStateFlow()

    private val _calcFeePercent = MutableStateFlow("13.0")
    val calcFeePercent: StateFlow<String> = _calcFeePercent.asStateFlow()

    // Garage Clusters
    private val _garageClusters = MutableStateFlow(
        listOf(
            GarageCluster(
                id = "cluster-1",
                neighborhoodName = "Sunrise Hills Multi-Family Yard Sale",
                activeHomesCount = 8,
                distanceMiles = 0.8,
                timeWindow = "Today 8:00 AM - 2:00 PM",
                topCategories = listOf("Vintage Streetwear", "Power Tools", "Retro Nintendo", "Pyrex/MCM"),
                addressSummary = "Starts at 4200 Sunrise Blvd & adjacent cul-de-sacs",
                isVerifiedCluster = true,
                specialHighlight = "Multi-family estate moving cleanout: 30 years of packed attic boxes!",
                pickerScore = 96,
                walkRouteEstimatedMins = 35
            ),
            GarageCluster(
                id = "cluster-2",
                neighborhoodName = "Oakridge Subdivision Moving Sale Cluster",
                activeHomesCount = 6,
                distanceMiles = 1.4,
                timeWindow = "Today 9:00 AM - 3:00 PM",
                topCategories = listOf("Vintage Audio & Vinyl", "Mid-Century Furniture", "Ceramics"),
                addressSummary = "Oakridge Dr & Maple Way loop",
                isVerifiedCluster = true,
                specialHighlight = "Retired audiophile selling 400+ vinyl records and tube amp components.",
                pickerScore = 92,
                walkRouteEstimatedMins = 25
            ),
            GarageCluster(
                id = "cluster-3",
                neighborhoodName = "Highland Estates Hoard Cleanout",
                activeHomesCount = 4,
                distanceMiles = 2.1,
                timeWindow = "Today 7:30 AM - 1:00 PM",
                topCategories = listOf("Vintage Denim", "Antique Toys & Diecast", "Silverplate & 925"),
                addressSummary = "Highland Park Cir",
                isVerifiedCluster = true,
                specialHighlight = "Barn and garage packed with 1970s-90s collectibles untouched for decades.",
                pickerScore = 94,
                walkRouteEstimatedMins = 20
            ),
            GarageCluster(
                id = "cluster-4",
                neighborhoodName = "Meadowview Block Yard Sale",
                activeHomesCount = 10,
                distanceMiles = 3.6,
                timeWindow = "Today 8:30 AM - 4:00 PM",
                topCategories = listOf("Books & Comics", "Board Games", "Kitchenware", "Camping Gear"),
                addressSummary = "Meadowview Terrace & 14th Ave",
                isVerifiedCluster = false,
                specialHighlight = "Full block community yard sale with neighborhood BBQ.",
                pickerScore = 88,
                walkRouteEstimatedMins = 45
            )
        )
    )
    val garageClusters: StateFlow<List<GarageCluster>> = _garageClusters.asStateFlow()

    // Live Yard Sale Streams
    private val _liveStreams = MutableStateFlow(
        listOf(
            LiveYardSaleStream(
                id = "stream-1",
                hostName = "Mike & Lisa's Attic Hoard",
                saleTitle = "Downsizing 25-Year Pack Rat Attic! Huge Retro Games & Clothes",
                viewerCount = 68,
                currentItemTitle = "Vintage 1989 Nintendo Game Boy + Tetris",
                currentItemPrice = 65.0,
                distanceMiles = 0.9,
                pickupCity = "Maplewood (Porch Box Pickup)",
                totalItemsLeft = 24,
                isLiveNow = true,
                recentChatSnippet = "Sarah: Is the screen lens scratched?"
            ),
            LiveYardSaleStream(
                id = "stream-2",
                hostName = "Vintage Val's Living Room Yard Sale",
                saleTitle = "No Sun, No Posters! Streaming Mid-Century Glass & Pyrex",
                viewerCount = 42,
                currentItemTitle = "Pyrex Gooseberry Cinderella Mixing Bowl",
                currentItemPrice = 40.0,
                distanceMiles = 1.7,
                pickupCity = "Oak Ridge (Driveway Box)",
                totalItemsLeft = 18,
                isLiveNow = true,
                recentChatSnippet = "Dave: GRIPPED for $40!"
            ),
            LiveYardSaleStream(
                id = "stream-3",
                hostName = "Garage Dave's Tool & Tech Clearout",
                saleTitle = "Garage Shelf Liquidator: Milwaukee Tools, Cameras, Audio",
                viewerCount = 89,
                currentItemTitle = "Olympus 35mm Point-and-Shoot Film Camera",
                currentItemPrice = 35.0,
                distanceMiles = 2.4,
                pickupCity = "West End (Contactless Porch)",
                totalItemsLeft = 32,
                isLiveNow = true,
                recentChatSnippet = "Alex: Does the flash work?"
            )
        )
    )
    val liveStreams: StateFlow<List<LiveYardSaleStream>> = _liveStreams.asStateFlow()

    // Local Buyer Bounties
    private val _buyerBounties = MutableStateFlow(
        listOf(
            LocalBuyerBounty(
                id = "bounty-1",
                buyerName = "Dave W. (Verified Collector)",
                buyerAvatarInitial = "D",
                itemWanted = "Vintage 90s Band Graphic Tees (Size L/XL)",
                category = "Vintage Clothing",
                offeringPriceRange = "$60 - $220 Cash",
                maxBudget = 220.0,
                distanceMiles = 1.2,
                timeRemaining = "Active 2h left",
                notes = "Will pay cash immediately today. Looking for Nirvana, Soundgarden, Metallica, Rap tees.",
                urgency = "High Demand ⚡"
            ),
            LocalBuyerBounty(
                id = "bounty-2",
                buyerName = "Sarah K. (MCM Restorer)",
                buyerAvatarInitial = "S",
                itemWanted = "Amish Butterprint or Pink Gooseberry Pyrex",
                category = "Ceramics & Glass",
                offeringPriceRange = "$35 - $90 Cash",
                maxBudget = 90.0,
                distanceMiles = 2.4,
                timeRemaining = "Active 4h left",
                notes = "Paying instant cash on porch pickup for any undamaged patterned Pyrex bowls.",
                urgency = "Immediate Pickup"
            ),
            LocalBuyerBounty(
                id = "bounty-3",
                buyerName = "Marcus T. (Streetwear Flipper)",
                buyerAvatarInitial = "M",
                itemWanted = "Carhartt J97 Detroit or Chore Canvas Jackets",
                category = "Vintage Clothing",
                offeringPriceRange = "$80 - $150 Cash",
                maxBudget = 150.0,
                distanceMiles = 3.1,
                timeRemaining = "Active 5h left",
                notes = "Fading and distressing preferred. Made in USA tags are instant buy.",
                urgency = "High Demand ⚡"
            ),
            LocalBuyerBounty(
                id = "bounty-4",
                buyerName = "Retro Audio Lab",
                buyerAvatarInitial = "R",
                itemWanted = "Sony Sports Walkmans & Cassette Players",
                category = "Retro Tech & Gaming",
                offeringPriceRange = "$40 - $120 Cash",
                maxBudget = 120.0,
                distanceMiles = 4.2,
                timeRemaining = "Active 6h left",
                notes = "Looking for yellow Sony Sports models. Working or broken for parts accepted.",
                urgency = "Cash in Hand"
            )
        )
    )
    val buyerBounties: StateFlow<List<LocalBuyerBounty>> = _buyerBounties.asStateFlow()

    // Test racks with realistic vintage & grocery items
    val sampleRackItems = listOf(
        SampleRackItem(
            title = "1993 Nirvana In Utero Tee",
            category = "Vintage Clothing",
            previewPriceTag = "$4.99",
            drawableRes = R.drawable.img_rustic_antique_hero,
            scanResult = ThriftScanResult(
                itemName = "1993 Nirvana In Utero Brockum Promo Tee",
                brand = "Brockum / Giant",
                category = "Vintage Clothing",
                era = "1993 (Grunge Era)",
                estimatedThriftPrice = 4.99,
                estimatedMarketPrice = 295.00,
                gripScore = 98,
                verdict = "INSTANT GRIP 🔥",
                verdictReason = "Holy grail band tee. Single stitch sleeve & hem, authentic 1993 copyright with zero dry rot.",
                keyDetails = listOf("Single-stitch sleeves & hem", "Brockum Made in USA tag", "1993 Geffen Records copyright", "Natural vintage sun fade"),
                recommendedPlatform = "Local Buyer / Grailed",
                flipTip = "Dave W. (1.2 mi away) is offering $220 cash right now!",
                isAiGenerated = true,
                storeType = "Thrift Shop",
                authenticityRating = "100% Verified Authentic Vintage",
                rarityTier = "Ultra Grail 🔥",
                rarityScore = 98,
                localBuyersNearCount = 5,
                localTopCashOffer = 220.0
            ),
            storeType = "Thrift"
        ),
        SampleRackItem(
            title = "Trader Joe's Pastel Mini Tote",
            category = "Grocery & Arbitrage",
            previewPriceTag = "$2.99",
            drawableRes = R.drawable.img_rustic_leather_vault,
            scanResult = ThriftScanResult(
                itemName = "Trader Joe's Mini Canvas Tote (Viral Drop)",
                brand = "Trader Joe's Exclusive",
                category = "Grocery & Arbitrage",
                era = "Seasonal 2024",
                estimatedThriftPrice = 2.99,
                estimatedMarketPrice = 28.00,
                gripScore = 94,
                verdict = "INSTANT GRIP 🔥",
                verdictReason = "Viral retail drop. Complete nationwide stockout; secondary market buyers paying 10x retail.",
                keyDetails = listOf("Original TJ hangtag attached", "Pastel colorway", "High velocity resale on Mercari", "Instant cash flip"),
                recommendedPlatform = "Local Cash / Mercari",
                flipTip = "Local buyer offered $20 cash for quick pickup today.",
                isAiGenerated = true,
                storeType = "Grocery Store",
                authenticityRating = "Store Barcode Verified",
                rarityTier = "Viral Scarcity 🔥",
                rarityScore = 91,
                localBuyersNearCount = 8,
                localTopCashOffer = 20.0
            ),
            storeType = "Grocery"
        ),
        SampleRackItem(
            title = "90s Carhartt Detroit Jacket",
            category = "Vintage Workwear",
            previewPriceTag = "$12.99",
            drawableRes = R.drawable.img_rustic_antique_hero,
            scanResult = ThriftScanResult(
                itemName = "Vintage J97 Detroit Blanket-Lined Jacket",
                brand = "Carhartt (Made in USA)",
                category = "Vintage Clothing",
                era = "Late 1990s",
                estimatedThriftPrice = 12.99,
                estimatedMarketPrice = 175.00,
                gripScore = 94,
                verdict = "INSTANT GRIP 🔥",
                verdictReason = "Made in USA J97 Duck canvas jacket with blanket lining. Huge global streetwear demand.",
                keyDetails = listOf("Crafted with Pride USA union tag", "Authentic corduroy collar", "Distressed honey patina on sleeves", "Smooth brass zipper"),
                recommendedPlatform = "Local Buyer / Depop",
                flipTip = "Marcus T. (3.1 mi away) will pay $140 cash today.",
                isAiGenerated = true,
                storeType = "Thrift Shop",
                authenticityRating = "100% Verified Union Made",
                rarityTier = "Rare",
                rarityScore = 88,
                localBuyersNearCount = 7,
                localTopCashOffer = 140.0
            ),
            storeType = "Thrift"
        ),
        SampleRackItem(
            title = "Pyrex Butterprint Cinderella Bowl",
            category = "Ceramics & Glass",
            previewPriceTag = "$6.99",
            drawableRes = R.drawable.img_vintage_curio,
            scanResult = ThriftScanResult(
                itemName = "Pyrex Butterprint Turquoise Cinderella #444",
                brand = "Corning / Pyrex USA",
                category = "Ceramics & Glass",
                era = "1957 - 1968",
                estimatedThriftPrice = 6.99,
                estimatedMarketPrice = 85.00,
                gripScore = 89,
                verdict = "SOLID FLIP 💰",
                verdictReason = "Highly collectible Amish Butterprint in vivid turquoise. No dishwasher etching.",
                keyDetails = listOf("Embossed bottom stamp '444 4 QT'", "High shine milk glass finish", "Zero chip damage on handle spouts", "Sought-after pattern"),
                recommendedPlatform = "Local Buyer / eBay",
                flipTip = "Sarah K. (2.4 mi away) is hunting this exact pattern.",
                isAiGenerated = true,
                storeType = "Garage Cluster",
                authenticityRating = "100% Genuine 1950s Corning",
                rarityTier = "Rare",
                rarityScore = 85,
                localBuyersNearCount = 4,
                localTopCashOffer = 60.0
            ),
            storeType = "Thrift"
        ),
        SampleRackItem(
            title = "Liquidated Pokémon Booster Pack",
            category = "Grocery & Arbitrage",
            previewPriceTag = "$3.49",
            drawableRes = R.drawable.img_rustic_parchment_banner,
            scanResult = ThriftScanResult(
                itemName = "Pokémon 151 Booster Pack",
                brand = "Nintendo / TCG",
                category = "Grocery & Arbitrage",
                era = "2023 Drop",
                estimatedThriftPrice = 3.49,
                estimatedMarketPrice = 14.50,
                gripScore = 90,
                verdict = "INSTANT GRIP 🔥",
                verdictReason = "Clearance grocery checkout rack liquidations! High liquidity and instant local buyer interest.",
                keyDetails = listOf("Factory foil crimp seals", "Tamper evident seal", "Charizard chase card potential", "High turnover"),
                recommendedPlatform = "Local Card Shop / Cash",
                flipTip = "Local card store or neighborhood buyer will pay $11 cash immediately.",
                isAiGenerated = true,
                storeType = "Grocery Store",
                authenticityRating = "Factory Sealed",
                rarityTier = "High Demand",
                rarityScore = 87,
                localBuyersNearCount = 8,
                localTopCashOffer = 11.0
            ),
            storeType = "Grocery"
        )
    )

    fun setScannerCategoryMode(mode: String) {
        _scannerCategoryMode.value = mode
    }

    fun setMembershipTier(tier: String) {
        _currentMembershipTier.value = tier
    }

    fun fulfillBounty(bountyId: String) {
        _buyerBounties.value = _buyerBounties.value.map { bounty ->
            if (bounty.id == bountyId) bounty.copy(isFulfilled = true) else bounty
        }
    }

    fun analyzeCapturedBuffer(
        primaryBuffer: CapturedImageBuffer,
        secondaryTagBuffer: CapturedImageBuffer? = null,
        askingPriceOverride: Double? = null
    ) {
        lastAnalyzedBuffers = primaryBuffer to secondaryTagBuffer
        lastAskingPriceOverride = askingPriceOverride
        viewModelScope.launch {
            _isScanning.value = true
            _analysisUiState.value = ScannerAnalysisUiState.Analyzing(
                if (secondaryTagBuffer != null) {
                    "Appraising item + tag buffers with live web comps..."
                } else {
                    "Appraising captured buffer with live web comps..."
                }
            )
            val preparedBitmap = withContext(Dispatchers.Default) {
                primaryBuffer.toPreparedBitmap(maxDimension = 1024)
            }
            _capturedBitmap.value = preparedBitmap
            _stagedPrimaryBuffer.value = null
            _stagedPrimaryBitmap.value = null

            try {
                val result = GeminiThriftScanner.analyzeImageBuffer(
                    primaryBuffer = primaryBuffer,
                    secondaryTagBuffer = secondaryTagBuffer,
                    mode = _scannerCategoryMode.value,
                    askingPriceOverride = askingPriceOverride
                )
                _currentScanResult.value = result
                _analysisUiState.value = ScannerAnalysisUiState.Success(result)
                _showResultSheet.value = true
                autoLogScannedItem(result, preparedBitmap)

                if (result.gripScore >= _minGripScoreAlert.value || result.estimatedProfit >= _minProfitAlert.value) {
                    if (_soundEnabled.value || _vibrationEnabled.value) {
                        soundHapticHelper.triggerGripAlert(result.gripScore)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _analysisUiState.value = ScannerAnalysisUiState.Error(
                    message = e.localizedMessage ?: "Failed to analyze captured image buffer.",
                    canRetry = true
                )
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun stagePrimaryBufferForTagShot(buffer: CapturedImageBuffer) {
        viewModelScope.launch {
            _stagedPrimaryBuffer.value = buffer
            _stagedPrimaryBitmap.value = withContext(Dispatchers.Default) {
                buffer.toPreparedBitmap(maxDimension = 512)
            }
        }
    }

    fun clearStagedBuffer() {
        _stagedPrimaryBuffer.value = null
        _stagedPrimaryBitmap.value = null
    }

    fun retryLastBufferAnalysis() {
        val pair = lastAnalyzedBuffers ?: return
        analyzeCapturedBuffer(
            primaryBuffer = pair.first,
            secondaryTagBuffer = pair.second,
            askingPriceOverride = lastAskingPriceOverride
        )
    }

    fun dismissAnalysisError() {
        if (_analysisUiState.value is ScannerAnalysisUiState.Error) {
            _analysisUiState.value = ScannerAnalysisUiState.Idle
        }
    }

    fun reportCaptureError(message: String) {
        _isScanning.value = false
        _analysisUiState.value = ScannerAnalysisUiState.Error(
            message = message,
            canRetry = lastAnalyzedBuffers != null
        )
    }

    fun updateStickerAskingPrice(newAskingPrice: Double) {
        val current = _currentScanResult.value ?: return
        val updated = current.withAskingPrice(newAskingPrice)
        _currentScanResult.value = updated
        if (_analysisUiState.value is ScannerAnalysisUiState.Success) {
            _analysisUiState.value = ScannerAnalysisUiState.Success(updated)
        }
        val activeId = _activeLoggedFoundItemId.value
        if (activeId != null) {
            viewModelScope.launch {
                foundItemRepository.updateScanStickerPrice(
                    id = activeId,
                    thriftPrice = updated.estimatedThriftPrice,
                    gripScore = updated.gripScore,
                    verdict = updated.verdict
                )
            }
        }
    }

    fun onAutoRadarFrameReceived(frameBuffer: CapturedImageBuffer) {
        if (!_autoRadarEnabled.value || _isScanning.value || _showResultSheet.value) return
        if (autoRadarJob?.isActive == true) return

        autoRadarJob = viewModelScope.launch {
            _isAutoRadarAnalyzing.value = true
            _autoRadarError.value = null
            try {
                val preview = GeminiThriftScanner.analyzeAutoRadarBuffer(
                    frameBuffer = frameBuffer,
                    mode = _scannerCategoryMode.value
                )
                if (_autoRadarEnabled.value) {
                    _autoRadarPreview.value = preview
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _autoRadarError.value = e.localizedMessage ?: "Auto-Radar check paused"
            } finally {
                _isAutoRadarAnalyzing.value = false
            }
        }
    }

    fun promoteAutoRadarToFullAppraisal() {
        val preview = _autoRadarPreview.value ?: return
        analyzeCapturedBuffer(primaryBuffer = preview.buffer)
    }

    fun scanBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val buffer = withContext(Dispatchers.Default) {
                CapturedImageBuffer.fromBitmap(bitmap)
            }
            analyzeCapturedBuffer(primaryBuffer = buffer)
        }
    }

    fun scanSampleItem(sample: SampleRackItem) {
        viewModelScope.launch {
            _isScanning.value = true
            var decodedBitmap: Bitmap? = null
            try {
                decodedBitmap = withContext(Dispatchers.IO) {
                    PerformanceOptimizer.decodeSampledResource(
                        context = getApplication(),
                        resId = sample.drawableRes,
                        maxDimension = 640
                    )
                }
                _capturedBitmap.value = decodedBitmap
            } catch (e: Exception) {
                _capturedBitmap.value = null
            }

            kotlinx.coroutines.delay(if (_performanceBoostMode.value) 180 else 420)
            _currentScanResult.value = sample.scanResult
            _analysisUiState.value = ScannerAnalysisUiState.Success(sample.scanResult)
            _showResultSheet.value = true
            _isScanning.value = false
            autoLogScannedItem(sample.scanResult, decodedBitmap)

            if (sample.scanResult.gripScore >= _minGripScoreAlert.value) {
                if (_soundEnabled.value || _vibrationEnabled.value) {
                    soundHapticHelper.triggerGripAlert(sample.scanResult.gripScore)
                }
            }
        }
    }

    fun togglePerformanceBoost() {
        val next = !_performanceBoostMode.value
        _performanceBoostMode.value = next
        if (next) {
            trimRuntimeCaches()
        } else {
            _availableRamMb.value = PerformanceOptimizer.formatAvailableRamMb(getApplication())
        }
    }

    fun trimRuntimeCaches() {
        autoRadarJob?.cancel()
        _autoRadarPreview.value = null
        _isAutoRadarAnalyzing.value = false
        if (!_showResultSheet.value) {
            _capturedBitmap.value = null
        }
        System.gc()
        _availableRamMb.value = PerformanceOptimizer.formatAvailableRamMb(getApplication())
    }

    fun dismissResultSheet() {
        _showResultSheet.value = false
    }

    fun requestOpenLocalScanLog() {
        _openLocalLogTabRequested.value = true
    }

    fun consumeOpenLocalScanLogRequest() {
        _openLocalLogTabRequested.value = false
    }

    private fun buildAiDescription(result: ThriftScanResult): String {
        val reason = result.verdictReason.trim()
        val details = result.keyDetails
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString(" • ")
        return when {
            reason.isNotBlank() && details.isNotBlank() -> "$reason ($details)"
            reason.isNotBlank() -> reason
            details.isNotBlank() -> details
            else -> result.flipTip.trim()
        }
    }

    private suspend fun autoLogScannedItem(result: ThriftScanResult, bitmap: Bitmap?) {
        val localImagePath = LocalScanLogStorage.saveScanThumbnail(getApplication(), bitmap)
        val now = System.currentTimeMillis()
        val foundEntry = FoundItem(
            name = result.itemName,
            estimatedPrice = result.estimatedMarketPrice,
            rarityScore = result.rarityScore.toDouble(),
            timestamp = now,
            imageUrl = localImagePath,
            brand = result.brand,
            category = result.category,
            era = result.era,
            thriftPrice = result.estimatedThriftPrice,
            gripScore = result.gripScore,
            verdict = result.verdict,
            recommendedPlatform = result.recommendedPlatform,
            flipTip = result.flipTip,
            storeType = result.storeType,
            isStashed = false,
            sourceMode = _scannerCategoryMode.value,
            isAiGenerated = result.isAiGenerated,
            aiDescription = buildAiDescription(result)
        )
        val insertedId = foundItemRepository.insertItem(foundEntry)
        _activeLoggedFoundItemId.value = insertedId
        _activeLoggedImagePath.value = localImagePath

        // Sync if sticker price was edited while disk logging was finishing
        val latest = _currentScanResult.value
        if (latest != null && latest.itemName == result.itemName &&
            latest.estimatedThriftPrice != result.estimatedThriftPrice
        ) {
            foundItemRepository.updateScanStickerPrice(
                id = insertedId,
                thriftPrice = latest.estimatedThriftPrice,
                gripScore = latest.gripScore,
                verdict = latest.verdict
            )
        }
    }

    fun stashCurrentResult(notes: String = "") {
        val result = _currentScanResult.value ?: return
        viewModelScope.launch {
            val savedPath = _activeLoggedImagePath.value
            val item = GrippedItem(
                title = result.itemName,
                brand = result.brand,
                category = result.category,
                era = result.era,
                buyPrice = result.estimatedThriftPrice,
                estResalePrice = result.estimatedMarketPrice,
                gripScore = result.gripScore,
                verdict = result.verdict,
                keyDetails = result.keyDetails.joinToString(" • "),
                recommendedPlatform = result.recommendedPlatform,
                notes = if (notes.isNotBlank()) notes else result.flipTip,
                imagePath = savedPath,
                sampleImageRes = R.drawable.img_rustic_antique_hero,
                status = "In Cart",
                rarityTier = result.rarityTier,
                storeType = result.storeType,
                localBuyersCount = result.localBuyersNearCount
            )
            repository.insertItem(item)

            val now = System.currentTimeMillis()
            val activeId = _activeLoggedFoundItemId.value
            val existing = if (activeId != null) foundItemRepository.getItemById(activeId) else null
            if (existing != null) {
                foundItemRepository.updateItem(
                    existing.copy(
                        isStashed = true,
                        preExistingDamageNotes = if (notes.isNotBlank()) notes else existing.preExistingDamageNotes,
                        damageLoggedTimestamp = if (notes.isNotBlank()) now else existing.damageLoggedTimestamp
                    )
                )
            } else {
                val foundTreasure = FoundItem(
                    name = result.itemName,
                    estimatedPrice = result.estimatedMarketPrice,
                    rarityScore = result.rarityScore.toDouble(),
                    timestamp = now,
                    imageUrl = savedPath,
                    preExistingDamageNotes = notes,
                    damageLoggedTimestamp = if (notes.isNotBlank()) now else 0L,
                    brand = result.brand,
                    category = result.category,
                    era = result.era,
                    thriftPrice = result.estimatedThriftPrice,
                    gripScore = result.gripScore,
                    verdict = result.verdict,
                    recommendedPlatform = result.recommendedPlatform,
                    flipTip = result.flipTip,
                    storeType = result.storeType,
                    isStashed = true,
                    sourceMode = _scannerCategoryMode.value,
                    isAiGenerated = result.isAiGenerated,
                    aiDescription = buildAiDescription(result)
                )
                foundItemRepository.insertItem(foundTreasure)
            }

            _showResultSheet.value = false
        }
    }

    fun stashFoundItemToHaul(found: FoundItem) {
        if (found.isStashed) return
        viewModelScope.launch {
            val item = GrippedItem(
                title = found.name,
                brand = found.brand.ifBlank { "Recorded Entry" },
                category = found.category.ifBlank { "Curated Find" },
                era = found.era.ifBlank { "Vintage" },
                buyPrice = found.thriftPrice,
                estResalePrice = found.estimatedPrice,
                gripScore = found.effectiveGripScore,
                verdict = found.verdict.ifBlank { "LOGGED FIND" },
                keyDetails = "Promoted from Local Scan Log • ${found.formattedScanDate()}",
                recommendedPlatform = found.recommendedPlatform.ifBlank { "Collector Ledger" },
                notes = found.preExistingDamageNotes.ifBlank { found.flipTip },
                imagePath = found.imageUrl,
                sampleImageRes = R.drawable.img_rustic_antique_hero,
                status = "Gripped",
                rarityTier = if (found.rarityScore >= 85.0) "Rare" else "Notable",
                storeType = found.storeType
            )
            repository.insertItem(item)
            foundItemRepository.updateStashedStatus(found.id, true)
        }
    }

    fun reopenLoggedScan(found: FoundItem) {
        viewModelScope.launch {
            val thumbnail = LocalScanLogStorage.loadScanThumbnail(found.imageUrl)
            val reconstructed = ThriftScanResult(
                itemName = found.name,
                brand = found.brand.ifBlank { "Recorded Piece" },
                category = found.category.ifBlank { "Collector Log" },
                era = found.era.ifBlank { "Archive" },
                estimatedThriftPrice = found.thriftPrice,
                estimatedMarketPrice = found.estimatedPrice,
                gripScore = found.effectiveGripScore,
                verdict = found.verdict.ifBlank {
                    when {
                        found.effectiveGripScore >= 85 -> "INSTANT GRIP 🔥"
                        found.effectiveGripScore >= 70 -> "SOLID FLIP 💰"
                        else -> "MARGINAL ⚖️"
                    }
                },
                verdictReason = found.aiDescription.ifBlank { found.flipTip }.ifBlank {
                    "Re-opened from your offline Room Scan Log (${found.formattedScanDate()})."
                },
                keyDetails = listOfNotNull(
                    "Logged ${found.formattedScanDate()}",
                    found.preExistingDamageNotes.takeIf { it.isNotBlank() }?.let { "Condition: $it" }
                ),
                recommendedPlatform = found.recommendedPlatform.ifBlank { "Safe Drop / Collector Sale" },
                flipTip = found.flipTip.ifBlank { "Review condition notes or adjust store tag price before stashing or shipping." },
                isAiGenerated = found.isAiGenerated,
                storeType = found.storeType,
                rarityScore = found.rarityScore.toInt().coerceIn(0, 100)
            )
            _capturedBitmap.value = thumbnail
            _activeLoggedFoundItemId.value = found.id
            _activeLoggedImagePath.value = found.imageUrl
            _currentScanResult.value = reconstructed
            _analysisUiState.value = ScannerAnalysisUiState.Success(reconstructed)
            _showResultSheet.value = true
        }
    }

    fun deleteFoundItem(found: FoundItem) {
        viewModelScope.launch {
            foundItemRepository.deleteItemById(found.id)
            LocalScanLogStorage.deleteScanThumbnail(found.imageUrl)
            if (_activeLoggedFoundItemId.value == found.id) {
                _activeLoggedFoundItemId.value = null
            }
        }
    }

    fun clearFoundItemsLog() {
        viewModelScope.launch {
            foundItemRepository.clearAll()
            LocalScanLogStorage.clearAllThumbnails(getApplication())
            _activeLoggedFoundItemId.value = null
            _activeLoggedImagePath.value = ""
        }
    }

    fun updateItemStatus(item: GrippedItem, newStatus: String) {
        viewModelScope.launch {
            repository.updateItem(item.copy(status = newStatus))
        }
    }

    fun deleteItem(item: GrippedItem) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }

    fun addManualFind(
        title: String,
        brand: String,
        category: String,
        buyPrice: Double,
        resalePrice: Double,
        gripScore: Int,
        platform: String,
        notes: String
    ) {
        viewModelScope.launch {
            val item = GrippedItem(
                title = title,
                brand = brand,
                category = category,
                buyPrice = buyPrice,
                estResalePrice = resalePrice,
                gripScore = gripScore,
                recommendedPlatform = platform,
                notes = notes,
                sampleImageRes = R.drawable.img_rustic_antique_hero,
                status = "Gripped"
            )
            repository.insertItem(item)
        }
    }

    fun toggleAutoRadar() {
        val next = !_autoRadarEnabled.value
        _autoRadarEnabled.value = next
        if (!next) {
            autoRadarJob?.cancel()
            _autoRadarPreview.value = null
            _autoRadarError.value = null
            _isAutoRadarAnalyzing.value = false
        }
    }

    fun updateMinProfitAlert(value: Double) { _minProfitAlert.value = value }
    fun updateMinGripScoreAlert(value: Int) { _minGripScoreAlert.value = value }
    fun toggleSound() { _soundEnabled.value = !_soundEnabled.value }
    fun toggleVibration() { _vibrationEnabled.value = !_vibrationEnabled.value }

    fun updateCalcThriftPrice(v: String) { _calcThriftPrice.value = v }
    fun updateCalcResalePrice(v: String) { _calcResalePrice.value = v }
    fun updateCalcShipping(v: String) { _calcShipping.value = v }
    fun updateCalcFeePercent(v: String) { _calcFeePercent.value = v }

    fun initiateEscrowForItem(
        name: String,
        price: Double,
        category: String = "Rare / Custom Item",
        damageNotes: String = "",
        counterpartyCodeId: String = ""
    ) {
        _pendingEscrowItem.value = PendingEscrowItem(name, price, category, damageNotes, counterpartyCodeId)
    }

    fun recordFoundItemDamageNotes(itemId: Long, notes: String) {
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            foundItemRepository.updateDamageNotes(itemId, notes, timestamp)
        }
    }

    fun clearPendingEscrowItem() {
        _pendingEscrowItem.value = null
    }

    fun createVaultShipment(
        itemName: String,
        declaredValue: Double,
        authenticator: SponsorAuthenticator,
        preExistingDamageNotes: String,
        senderSignature: String,
        intakeOfficerName: String,
        intakeBadge: String,
        senderPostOffice: String,
        receiverCustomerCode: String,
        receiverPostOffice: String,
        insuranceCoverage: Double,
        privacyProtectionEnabled: Boolean = true,
        insuranceEnabled: Boolean = insuranceCoverage > 0.0
    ): SovereignVaultShipment {
        val shipment = escrowRepository.createShipment(
            itemName = itemName,
            declaredValue = declaredValue,
            authenticator = authenticator,
            preExistingDamageNotes = preExistingDamageNotes,
            senderSignature = senderSignature,
            intakeOfficerName = intakeOfficerName,
            intakeBadge = intakeBadge,
            senderPostOffice = senderPostOffice,
            receiverCustomerCode = receiverCustomerCode,
            receiverPostOffice = receiverPostOffice,
            insuranceCoverage = insuranceCoverage,
            privacyProtectionEnabled = privacyProtectionEnabled,
            insuranceEnabled = insuranceEnabled
        )
        _pendingEscrowItem.value = null
        return shipment
    }

    fun signOffReceiver(
        shipmentId: String,
        receiverName: String,
        destinationPoOfficerName: String = "Destination P.O. Clerk Verified",
        scannedBarcode: String = "",
        idVerified: Boolean = true,
        conditionApproved: Boolean = true
    ) {
        escrowRepository.signOffReceiver(
            shipmentId = shipmentId,
            receiverName = receiverName,
            destinationPoOfficerName = destinationPoOfficerName,
            scannedBarcode = scannedBarcode,
            idVerified = idVerified,
            conditionApproved = conditionApproved
        )
    }

    override fun onCleared() {
        super.onCleared()
        soundHapticHelper.release()
    }
}
