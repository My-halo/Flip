package com.example.data.model

import com.example.data.FoundItem
import com.example.data.api.ThriftScanResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

data class CollectionOwnedPiece(
    val slotLabel: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val sourceType: String = "HAUL", // "HAUL" or "SCAN_LOG"
    val sourceId: String = "",
    val estimatedValue: Double = 0.0,
    val buyCost: Double = 0.0
) {
    fun toMap(): Map<String, Any> = mapOf(
        "slotLabel" to slotLabel.take(80),
        "title" to title.take(120),
        "imageUrl" to imageUrl.take(300),
        "sourceType" to sourceType,
        "sourceId" to sourceId.take(64),
        "estimatedValue" to estimatedValue.coerceIn(0.0, 1_000_000.0),
        "buyCost" to buyCost.coerceIn(0.0, 1_000_000.0)
    )

    companion object {
        fun fromMap(raw: Map<*, *>): CollectionOwnedPiece {
            return CollectionOwnedPiece(
                slotLabel = (raw["slotLabel"] as? String).orEmpty(),
                title = (raw["title"] as? String).orEmpty(),
                imageUrl = (raw["imageUrl"] as? String).orEmpty(),
                sourceType = (raw["sourceType"] as? String) ?: "HAUL",
                sourceId = (raw["sourceId"] as? String).orEmpty(),
                estimatedValue = (raw["estimatedValue"] as? Number)?.toDouble() ?: 0.0,
                buyCost = (raw["buyCost"] as? Number)?.toDouble() ?: 0.0
            )
        }
    }
}

