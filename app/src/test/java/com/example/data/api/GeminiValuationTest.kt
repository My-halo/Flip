package com.example.data.api

import android.graphics.Bitmap
import com.example.data.repository.SovereignEscrowRepository
import com.example.util.PerformanceOptimizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GeminiValuationTest {

    @Test
    fun withAskingPrice_updatesProfitRoiAndVerdictCleanly() {
        val base = ThriftScanResult(
            itemName = "Vintage Brockum Tee",
            brand = "Brockum",
            category = "Vintage Clothing",
            era = "1993",
            estimatedThriftPrice = 5.00,
            estimatedMarketPrice = 105.00,
            gripScore = 95,
            verdict = "INSTANT GRIP 🔥",
            verdictReason = "High collector value",
            keyDetails = listOf("Single stitch"),
            recommendedPlatform = "eBay",
            flipTip = "Sell fast"
        )

        val updatedLowCost = base.withAskingPrice(10.00)
        assertEquals(95.00, updatedLowCost.estimatedProfit, 0.01)
        assertEquals(950.0, updatedLowCost.roiPercent, 0.1)
        assertEquals("INSTANT GRIP 🔥", updatedLowCost.verdict)

        val updatedHighCost = base.withAskingPrice(102.00)
        assertEquals(3.00, updatedHighCost.estimatedProfit, 0.01)
        assertEquals("PASS 🛑", updatedHighCost.verdict)
    }

    @Test
    fun priceTrajectory_detectsCoolingDropAndSuggestsWarnerAndSalesConnectors() {
        val coolingItem = ThriftScanResult(
            itemName = "1995 Batman Forever Promo Mug",
            brand = "Warner Bros Studio Store",
            category = "Collectibles",
            era = "1995",
            estimatedThriftPrice = 3.99,
            estimatedMarketPrice = 42.00,
            gripScore = 82,
            verdict = "SOLID FLIP 💰",
            verdictReason = "Collector hype fading post-anniversary",
            keyDetails = listOf("Stamped Warner Bros 1995"),
            recommendedPlatform = "eBay",
            flipTip = "List before summer cycle",
            trendDirection = TrendDirection.COOLING,
            estimatedValueLow = 28.0,
            estimatedValueHigh = 58.0
        )

        val trajectory = coolingItem.resolvedPriceTrajectory()
        assertEquals(6, trajectory.size)
        assertTrue(coolingItem.isPriceDropping)
        assertTrue(trajectory.last().price < trajectory.first().price)

        val connectors = coolingItem.recommendedPartnerConnectors()
        assertTrue(connectors.any { it.connectorType == PartnerConnectorType.WARNER_PROMO })
        assertTrue(connectors.all { it.estimatedNetPayout > 0.0 })
    }

    @Test
    fun capturedImageBuffer_and_performanceDownsampler_boundMemoryUsage() {
        val sourceBitmap = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val buffer = CapturedImageBuffer.fromBitmap(sourceBitmap, BufferCaptureRole.PRIMARY_ITEM)
        assertTrue(buffer.bytes.isNotEmpty())
        assertEquals(800, buffer.width)
        assertEquals(600, buffer.height)

        val prepared = buffer.toPreparedBitmap(maxDimension = 200)
        assertNotNull(prepared)
        assertTrue(prepared!!.width <= 200)
        assertTrue(prepared.height <= 200)

        assertEquals(4, PerformanceOptimizer.computeInSampleSize(2400, 1800, 512))
    }

    @Test
    fun sovereignEscrow_supportsOptionalPrivacyInsuranceAndBarcodeRelease() {
        val repo = SovereignEscrowRepository()
        val auth = repo.sponsorAuthenticators.first()

        val shipment = repo.createShipment(
            itemName = "Sealed Vintage Console",
            declaredValue = 500.0,
            authenticator = auth,
            preExistingDamageNotes = "Corner crease documented at P.O. counter",
            senderSignature = "Seller A",
            intakeOfficerName = "Clerk B",
            intakeBadge = "USPS-101",
            senderPostOffice = "USPS Hub 10001",
            receiverCustomerCode = "CUST-9021-CA",
            receiverPostOffice = "USPS Hub 90210",
            insuranceCoverage = 0.0,
            privacyProtectionEnabled = true,
            insuranceEnabled = false
        )

        assertTrue(shipment.routing.privacyProtectionEnabled)
        assertTrue(shipment.routing.buyerPickupBarcodeId.startsWith("BAR-"))
        assertFalse(shipment.insurance.insuranceEnabled)
        assertEquals(0.0, shipment.insurance.premiumFee, 0.01)

        repo.signOffReceiver(
            shipmentId = shipment.id,
            receiverName = "Buyer Verified",
            destinationPoOfficerName = "Clerk Z",
            scannedBarcode = shipment.routing.buyerPickupBarcodeId,
            idVerified = true,
            conditionApproved = true
        )

        val updated = repo.shipments.value.first { it.id == shipment.id }
        assertTrue(updated.damageRecord.buyerIdVerifiedAtPickup)
        assertTrue(updated.damageRecord.destinationPoOfficerSigned)
        assertTrue(updated.damageRecord.barcodeScannedReceived)
        assertTrue(updated.damageRecord.conditionApprovedForCompanyProtection)
    }
}
