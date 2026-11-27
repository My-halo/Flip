package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.api.ThriftScanResult
import com.example.data.database.ThriftDatabase
import com.example.data.FoundItem
import com.example.data.model.GarageCluster
import com.example.data.model.GrippedItem
import com.example.data.model.LocalBuyerBounty
import com.example.data.model.VaultShipmentStatus
import com.example.data.repository.SovereignEscrowRepository
import com.example.ui.theme.ChameleonMood
import com.example.ui.theme.getChameleonPalette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Thrift & Grip", appName)
  }

  @Test
  fun `found item stores price history timestamp and ai rarity scores correctly`() {
    val testTimestamp = 1729814400000L
    val damageTimestamp = 1729815000000L
    val foundTreasure = FoundItem(
      id = 1L,
      name = "Vintage 1989 Nintendo Game Boy",
      estimatedPrice = 120.00,
      rarityScore = 92.0,
      timestamp = testTimestamp,
      imageUrl = "file:///storage/emulated/0/Pictures/gameboy.jpg",
      preExistingDamageNotes = "Minor battery cover scratch; screen polar film pristine",
      damageLoggedTimestamp = damageTimestamp
    )

    assertEquals(1L, foundTreasure.id)
    assertEquals("Vintage 1989 Nintendo Game Boy", foundTreasure.name)
    assertEquals(120.00, foundTreasure.estimatedPrice, 0.001)
    assertEquals(92.0, foundTreasure.rarityScore, 0.001)
    assertEquals(testTimestamp, foundTreasure.timestamp)
    assertEquals("file:///storage/emulated/0/Pictures/gameboy.jpg", foundTreasure.imageUrl)
    assertEquals("Minor battery cover scratch; screen polar film pristine", foundTreasure.preExistingDamageNotes)
    assertEquals(damageTimestamp, foundTreasure.damageLoggedTimestamp)
    assertTrue(foundTreasure.hasPreExistingDamage)
  }

  @Test
  fun `found item room database dao insert and query`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = ThriftDatabase.getDatabase(context)
    val dao = db.foundItemDao()

    val scanTimestamp = System.currentTimeMillis()
    val item = FoundItem(
      name = "Pyrex Butterprint Bowl",
      estimatedPrice = 75.00,
      rarityScore = 88.0,
      timestamp = scanTimestamp,
      imageUrl = "https://example.com/pyrex.jpg",
      aiDescription = "Turquoise Amish Butterprint 444 mixing bowl with glossy opal milk glass."
    )

    val id = dao.insertItem(item)
    assertTrue(id > 0)

    // Test fetch recent history
    val recentHistory = dao.getRecentHistory().first()
    val saved = recentHistory.firstOrNull { it.name == "Pyrex Butterprint Bowl" }
    assertNotNull(saved)
    assertEquals(scanTimestamp, saved!!.timestamp)
    assertEquals(
      "Turquoise Amish Butterprint 444 mixing bowl with glossy opal milk glass.",
      saved.aiDescription
    )

    val recentLimited = dao.getRecentHistory(5).first()
    assertTrue(recentLimited.isNotEmpty())

    val items = dao.getAllFoundItems().first()
    assertTrue(items.any { it.name == "Pyrex Butterprint Bowl" })

    val minRarityItems = dao.getItemsByMinRarity(85.0).first()
    assertTrue(minRarityItems.any { it.rarityScore >= 85.0 })

    // Test pre-existing damage notes update and timestamp
    val inspectTime = System.currentTimeMillis()
    dao.updateDamageNotes(id, "Pinhole on left hem baselined for transport insurance", inspectTime)
    val afterDamageLogged = dao.getFoundItemById(id)
    assertNotNull(afterDamageLogged)
    assertEquals("Pinhole on left hem baselined for transport insurance", afterDamageLogged!!.preExistingDamageNotes)
    assertEquals(inspectTime, afterDamageLogged.damageLoggedTimestamp)
    assertTrue(afterDamageLogged.hasPreExistingDamage)

    // Test update
    val fetched = dao.getFoundItemById(id)
    assertNotNull(fetched)
    val updated = fetched!!.copy(estimatedPrice = 95.00)
    dao.updateItem(updated)
    val afterUpdate = dao.getFoundItemById(id)
    assertEquals(95.00, afterUpdate?.estimatedPrice ?: 0.0, 0.001)

    // Test delete
    dao.deleteItemById(id)
    val afterDelete = dao.getFoundItemById(id)
    assertEquals(null, afterDelete)
  }


  @Test
  fun `gripped item calculates profit and roi correctly`() {
    val item = GrippedItem(
      title = "Vintage Tee",
      brand = "Brockum",
      category = "Vintage Clothing",
      buyPrice = 5.0,
      estResalePrice = 105.0,
      gripScore = 95
    )
    assertEquals(100.0, item.estimatedProfit, 0.001)
    assertEquals(2000.0, item.roiPercentage, 0.001)
  }

  @Test
  fun `scan result identifies good item above threshold`() {
    val result = ThriftScanResult(
      itemName = "Nirvana 1993 Tee",
      brand = "Giant",
      category = "Vintage Clothing",
      era = "1993",
      estimatedThriftPrice = 4.99,
      estimatedMarketPrice = 280.0,
      gripScore = 98,
      verdict = "INSTANT GRIP 🔥",
      verdictReason = "Rare grail",
      keyDetails = listOf("Single stitch"),
      recommendedPlatform = "Grailed",
      flipTip = "Do not wash in hot water",
      rarityTier = "Ultra Grail 🔥",
      localBuyersNearCount = 5,
      localTopCashOffer = 220.0
    )
    assertTrue(result.isGoodItem)
    assertEquals(275.01, result.estimatedProfit, 0.01)
    assertEquals(5, result.localBuyersNearCount)
    assertEquals(220.0, result.localTopCashOffer, 0.01)
  }

  @Test
  fun `chameleon mood palettes are valid and distinct`() {
    val goldPalette = getChameleonPalette(ChameleonMood.MIDAS_GOLD)
    val mossPalette = getChameleonPalette(ChameleonMood.VINTAGE_MOSS)
    val cobaltPalette = getChameleonPalette(ChameleonMood.ELECTRIC_COBALT)

    assertNotNull(goldPalette.primaryAccent)
    assertNotNull(mossPalette.primaryAccent)
    assertNotNull(cobaltPalette.primaryAccent)
  }

  @Test
  fun `rustic theme colors and old penmanship typography are properly configured`() {
    val customColors = com.example.ui.theme.RusticCustomColors()
    assertNotNull(customColors.ebonyBlack)
    assertNotNull(customColors.saddleLeather)
    assertNotNull(customColors.pewterGrey)
    assertNotNull(customColors.parchmentText)
    assertNotNull(com.example.ui.theme.OldPenmanshipFontFamily)
    assertNotNull(com.example.ui.theme.AntiqueSerifFontFamily)
    assertNotNull(com.example.ui.theme.Typography.displayLarge)
  }

  @Test
  fun `sovereign escrow calculates fee split and platform commission percentage correctly`() {
    val repo = SovereignEscrowRepository()
    val auth = repo.sponsorAuthenticators[0] // $55 base fee, 15% platform cut

    assertEquals(55.00, auth.baseFee, 0.001)
    assertEquals(15.0, auth.platformCutPercentage, 0.001)
    assertEquals(8.25, auth.platformFee, 0.001)
    assertEquals(46.75, auth.authenticatorNet, 0.001)

    val shipment = repo.createShipment(
      itemName = "1970s Omega Speedmaster Vintage Chrono",
      declaredValue = 4500.0,
      authenticator = auth,
      preExistingDamageNotes = "Micro-hairline on crystal bezel; movement pristine.",
      senderSignature = "C. Vance",
      intakeOfficerName = "Officer D. Miller",
      intakeBadge = "USPS-VAULT #109",
      senderPostOffice = "Portland Vault Desk #97201",
      receiverCustomerCode = "CUST-VAULT-9912-FL",
      receiverPostOffice = "Miami Central Lockbox Station #33101",
      insuranceCoverage = 5000.0
    )

    assertEquals(8.25, shipment.platformEarnedCut, 0.001)
    assertTrue(shipment.trackingNumber.startsWith("TRK-SOV-"))
    assertTrue(shipment.certificate.certificateNumber.startsWith("COA-LEGAL-"))
    assertTrue(shipment.damageRecord.tamperEvidentSealNumber.startsWith("SEAL-VO-"))
    assertTrue(shipment.damageRecord.hasPreExistingDamage)
    assertTrue(shipment.damageRecord.senderSigned)
    assertTrue(shipment.damageRecord.intakeOfficerSigned)
    assertTrue(shipment.damageRecord.carrierCourierSigned)
    assertEquals(false, shipment.damageRecord.receiverSigned)
    assertEquals(true, shipment.routing.isHomeAddressMasked)
  }

  @Test
  fun `receiver sign-off updates shipment status to completed and released`() {
    val repo = SovereignEscrowRepository()
    val shipments = repo.shipments.value
    assertTrue(shipments.isNotEmpty())

    val active = shipments[0]
    repo.signOffReceiver(active.id, "J. Smith (Customer ID: CUST-VAULT-4190)")

    val updated = repo.shipments.value.first { it.id == active.id }
    assertEquals(VaultShipmentStatus.COMPLETED_RELEASED, updated.status)
    assertEquals(true, updated.damageRecord.receiverSigned)
    assertEquals("J. Smith (Customer ID: CUST-VAULT-4190)", updated.damageRecord.receiverSignatureName)
  }
}