@IgnoreExtraProperties
data class CollectorCollection(
    @DocumentId val id: String = "",
    val userId: String = "",
    val collectionName: String = "",
    val category: String = "Ceramics & Glass",
    val eraOrMaker: String = "",
    val targetSlotLabels: List<String> = emptyList(),
    val ownedPieces: List<CollectionOwnedPiece> = emptyList(),
    val estimatedSumOfParts: Double = 0.0,
    val estimatedCompleteSetValue: Double = 0.0,
    val completionUpliftAmount: Double = 0.0,
    val completionUpliftPercent: Double = 0.0,
    val projectedRoiPercent: Double = 0.0,
    val syncMissingToWishlist: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun missingSlotLabels(): List<String> {
        val filled = ownedPieces.map { it.slotLabel.trim().lowercase(Locale.US) }.toSet()
        return targetSlotLabels.filter { it.trim().lowercase(Locale.US) !in filled }
    }

    val totalSlotsCount: Int
        get() = targetSlotLabels.size.coerceAtLeast(ownedPieces.size).coerceAtLeast(1)

    val ownedCount: Int
        get() = ownedPieces.size.coerceAtMost(totalSlotsCount)

    val isComplete: Boolean
        get() = missingSlotLabels().isEmpty() && targetSlotLabels.isNotEmpty()

    val completionFraction: Float
        get() = (ownedCount.toFloat() / totalSlotsCount.toFloat()).coerceIn(0f, 1f)

    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "collectionName" to collectionName.trim().take(120).ifEmpty { "Collector Set" },
        "category" to category.trim().take(60).ifEmpty { "Collectibles" },
        "eraOrMaker" to eraOrMaker.trim().take(80),
        "targetSlotLabels" to targetSlotLabels.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(20),
        "ownedPieces" to ownedPieces.take(20).map { it.toMap() },
        "estimatedSumOfParts" to estimatedSumOfParts.coerceIn(0.0, 1_000_000.0),
        "estimatedCompleteSetValue" to estimatedCompleteSetValue.coerceIn(0.0, 1_000_000.0),
        "completionUpliftAmount" to completionUpliftAmount.coerceIn(0.0, 1_000_000.0),
        "completionUpliftPercent" to completionUpliftPercent.coerceIn(0.0, 10_000.0),
        "projectedRoiPercent" to projectedRoiPercent.coerceIn(-100.0, 10_000.0),
        "syncMissingToWishlist" to syncMissingToWishlist,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): CollectorCollection? {
            if (!doc.exists()) return null
            val rawSlots = (doc.get("targetSlotLabels") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val rawOwned = (doc.get("ownedPieces") as? List<*>)?.mapNotNull { entry ->
                (entry as? Map<*, *>)?.let { CollectionOwnedPiece.fromMap(it) }
            } ?: emptyList()
            return CollectorCollection(
                id = doc.id,
                userId = doc.getString("userId") ?: "",
                collectionName = doc.getString("collectionName") ?: "Collector Set",
                category = doc.getString("category") ?: "Collectibles",
                eraOrMaker = doc.getString("eraOrMaker") ?: "",
                targetSlotLabels = rawSlots,
                ownedPieces = rawOwned,
                estimatedSumOfParts = doc.getDouble("estimatedSumOfParts") ?: 0.0,
                estimatedCompleteSetValue = doc.getDouble("estimatedCompleteSetValue") ?: 0.0,
                completionUpliftAmount = doc.getDouble("completionUpliftAmount") ?: 0.0,
                completionUpliftPercent = doc.getDouble("completionUpliftPercent") ?: 0.0,
                projectedRoiPercent = doc.getDouble("projectedRoiPercent") ?: 0.0,
                syncMissingToWishlist = doc.getBoolean("syncMissingToWishlist") ?: true,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

data class CollectionScanMatch(
    val matchKey: String,
    val collection: CollectorCollection,
    val matchedSlotLabel: String,
    val candidateItemName: String,
    val candidateBrand: String,
    val candidateCategory: String,
    val candidateImageUrl: String = "",
    val candidateBuyPrice: Double = 0.0,
    val candidateMarketPrice: Double = 0.0,
    val estimatedIndividualSumAfterAdd: Double = 0.0,
    val estimatedCompleteSetValueAfterAdd: Double = 0.0,
    val estimatedUpliftDollars: Double = 0.0,
    val estimatedUpliftPercent: Double = 0.0,
    val projectedNetReturnUsd: Double = 0.0,
    val projectedRoiPercent: Double = 0.0,
    val willCompleteSet: Boolean = false,
    val matchScore: Int = 75,
    val sourceLabel: String = "Live Scan"
)

data class CollectionSetAppraisal(
    val individualSumUsd: Double,
    val completeSetValueUsd: Double,
    val upliftDollars: Double,
    val upliftPercent: Double,
    val projectedNetReturnUsd: Double,
    val projectedRoiPercent: Double,
    val collectorRationale: String,
    val isAiGrounded: Boolean = true
)

enum class RefurbishCraftSpecialty(val label: String, val keywords: List<String>) {
    WOODWORK("Furniture & Woodwork", listOf("wood", "furniture", "chair", "table", "walnut", "oak", "veneer", "cabinet", "clock", "mid-century")),
    METAL_BRASS("Brass, Silver & Metalwork", listOf("brass", "silver", "copper", "pewter", "lamp", "candle", "watch", "jewelry", "metal", "patina", "cast iron")),
    PORCELAIN_GLASS("Porcelain, Ceramic & Glass", listOf("pyrex", "ceramic", "porcelain", "glass", "pottery", "vase", "bowl", "china", "chip", "glaze", "craze")),
    VINTAGE_ELECTRONICS("Vintage Audio & Electronics", listOf("turntable", "audio", "vinyl", "stereo", "amp", "radio", "camera", "polaroid", "nintendo", "game boy", "console")),
    LEATHER_TEXTILE("Leather, Rug & Textile", listOf("leather", "bag", "jacket", "boot", "tee", "denim", "rug", "wool", "stitch", "pinhole", "seam"))
}

enum class RefurbishPartnerTier(val wireValue: String, val displayLabel: String) {
    FEATURED_PARTNER("FEATURED_PARTNER", "Featured Workshop + Referral Split"),
    DIRECTORY_LISTING("DIRECTORY_LISTING", "Guild Directory Listing");

    companion object {
        fun fromWire(value: String?): RefurbishPartnerTier =
            entries.firstOrNull { it.wireValue == value } ?: FEATURED_PARTNER
    }
}

@IgnoreExtraProperties
data class RefurbishShopListing(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val ownerCodeId: String = "",
    val shopName: String = "",
    val headlinePitch: String = "",
    val contactHandle: String = "",
    val craftSpecialties: List<String> = emptyList(),
    val serviceZone: String = "Northside Thrift District",
    val startingRateUsd: Double = 45.0,
    val turnaroundDays: Int = 5,
    val partnerCommissionPercent: Double = 15.0,
    val partnerTier: String = RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
    val partnerAgreementAccepted: Boolean = true,
    val verifiedPartner: Boolean = false,
    val active: Boolean = true,
    val isFoundingSpotlight: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "ownerUid" to ownerUid,
        "ownerCodeId" to ownerCodeId.ifBlank { "TG-SHOP" }.take(20),
        "shopName" to shopName.trim().take(120),
        "headlinePitch" to headlinePitch.trim().take(240),
        "contactHandle" to contactHandle.trim().take(160),
        "craftSpecialties" to craftSpecialties.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(8),
        "serviceZone" to serviceZone.trim().ifBlank { "Local Collector Corridor" }.take(100),
        "startingRateUsd" to startingRateUsd.coerceIn(0.0, 50_000.0),
        "turnaroundDays" to turnaroundDays.coerceIn(1, 365),
        "partnerCommissionPercent" to partnerCommissionPercent.coerceIn(0.0, 50.0),
        "partnerTier" to partnerTier,
        "partnerAgreementAccepted" to partnerAgreementAccepted,
        "verifiedPartner" to false,
        "active" to active,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): RefurbishShopListing? {
            if (!doc.exists()) return null
            val specs = (doc.get("craftSpecialties") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            return RefurbishShopListing(
                id = doc.id,
                ownerUid = doc.getString("ownerUid") ?: "",
                ownerCodeId = doc.getString("ownerCodeId") ?: "TG-SHOP",
                shopName = doc.getString("shopName") ?: "Local Restoration Guild",
                headlinePitch = doc.getString("headlinePitch") ?: "",
                contactHandle = doc.getString("contactHandle") ?: "",
                craftSpecialties = specs,
                serviceZone = doc.getString("serviceZone") ?: "Local Collector Corridor",
                startingRateUsd = doc.getDouble("startingRateUsd") ?: 45.0,
                turnaroundDays = (doc.getLong("turnaroundDays") ?: 5L).toInt(),
                partnerCommissionPercent = doc.getDouble("partnerCommissionPercent") ?: 15.0,
                partnerTier = doc.getString("partnerTier") ?: RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
                partnerAgreementAccepted = doc.getBoolean("partnerAgreementAccepted") ?: true,
                verifiedPartner = doc.getBoolean("verifiedPartner") ?: false,
                active = doc.getBoolean("active") ?: true,
                isFoundingSpotlight = false,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

data class CollectionTemplatePreset(
    val name: String,
    val category: String,
    val eraOrMaker: String,
    val slots: List<String>
)

object CollectionMatcherEngine {

    val PRESET_TEMPLATES = listOf(
        CollectionTemplatePreset(
            name = "Pyrex Butterprint 4-Pc Mixing Set",
            category = "Ceramics & Glass",
            eraOrMaker = "Pyrex 1957",
            slots = listOf("401 Small Bowl", "402 Medium Bowl", "403 Large Bowl", "404 Mixing Bowl")
        ),
        CollectionTemplatePreset(
            name = "Antique Brass Mantel & Candle Trio",
            category = "Collectibles",
            eraOrMaker = "Victorian / Mid-Century Brass",
            slots = listOf("Mantel Clock", "Left Brass Candlestick", "Right Brass Candlestick")
        ),
        CollectionTemplatePreset(
            name = "Vintage Hi-Fi & Vinyl Listening Rig",
            category = "Vinyl & Audio",
            eraOrMaker = "1970s Silver-Face",
            slots = listOf("Stereo Receiver", "Belt-Drive Turntable", "Bookshelf Speaker Pair")
        ),
        CollectionTemplatePreset(
            name = "90s Single-Stitch Tour Capsule",
            category = "Vintage Clothing",
            eraOrMaker = "1990s Rock & Grunge",
            slots = listOf("Headliner Tour Tee", "Vintage Flannel Layer", "Selvedge Denim Jacket")
        )
    )

    val FOUNDING_GUILD_SPOTLIGHTS = listOf(
        RefurbishShopListing(
            id = "spotlight_alder_brass",
            ownerUid = "founding_guild",
            ownerCodeId = "GUILD-01",
            shopName = "Alder & Brass Restoration Works",
            headlinePitch = "Heirloom brass burnishing, antique lamp rewiring, and walnut veneer inlay with partner collector rates.",
            contactHandle = "alderbrass.guild.local",
            craftSpecialties = listOf(
                RefurbishCraftSpecialty.METAL_BRASS.label,
                RefurbishCraftSpecialty.WOODWORK.label
            ),
            serviceZone = "Northside Thrift District",
            startingRateUsd = 40.0,
            turnaroundDays = 5,
            partnerCommissionPercent = 15.0,
            partnerTier = RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
            partnerAgreementAccepted = true,
            verifiedPartner = true,
            active = true,
            isFoundingSpotlight = true
        ),
        RefurbishShopListing(
            id = "spotlight_kiln_porcelain",
            ownerUid = "founding_guild",
            ownerCodeId = "GUILD-02",
            shopName = "Heirloom Kiln & Porcelain Mending",
            headlinePitch = "Rim chip smoothing, glaze restoration, and Pyrex/ceramic set color-matching for complete display shelves.",
            contactHandle = "heirloomkiln.guild.local",
            craftSpecialties = listOf(RefurbishCraftSpecialty.PORCELAIN_GLASS.label),
            serviceZone = "Old Mill Vintage Row",
            startingRateUsd = 35.0,
            turnaroundDays = 4,
            partnerCommissionPercent = 12.0,
            partnerTier = RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
            partnerAgreementAccepted = true,
            verifiedPartner = true,
            active = true,
            isFoundingSpotlight = true
        ),
        RefurbishShopListing(
            id = "spotlight_analog_bench",
            ownerUid = "founding_guild",
            ownerCodeId = "GUILD-03",
            shopName = "Needle & Tube Analog Bench",
            headlinePitch = "Capacitor recapping, turntable belt calibration, leather case conditioning & vintage camera shutter tune-ups.",
            contactHandle = "needletube.guild.local",
            craftSpecialties = listOf(
                RefurbishCraftSpecialty.VINTAGE_ELECTRONICS.label,
                RefurbishCraftSpecialty.LEATHER_TEXTILE.label
            ),
            serviceZone = "Oakridge Collector Quarter",
            startingRateUsd = 55.0,
            turnaroundDays = 7,
            partnerCommissionPercent = 18.0,
            partnerTier = RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
            partnerAgreementAccepted = true,
            verifiedPartner = true,
            active = true,
            isFoundingSpotlight = true
        )
    )

    fun matchScanToCollections(
        scan: ThriftScanResult,
        collections: List<CollectorCollection>,
        scanKey: String
    ): CollectionScanMatch? {
        return matchCandidateToCollections(
            candidateName = scan.itemName,
            candidateBrand = scan.brand,
            candidateCategory = scan.category,
            candidateDetails = (scan.keyDetails + listOf(scan.era, scan.rarityTier)).joinToString(" "),
            candidateImageUrl = "",
            candidateBuyPrice = scan.estimatedThriftPrice,
            candidateMarketPrice = scan.estimatedMarketPrice,
            collections = collections,
            matchKey = "scan_$scanKey",
            sourceLabel = "Live Appraisal Scan"
        )
    }

    fun matchAlertToCollections(
        alert: AreaAlert,
        collections: List<CollectorCollection>
    ): CollectionScanMatch? {
        val buyCost = if (alert.isForSale && alert.askingPrice > 0.0) alert.askingPrice else alert.estimatedPrice * 0.65
        return matchCandidateToCollections(
            candidateName = alert.itemName,
            candidateBrand = alert.brand,
            candidateCategory = alert.category,
            candidateDetails = alert.keywords.joinToString(" "),
            candidateImageUrl = "",
            candidateBuyPrice = buyCost,
            candidateMarketPrice = alert.estimatedPrice,
            collections = collections,
            matchKey = "alert_${alert.id}",
            sourceLabel = "Area Alert (${alert.finderCodeId})"
        )
    }

    fun matchCandidateToCollections(
        candidateName: String,
        candidateBrand: String,
        candidateCategory: String,
        candidateDetails: String,
        candidateImageUrl: String,
        candidateBuyPrice: Double,
        candidateMarketPrice: Double,
        collections: List<CollectorCollection>,
        matchKey: String,
        sourceLabel: String
    ): CollectionScanMatch? {
        if (collections.isEmpty() || candidateName.isBlank()) return null

        val candidateHaystack = "$candidateName $candidateBrand $candidateCategory $candidateDetails"
            .lowercase(Locale.US)
        val candidateTokens = tokenizeSignificant(candidateHaystack)

        var bestMatch: CollectionScanMatch? = null

        collections.forEach { collection ->
            val missingSlots = collection.missingSlotLabels()
            if (missingSlots.isEmpty()) return@forEach

            val setContextTokens = tokenizeSignificant("${collection.collectionName} ${collection.eraOrMaker}")
            val categoryMatch = collection.category.equals("All Categories", ignoreCase = true) ||
                candidateCategory.contains(collection.category, ignoreCase = true) ||
                collection.category.contains(candidateCategory, ignoreCase = true)

            val sharedSetTokens = setContextTokens.intersect(candidateTokens)

            missingSlots.forEach { slot ->
                val slotTokens = tokenizeSignificant(slot)
                val sharedSlotTokens = slotTokens.intersect(candidateTokens)

                var score = 0
                if (categoryMatch) score += 20
                if (sharedSetTokens.isNotEmpty()) score += (sharedSetTokens.size * 24).coerceAtMost(48)
                if (sharedSlotTokens.isNotEmpty()) score += (sharedSlotTokens.size * 22).coerceAtMost(44)
                if (collection.eraOrMaker.isNotBlank() && candidateHaystack.contains(collection.eraOrMaker.lowercase(Locale.US))) {
                    score += 20
                }

                // Require strong semantic overlap with either the set name/maker or specific missing slot
                val qualifies = (sharedSetTokens.isNotEmpty() && (categoryMatch || sharedSlotTokens.isNotEmpty())) ||
                    (sharedSlotTokens.size >= 2 && categoryMatch)

                if (qualifies && score >= 42) {
                    val existingPartsSum = collection.ownedPieces.sumOf { it.estimatedValue }
                        .takeIf { it > 0.0 } ?: collection.estimatedSumOfParts
                    val existingBuySum = collection.ownedPieces.sumOf { it.buyCost }
                    val newSumOfParts = existingPartsSum + candidateMarketPrice.coerceAtLeast(10.0)
                    val totalBuyCost = (existingBuySum + candidateBuyPrice).coerceAtLeast(1.0)

                    val willComplete = missingSlots.size == 1
                    val premiumFactor = if (willComplete) 1.28 else 1.15
                    val projectedSetVal = maxOf(
                        collection.estimatedCompleteSetValue,
                        newSumOfParts * premiumFactor
                    )
                    val upliftDollars = (projectedSetVal - newSumOfParts).coerceAtLeast(0.0)
                    val upliftPercent = if (newSumOfParts > 0.0) (upliftDollars / newSumOfParts) * 100.0 else 0.0
                    val netReturn = (projectedSetVal - totalBuyCost).coerceAtLeast(0.0)
                    val roiPercent = (netReturn / totalBuyCost) * 100.0

                    val candidate = CollectionScanMatch(
                        matchKey = matchKey,
                        collection = collection,
                        matchedSlotLabel = slot,
                        candidateItemName = candidateName,
                        candidateBrand = candidateBrand,
                        candidateCategory = candidateCategory,
                        candidateImageUrl = candidateImageUrl,
                        candidateBuyPrice = candidateBuyPrice,
                        candidateMarketPrice = candidateMarketPrice,
                        estimatedIndividualSumAfterAdd = newSumOfParts,
                        estimatedCompleteSetValueAfterAdd = projectedSetVal,
                        estimatedUpliftDollars = upliftDollars,
                        estimatedUpliftPercent = upliftPercent,
                        projectedNetReturnUsd = netReturn,
                        projectedRoiPercent = roiPercent,
                        willCompleteSet = willComplete,
                        matchScore = score.coerceIn(40, 100),
                        sourceLabel = sourceLabel
                    )

                    if (bestMatch == null || candidate.matchScore > bestMatch!!.matchScore ||
                        (candidate.willCompleteSet && !bestMatch!!.willCompleteSet)
                    ) {
                        bestMatch = candidate
                    }
                }
            }
        }

        return bestMatch
    }

    fun suggestOwnedMatchesForCollection(
        collection: CollectorCollection,
        haulItems: List<GrippedItem>,
        foundItems: List<FoundItem>
    ): List<CollectionOwnedPiece> {
        val existingIds = collection.ownedPieces.map { "${it.sourceType}:${it.sourceId}" }.toSet()
        val missing = collection.missingSlotLabels()
        if (missing.isEmpty()) return emptyList()

        val setTokens = tokenizeSignificant("${collection.collectionName} ${collection.eraOrMaker}")
        val suggestions = mutableListOf<CollectionOwnedPiece>()

        haulItems.forEach { item ->
            val key = "HAUL:${item.id}"
            if (key in existingIds) return@forEach
            val hay = "${item.title} ${item.brand} ${item.category} ${item.era}".lowercase(Locale.US)
            val overlap = setTokens.intersect(tokenizeSignificant(hay))
            val catOk = item.category.contains(collection.category, ignoreCase = true) ||
                collection.category.contains(item.category, ignoreCase = true)
            if (overlap.isNotEmpty() || catOk) {
                val bestSlot = pickBestSlotForText(hay, missing) ?: missing.first()
                suggestions.add(
                    CollectionOwnedPiece(
                        slotLabel = bestSlot,
                        title = item.title,
                        imageUrl = item.imagePath,
                        sourceType = "HAUL",
                        sourceId = item.id.toString(),
                        estimatedValue = item.estResalePrice,
                        buyCost = item.buyPrice
                    )
                )
            }
        }

        foundItems.forEach { found ->
            val key = "SCAN_LOG:${found.id}"
            if (key in existingIds) return@forEach
            val hay = "${found.name} ${found.brand} ${found.category} ${found.era}".lowercase(Locale.US)
            val overlap = setTokens.intersect(tokenizeSignificant(hay))
            val catOk = found.category.contains(collection.category, ignoreCase = true) ||
                collection.category.contains(found.category, ignoreCase = true)
            if (overlap.isNotEmpty() || catOk) {
                val bestSlot = pickBestSlotForText(hay, missing) ?: missing.first()
                suggestions.add(
                    CollectionOwnedPiece(
                        slotLabel = bestSlot,
                        title = found.name,
                        imageUrl = found.imageUrl,
                        sourceType = "SCAN_LOG",
                        sourceId = found.id.toString(),
                        estimatedValue = found.estimatedPrice,
                        buyCost = found.thriftPrice
                    )
                )
            }
        }

        return suggestions.distinctBy { "${it.sourceType}:${it.sourceId}" }.take(8)
    }

    fun recommendRefurbishShops(
        shops: List<RefurbishShopListing>,
        itemName: String,
        category: String,
        damageNotes: String
    ): List<RefurbishShopListing> {
        if (shops.isEmpty()) return emptyList()
        val hay = "$itemName $category $damageNotes".lowercase(Locale.US)

        return shops
            .filter { it.active }
            .sortedByDescending { shop ->
                var score = 0
                if (shop.partnerTier == RefurbishPartnerTier.FEATURED_PARTNER.wireValue) score += 10
                if (!shop.isFoundingSpotlight) score += 15 // Prioritize live registered partner shops
                shop.craftSpecialties.forEach { specLabel ->
                    val matchedEnum = RefurbishCraftSpecialty.entries.firstOrNull {
                        it.label.equals(specLabel, ignoreCase = true)
                    }
                    if (matchedEnum != null) {
                        val hits = matchedEnum.keywords.count { kw -> hay.contains(kw) }
                        score += hits * 12
                    } else if (hay.contains(specLabel.lowercase(Locale.US))) {
                        score += 12
                    }
                }
                if (damageNotes.isNotBlank()) score += 5
                score
            }
    }

    private fun pickBestSlotForText(text: String, slots: List<String>): String? {
        val textTokens = tokenizeSignificant(text)
        return slots.maxByOrNull { slot ->
            tokenizeSignificant(slot).intersect(textTokens).size
        }?.takeIf { best ->
            tokenizeSignificant(best).intersect(textTokens).isNotEmpty()
        }
    }

    private fun tokenizeSignificant(text: String): Set<String> {
        val stopWords = setOf(
            "the", "and", "for", "with", "set", "piece", "vintage", "antique",
            "small", "medium", "large", "item", "collectibles", "all", "categories"
        )
        return text.lowercase(Locale.US)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 && it !in stopWords }
            .toSet()
    }
}
