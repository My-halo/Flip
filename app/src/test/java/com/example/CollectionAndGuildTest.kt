package com.example

import com.example.data.FoundItem
import com.example.data.api.ThriftScanResult
import com.example.data.model.CollectionMatcherEngine
import com.example.data.model.CollectionOwnedPiece
import com.example.data.model.CollectorCollection
import com.example.data.model.GrippedItem
import com.example.data.model.RefurbishCraftSpecialty
import com.example.data.model.RefurbishPartnerTier
import com.example.data.model.RefurbishShopListing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CollectionAndGuildTest {

    @Test
    fun `scan matching final missing slot triggers completion and uplift math`() {
        val pyrexSet = CollectorCollection(
            id = "col_pyrex",
            userId = "user_1",
            collectionName = "Pyrex Butterprint 4-Pc Mixing Set",
            category = "Ceramics & Glass",
            eraOrMaker = "Pyrex 1957",
            targetSlotLabels = listOf("401 Small Bowl", "402 Medium Bowl", "403 Large Bowl", "404 Mixing Bowl"),
            ownedPieces = listOf(
                CollectionOwnedPiece(slotLabel = "401 Small Bowl", title = "Pyrex 401 Turquoise", estimatedValue = 35.0, buyCost = 8.0),
                CollectionOwnedPiece(slotLabel = "402 Medium Bowl", title = "Pyrex 402 Turquoise", estimatedValue = 45.0, buyCost = 10.0),
                CollectionOwnedPiece(slotLabel = "403 Large Bowl", title = "Pyrex 403 Turquoise", estimatedValue = 65.0, buyCost = 14.0)
            )
        )

        val scan = ThriftScanResult(
            itemName = "Vintage Pyrex Butterprint 404 Mixing Bowl",
            brand = "Pyrex",
            category = "Ceramics & Glass",
            era = "1957",
            estimatedThriftPrice = 18.0,
            estimatedMarketPrice = 95.0,
            gripScore = 92,
            verdict = "MUST GRIP",
            verdictReason = "Completes 4-piece nesting bowl set.",
            keyDetails = listOf("Turquoise Amish Butterprint motif", "404 4-quart stamp"),
            recommendedPlatform = "eBay",
            flipTip = "Sell as complete 4-pc set for collector premium.",
            rarityTier = "Scarce",
            rarityScore = 88,
            authenticityRating = "Authentic",
            confidenceLevel = "High",
            storeType = "Thrift",
            estimatedValueLow = 80.0,
            estimatedValueHigh = 115.0
        )

        val match = CollectionMatcherEngine.matchScanToCollections(
            scan = scan,
            collections = listOf(pyrexSet),
            scanKey = "scan_404"
        )

        assertNotNull(match)
        assertEquals("404 Mixing Bowl", match!!.matchedSlotLabel)
        assertTrue(match.willCompleteSet)
        assertEquals(240.0, match.estimatedIndividualSumAfterAdd, 0.01)
        assertTrue(match.estimatedCompleteSetValueAfterAdd > 240.0)
        assertTrue(match.estimatedUpliftDollars > 0.0)
        assertTrue(match.projectedNetReturnUsd > 200.0)
        assertTrue(match.projectedRoiPercent > 100.0)
    }

    @Test
    fun `suggestOwnedMatchesForCollection surfaces unlinked Haul and Local Scan Log items`() {
        val brassSet = CollectorCollection(
            id = "col_brass",
            userId = "user_1",
            collectionName = "Antique Brass Mantel & Candle Trio",
            category = "Collectibles",
            eraOrMaker = "Mid-Century Brass",
            targetSlotLabels = listOf("Mantel Clock", "Left Brass Candlestick", "Right Brass Candlestick"),
            ownedPieces = listOf(
                CollectionOwnedPiece(
                    slotLabel = "Mantel Clock",
                    title = "Brass Mantel Clock",
                    sourceType = "HAUL",
                    sourceId = "10",
                    estimatedValue = 120.0,
                    buyCost = 25.0
                )
            )
        )

        val haulItems = listOf(
            GrippedItem(
                id = 10L,
                title = "Brass Mantel Clock",
                brand = "Seth Thomas",
                category = "Collectibles",
                era = "1960s",
                buyPrice = 25.0,
                estResalePrice = 120.0,
                gripScore = 88,
                verdict = "GRIP",
                keyDetails = "",
                recommendedPlatform = "eBay",
                status = "Gripped"
            ),
            GrippedItem(
                id = 11L,
                title = "Left Brass Candlestick Holder",
                brand = "Virginia Metalcrafters",
                category = "Collectibles",
                era = "1960s",
                buyPrice = 9.0,
                estResalePrice = 45.0,
                gripScore = 82,
                verdict = "GRIP",
                keyDetails = "",
                recommendedPlatform = "Etsy",
                status = "Gripped"
            )
        )

        val foundItems = listOf(
            FoundItem(
                id = 21L,
                name = "Right Brass Candlestick Pair Match",
                brand = "Brass Craft",
                category = "Collectibles",
                thriftPrice = 8.0,
                estimatedPrice = 42.0,
                rarityScore = 76.0,
                timestamp = 1732500000000L,
                imageUrl = ""
            )
        )

        val suggestions = CollectionMatcherEngine.suggestOwnedMatchesForCollection(
            collection = brassSet,
            haulItems = haulItems,
            foundItems = foundItems
        )

        assertEquals(2, suggestions.size)
        assertFalse(suggestions.any { it.sourceId == "10" && it.sourceType == "HAUL" })
        assertTrue(suggestions.any { it.title.contains("Left Brass Candlestick") && it.sourceType == "HAUL" })
        assertTrue(suggestions.any { it.title.contains("Right Brass Candlestick") && it.sourceType == "SCAN_LOG" })
    }

    @Test
    fun `recommendRefurbishShops prioritizes matching craft specialty and live partner shops`() {
        val partnerKiln = RefurbishShopListing(
            id = "partner_kiln_1",
            ownerUid = "owner_1",
            shopName = "Summit Porcelain & Pyrex Studio",
            craftSpecialties = listOf(RefurbishCraftSpecialty.PORCELAIN_GLASS.label),
            partnerTier = RefurbishPartnerTier.FEATURED_PARTNER.wireValue,
            active = true,
            isFoundingSpotlight = false
        )

        val allShops = CollectionMatcherEngine.FOUNDING_GUILD_SPOTLIGHTS + partnerKiln
        val ranked = CollectionMatcherEngine.recommendRefurbishShops(
            shops = allShops,
            itemName = "Pyrex Butterprint 404 Bowl",
            category = "Ceramics & Glass",
            damageNotes = "Small rim chip and faded glaze"
        )

        assertTrue(ranked.isNotEmpty())
        assertEquals("partner_kiln_1", ranked.first().id)
    }
}
