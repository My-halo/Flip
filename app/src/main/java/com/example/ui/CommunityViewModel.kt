package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.graphics.Bitmap
import com.example.data.api.CollectionAiShowcaseEngine
import com.example.data.api.GeminiThriftScanner
import com.example.data.api.StagingBackdropStyle
import com.example.data.api.ThriftScanResult
import com.example.data.model.AlertVenueType
import com.example.data.model.AreaAlert
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectionScanMatch
import com.example.data.model.CollectionSetAppraisal
import com.example.data.model.CollectorCollection
import com.example.data.model.FulfillmentOption
import com.example.data.model.InterestMatcherEngine
import com.example.data.model.LocationPrivacyChoice
import com.example.data.model.MemberProfile
import com.example.data.model.NegotiationMessage
import com.example.data.model.NegotiationThread
import com.example.data.model.PersonalizedAlertMatch
import com.example.data.model.PriceDropAlert
import com.example.data.model.PriceDropAlertStatus
import com.example.data.model.PriceDropMonitorEngine
import com.example.data.model.PriceDropPushMessage
import com.example.data.model.RefurbishPartnerTier
import com.example.data.model.RefurbishShopListing
import com.example.data.model.ScanWishlistMatch
import com.example.data.model.WishlistRule
import com.example.data.remote.FcmRegistrationHelper
import com.example.data.remote.PriceDropPushBus
import com.example.data.repository.CommunityRepository
import com.example.util.LocalScanLogStorage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ShowcaseGenUiState {
    data object Idle : ShowcaseGenUiState
    data object Loading : ShowcaseGenUiState
    data class Success(
        val bitmap: Bitmap,
        val style: StagingBackdropStyle,
        val collectionId: String
    ) : ShowcaseGenUiState
    data class Error(val message: String) : ShowcaseGenUiState
}

