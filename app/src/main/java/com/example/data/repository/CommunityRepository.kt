package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.AreaAlert
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectorCollection
import com.example.data.model.MemberProfile
import com.example.data.model.NegotiationMessage
import com.example.data.model.NegotiationThread
import com.example.data.model.PriceDropAlert
import com.example.data.model.PriceDropAlertStatus
import com.example.data.model.RefurbishShopListing
import com.example.data.model.WishlistRule
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CommunityRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logFirestoreErrors(uidForGuard: String, op: OperationType, path: String): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uidForGuard) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- 1. MEMBER PROFILE & LEARNED INTERESTS ---

    fun observeMyProfile(userId: String): Flow<MemberProfile?> {
        val path = "member_profiles/$userId"
        return db.collection("member_profiles").document(userId)
            .snapshots()
            .map { MemberProfile.fromSnapshot(it) }
            .logFirestoreErrors(userId, OperationType.GET, path)
    }

    suspend fun ensureMyProfile(): Result<MemberProfile> {
        val uid = requireUserId()
        val path = "member_profiles/$uid"
        val docRef = db.collection("member_profiles").document(uid)
        return try {
            val existing = MemberProfile.fromSnapshot(docRef.get().await())
            if (existing != null) {
                Result.success(existing)
            } else {
                val created = MemberProfile(
                    id = uid,
                    userId = uid,
                    memberCodeId = MemberProfile.generateMemberCode(uid),
                    displayHandle = "",
                    likes = listOf("Vintage Clothing", "Ceramics & Glass"),
                    favoriteStores = listOf("Old Mill Thrift"),
                    fleaMarkets = listOf("Sunday Heritage Flea"),
                    learnedAffinities = mapOf("Vintage" to 5L),
                    linkedApps = emptyList(),
                    alertsEnabled = true
                )
                docRef.set(created.toCreateMap()).await()
                Result.success(created)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMyProfile(profile: MemberProfile): Result<Unit> {
        val uid = requireUserId()
        val path = "member_profiles/$uid"
        val docRef = db.collection("member_profiles").document(uid)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val initial = profile.copy(
                    id = uid,
                    userId = uid,
                    memberCodeId = profile.memberCodeId.ifBlank { MemberProfile.generateMemberCode(uid) }
                )
                docRef.set(initial.toCreateMap()).await()
            } else {
                docRef.update(profile.toUpdateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLearnedAffinity(category: String, keywords: List<String>): Result<Unit> {
        val uid = requireUserId()
        val path = "member_profiles/$uid"
        val docRef = db.collection("member_profiles").document(uid)
        return try {
            val current = ensureMyProfile().getOrThrow()
            val updatedMap = current.learnedAffinities.toMutableMap()
            val tokens = (listOf(category) + keywords)
                .map { it.trim().take(32) }
                .filter { it.length >= 2 }
                .distinct()
            tokens.forEach { token ->
                val cur = updatedMap[token] ?: 0L
                updatedMap[token] = (cur + 2L).coerceAtMost(100L)
            }
            val boundedMap = updatedMap.entries
                .sortedByDescending { it.value }
                .take(30)
                .associate { it.key to it.value }
            docRef.update(
                mapOf(
                    "learnedAffinities" to boundedMap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 2. WISHLISTS ---

    fun observeMyWishlists(userId: String): Flow<List<WishlistRule>> {
        val path = "member_profiles/$userId/wishlists"
        return db.collection("member_profiles").document(userId).collection("wishlists")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { WishlistRule.fromSnapshot(it) }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(userId, OperationType.LIST, path)
    }

    suspend fun addWishlistRule(
        keyword: String,
        category: String,
        maxPrice: Double,
        preferredFulfillment: String,
        tags: List<String> = emptyList()
    ): Result<String> {
        val uid = requireUserId()
        val ruleId = "wl_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val docRef = db.collection("member_profiles").document(uid).collection("wishlists").document(ruleId)
        val mergedTags = (tags + keyword.split(",", ";"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(15)
        val primaryKeyword = keyword.trim().ifEmpty { mergedTags.firstOrNull() ?: "Wishlist" }
        val rule = WishlistRule(
            id = ruleId,
            userId = uid,
            keyword = primaryKeyword,
            tags = mergedTags,
            category = category,
            maxPrice = maxPrice,
            preferredFulfillment = preferredFulfillment,
            notifyEnabled = true
        )
        return try {
            docRef.set(rule.toCreateMap()).await()
            Result.success(ruleId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWishlistNotify(wishlistId: String, notifyEnabled: Boolean): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid).collection("wishlists").document(wishlistId)
        return try {
            docRef.update(
                mapOf(
                    "notifyEnabled" to notifyEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateWishlistTags(wishlistId: String, tags: List<String>): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid).collection("wishlists").document(wishlistId)
        val cleanTags = tags.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(15)
        val primaryKeyword = cleanTags.firstOrNull() ?: "Wishlist"
        return try {
            docRef.update(
                mapOf(
                    "keyword" to primaryKeyword.take(80),
                    "tags" to cleanTags,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteWishlistRule(wishlistId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid).collection("wishlists").document(wishlistId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 3. AREA SCAN ALERTS & FOR-SALE LISTINGS ---

    fun observeAreaAlerts(currentUserId: String): Flow<List<AreaAlert>> = flow {
        val path = "area_alerts"
        emitAll(
            db.collection("area_alerts")
                .whereEqualTo("visibility", "AREA_MEMBERS")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { AreaAlert.fromSnapshot(it) }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .logFirestoreErrors(currentUserId, OperationType.LIST, path)
        )
    }

    suspend fun publishAreaAlert(alert: AreaAlert): Result<String> {
        val uid = requireUserId()
        val alertId = alert.id.ifBlank {
            "alt_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        }
        val docRef = db.collection("area_alerts").document(alertId)
        val clean = alert.copy(
            id = alertId,
            finderUid = uid,
            status = "ACTIVE"
        )
        return try {
            docRef.set(clean.toCreateMap()).await()
            Result.success(alertId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun getAreaAlert(alertId: String): Result<AreaAlert?> {
        requireUserId()
        val docRef = db.collection("area_alerts").document(alertId)
        return try {
            val alert = AreaAlert.fromSnapshot(docRef.get().await())
            Result.success(alert)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateAlertStatus(alertId: String, newStatus: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("area_alerts").document(alertId)
        return try {
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 4. TWO-PARTY CHAT & NEGOTIATIONS ---

    fun observeMyNegotiations(userId: String): Flow<List<NegotiationThread>> {
        val path = "negotiations"
        return db.collection("negotiations")
            .whereArrayContains("participantUids", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { NegotiationThread.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(userId, OperationType.LIST, path)
    }

    fun observeNegotiation(negotiationId: String, currentUserId: String): Flow<NegotiationThread?> {
        val path = "negotiations/$negotiationId"
        return db.collection("negotiations").document(negotiationId)
            .snapshots()
            .map { NegotiationThread.fromSnapshot(it) }
            .logFirestoreErrors(currentUserId, OperationType.GET, path)
    }

    fun observeMessages(negotiationId: String, currentUserId: String): Flow<List<NegotiationMessage>> {
        val path = "negotiations/$negotiationId/messages"
        return db.collection("negotiations").document(negotiationId)
            .collection("messages")
            .whereArrayContains("participantUids", currentUserId)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { NegotiationMessage.fromSnapshot(it) }
                    .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
            }
            .logFirestoreErrors(currentUserId, OperationType.LIST, path)
    }

    suspend fun startOrGetNegotiation(
        alert: AreaAlert,
        buyerCodeId: String,
        initialOfferPrice: Double?,
        fulfillmentMethod: String,
        insuranceRequested: Boolean,
        localShippingPartner: String,
        notaryRequested: Boolean,
        localNotaryPartner: String
    ): Result<String> {
        val buyerUid = requireUserId()
        require(alert.finderUid != buyerUid) { "Cannot negotiate against your own alert." }

        val threadId = "neg_${alert.id.take(40)}_${buyerUid.take(20)}"
            .replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val docRef = db.collection("negotiations").document(threadId)

        return try {
            val existing = NegotiationThread.fromSnapshot(docRef.get().await())
            if (existing != null) {
                return Result.success(existing.id)
            }

            val participants = listOf(alert.finderUid, buyerUid)
            val ask = if (alert.askingPrice > 0) alert.askingPrice else alert.estimatedPrice
            val offerAmt = initialOfferPrice ?: ask
            val hasOffer = initialOfferPrice != null && initialOfferPrice > 0.0
            val preview = if (hasOffer) {
                "$buyerCodeId offered $${offerAmt.toInt()} (${alert.itemName})"
            } else {
                "$buyerCodeId opened chat about ${alert.itemName}"
            }

            val thread = NegotiationThread(
                id = threadId,
                alertId = alert.id,
                itemTitle = alert.itemName,
                sellerUid = alert.finderUid,
                sellerCodeId = alert.finderCodeId,
                buyerUid = buyerUid,
                buyerCodeId = buyerCodeId,
                participantUids = participants,
                askingPrice = ask,
                currentOfferPrice = offerAmt,
                lastOfferByUid = buyerUid,
                agreedPrice = 0.0,
                status = if (hasOffer) "OFFER_PENDING" else "OPEN",
                fulfillmentMethod = fulfillmentMethod,
                shippingInsuranceRequested = insuranceRequested,
                localShippingPartner = localShippingPartner,
                notaryRequested = notaryRequested,
                localNotaryPartner = localNotaryPartner,
                preExistingDamageNotes = alert.preExistingDamageNotes,
                damageAcknowledgedByBuyer = false,
                damageAcknowledgedBySeller = false,
                lastMessagePreview = preview
            )

            docRef.set(thread.toCreateMap()).await()

            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
            val firstMessage = NegotiationMessage(
                id = msgId,
                negotiationId = threadId,
                participantUids = participants,
                senderUid = buyerUid,
                senderCodeId = buyerCodeId,
                type = if (hasOffer) "OFFER" else "TEXT",
                text = if (hasOffer) {
                    "Initial offer: $${String.format("%.2f", offerAmt)} • Pre-existing condition reviewed."
                } else {
                    "Interested in ${alert.itemName}. Can we discuss condition and pricing?"
                },
                offerAmount = if (hasOffer) offerAmt else 0.0
            )
            docRef.collection("messages").document(msgId).set(firstMessage.toCreateMap()).await()

            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendChatMessage(
        thread: NegotiationThread,
        senderCodeId: String,
        text: String
    ): Result<Unit> {
        val uid = requireUserId()
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Message cannot be empty" }
        val docRef = db.collection("negotiations").document(thread.id)
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val msgRef = docRef.collection("messages").document(msgId)
        val msg = NegotiationMessage(
            id = msgId,
            negotiationId = thread.id,
            participantUids = thread.participantUids,
            senderUid = uid,
            senderCodeId = senderCodeId,
            type = "TEXT",
            text = trimmed,
            offerAmount = 0.0
        )
        return try {
            msgRef.set(msg.toCreateMap()).await()
            docRef.update(
                mapOf(
                    "lastMessagePreview" to "$senderCodeId: $trimmed".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendOfferOrCounter(
        thread: NegotiationThread,
        senderCodeId: String,
        offerAmount: Double,
        note: String
    ): Result<Unit> {
        val uid = requireUserId()
        require(offerAmount > 0.0) { "Offer must be positive" }
        val isCounter = thread.status == "OFFER_PENDING"
        val msgType = if (isCounter) "COUNTER_OFFER" else "OFFER"
        val docRef = db.collection("negotiations").document(thread.id)
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val msgRef = docRef.collection("messages").document(msgId)
        val body = buildString {
            append(if (isCounter) "Counter-offer" else "Offer")
            append(": $")
            append(String.format("%.2f", offerAmount))
            if (note.isNotBlank()) {
                append(" — ")
                append(note.trim())
            }
        }
        val msg = NegotiationMessage(
            id = msgId,
            negotiationId = thread.id,
            participantUids = thread.participantUids,
            senderUid = uid,
            senderCodeId = senderCodeId,
            type = msgType,
            text = body,
            offerAmount = offerAmount
        )
        return try {
            msgRef.set(msg.toCreateMap()).await()
            docRef.update(
                mapOf(
                    "currentOfferPrice" to offerAmount,
                    "lastOfferByUid" to uid,
                    "status" to "OFFER_PENDING",
                    "lastMessagePreview" to "$senderCodeId proposed $${offerAmount.toInt()}".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateNegotiationTerms(
        thread: NegotiationThread,
        actorCodeId: String,
        fulfillmentMethod: String,
        insuranceRequested: Boolean,
        localShippingPartner: String,
        notaryRequested: Boolean,
        localNotaryPartner: String,
        acknowledgeDamage: Boolean
    ): Result<Unit> {
        val uid = requireUserId()
        val isBuyer = uid == thread.buyerUid
        val docRef = db.collection("negotiations").document(thread.id)
        val buyerAck = if (isBuyer) acknowledgeDamage else thread.damageAcknowledgedByBuyer
        val sellerAck = if (!isBuyer) acknowledgeDamage else thread.damageAcknowledgedBySeller
        return try {
            docRef.update(
                mapOf(
                    "fulfillmentMethod" to fulfillmentMethod,
                    "shippingInsuranceRequested" to insuranceRequested,
                    "localShippingPartner" to localShippingPartner.take(100),
                    "notaryRequested" to notaryRequested,
                    "localNotaryPartner" to localNotaryPartner.take(100),
                    "preExistingDamageNotes" to thread.preExistingDamageNotes.take(500),
                    "damageAcknowledgedByBuyer" to buyerAck,
                    "damageAcknowledgedBySeller" to sellerAck,
                    "lastMessagePreview" to "$actorCodeId updated delivery & notary terms".take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun acceptNegotiationOffer(
        thread: NegotiationThread,
        acceptorCodeId: String
    ): Result<Unit> {
        val uid = requireUserId()
        val agreedAmount = if (thread.currentOfferPrice > 0.0) thread.currentOfferPrice else thread.askingPrice
        val docRef = db.collection("negotiations").document(thread.id)
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val msgRef = docRef.collection("messages").document(msgId)
        val msg = NegotiationMessage(
            id = msgId,
            negotiationId = thread.id,
            participantUids = thread.participantUids,
            senderUid = uid,
            senderCodeId = acceptorCodeId,
            type = "SYSTEM_AGREEMENT",
            text = "Deal agreed at $${String.format("%.2f", agreedAmount)} via $acceptorCodeId.",
            offerAmount = agreedAmount
        )
        return try {
            msgRef.set(msg.toCreateMap()).await()
            docRef.update(
                mapOf(
                    "agreedPrice" to agreedAmount,
                    "status" to "AGREED",
                    "lastMessagePreview" to "Agreed at $${agreedAmount.toInt()} — ready for pickup/escrow",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markNegotiationInEscrow(thread: NegotiationThread): Result<Unit> {
        requireUserId()
        val docRef = db.collection("negotiations").document(thread.id)
        return try {
            docRef.update(
                mapOf(
                    "status" to "IN_ESCROW",
                    "lastMessagePreview" to "Dispatched to Blind Post-Office Escrow",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 5. FCM REGISTRATION TOKENS & PRICE DROP ALERTS ---

    suspend fun upsertFcmDeviceToken(token: String, tokenId: String = "primary"): Result<Unit> {
        val uid = requireUserId()
        val cleanToken = token.trim().take(512)
        require(cleanToken.isNotEmpty()) { "FCM token cannot be blank" }
        val docRef = db.collection("member_profiles").document(uid)
            .collection("fcm_tokens").document(tokenId)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "token" to cleanToken,
                        "platform" to "android",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "token" to cleanToken,
                        "platform" to "android",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeMyPriceDropAlerts(userId: String): Flow<List<PriceDropAlert>> {
        val path = "member_profiles/$userId/price_drop_alerts"
        return db.collection("member_profiles").document(userId)
            .collection("price_drop_alerts")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { PriceDropAlert.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(userId, OperationType.LIST, path)
    }

    suspend fun createPriceDropAlert(
        itemName: String,
        brand: String,
        category: String,
        baselineMarketValue: Double,
        targetThresholdPrice: Double,
        fcmToken: String,
        fcmTopic: String? = null
    ): Result<PriceDropAlert> {
        val uid = requireUserId()
        val alertId = "pda_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val docRef = db.collection("member_profiles").document(uid)
            .collection("price_drop_alerts").document(alertId)
        val isHitImmediately = baselineMarketValue > 0.0 && baselineMarketValue <= targetThresholdPrice
        val alert = PriceDropAlert(
            id = alertId,
            userId = uid,
            itemName = itemName.trim().ifEmpty { "Tracked Collectible" }.take(120),
            brand = brand.trim().take(80),
            category = category.trim().ifEmpty { "Vintage / Collectible" }.take(60),
            baselineMarketValue = baselineMarketValue.coerceIn(0.0, 1_000_000.0),
            currentMarketValue = baselineMarketValue.coerceIn(0.0, 1_000_000.0),
            targetThresholdPrice = targetThresholdPrice.coerceIn(0.0, 1_000_000.0),
            fcmToken = fcmToken.take(512),
            fcmTopic = (fcmTopic ?: PriceDropAlert.defaultTopicForUser(uid)).take(128),
            enabled = true,
            triggered = isHitImmediately,
            triggeredCount = if (isHitImmediately) 1 else 0,
            status = if (isHitImmediately) {
                PriceDropAlertStatus.THRESHOLD_HIT.wireValue
            } else {
                PriceDropAlertStatus.MONITORING.wireValue
            }
        )
        return try {
            docRef.set(alert.toCreateMap()).await()
            Result.success(alert)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updatePriceDropAlert(
        alertId: String,
        currentMarketValue: Double,
        targetThresholdPrice: Double,
        enabled: Boolean,
        triggered: Boolean,
        triggeredCount: Int,
        status: String,
        fcmToken: String,
        fcmTopic: String
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid)
            .collection("price_drop_alerts").document(alertId)
        return try {
            docRef.update(
                mapOf(
                    "currentMarketValue" to currentMarketValue.coerceIn(0.0, 1_000_000.0),
                    "targetThresholdPrice" to targetThresholdPrice.coerceIn(0.0, 1_000_000.0),
                    "enabled" to enabled,
                    "triggered" to triggered,
                    "triggeredCount" to triggeredCount.coerceIn(0, 100_000),
                    "status" to status,
                    "fcmToken" to fcmToken.take(512),
                    "fcmTopic" to fcmTopic.ifBlank { PriceDropAlert.defaultTopicForUser(uid) }.take(128),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePriceDropAlert(alertId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid)
            .collection("price_drop_alerts").document(alertId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 6. NAMED COLLECTOR COLLECTIONS (HAUL & SCAN LOG LINKED SETS) ---

    fun observeMyCollections(userId: String): Flow<List<CollectorCollection>> {
        val path = "member_profiles/$userId/collections"
        return db.collection("member_profiles").document(userId)
            .collection("collections")
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { CollectorCollection.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(userId, OperationType.LIST, path)
    }

    suspend fun createCollectorCollection(collection: CollectorCollection): Result<CollectorCollection> {
        val uid = requireUserId()
        val colId = collection.id.ifBlank {
            "col_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }
        val docRef = db.collection("member_profiles").document(uid)
            .collection("collections").document(colId)

        val partsSum = collection.ownedPieces.sumOf { it.estimatedValue }
        val totalCost = collection.ownedPieces.sumOf { it.buyCost }.coerceAtLeast(1.0)
        val estComplete = if (collection.estimatedCompleteSetValue > 0.0) {
            collection.estimatedCompleteSetValue
        } else {
            (partsSum.coerceAtLeast(35.0) * 1.25)
        }
        val upliftAmt = (estComplete - partsSum).coerceAtLeast(0.0)
        val upliftPct = if (partsSum > 0.0) (upliftAmt / partsSum) * 100.0 else 25.0
        val roiPct = ((estComplete - totalCost) / totalCost) * 100.0

        val clean = collection.copy(
            id = colId,
            userId = uid,
            estimatedSumOfParts = partsSum,
            estimatedCompleteSetValue = estComplete,
            completionUpliftAmount = upliftAmt,
            completionUpliftPercent = upliftPct,
            projectedRoiPercent = roiPct
        )
        return try {
            docRef.set(clean.toCreateMap()).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateCollectionPiecesAndValuation(
        collection: CollectorCollection,
        updatedPieces: List<CollectionOwnedPiece>,
        updatedSlots: List<String> = collection.targetSlotLabels,
        completeSetValueOverride: Double? = null
    ): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid)
            .collection("collections").document(collection.id)

        val cleanSlots = updatedSlots.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20)
        val cleanPieces = updatedPieces.take(20)
        val partsSum = cleanPieces.sumOf { it.estimatedValue }.coerceAtLeast(0.0)
        val totalCost = cleanPieces.sumOf { it.buyCost }.coerceAtLeast(1.0)
        val setVal = (completeSetValueOverride ?: collection.estimatedCompleteSetValue)
            .coerceAtLeast(partsSum)
        val upliftAmt = (setVal - partsSum).coerceAtLeast(0.0)
        val upliftPct = if (partsSum > 0.0) (upliftAmt / partsSum) * 100.0 else 0.0
        val roiPct = ((setVal - totalCost) / totalCost) * 100.0

        return try {
            docRef.update(
                mapOf(
                    "targetSlotLabels" to cleanSlots,
                    "ownedPieces" to cleanPieces.map { it.toMap() },
                    "estimatedSumOfParts" to partsSum,
                    "estimatedCompleteSetValue" to setVal,
                    "completionUpliftAmount" to upliftAmt,
                    "completionUpliftPercent" to upliftPct,
                    "projectedRoiPercent" to roiPct,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteCollectorCollection(collectionId: String): Result<Unit> {
        val uid = requireUserId()
        val docRef = db.collection("member_profiles").document(uid)
            .collection("collections").document(collectionId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 7. LOCAL REFURBISH SHOP PARTNER DIRECTORY & LISTINGS ---

    fun observeActiveRefurbishShops(currentUserId: String): Flow<List<RefurbishShopListing>> {
        val path = "refurbish_shops"
        return db.collection("refurbish_shops")
            .whereEqualTo("active", true)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { RefurbishShopListing.fromSnapshot(it) }
                    .sortedByDescending { it.updatedAt?.toDate()?.time ?: it.createdAt?.toDate()?.time ?: 0L }
            }
            .logFirestoreErrors(currentUserId, OperationType.LIST, path)
    }

    suspend fun publishRefurbishShopListing(listing: RefurbishShopListing): Result<RefurbishShopListing> {
        val uid = requireUserId()
        val shopId = listing.id.ifBlank {
            "shop_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }
        val docRef = db.collection("refurbish_shops").document(shopId)
        val clean = listing.copy(
            id = shopId,
            ownerUid = uid,
            verifiedPartner = false,
            active = true
        )
        return try {
            docRef.set(clean.toCreateMap()).await()
            Result.success(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteRefurbishShopListing(shopId: String): Result<Unit> {
        requireUserId()
        val docRef = db.collection("refurbish_shops").document(shopId)
        return try {
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }
}
