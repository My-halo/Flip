package com.example.data.model

import com.example.data.api.ThriftScanResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LocationPrivacyChoice(
    val wireValue: String,
    val displayLabel: String,
    val summary: String
) {
    ZONE_ONLY(
        wireValue = "ZONE_ONLY",
        displayLabel = "Neighborhood Zone",
        summary = "Shows general district & blind P.O. shipping; exact address hidden"
    ),
    EXACT_VENUE(
        wireValue = "EXACT_VENUE",
        displayLabel = "Exact Venue Pin",
        summary = "Pins shop, yard sale, flea market, or curb spot on area map"
    ),
    HIDDEN(
        wireValue = "HIDDEN",
        displayLabel = "Hidden (Blind Mail Only)",
        summary = "Omitted from map coordinates; deals shipped via Customer Code ID"
    );

    companion object {
        fun fromWire(value: String?): LocationPrivacyChoice =
            entries.firstOrNull { it.wireValue == value } ?: ZONE_ONLY
    }
}

enum class AlertVenueType(
    val wireValue: String,
    val label: String,
    val shortBadge: String
) {
    LOCAL_SHOP("LOCAL_SHOP", "Local Shop", "Shop"),
    YARD_SALE("YARD_SALE", "Yard Sale", "Yard"),
    CURB_PICKUP("CURB_PICKUP", "Curb Pickup", "Curb"),
    FLEA_MARKET("FLEA_MARKET", "Flea Market", "Flea"),
    BLIND_SHIPPING("BLIND_SHIPPING", "Blind P.O. Ship", "Mail");

    companion object {
        fun fromWire(value: String?): AlertVenueType =
            entries.firstOrNull { it.wireValue == value } ?: LOCAL_SHOP
    }
}

enum class FulfillmentOption(val wireValue: String, val label: String) {
    LOCAL_PICKUP("LOCAL_PICKUP", "Local Venue / Porch Pickup"),
    BLIND_PO_SHIPPING("BLIND_PO_SHIPPING", "Encrypted P.O.-to-P.O. Label (Customer Code ID)"),
    LOCAL_PARTNER_DELIVERY("LOCAL_PARTNER_DELIVERY", "Sponsored Local Courier Partner");

    companion object {
        fun fromWire(value: String?): FulfillmentOption =
            entries.firstOrNull { it.wireValue == value } ?: BLIND_PO_SHIPPING
    }
}