sealed interface SetAppraisalUiState {
    data object Idle : SetAppraisalUiState
    data object Loading : SetAppraisalUiState
    data class Success(val appraisal: CollectionSetAppraisal, val collectionId: String) : SetAppraisalUiState
    data class Error(val message: String) : SetAppraisalUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModel(
    private val repository: CommunityRepository,
    val currentUserId: String
) : ViewModel() {

    private fun unwrapFirestoreFailure(error: Throwable, fallback: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        val root = firestoreError ?: error
        Log.w(TAG, fallback, root)
        return UiState.Error(root.message ?: fallback)
    }

    val profileState: StateFlow<UiState<MemberProfile?>> = repository.observeMyProfile(currentUserId)
        .map<MemberProfile?, UiState<MemberProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to load member profile"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val wishlistsState: StateFlow<UiState<List<WishlistRule>>> = repository.observeMyWishlists(currentUserId)
        .map<List<WishlistRule>, UiState<List<WishlistRule>>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to load wishlists"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val areaAlertsState: StateFlow<UiState<List<AreaAlert>>> = repository.observeAreaAlerts(currentUserId)
        .map<List<AreaAlert>, UiState<List<AreaAlert>>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to observe area alerts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val negotiationsState: StateFlow<UiState<List<NegotiationThread>>> = repository.observeMyNegotiations(currentUserId)
        .map<List<NegotiationThread>, UiState<List<NegotiationThread>>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to load negotiations"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val personalizedMatches: StateFlow<List<PersonalizedAlertMatch>> = combine(
        areaAlertsState,
        profileState,
        wishlistsState
    ) { alertsUi, profileUi, wishlistsUi ->
        val alerts = (alertsUi as? UiState.Success)?.data ?: emptyList()
        val profile = (profileUi as? UiState.Success)?.data
        val wishlists = (wishlistsUi as? UiState.Success)?.data ?: emptyList()

        alerts.map { alert ->
            InterestMatcherEngine.scoreAlertForMember(alert, profile, wishlists)
        }.sortedWith(
            compareByDescending<PersonalizedAlertMatch> { it.matchScore }
                .thenByDescending { it.alert.createdAt?.toDate()?.time ?: 0L }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    private val _dismissedBannerAlertIds = MutableStateFlow<Set<String>>(emptySet())

    val activeMatchBanner: StateFlow<PersonalizedAlertMatch?> = combine(
        personalizedMatches,
        profileState,
        _dismissedBannerAlertIds
    ) { matches, profileUi, dismissed ->
        val profile = (profileUi as? UiState.Success)?.data
        if (profile != null && !profile.alertsEnabled) return@combine null
        matches.firstOrNull { match ->
            match.alert.id !in dismissed &&
                match.alert.status == "ACTIVE" &&
                (match.matchScore >= 35 || match.alert.isForSale)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _latestScanEntry = MutableStateFlow<Pair<String, ThriftScanResult>?>(null)
    private val _dismissedScanKeys = MutableStateFlow<Set<String>>(emptySet())
    private val _recentScanMatches = MutableStateFlow<List<ScanWishlistMatch>>(emptyList())
    val recentScanMatches: StateFlow<List<ScanWishlistMatch>> = _recentScanMatches.asStateFlow()

    val activeScanWishlistMatch: StateFlow<ScanWishlistMatch?> = combine(
        _latestScanEntry,
        profileState,
        wishlistsState,
        _dismissedScanKeys
    ) { scanEntry, profileUi, wishlistsUi, dismissedKeys ->
        val entry = scanEntry ?: return@combine null
        val (scanKey, scanResult) = entry
        if (scanKey in dismissedKeys) return@combine null
        val profile = (profileUi as? UiState.Success)?.data
        if (profile != null && !profile.alertsEnabled) return@combine null
        val wishlists = (wishlistsUi as? UiState.Success)?.data ?: emptyList()

        val match = InterestMatcherEngine.matchScannedItem(
            scan = scanResult,
            profile = profile,
            wishlists = wishlists,
            scanKey = scanKey
        )
        if (match != null && _recentScanMatches.value.none { it.scanKey == match.scanKey }) {
            _recentScanMatches.value = (listOf(match) + _recentScanMatches.value).take(20)
        }
        match
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _activeThreadId = MutableStateFlow<String?>(null)
    val activeThreadId: StateFlow<String?> = _activeThreadId.asStateFlow()

    val activeThread: StateFlow<NegotiationThread?> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null) flowOf(null)
            else repository.observeNegotiation(threadId, currentUserId).catch { emit(null) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val activeMessages: StateFlow<List<NegotiationMessage>> = _activeThreadId
        .flatMapLatest { threadId ->
            if (threadId == null) flowOf(emptyList())
            else repository.observeMessages(threadId, currentUserId).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val priceDropAlertsState: StateFlow<UiState<List<PriceDropAlert>>> = repository.observeMyPriceDropAlerts(currentUserId)
        .map<List<PriceDropAlert>, UiState<List<PriceDropAlert>>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to load price drop alerts"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val fcmTokenState: StateFlow<String?> = PriceDropPushBus.currentFcmToken
    val fcmTopicSubscribed: StateFlow<Boolean> = PriceDropPushBus.topicSubscribed
    val latestFcmPushMessage: StateFlow<PriceDropPushMessage?> = PriceDropPushBus.latestPushMessage

    private val _dismissedPriceDropBannerIds = MutableStateFlow<Set<String>>(emptySet())
    val activePriceDropBanner: StateFlow<PriceDropAlert?> = combine(
        priceDropAlertsState,
        _dismissedPriceDropBannerIds
    ) { alertsUi, dismissedIds ->
        val list = (alertsUi as? UiState.Success)?.data ?: emptyList()
        list.firstOrNull { alert ->
            alert.enabled && alert.triggered && alert.id !in dismissedIds
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _isCheckingPriceDrops = MutableStateFlow(false)
    val isCheckingPriceDrops: StateFlow<Boolean> = _isCheckingPriceDrops.asStateFlow()

    val collectionsState: StateFlow<UiState<List<CollectorCollection>>> = repository.observeMyCollections(currentUserId)
        .map<List<CollectorCollection>, UiState<List<CollectorCollection>>> { UiState.Success(it) }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            emit(unwrapFirestoreFailure(error, "Failed to load collections"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val refurbishShopsState: StateFlow<UiState<List<RefurbishShopListing>>> = repository.observeActiveRefurbishShops(currentUserId)
        .map<List<RefurbishShopListing>, UiState<List<RefurbishShopListing>>> { liveShops ->
            val merged = (liveShops + CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS)
                .distinctBy { it.id }
            UiState.Success(merged)
        }
        .catch { error ->
            val fs = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fs == null && error is CancellationException) throw error
            // Still surface founding guild spotlights if Firestore offline/unavailable while logging
            Log.w(TAG, "Falling back to guild spotlights while refurbish shops stream recovers", error)
            emit(UiState.Success(CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            UiState.Success(CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS)
        )

    private val _dismissedCollectionMatchKeys = MutableStateFlow<Set<String>>(emptySet())
    val activeCollectionMatchBanner: StateFlow<CollectionScanMatch?> = combine(
        _latestScanEntry,
        collectionsState,
        areaAlertsState,
        _dismissedCollectionMatchKeys
    ) { scanEntry, collectionsUi, alertsUi, dismissedKeys ->
        val collections = (collectionsUi as? UiState.Success)?.data ?: return@combine null
        if (collections.isEmpty()) return@combine null

        val scanMatch = scanEntry?.let { (key, scan) ->
            CollectionMatcherEngine.matchScanToCollections(scan, collections, key)
        }?.takeIf { it.matchKey !in dismissedKeys }

        if (scanMatch != null) return@combine scanMatch

        val alerts = (alertsUi as? UiState.Success)?.data.orEmpty()
            .filter { it.status == "ACTIVE" && it.finderUid != currentUserId }
        alerts.firstNotNullOfOrNull { alert ->
            CollectionMatcherEngine.matchAlertToCollections(alert, collections)
                ?.takeIf { it.matchKey !in dismissedKeys }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    private val _showcaseUiState = MutableStateFlow<ShowcaseGenUiState>(ShowcaseGenUiState.Idle)
    val showcaseUiState: StateFlow<ShowcaseGenUiState> = _showcaseUiState.asStateFlow()

    private val _setAppraisalUiState = MutableStateFlow<SetAppraisalUiState>(SetAppraisalUiState.Idle)
    val setAppraisalUiState: StateFlow<SetAppraisalUiState> = _setAppraisalUiState.asStateFlow()

    private val _actionStatusMessage = MutableStateFlow<String?>(null)
    val actionStatusMessage: StateFlow<String?> = _actionStatusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureMyProfile()
        }
    }

    fun currentMemberCodeId(): String {
        val profile = (profileState.value as? UiState.Success)?.data
        return profile?.memberCodeId ?: MemberProfile.generateMemberCode(currentUserId)
    }

    fun clearStatusMessage() {
        _actionStatusMessage.value = null
    }

    fun dismissMatchBanner(alertId: String) {
        _dismissedBannerAlertIds.value = _dismissedBannerAlertIds.value + alertId
    }

    fun broadcastScanAlert(
        itemName: String,
        brand: String,
        category: String,
        estimatedPrice: Double,
        askingPrice: Double,
        isForSale: Boolean,
        rarityScore: Double,
        venueType: AlertVenueType,
        venueName: String,
        locationPrivacy: LocationPrivacyChoice,
        areaZoneLabel: String,
        mapX: Double,
        mapY: Double,
        latitude: Double = 0.0,
        longitude: Double = 0.0,
        preExistingDamageNotes: String = "",
        linkedListingUrl: String = "",
        keywords: List<String> = emptyList(),
        isPublicToArea: Boolean = true,
        onPublished: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val codeId = currentMemberCodeId()
            val derivedKeywords = (keywords + listOf(brand, category) + itemName.split(" "))
                .map { it.trim().replace(Regex("[^a-zA-Z0-9\\-]"), "") }
                .filter { it.length >= 3 }
                .distinct()
                .take(10)

            val alert = AreaAlert(
                finderUid = currentUserId,
                finderCodeId = codeId,
                visibility = if (isPublicToArea) "AREA_MEMBERS" else "PRIVATE",
                itemName = itemName.ifBlank { "Vintage Curio" },
                brand = brand,
                category = category.ifBlank { "Vintage Curio" },
                estimatedPrice = estimatedPrice.coerceAtLeast(0.0),
                askingPrice = if (isForSale) askingPrice.coerceAtLeast(1.0) else 0.0,
                isForSale = isForSale,
                rarityScore = rarityScore.coerceIn(0.0, 100.0),
                venueType = venueType.wireValue,
                venueName = if (locationPrivacy == LocationPrivacyChoice.HIDDEN) "" else venueName,
                locationPrivacyMode = locationPrivacy.wireValue,
                areaZoneLabel = if (locationPrivacy == LocationPrivacyChoice.HIDDEN) {
                    "Blind P.O. Vault Ship Only"
                } else {
                    areaZoneLabel.ifBlank { "Northside Thrift District" }
                },
                mapX = mapX.coerceIn(0.08, 0.92),
                mapY = mapY.coerceIn(0.08, 0.92),
                latitude = if (locationPrivacy == LocationPrivacyChoice.EXACT_VENUE) latitude else 0.0,
                longitude = if (locationPrivacy == LocationPrivacyChoice.EXACT_VENUE) longitude else 0.0,
                preExistingDamageNotes = preExistingDamageNotes,
                damageLoggedMillis = if (preExistingDamageNotes.isNotBlank()) System.currentTimeMillis() else 0L,
                status = "ACTIVE",
                linkedListingUrl = linkedListingUrl.trim(),
                keywords = derivedKeywords
            )

            val res = repository.publishAreaAlert(alert)
            if (res.isSuccess) {
                repository.recordLearnedAffinity(category, derivedKeywords.take(4))
                val label = if (isForSale) {
                    "Alert fired for nearby members: ${alert.itemName} ($${askingPrice.toInt()}) • ID $codeId"
                } else {
                    "Logged scan to nearby area radar • ID $codeId"
                }
                _actionStatusMessage.value = label
                onPublished(res.getOrThrow())
            } else {
                _actionStatusMessage.value = "Could not publish area alert: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    fun evaluateScannedItem(scan: ThriftScanResult) {
        val key = "${scan.itemName}_${scan.brand}_${scan.estimatedThriftPrice}"
        _latestScannedIfNew(key, scan)
        viewModelScope.launch {
            repository.recordLearnedAffinity(scan.category, listOf(scan.brand, scan.era))
            checkPriceDropThresholdsForItem(
                itemName = scan.itemName,
                brand = scan.brand,
                category = scan.category,
                newValuation = scan.estimatedMarketPrice
            )
        }
    }

    fun syncFcmRegistration(context: Context) {
        viewModelScope.launch {
            FcmRegistrationHelper.syncTokenAndTopic(
                context = context.applicationContext,
                userId = currentUserId,
                repository = repository
            )
        }
    }

    fun armPriceDropAlertFromScan(
        scan: ThriftScanResult,
        targetThresholdPrice: Double
    ) {
        val baseline = if (scan.estimatedMarketPrice > 0.0) {
            scan.estimatedMarketPrice
        } else {
            scan.estimatedThriftPrice.coerceAtLeast(1.0)
        }
        val cleanThreshold = targetThresholdPrice.coerceIn(1.0, 1_000_000.0)
        val token = PriceDropPushBus.currentFcmToken.value ?: ""
        val topic = PriceDropAlert.defaultTopicForUser(currentUserId)

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createPriceDropAlert(
                itemName = scan.itemName,
                brand = scan.brand,
                category = scan.category,
                baselineMarketValue = baseline,
                targetThresholdPrice = cleanThreshold,
                fcmToken = token,
                fcmTopic = topic
            )
            if (res.isSuccess) {
                val created = res.getOrThrow()
                if (created.triggered) {
                    _dismissedPriceDropBannerIds.value = _dismissedPriceDropBannerIds.value - created.id
                    emitLocalThresholdPushMessage(created, created.currentMarketValue)
                }
                _actionStatusMessage.value =
                    "FCM Price Drop Alert armed for ${created.itemName} (target ≤ $${String.format("%.2f", cleanThreshold)})"
            } else {
                _actionStatusMessage.value =
                    "Could not arm price drop alert: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    private suspend fun checkPriceDropThresholdsForItem(
        itemName: String,
        brand: String,
        category: String,
        newValuation: Double
    ) {
        val alerts = (priceDropAlertsState.value as? UiState.Success)?.data ?: return
        val hits = PriceDropMonitorEngine.evaluateValuationUpdate(
            alerts = alerts,
            itemName = itemName,
            brand = brand,
            category = category,
            newValuation = newValuation
        )
        hits.forEach { hit ->
            applyValuationUpdateForAlertInternal(hit.alert, hit.newValuation)
        }
    }

    fun togglePriceDropAlert(alert: PriceDropAlert, enabled: Boolean) {
        viewModelScope.launch {
            val nextStatus = when {
                !enabled -> PriceDropAlertStatus.PAUSED.wireValue
                alert.triggered -> PriceDropAlertStatus.THRESHOLD_HIT.wireValue
                else -> PriceDropAlertStatus.MONITORING.wireValue
            }
            val res = repository.updatePriceDropAlert(
                alertId = alert.id,
                currentMarketValue = alert.currentMarketValue,
                targetThresholdPrice = alert.targetThresholdPrice,
                enabled = enabled,
                triggered = alert.triggered,
                triggeredCount = alert.triggeredCount,
                status = nextStatus,
                fcmToken = PriceDropPushBus.currentFcmToken.value ?: alert.fcmToken,
                fcmTopic = alert.fcmTopic.ifBlank { PriceDropAlert.defaultTopicForUser(currentUserId) }
            )
            if (res.isFailure) {
                _actionStatusMessage.value = "Toggle failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun updatePriceDropThreshold(alert: PriceDropAlert, newThreshold: Double) {
        val cleanThreshold = newThreshold.coerceIn(1.0, 1_000_000.0)
        viewModelScope.launch {
            val nowHit = PriceDropMonitorEngine.shouldTriggerThreshold(
                alert.copy(targetThresholdPrice = cleanThreshold),
                alert.currentMarketValue
            )
            val nextCount = if (nowHit && !alert.triggered) alert.triggeredCount + 1 else alert.triggeredCount
            val nextStatus = when {
                !alert.enabled -> PriceDropAlertStatus.PAUSED.wireValue
                nowHit -> PriceDropAlertStatus.THRESHOLD_HIT.wireValue
                else -> PriceDropAlertStatus.MONITORING.wireValue
            }
            val res = repository.updatePriceDropAlert(
                alertId = alert.id,
                currentMarketValue = alert.currentMarketValue,
                targetThresholdPrice = cleanThreshold,
                enabled = alert.enabled,
                triggered = nowHit,
                triggeredCount = nextCount,
                status = nextStatus,
                fcmToken = PriceDropPushBus.currentFcmToken.value ?: alert.fcmToken,
                fcmTopic = alert.fcmTopic.ifBlank { PriceDropAlert.defaultTopicForUser(currentUserId) }
            )
            if (res.isSuccess) {
                if (nowHit) {
                    _dismissedPriceDropBannerIds.value = _dismissedPriceDropBannerIds.value - alert.id
                    emitLocalThresholdPushMessage(
                        alert.copy(targetThresholdPrice = cleanThreshold),
                        alert.currentMarketValue
                    )
                }
                _actionStatusMessage.value =
                    "Updated threshold for ${alert.itemName} to $${String.format("%.2f", cleanThreshold)}"
            } else {
                _actionStatusMessage.value = "Threshold update failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun applyValuationUpdateForAlert(alert: PriceDropAlert, newValuation: Double) {
        viewModelScope.launch {
            applyValuationUpdateForAlertInternal(alert, newValuation)
        }
    }

    private suspend fun applyValuationUpdateForAlertInternal(alert: PriceDropAlert, newValuation: Double) {
        val cleanVal = newValuation.coerceIn(0.0, 1_000_000.0)
        val hitThreshold = PriceDropMonitorEngine.shouldTriggerThreshold(alert, cleanVal)
        val nextCount = if (hitThreshold) alert.triggeredCount + 1 else alert.triggeredCount
        val nextStatus = when {
            !alert.enabled -> PriceDropAlertStatus.PAUSED.wireValue
            hitThreshold -> PriceDropAlertStatus.THRESHOLD_HIT.wireValue
            else -> PriceDropAlertStatus.MONITORING.wireValue
        }
        val activeToken = PriceDropPushBus.currentFcmToken.value ?: alert.fcmToken
        val topic = alert.fcmTopic.ifBlank { PriceDropAlert.defaultTopicForUser(currentUserId) }

        val res = repository.updatePriceDropAlert(
            alertId = alert.id,
            currentMarketValue = cleanVal,
            targetThresholdPrice = alert.targetThresholdPrice,
            enabled = alert.enabled,
            triggered = hitThreshold,
            triggeredCount = nextCount,
            status = nextStatus,
            fcmToken = activeToken,
            fcmTopic = topic
        )
        if (res.isSuccess && hitThreshold) {
            _dismissedPriceDropBannerIds.value = _dismissedPriceDropBannerIds.value - alert.id
            val updated = alert.copy(
                currentMarketValue = cleanVal,
                triggered = true,
                triggeredCount = nextCount,
                status = nextStatus
            )
            emitLocalThresholdPushMessage(updated, cleanVal)
            _actionStatusMessage.value =
                "PRICE DROP HIT: ${alert.itemName} fell to $${String.format("%.2f", cleanVal)}"
        }
    }

    fun recheckAllPriceDropAlerts(scanner: GeminiThriftScanner) {
        val alerts = (priceDropAlertsState.value as? UiState.Success)?.data.orEmpty()
            .filter { it.enabled }
        if (alerts.isEmpty()) {
            _actionStatusMessage.value = "No active Price Drop Alerts to re-check."
            return
        }
        viewModelScope.launch {
            _isCheckingPriceDrops.value = true
            var checkedCount = 0
            var triggeredCount = 0
            for (alert in alerts) {
                val res = scanner.checkLiveMarketValuation(
                    itemName = alert.itemName,
                    brand = alert.brand,
                    category = alert.category,
                    baselineValue = alert.currentMarketValue
                )
                val latestPrice = res.getOrNull()
                if (latestPrice != null) {
                    checkedCount++
                    if (PriceDropMonitorEngine.shouldTriggerThreshold(alert, latestPrice)) {
                        triggeredCount++
                    }
                    applyValuationUpdateForAlertInternal(alert, latestPrice)
                }
            }
            _isCheckingPriceDrops.value = false
            _actionStatusMessage.value = if (checkedCount > 0) {
                "Checked $checkedCount monitored item(s) • $triggeredCount threshold alert(s) triggered"
            } else {
                "Could not reach live comps right now; threshold watches remain armed."
            }
        }
    }

    fun deletePriceDropAlert(alertId: String) {
        viewModelScope.launch {
            repository.deletePriceDropAlert(alertId)
        }
    }

    fun dismissPriceDropBanner(alertId: String) {
        _dismissedPriceDropBannerIds.value = _dismissedPriceDropBannerIds.value + alertId
        PriceDropPushBus.dismissLatestBanner()
    }

    private fun emitLocalThresholdPushMessage(alert: PriceDropAlert, valuation: Double) {
        PriceDropPushBus.emitIncoming(
            PriceDropPushMessage(
                alertId = alert.id,
                itemName = alert.itemName,
                currentValuation = valuation,
                targetThreshold = alert.targetThresholdPrice,
                title = "Price Drop Alert: ${alert.itemName}",
                body = "Valuation dropped to $${String.format("%.2f", valuation)} (below your $${String.format("%.2f", alert.targetThresholdPrice)} threshold).",
                viaFcmRemote = false
            )
        )
    }

    private fun _latestScannedIfNew(key: String, scan: ThriftScanResult) {
        if (_latestScanEntry.value?.first != key) {
            _dismissedScanKeys.value = _dismissedScanKeys.value - key
        }
        _latestScanEntry.value = key to scan
    }

    fun dismissScanMatchAlert(scanKey: String) {
        _dismissedScanKeys.value = _dismissedScanKeys.value + scanKey
    }

    fun recordInteractionInterest(category: String, keywords: List<String>) {
        viewModelScope.launch {
            repository.recordLearnedAffinity(category, keywords)
        }
    }

    fun updateMemberProfile(
        displayHandle: String,
        privacyChoice: LocationPrivacyChoice,
        preferredZone: String,
        likes: List<String>,
        favoriteStores: List<String>,
        fleaMarkets: List<String>,
        linkedApps: List<String>,
        alertsEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val existing = (profileState.value as? UiState.Success)?.data
                ?: repository.ensureMyProfile().getOrNull()
                ?: MemberProfile(id = currentUserId, userId = currentUserId, memberCodeId = currentMemberCodeId())

            val updated = existing.copy(
                displayHandle = displayHandle.trim(),
                locationPrivacyMode = privacyChoice.wireValue,
                preferredZone = preferredZone.trim().ifBlank { "Northside Thrift District" },
                likes = likes,
                favoriteStores = favoriteStores,
                fleaMarkets = fleaMarkets,
                linkedApps = linkedApps,
                alertsEnabled = alertsEnabled
            )
            val res = repository.updateMyProfile(updated)
            _actionStatusMessage.value = if (res.isSuccess) {
                "Member profile & alert preferences saved"
            } else {
                "Save failed: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    fun addWishlistRule(
        keyword: String,
        category: String,
        maxPrice: Double,
        preferredFulfillment: String,
        tags: List<String> = emptyList()
    ) {
        val cleanTags = (tags + keyword.split(",", ";"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        if (cleanTags.isEmpty()) return
        val primary = keyword.trim().ifEmpty { cleanTags.first() }
        viewModelScope.launch {
            val res = repository.addWishlistRule(primary, category, maxPrice, preferredFulfillment, cleanTags)
            if (res.isSuccess) {
                repository.recordLearnedAffinity(category, cleanTags.take(4))
                _actionStatusMessage.value = "Wishlist watch saved: ${cleanTags.joinToString(", ")}"
            } else {
                _actionStatusMessage.value = "Could not add wishlist: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun toggleWishlistNotify(wishlistId: String, notifyEnabled: Boolean) {
        viewModelScope.launch {
            val res = repository.updateWishlistNotify(wishlistId, notifyEnabled)
            if (res.isFailure) {
                _actionStatusMessage.value = "Could not update alert toggle: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteWishlistRule(wishlistId: String) {
        viewModelScope.launch {
            repository.deleteWishlistRule(wishlistId)
        }
    }

    fun openExistingThread(threadId: String) {
        _activeThreadId.value = threadId
    }

    fun closeNegotiationChat() {
        _activeThreadId.value = null
    }

    fun startNegotiationForAlert(
        alert: AreaAlert,
        initialOfferPrice: Double?,
        fulfillment: FulfillmentOption,
        insuranceRequested: Boolean,
        localShippingPartner: String,
        notaryRequested: Boolean,
        localNotaryPartner: String,
        onOpened: (String) -> Unit
    ) {
        if (alert.finderUid == currentUserId) {
            _actionStatusMessage.value = "This alert is under your Member ID (${alert.finderCodeId}). Nearby buyers can message you here."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.startOrGetNegotiation(
                alert = alert,
                buyerCodeId = currentMemberCodeId(),
                initialOfferPrice = initialOfferPrice,
                fulfillmentMethod = fulfillment.wireValue,
                insuranceRequested = insuranceRequested,
                localShippingPartner = localShippingPartner,
                notaryRequested = notaryRequested,
                localNotaryPartner = localNotaryPartner
            )
            if (res.isSuccess) {
                val id = res.getOrThrow()
                _activeThreadId.value = id
                repository.recordLearnedAffinity(alert.category, alert.keywords)
                onOpened(id)
            } else {
                _actionStatusMessage.value = "Could not open chat: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    fun sendChatMessage(text: String) {
        val thread = activeThread.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val res = repository.sendChatMessage(thread, currentMemberCodeId(), text)
            if (res.isFailure) {
                _actionStatusMessage.value = "Message failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun sendOfferOrCounter(amount: Double, note: String) {
        val thread = activeThread.value ?: return
        if (amount <= 0.0) return
        viewModelScope.launch {
            val res = repository.sendOfferOrCounter(thread, currentMemberCodeId(), amount, note)
            if (res.isFailure) {
                _actionStatusMessage.value = "Offer failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun updateNegotiationLogistics(
        fulfillment: FulfillmentOption,
        insuranceRequested: Boolean,
        localShippingPartner: String,
        notaryRequested: Boolean,
        localNotaryPartner: String,
        acknowledgeDamage: Boolean
    ) {
        val thread = activeThread.value ?: return
        viewModelScope.launch {
            val res = repository.updateNegotiationTerms(
                thread = thread,
                actorCodeId = currentMemberCodeId(),
                fulfillmentMethod = fulfillment.wireValue,
                insuranceRequested = insuranceRequested,
                localShippingPartner = localShippingPartner,
                notaryRequested = notaryRequested,
                localNotaryPartner = localNotaryPartner,
                acknowledgeDamage = acknowledgeDamage
            )
            if (res.isSuccess) {
                _actionStatusMessage.value = "Updated delivery, insurance & notary terms"
            } else {
                _actionStatusMessage.value = "Update failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun acceptCurrentOffer() {
        val thread = activeThread.value ?: return
        viewModelScope.launch {
            val res = repository.acceptNegotiationOffer(thread, currentMemberCodeId())
            if (res.isSuccess) {
                _actionStatusMessage.value = "Deal agreed! Ready to lock in Blind P.O. Vault Escrow."
            } else {
                _actionStatusMessage.value = "Accept failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun markActiveDealInEscrow(onEscrowReady: (NegotiationThread) -> Unit) {
        val thread = activeThread.value ?: return
        viewModelScope.launch {
            if (thread.status == "OPEN" || thread.status == "OFFER_PENDING") {
                repository.acceptNegotiationOffer(thread, currentMemberCodeId())
            }
            val latest = activeThread.value ?: thread
            val res = repository.markNegotiationInEscrow(latest)
            if (res.isSuccess) {
                onEscrowReady(latest)
            } else {
                _actionStatusMessage.value = "Escrow lock failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    // --- NAMED COLLECTIONS & SET COMPLETION SHOWCASE ---

    fun createCollectionSet(
        name: String,
        category: String,
        eraOrMaker: String,
        targetSlots: List<String>,
        initialOwnedPieces: List<CollectionOwnedPiece>,
        syncMissingToWishlist: Boolean,
        onCreated: (CollectorCollection) -> Unit = {}
    ) {
        val cleanName = name.trim()
        val cleanSlots = targetSlots.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (cleanName.isEmpty() || cleanSlots.isEmpty()) return

        viewModelScope.launch {
            _isBusy.value = true
            val collection = CollectorCollection(
                userId = currentUserId,
                collectionName = cleanName,
                category = category.ifBlank { "Collectibles" },
                eraOrMaker = eraOrMaker.trim(),
                targetSlotLabels = cleanSlots,
                ownedPieces = initialOwnedPieces,
                syncMissingToWishlist = syncMissingToWishlist
            )
            val res = repository.createCollectorCollection(collection)
            if (res.isSuccess) {
                val created = res.getOrThrow()
                if (syncMissingToWishlist) {
                    val missing = created.missingSlotLabels()
                    if (missing.isNotEmpty()) {
                        val tags = (listOf(cleanName, eraOrMaker) + missing)
                            .map { it.trim() }
                            .filter { it.length >= 2 }
                            .distinct()
                            .take(12)
                        repository.addWishlistRule(
                            keyword = cleanName,
                            category = category,
                            maxPrice = 250.0,
                            preferredFulfillment = "ANY",
                            tags = tags
                        )
                    }
                }
                _actionStatusMessage.value = "Collection created: $cleanName (${created.ownedCount}/${created.totalSlotsCount} pieces)"
                onCreated(created)
            } else {
                _actionStatusMessage.value = "Could not save collection: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    fun pinPieceToCollection(
        collection: CollectorCollection,
        piece: CollectionOwnedPiece
    ) {
        viewModelScope.launch {
            val filtered = collection.ownedPieces.filterNot {
                it.slotLabel.equals(piece.slotLabel, ignoreCase = true) ||
                    (it.sourceId.isNotBlank() && it.sourceId == piece.sourceId && it.sourceType == piece.sourceType)
            }
            val updatedPieces = filtered + piece
            val updatedSlots = if (collection.targetSlotLabels.any { it.equals(piece.slotLabel, ignoreCase = true) }) {
                collection.targetSlotLabels
            } else {
                collection.targetSlotLabels + piece.slotLabel
            }
            val res = repository.updateCollectionPiecesAndValuation(
                collection = collection,
                updatedPieces = updatedPieces,
                updatedSlots = updatedSlots
            )
            _actionStatusMessage.value = if (res.isSuccess) {
                "Linked '${piece.title}' into ${collection.collectionName} (${piece.slotLabel})"
            } else {
                "Failed to link piece: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun removePieceFromCollection(
        collection: CollectorCollection,
        slotLabel: String
    ) {
        viewModelScope.launch {
            val updated = collection.ownedPieces.filterNot { it.slotLabel.equals(slotLabel, ignoreCase = true) }
            val res = repository.updateCollectionPiecesAndValuation(
                collection = collection,
                updatedPieces = updated
            )
            if (res.isFailure) {
                _actionStatusMessage.value = "Could not remove piece: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun deleteCollectionSet(collectionId: String) {
        viewModelScope.launch {
            val res = repository.deleteCollectorCollection(collectionId)
            if (res.isSuccess) {
                _actionStatusMessage.value = "Collection removed"
            }
        }
    }

    fun dismissCollectionMatch(matchKey: String) {
        _dismissedCollectionMatchKeys.value = _dismissedCollectionMatchKeys.value + matchKey
    }

    fun resetShowcasePreview() {
        _showcaseUiState.value = ShowcaseGenUiState.Idle
        _setAppraisalUiState.value = SetAppraisalUiState.Idle
    }

    fun refreshSetAppraisalOnly(
        collection: CollectorCollection,
        candidateName: String,
        candidateBuyPrice: Double,
        candidateMarketPrice: Double
    ) {
        viewModelScope.launch {
            _setAppraisalUiState.value = SetAppraisalUiState.Loading
            val res = CollectionAiShowcaseEngine.appraiseCollectionCompletion(
                collection = collection,
                candidateName = candidateName,
                candidateMarketPrice = candidateMarketPrice,
                candidateBuyPrice = candidateBuyPrice
            )
            if (res.isSuccess) {
                val appraisal = res.getOrThrow()
                _setAppraisalUiState.value = SetAppraisalUiState.Success(appraisal, collection.id)
                if (collection.id.isNotBlank()) {
                    repository.updateCollectionPiecesAndValuation(
                        collection = collection,
                        updatedPieces = collection.ownedPieces,
                        completeSetValueOverride = appraisal.completeSetValueUsd
                    )
                }
            } else {
                _setAppraisalUiState.value = SetAppraisalUiState.Error(
                    res.exceptionOrNull()?.localizedMessage ?: "Set uplift appraisal unavailable."
                )
            }
        }
    }

    fun generateShowcaseAndSetAppraisal(
        context: Context,
        collection: CollectorCollection,
        candidateName: String,
        candidateBitmap: Bitmap?,
        candidateBuyPrice: Double,
        candidateMarketPrice: Double,
        stagingStyle: StagingBackdropStyle
    ) {
        viewModelScope.launch {
            _showcaseUiState.value = ShowcaseGenUiState.Loading
            _setAppraisalUiState.value = SetAppraisalUiState.Loading

            val ownedWithBitmaps = collection.ownedPieces.take(3).map { piece ->
                val bmp = LocalScanLogStorage.loadScanThumbnail(piece.imageUrl)
                piece to bmp
            }

            // Launch structured set value appraisal alongside staged image generation
            val appraisalJob = viewModelScope.launch {
                val appRes = CollectionAiShowcaseEngine.appraiseCollectionCompletion(
                    collection = collection,
                    candidateName = candidateName,
                    candidateMarketPrice = candidateMarketPrice,
                    candidateBuyPrice = candidateBuyPrice
                )
                if (appRes.isSuccess) {
                    val appraisal = appRes.getOrThrow()
                    _setAppraisalUiState.value = SetAppraisalUiState.Success(appraisal, collection.id)
                } else {
                    _setAppraisalUiState.value = SetAppraisalUiState.Error(
                        appRes.exceptionOrNull()?.localizedMessage ?: "Set uplift appraisal failed."
                    )
                }
            }

            val imageRes = CollectionAiShowcaseEngine.generateStagedCollectionShowcase(
                collectionName = collection.collectionName,
                eraOrMaker = collection.eraOrMaker,
                stagingStyle = stagingStyle,
                ownedPiecesWithBitmaps = ownedWithBitmaps,
                candidateTitle = candidateName,
                candidateBitmap = candidateBitmap
            )

            _showcaseUiState.value = if (imageRes.isSuccess) {
                ShowcaseGenUiState.Success(
                    bitmap = imageRes.getOrThrow(),
                    style = stagingStyle,
                    collectionId = collection.id
                )
            } else {
                ShowcaseGenUiState.Error(
                    imageRes.exceptionOrNull()?.localizedMessage
                        ?: "AI showcase generation failed. Check connection and Blaze/App Check status."
                )
            }

            appraisalJob.join()
        }
    }

    // --- LOCAL REFURBISH GUILD PARTNER LISTINGS ---

    fun registerRefurbishShop(
        shopName: String,
        headlinePitch: String,
        contactHandle: String,
        craftSpecialties: List<String>,
        serviceZone: String,
        startingRateUsd: Double,
        turnaroundDays: Int,
        partnerCommissionPercent: Double,
        partnerTier: RefurbishPartnerTier,
        partnerAgreementAccepted: Boolean,
        onPublished: (RefurbishShopListing) -> Unit = {}
    ) {
        if (shopName.isBlank() || contactHandle.isBlank() || craftSpecialties.isEmpty() || !partnerAgreementAccepted) {
            _actionStatusMessage.value = "Complete shop name, contact, specialty, and partner agreement."
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val listing = RefurbishShopListing(
                ownerUid = currentUserId,
                ownerCodeId = currentMemberCodeId(),
                shopName = shopName.trim(),
                headlinePitch = headlinePitch.trim(),
                contactHandle = contactHandle.trim(),
                craftSpecialties = craftSpecialties,
                serviceZone = serviceZone.trim().ifBlank { "Local Collector Corridor" },
                startingRateUsd = startingRateUsd.coerceIn(0.0, 50_000.0),
                turnaroundDays = turnaroundDays.coerceIn(1, 365),
                partnerCommissionPercent = partnerCommissionPercent.coerceIn(0.0, 50.0),
                partnerTier = partnerTier.wireValue,
                partnerAgreementAccepted = partnerAgreementAccepted,
                verifiedPartner = false,
                active = true
            )
            val res = repository.publishRefurbishShopListing(listing)
            if (res.isSuccess) {
                val created = res.getOrThrow()
                _actionStatusMessage.value = "Refurbish Partner listing live: ${created.shopName}"
                onPublished(created)
            } else {
                _actionStatusMessage.value = "Partner signup failed: ${res.exceptionOrNull()?.message}"
            }
            _isBusy.value = false
        }
    }

    fun deleteRefurbishShop(shopId: String) {
        viewModelScope.launch {
            val res = repository.deleteRefurbishShopListing(shopId)
            _actionStatusMessage.value = if (res.isSuccess) {
                "Workshop listing removed"
            } else {
                "Remove failed: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    private companion object {
        const val TAG = "CommunityVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
