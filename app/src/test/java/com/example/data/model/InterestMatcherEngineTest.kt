package com.example.data.model

import com.example.data.api.ThriftScanResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InterestMatcherEngineTest {

    @Test
    fun `wishlist match and favorite store boost alert score above threshold`() {
        val profile = MemberProfile(
            id = "u1",
            userId = "u1",
            memberCodeId = MemberProfile.generateMemberCode("u1"),
            likes = listOf("Pyrex"),
            favoriteStores = listOf("Old Mill Thrift"),
            fleaMarkets = listOf("Maple Sunday Flea"),
            learnedAffinities = mapOf("Kitchenware" to 4L)
        )

        val wishlists = listOf(
            WishlistRule(
                id = "w1",
                userId = "u1",
                keyword = "Butterprint",
                category = "All Categories",
                maxPrice = 90.0,
                notifyEnabled = true
            )
        )

        val alert = AreaAlert(
            id = "a1",
            finderUid = "u2",
            finderCodeId = "TG-FIND02",
            itemName = "1957 Pyrex Butterprint Mixing Bowl",
            brand = "Pyrex",
            category = "Kitchenware",
            estimatedPrice = 85.0,
            askingPrice = 65.0,
            isForSale = true,
            venueType = AlertVenueType.LOCAL_SHOP.wireValue,
            venueName = "Old Mill Thrift",
            locationPrivacyMode = LocationPrivacyChoice.ZONE_ONLY.wireValue,
            areaZoneLabel = "Old Mill Vintage Row"
        )

        val scored = InterestMatcherEngine.scoreAlertForMember(alert, profile, wishlists)

        assertTrue(scored.matchScore >= 85)
        assertTrue(scored.matchReasons.any { it.contains("Wishlist: Butterprint") })
        assertTrue(scored.matchReasons.any { it.contains("Favorite Store: Old Mill Thrift") })
    }

    @Test
    fun `wishlist price cap filters out overpriced alerts`() {
        val wishlists = listOf(
            WishlistRule(
                id = "w2",
                userId = "u1",
                keyword = "Game Boy",
                category = "All Categories",
                maxPrice = 50.0,
                notifyEnabled = true
            )
        )

        val expensiveAlert = AreaAlert(
            id = "a2",
            finderUid = "u3",
            itemName = "1989 Nintendo Game Boy Boxed",
            category = "Retro Gaming",
            askingPrice = 140.0,
            isForSale = true
        )

        val scored = InterestMatcherEngine.scoreAlertForMember(expensiveAlert, null, wishlists)

        assertFalse(scored.matchReasons.any { it.contains("Wishlist: Game Boy") })
        assertEquals(10, scored.matchScore)
    }

    @Test
    fun `wishlist effectiveTags deduplicates comma keywords and explicit tags`() {
        val rule = WishlistRule(
            id = "w3",
            userId = "u1",
            keyword = "Carhartt, Detroit",
            tags = listOf("Detroit", "Selvedge", "1990s"),
            category = "Vintage Clothing",
            maxPrice = 120.0
        )

        assertEquals(listOf("Detroit", "Selvedge", "1990s", "Carhartt"), rule.effectiveTags())
    }

    @Test
    fun `matchScannedItem triggers when scanned item satisfies wishlist tags category budget and likes`() {
        val profile = MemberProfile(
            id = "u1",
            userId = "u1",
            memberCodeId = MemberProfile.generateMemberCode("u1"),
            likes = listOf("90s"),
            alertsEnabled = true
        )
        val wishlists = listOf(
            WishlistRule(
                id = "w_tags",
                userId = "u1",
                keyword = "Carhartt",
                tags = listOf("Carhartt", "Detroit", "Jacket"),
                category = "Vintage Clothing",
                maxPrice = 75.0,
                notifyEnabled = true
            )
        )
        val scan = ThriftScanResult(
            itemName = "Vintage Carhartt Detroit Blanket-Lined Jacket",
            brand = "Carhartt",
            category = "Vintage Clothing",
            era = "Late 90s",
            estimatedThriftPrice = 34.0,
            estimatedMarketPrice = 210.0,
            gripScore = 93,
            verdict = "INSTANT GRIP 🔥",
            verdictReason = "Classic 90s MIUSA workwear in demand.",
            keyDetails = listOf("Brass YKK zip", "Duck canvas"),
            recommendedPlatform = "Depop",
            flipTip = "Photograph woven tag."
        )

        val match = InterestMatcherEngine.matchScannedItem(scan, profile, wishlists, "scan_1")

        assertNotNull(match)
        assertTrue(match!!.matchedTags.containsAll(listOf("Carhartt", "Detroit", "Jacket", "90s")))
        assertTrue(match.matchedRuleIds.contains("w_tags"))
        assertTrue(match.withinBudget)
        assertTrue(match.matchScore >= 80)
    }

    @Test
    fun `matchScannedItem ignores muted rules or scans exceeding maxPrice budget`() {
        val wishlists = listOf(
            WishlistRule(
                id = "w_expensive",
                userId = "u1",
                tags = listOf("Leica", "35mm"),
                category = "All Categories",
                maxPrice = 100.0,
                notifyEnabled = true
            ),
            WishlistRule(
                id = "w_muted",
                userId = "u1",
                tags = listOf("Pyrex"),
                category = "All Categories",
                maxPrice = 250.0,
                notifyEnabled = false
            )
        )
        val overpricedCamera = ThriftScanResult(
            itemName = "Leica M6 35mm Rangefinder",
            brand = "Leica",
            category = "Electronics & Cameras",
            era = "1985",
            estimatedThriftPrice = 450.0,
            estimatedMarketPrice = 2400.0,
            gripScore = 98,
            verdict = "INSTANT GRIP 🔥",
            verdictReason = "Grail find.",
            keyDetails = emptyList(),
            recommendedPlatform = "eBay",
            flipTip = "Verify shutter curtain."
        )
        val mutedPyrex = overpricedCamera.copy(
            itemName = "Pyrex Opal Mixing Bowl",
            brand = "Pyrex",
            category = "Ceramics & Glass",
            estimatedThriftPrice = 12.0,
            estimatedMarketPrice = 55.0
        )

        assertNull(InterestMatcherEngine.matchScannedItem(overpricedCamera, null, wishlists, "k1"))
        assertNull(InterestMatcherEngine.matchScannedItem(mutedPyrex, null, wishlists, "k2"))
    }

    @Test
    fun `member code id and privacy enums resolve consistently`() {
        val code = MemberProfile.generateMemberCode("abc123xyz99")
        assertTrue(code.startsWith("TG-"))
        assertEquals(LocationPrivacyChoice.HIDDEN, LocationPrivacyChoice.fromWire("HIDDEN"))
        assertEquals(LocationPrivacyChoice.ZONE_ONLY, LocationPrivacyChoice.fromWire("UNKNOWN"))
        assertEquals(FulfillmentOption.BLIND_PO_SHIPPING, FulfillmentOption.fromWire("BLIND_PO_SHIPPING"))
        assertEquals(AlertVenueType.CURB_PICKUP, AlertVenueType.fromWire("CURB_PICKUP"))
    }
}
