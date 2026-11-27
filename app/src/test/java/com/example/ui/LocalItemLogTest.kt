package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.FoundItem
import com.example.data.database.ThriftDatabase
import com.example.ui.components.LocalScanLogView
import com.example.ui.theme.MyApplicationTheme
import com.example.util.LocalScanLogStorage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class LocalItemLogTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun roomFoundItemDao_supportsSearchStashStatusAndStickerUpdates() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val db = ThriftDatabase.getDatabase(context)
        val dao = db.foundItemDao()
        dao.clearAllFoundItems()

        val scanTime = System.currentTimeMillis()
        val id = dao.insertItem(
            FoundItem(
                name = "1974 Brass Ship Compass",
                estimatedPrice = 165.0,
                rarityScore = 89.0,
                timestamp = scanTime,
                imageUrl = "",
                brand = "Kelvin & Hughes",
                category = "Nautical Brass",
                era = "1970s",
                thriftPrice = 14.0,
                gripScore = 91,
                verdict = "INSTANT GRIP 🔥",
                aiDescription = "Gimbal-mounted solid brass maritime binnacle compass with crisp degree card."
            )
        )

        val searchHits = dao.searchFoundItems("Kelvin").first()
        assertEquals(1, searchHits.size)
        assertEquals("1974 Brass Ship Compass", searchHits.first().name)
        assertEquals(scanTime, searchHits.first().timestamp)
        assertEquals(
            "Gimbal-mounted solid brass maritime binnacle compass with crisp degree card.",
            searchHits.first().aiDescription
        )

        val descHits = dao.searchFoundItems("binnacle").first()
        assertEquals(1, descHits.size)
        assertEquals(id, descHits.first().id)

        dao.updateScanStickerPrice(id, 19.50, 88, "SOLID FLIP 💰")
        dao.updateStashedStatus(id, true)

        val updated = dao.getFoundItemById(id)
        assertNotNull(updated)
        assertEquals(19.50, updated!!.thriftPrice, 0.01)
        assertEquals(88, updated.gripScore)
        assertTrue(updated.isStashed)

        dao.clearAllFoundItems()
    }

    @Test
    fun localScanLogStorage_savesAndDeletesAppPrivateThumbnail() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        val path = LocalScanLogStorage.saveScanThumbnail(context, bmp)
        assertTrue(path.isNotBlank())
        assertTrue(File(path).exists())

        val reloaded = LocalScanLogStorage.loadScanThumbnail(path)
        assertNotNull(reloaded)

        LocalScanLogStorage.deleteScanThumbnail(path)
        assertFalse(File(path).exists())
    }

    @Test
    fun mainViewModel_autoLogsScannedSampleAndUpdatesExistingRowOnStash() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = ThriftDatabase.getDatabase(app)
        db.foundItemDao().clearAllFoundItems()

        val shadowLooper = org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
        val viewModel = MainViewModel(app)
        val sample = viewModel.sampleRackItems.first()

        viewModel.scanSampleItem(sample)

        // Advance Robolectric main looper + wait for Room IO insert and ViewModel ID update
        val deadline = System.currentTimeMillis() + 5000L
        var logged = db.foundItemDao().getAllFoundItems().first()
        while ((logged.isEmpty() || viewModel.activeLoggedFoundItemId.value == null) &&
            System.currentTimeMillis() < deadline
        ) {
            shadowLooper.idleFor(java.time.Duration.ofMillis(100))
            Thread.sleep(50)
            logged = db.foundItemDao().getAllFoundItems().first()
        }

        assertEquals(1, logged.size)
        val firstEntry = logged.first()
        assertEquals(sample.scanResult.itemName, firstEntry.name)
        assertEquals(sample.scanResult.brand, firstEntry.brand)
        assertEquals(sample.scanResult.estimatedMarketPrice, firstEntry.estimatedPrice, 0.01)
        assertTrue(firstEntry.timestamp > 0L)
        assertTrue(firstEntry.aiDescription.contains(sample.scanResult.verdictReason))
        assertFalse(firstEntry.isStashed)

        // Re-opening a logged scan restores the AI-generated description
        viewModel.reopenLoggedScan(firstEntry)
        val reopenDeadline = System.currentTimeMillis() + 3000L
        while (viewModel.currentScanResult.value?.verdictReason != firstEntry.aiDescription &&
            System.currentTimeMillis() < reopenDeadline
        ) {
            shadowLooper.idleFor(java.time.Duration.ofMillis(50))
            Thread.sleep(25)
        }
        assertEquals(firstEntry.aiDescription, viewModel.currentScanResult.value?.verdictReason)

        // Adjusting sticker asking price updates the existing local log entry
        viewModel.updateStickerAskingPrice(12.50)
        val priceDeadline = System.currentTimeMillis() + 3000L
        var afterPriceUpdate = db.foundItemDao().getFoundItemById(firstEntry.id)
        while ((afterPriceUpdate?.thriftPrice ?: 0.0) != 12.50 && System.currentTimeMillis() < priceDeadline) {
            shadowLooper.idleFor(java.time.Duration.ofMillis(50))
            Thread.sleep(50)
            afterPriceUpdate = db.foundItemDao().getFoundItemById(firstEntry.id)
        }
        assertNotNull(afterPriceUpdate)
        assertEquals(12.50, afterPriceUpdate!!.thriftPrice, 0.01)

        // Stashing updates the same logged entry instead of duplicating it
        viewModel.stashCurrentResult("Faint brass patina along base")
        val stashDeadline = System.currentTimeMillis() + 3000L
        var afterStash = db.foundItemDao().getAllFoundItems().first()
        while (afterStash.none { it.isStashed } && System.currentTimeMillis() < stashDeadline) {
            shadowLooper.idleFor(java.time.Duration.ofMillis(50))
            Thread.sleep(50)
            afterStash = db.foundItemDao().getAllFoundItems().first()
        }
        assertEquals(1, afterStash.size)
        assertTrue(afterStash.first().isStashed)
        assertEquals("Faint brass patina along base", afterStash.first().preExistingDamageNotes)

        db.foundItemDao().clearAllFoundItems()
    }

    @Test
    fun localScanLogView_filtersSearchesAndInvokesActions() {
        val now = System.currentTimeMillis()
        val entries = listOf(
            FoundItem(
                id = 101L,
                name = "Cast Iron Griswold Skillet #8",
                estimatedPrice = 145.0,
                rarityScore = 88.0,
                timestamp = now,
                imageUrl = "",
                brand = "Griswold",
                category = "Cookware",
                thriftPrice = 15.0,
                gripScore = 92,
                isStashed = false,
                aiDescription = "Early Erie-stamped #8 cast iron skillet with heat ring and smooth cooking floor."
            ),
            FoundItem(
                id = 102L,
                name = "Everyday Ceramic Mug",
                estimatedPrice = 12.0,
                rarityScore = 40.0,
                timestamp = now - 60_000L,
                imageUrl = "",
                brand = "Unbranded",
                category = "Kitchenware",
                thriftPrice = 4.0,
                gripScore = 42,
                preExistingDamageNotes = "Small rim chip",
                damageLoggedTimestamp = now - 30_000L,
                isStashed = true
            )
        )

        var inspectedId: Long? = null
        var stashedId: Long? = null
        var deletedId: Long? = null

        composeRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                LocalScanLogView(
                    foundItems = entries,
                    onEditDamage = {},
                    onInspectFound = { inspectedId = it.id },
                    onStashFound = { stashedId = it.id },
                    onBroadcastFound = {},
                    onInitiateEscrow = {},
                    onDeleteFound = { deletedId = it.id },
                    onClearAllFound = {},
                    onNavigateToScan = {}
                )
            }
        }

        composeRule.onNodeWithText("Cast Iron Griswold Skillet #8").assertIsDisplayed()
        composeRule.onNodeWithTag("text_ai_description_101").assertIsDisplayed()

        // Filter to In Haul
        composeRule.onNodeWithTag("chip_log_filter_stashed").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Everyday Ceramic Mug").assertIsDisplayed()
        composeRule.onNodeWithText("Cast Iron Griswold Skillet #8").assertDoesNotExist()

        // Filter to 80+ Grails
        composeRule.onNodeWithTag("chip_log_filter_top_grips").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cast Iron Griswold Skillet #8").assertIsDisplayed()
        composeRule.onNodeWithText("Everyday Ceramic Mug").assertDoesNotExist()

        // Reset filter & search by AI-generated description text
        composeRule.onNodeWithTag("chip_log_filter_all").performClick()
        composeRule.onNodeWithTag("input_local_log_search").performTextInput("heat ring")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cast Iron Griswold Skillet #8").assertIsDisplayed()
        composeRule.onNodeWithText("Everyday Ceramic Mug").assertDoesNotExist()

        // Invoke row actions
        composeRule.onNodeWithTag("btn_inspect_logged_101").performScrollTo().performClick()
        assertEquals(101L, inspectedId)

        composeRule.onNodeWithTag("btn_stash_logged_101").performScrollTo().performClick()
        assertEquals(101L, stashedId)

        composeRule.onNodeWithTag("btn_delete_logged_101").performScrollTo().performClick()
        assertEquals(101L, deletedId)
    }
}