@IgnoreExtraProperties
data class MemberProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val memberCodeId: String = "",
    val displayHandle: String = "",
    val locationPrivacyMode: String = LocationPrivacyChoice.ZONE_ONLY.wireValue,
    val preferredZone: String = "Northside Thrift District",
    val likes: List<String> = emptyList(),
    val favoriteStores: List<String> = emptyList(),
    val fleaMarkets: List<String> = emptyList(),
    val learnedAffinities: Map<String, Long> = emptyMap(),
    val linkedApps: List<String> = emptyList(),
    val alertsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "memberCodeId" to memberCodeId,
        "displayHandle" to displayHandle.take(40),
        "locationPrivacyMode" to locationPrivacyMode,
        "preferredZone" to preferredZone.ifBlank { "Northside Thrift District" }.take(80),
        "likes" to likes.take(25),
        "favoriteStores" to favoriteStores.take(20),
        "fleaMarkets" to fleaMarkets.take(20),
        "learnedAffinities" to learnedAffinities.entries.take(30).associate { it.key to it.value },
        "linkedApps" to linkedApps.take(10),
        "alertsEnabled" to alertsEnabled,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "displayHandle" to displayHandle.take(40),
        "locationPrivacyMode" to locationPrivacyMode,
        "preferredZone" to preferredZone.ifBlank { "Northside Thrift District" }.take(80),
        "likes" to likes.take(25),
        "favoriteStores" to favoriteStores.take(20),
        "fleaMarkets" to fleaMarkets.take(20),
        "learnedAffinities" to learnedAffinities.entries.take(30).associate { it.key to it.value },
        "linkedApps" to linkedApps.take(10),
        "alertsEnabled" to alertsEnabled,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): MemberProfile? {
            if (!doc.exists()) return null
            val rawAffinities = doc.get("learnedAffinities") as? Map<*, *> ?: emptyMap<Any, Any>()
            val affinities = mutableMapOf<String, Long>()
            rawAffinities.forEach { (k, v) ->
                val key = k as? String
                val num = (v as? Number)?.toLong()
                if (key != null && num != null) {
                    affinities[key] = num
                }
            }
            return MemberProfile(
                id = doc.id,
                userId = doc.getString("userId") ?: doc.id,
                memberCodeId = doc.getString("memberCodeId") ?: generateMemberCode(doc.id),
                displayHandle = doc.getString("displayHandle") ?: "",
                locationPrivacyMode = doc.getString("locationPrivacyMode") ?: LocationPrivacyChoice.ZONE_ONLY.wireValue,
                preferredZone = doc.getString("preferredZone") ?: "Northside Thrift District",
                likes = (doc.get("likes") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                favoriteStores = (doc.get("favoriteStores") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                fleaMarkets = (doc.get("fleaMarkets") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                learnedAffinities = affinities,
                linkedApps = (doc.get("linkedApps") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                alertsEnabled = doc.getBoolean("alertsEnabled") ?: true,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }

        fun generateMemberCode(uid: String): String {
            val clean = uid.uppercase(Locale.US).filter { it.isLetterOrDigit() }
            val suffix = (clean.takeLast(6)).ifEmpty { "0001" }
            return "TG-$suffix"
        }
    }
}

@IgnoreExtraProperties
data class WishlistRule(
    @DocumentId val id: String = "",
    val userId: String = "",
    val keyword: String = "",
    val tags: List<String> = emptyList(),
    val category: String = "All Categories",
    val maxPrice: Double = 250.0,
    val preferredFulfillment: String = "ANY",
    val notifyEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveTags(): List<String> {
        val fromKeyword = keyword.split(",", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return (tags.map { it.trim() }.filter { it.isNotEmpty() } + fromKeyword).distinct()
    }

    fun toCreateMap(): Map<String, Any> {
        val cleanTags = effectiveTags().take(15)
        val primaryKeyword = keyword.trim().ifEmpty { cleanTags.firstOrNull() ?: "Wishlist" }.take(80)
        return mapOf(
            "userId" to userId,
            "keyword" to primaryKeyword,
            "tags" to cleanTags,
            "category" to category.ifBlank { "All Categories" }.take(50),
            "maxPrice" to maxPrice.coerceIn(0.0, 1_000_000.0),
            "preferredFulfillment" to preferredFulfillment,
            "notifyEnabled" to notifyEnabled,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): WishlistRule? {
            if (!doc.exists()) return null
            val rawTags = (doc.get("tags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            return WishlistRule(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                keyword = doc.getString("keyword") ?: "",
                tags = rawTags,
                category = doc.getString("category") ?: "All Categories",
                maxPrice = doc.getDouble("maxPrice") ?: 250.0,
                preferredFulfillment = doc.getString("preferredFulfillment") ?: "ANY",
                notifyEnabled = doc.getBoolean("notifyEnabled") ?: true,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@IgnoreExtraProperties
data class AreaAlert(
    @DocumentId val id: String = "",
    val finderUid: String = "",
    val finderCodeId: String = "",
    val visibility: String = "AREA_MEMBERS",
    val itemName: String = "",
    val brand: String = "",
    val category: String = "",
    val estimatedPrice: Double = 0.0,
    val askingPrice: Double = 0.0,
    @get:PropertyName("isForSale") @set:PropertyName("isForSale")
    var isForSale: Boolean = false,
    val rarityScore: Double = 0.0,
    val venueType: String = AlertVenueType.LOCAL_SHOP.wireValue,
    val venueName: String = "",
    val locationPrivacyMode: String = LocationPrivacyChoice.ZONE_ONLY.wireValue,
    val areaZoneLabel: String = "Northside Thrift District",
    val mapX: Double = 0.5,
    val mapY: Double = 0.5,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val preExistingDamageNotes: String = "",
    val damageLoggedMillis: Long = 0L,
    val status: String = "ACTIVE",
    val linkedListingUrl: String = "",
    val keywords: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "finderUid" to finderUid,
        "finderCodeId" to finderCodeId,
        "visibility" to visibility,
        "itemName" to itemName.take(120),
        "brand" to brand.take(80),
        "category" to category.ifBlank { "Vintage Curio" }.take(60),
        "estimatedPrice" to estimatedPrice.coerceIn(0.0, 1_000_000.0),
        "askingPrice" to askingPrice.coerceIn(0.0, 1_000_000.0),
        "isForSale" to isForSale,
        "rarityScore" to rarityScore.coerceIn(0.0, 100.0),
        "venueType" to venueType,
        "venueName" to venueName.take(100),
        "locationPrivacyMode" to locationPrivacyMode,
        "areaZoneLabel" to areaZoneLabel.ifBlank { "Local Collector Zone" }.take(100),
        "mapX" to mapX.coerceIn(0.0, 1.0),
        "mapY" to mapY.coerceIn(0.0, 1.0),
        "latitude" to latitude.coerceIn(-90.0, 90.0),
        "longitude" to longitude.coerceIn(-180.0, 180.0),
        "preExistingDamageNotes" to preExistingDamageNotes.take(500),
        "damageLoggedMillis" to damageLoggedMillis.coerceAtLeast(0L),
        "status" to status,
        "linkedListingUrl" to linkedListingUrl.take(300),
        "keywords" to keywords.take(10),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun formattedLoggedTime(): String {
        val ms = createdAt?.toDate()?.time ?: System.currentTimeMillis()
        return SimpleDateFormat("MMM dd, h:mm a", Locale.US).format(Date(ms))
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): AreaAlert? {
            if (!doc.exists()) return null
            return AreaAlert(
                id = doc.id,
                finderUid = doc.getString("finderUid") ?: "",
                finderCodeId = doc.getString("finderCodeId") ?: "TG-ANON",
                visibility = doc.getString("visibility") ?: "AREA_MEMBERS",
                itemName = doc.getString("itemName") ?: "",
                brand = doc.getString("brand") ?: "",
                category = doc.getString("category") ?: "Vintage Curio",
                estimatedPrice = doc.getDouble("estimatedPrice") ?: 0.0,
                askingPrice = doc.getDouble("askingPrice") ?: 0.0,
                isForSale = doc.getBoolean("isForSale") ?: doc.getBoolean("forSale") ?: false,
                rarityScore = doc.getDouble("rarityScore") ?: 0.0,
                venueType = doc.getString("venueType") ?: AlertVenueType.LOCAL_SHOP.wireValue,
                venueName = doc.getString("venueName") ?: "",
                locationPrivacyMode = doc.getString("locationPrivacyMode") ?: LocationPrivacyChoice.ZONE_ONLY.wireValue,
                areaZoneLabel = doc.getString("areaZoneLabel") ?: "Local Zone",
                mapX = doc.getDouble("mapX") ?: 0.5,
                mapY = doc.getDouble("mapY") ?: 0.5,
                latitude = doc.getDouble("latitude") ?: 0.0,
                longitude = doc.getDouble("longitude") ?: 0.0,
                preExistingDamageNotes = doc.getString("preExistingDamageNotes") ?: "",
                damageLoggedMillis = doc.getLong("damageLoggedMillis") ?: 0L,
                status = doc.getString("status") ?: "ACTIVE",
                linkedListingUrl = doc.getString("linkedListingUrl") ?: "",
                keywords = (doc.get("keywords") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@IgnoreExtraProperties
data class NegotiationThread(
    @DocumentId val id: String = "",
    val alertId: String = "",
    val itemTitle: String = "",
    val sellerUid: String = "",
    val sellerCodeId: String = "",
    val buyerUid: String = "",
    val buyerCodeId: String = "",
    val participantUids: List<String> = emptyList(),
    val askingPrice: Double = 0.0,
    val currentOfferPrice: Double = 0.0,
    val lastOfferByUid: String = "",
    val agreedPrice: Double = 0.0,
    val status: String = "OPEN",
    val fulfillmentMethod: String = FulfillmentOption.BLIND_PO_SHIPPING.wireValue,
    val shippingInsuranceRequested: Boolean = true,
    val localShippingPartner: String = "ParcelGuard Local Relay",
    val notaryRequested: Boolean = false,
    val localNotaryPartner: String = "Alder Street Local Notary Guild",
    val preExistingDamageNotes: String = "",
    val damageAcknowledgedByBuyer: Boolean = false,
    val damageAcknowledgedBySeller: Boolean = false,
    val lastMessagePreview: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "alertId" to alertId,
        "itemTitle" to itemTitle.take(120),
        "sellerUid" to sellerUid,
        "sellerCodeId" to sellerCodeId,
        "buyerUid" to buyerUid,
        "buyerCodeId" to buyerCodeId,
        "participantUids" to participantUids,
        "askingPrice" to askingPrice.coerceIn(0.0, 1_000_000.0),
        "currentOfferPrice" to currentOfferPrice.coerceIn(0.0, 1_000_000.0),
        "lastOfferByUid" to lastOfferByUid,
        "agreedPrice" to agreedPrice.coerceIn(0.0, 1_000_000.0),
        "status" to status,
        "fulfillmentMethod" to fulfillmentMethod,
        "shippingInsuranceRequested" to shippingInsuranceRequested,
        "localShippingPartner" to localShippingPartner.take(100),
        "notaryRequested" to notaryRequested,
        "localNotaryPartner" to localNotaryPartner.take(100),
        "preExistingDamageNotes" to preExistingDamageNotes.take(500),
        "damageAcknowledgedByBuyer" to damageAcknowledgedByBuyer,
        "damageAcknowledgedBySeller" to damageAcknowledgedBySeller,
        "lastMessagePreview" to lastMessagePreview.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): NegotiationThread? {
            if (!doc.exists()) return null
            return NegotiationThread(
                id = doc.id,
                alertId = doc.getString("alertId") ?: "",
                itemTitle = doc.getString("itemTitle") ?: "",
                sellerUid = doc.getString("sellerUid") ?: "",
                sellerCodeId = doc.getString("sellerCodeId") ?: "",
                buyerUid = doc.getString("buyerUid") ?: "",
                buyerCodeId = doc.getString("buyerCodeId") ?: "",
                participantUids = (doc.get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                askingPrice = doc.getDouble("askingPrice") ?: 0.0,
                currentOfferPrice = doc.getDouble("currentOfferPrice") ?: 0.0,
                lastOfferByUid = doc.getString("lastOfferByUid") ?: "",
                agreedPrice = doc.getDouble("agreedPrice") ?: 0.0,
                status = doc.getString("status") ?: "OPEN",
                fulfillmentMethod = doc.getString("fulfillmentMethod") ?: FulfillmentOption.BLIND_PO_SHIPPING.wireValue,
                shippingInsuranceRequested = doc.getBoolean("shippingInsuranceRequested") ?: false,
                localShippingPartner = doc.getString("localShippingPartner") ?: "",
                notaryRequested = doc.getBoolean("notaryRequested") ?: false,
                localNotaryPartner = doc.getString("localNotaryPartner") ?: "",
                preExistingDamageNotes = doc.getString("preExistingDamageNotes") ?: "",
                damageAcknowledgedByBuyer = doc.getBoolean("damageAcknowledgedByBuyer") ?: false,
                damageAcknowledgedBySeller = doc.getBoolean("damageAcknowledgedBySeller") ?: false,
                lastMessagePreview = doc.getString("lastMessagePreview") ?: "",
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@IgnoreExtraProperties
data class NegotiationMessage(
    @DocumentId val id: String = "",
    val negotiationId: String = "",
    val participantUids: List<String> = emptyList(),
    val senderUid: String = "",
    val senderCodeId: String = "",
    val type: String = "TEXT",
    val text: String = "",
    val offerAmount: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "negotiationId" to negotiationId,
        "participantUids" to participantUids,
        "senderUid" to senderUid,
        "senderCodeId" to senderCodeId,
        "type" to type,
        "text" to text.trim().take(500).ifEmpty { "Message" },
        "offerAmount" to offerAmount.coerceIn(0.0, 1_000_000.0),
        "createdAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): NegotiationMessage? {
            if (!doc.exists()) return null
            return NegotiationMessage(
                id = doc.id,
                negotiationId = doc.getString("negotiationId") ?: "",
                participantUids = (doc.get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                senderUid = doc.getString("senderUid") ?: "",
                senderCodeId = doc.getString("senderCodeId") ?: "",
                type = doc.getString("type") ?: "TEXT",
                text = doc.getString("text") ?: "",
                offerAmount = doc.getDouble("offerAmount") ?: 0.0,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

data class PersonalizedAlertMatch(
    val alert: AreaAlert,
    val matchScore: Int,
    val matchReasons: List<String>
)

data class ScanWishlistMatch(
    val scanKey: String,
    val itemName: String,
    val brand: String,
    val category: String,
    val estimatedThriftPrice: Double,
    val estimatedMarketPrice: Double,
    val gripScore: Int,
    val matchedTags: List<String>,
    val matchedRuleIds: List<String>,
    val matchReasons: List<String>,
    val matchScore: Int,
    val withinBudget: Boolean,
    val triggeredAtMillis: Long = System.currentTimeMillis()
)

object InterestMatcherEngine {
    fun scoreAlertForMember(
        alert: AreaAlert,
        profile: MemberProfile?,
        wishlists: List<WishlistRule>
    ): PersonalizedAlertMatch {
        if (profile == null && wishlists.isEmpty()) {
            return PersonalizedAlertMatch(alert, 0, emptyList())
        }

        val haystack = buildString {
            append(alert.itemName).append(' ')
            append(alert.brand).append(' ')
            append(alert.category).append(' ')
            append(alert.venueName).append(' ')
            append(alert.areaZoneLabel).append(' ')
            append(alert.keywords.joinToString(" "))
        }.lowercase(Locale.US)

        var score = 0
        val reasons = mutableListOf<String>()

        // 1. Explicit Wishlist Tag Match (Highest signal)
        wishlists.filter { it.notifyEnabled }.forEach { rule ->
            val catMatch = rule.category.equals("All Categories", ignoreCase = true) ||
                alert.category.contains(rule.category, ignoreCase = true)
            val matchedRuleTags = rule.effectiveTags().filter { tag ->
                val t = tag.trim().lowercase(Locale.US)
                t.isNotEmpty() && haystack.contains(t)
            }
            val effectivePrice = if (alert.isForSale && alert.askingPrice > 0) alert.askingPrice else alert.estimatedPrice
            val priceOk = rule.maxPrice <= 0.0 || effectivePrice <= rule.maxPrice
            if (matchedRuleTags.isNotEmpty() && catMatch && priceOk) {
                score += 60
                reasons.add("Wishlist: ${matchedRuleTags.first()}")
            }
        }

        if (profile != null) {
            // 2. Explicit Likes Match
            profile.likes.forEach { like ->
                val token = like.trim().lowercase(Locale.US)
                if (token.isNotEmpty() && haystack.contains(token)) {
                    score += 25
                    reasons.add("Liked: $like")
                }
            }

            // 3. Favorite Stores & Flea Markets Match
            profile.favoriteStores.forEach { store ->
                val s = store.trim().lowercase(Locale.US)
                if (s.isNotEmpty() && haystack.contains(s)) {
                    score += 30
                    reasons.add("Favorite Store: $store")
                }
            }
            profile.fleaMarkets.forEach { market ->
                val m = market.trim().lowercase(Locale.US)
                if (m.isNotEmpty() && haystack.contains(m)) {
                    score += 30
                    reasons.add("Flea Market: $market")
                }
            }

            // 4. Adaptive Learned Affinities from past scans & interactions
            profile.learnedAffinities.forEach { (affinityKey, weight) ->
                val token = affinityKey.trim().lowercase(Locale.US)
                if (token.isNotEmpty() && haystack.contains(token) && weight > 0) {
                    val pts = (weight * 4).toInt().coerceIn(5, 30)
                    score += pts
                    reasons.add("Learned Interest: $affinityKey")
                }
            }
        }

        if (alert.isForSale) {
            score += 10
            if (reasons.isEmpty()) reasons.add("Listed For Sale Nearby")
        }

        return PersonalizedAlertMatch(
            alert = alert,
            matchScore = score.coerceIn(0, 100),
            matchReasons = reasons.distinct().take(3)
        )
    }

    fun matchScannedItem(
        scan: ThriftScanResult,
        profile: MemberProfile?,
        wishlists: List<WishlistRule>,
        scanKey: String
    ): ScanWishlistMatch? {
        if (profile == null && wishlists.isEmpty()) return null

        val haystack = buildString {
            append(scan.itemName).append(' ')
            append(scan.brand).append(' ')
            append(scan.category).append(' ')
            append(scan.era).append(' ')
            append(scan.rarityTier).append(' ')
            append(scan.storeType).append(' ')
            append(scan.recommendedPlatform).append(' ')
            append(scan.keyDetails.joinToString(" "))
        }.lowercase(Locale.US)

        var score = 0
        val matchedTags = mutableListOf<String>()
        val matchedRuleIds = mutableListOf<String>()
        val reasons = mutableListOf<String>()
        var anyBudgetPass = false

        wishlists.filter { it.notifyEnabled }.forEach { rule ->
            val catMatch = rule.category.equals("All Categories", ignoreCase = true) ||
                scan.category.contains(rule.category, ignoreCase = true)
            val hits = rule.effectiveTags().filter { tag ->
                val clean = tag.trim().lowercase(Locale.US)
                clean.isNotEmpty() && haystack.contains(clean)
            }
            val priceToCheck = if (scan.estimatedThriftPrice > 0.0) scan.estimatedThriftPrice else scan.estimatedMarketPrice
            val priceOk = rule.maxPrice <= 0.0 || priceToCheck <= rule.maxPrice

            if (hits.isNotEmpty() && catMatch && priceOk) {
                score += 60 + (hits.size - 1) * 10
                matchedTags.addAll(hits)
                if (rule.id.isNotBlank()) matchedRuleIds.add(rule.id)
                anyBudgetPass = true
                reasons.add("Wishlist Tag: ${hits.joinToString(", ")}" + if (rule.maxPrice > 0) " (Under $${rule.maxPrice.toInt()})" else "")
            } else if (hits.isEmpty() && !rule.category.equals("All Categories", ignoreCase = true) && catMatch && priceOk && rule.effectiveTags().isEmpty()) {
                score += 45
                matchedTags.add(rule.category)
                if (rule.id.isNotBlank()) matchedRuleIds.add(rule.id)
                anyBudgetPass = true
                reasons.add("Category Watch: ${rule.category}")
            }
        }

        profile?.likes?.forEach { like ->
            val clean = like.trim().lowercase(Locale.US)
            if (clean.isNotEmpty() && haystack.contains(clean)) {
                score += 30
                matchedTags.add(like.trim())
                reasons.add("Saved Interest: $like")
            }
        }

        if (matchedTags.isEmpty()) return null

        return ScanWishlistMatch(
            scanKey = scanKey,
            itemName = scan.itemName,
            brand = scan.brand,
            category = scan.category,
            estimatedThriftPrice = scan.estimatedThriftPrice,
            estimatedMarketPrice = scan.estimatedMarketPrice,
            gripScore = scan.gripScore,
            matchedTags = matchedTags.distinct(),
            matchedRuleIds = matchedRuleIds.distinct(),
            matchReasons = reasons.distinct().take(4),
            matchScore = score.coerceIn(1, 100),
            withinBudget = anyBudgetPass || matchedRuleIds.isEmpty()
        )
    }
}
