package com.example.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.model.PriceDropAlert
import com.example.data.model.PriceDropAlertStatus
import com.example.data.model.PriceDropMonitorEngine
import com.example.data.model.PriceDropPushMessage
import com.example.data.remote.PriceDropPushBus
import com.example.ui.components.PriceDropAlertMonitorCard
import com.example.ui.components.PriceDropAlertSetupCard
import com.example.ui.components.PriceDropTriggeredBanner
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PriceDropAlertTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun monitorEngine_triggersWhenValuationDropsAtOrBelowThreshold() {
        val alerts = listOf(
            PriceDropAlert(
                id = "pda_1",
                userId = "u1",
                itemName = "1993 Nirvana In Utero Tee",
                brand = "Giant",
                category = "Vintage Clothing",
                baselineMarketValue = 280.0,
                currentMarketValue = 280.0,
                targetThresholdPrice = 220.0,
                enabled = true,
                triggered = false
            ),
            PriceDropAlert(
                id = "pda_paused",
                userId = "u1",
                itemName = "1993 Nirvana In Utero Tee",
                brand = "Giant",
                category = "Vintage Clothing",
                baselineMarketValue = 280.0,
                currentMarketValue = 280.0,
                targetThresholdPrice = 220.0,
                enabled = false,
                triggered = false
            )
        )

        // Above threshold -> no hit
        val noHit = PriceDropMonitorEngine.evaluateValuationUpdate(
            alerts = alerts,
            itemName = "1993 Nirvana In Utero Tee",
            brand = "Giant",
            category = "Vintage Clothing",
            newValuation = 245.0
        )
        assertTrue(noHit.isEmpty())

        // Crosses threshold -> active alert hits, paused alert ignored
        val hits = PriceDropMonitorEngine.evaluateValuationUpdate(
            alerts = alerts,
            itemName = "1993 Nirvana In Utero Tee",
            brand = "Giant",
            category = "Vintage Clothing",
            newValuation = 215.0
        )
        assertEquals(1, hits.size)
        assertEquals("pda_1", hits.first().alert.id)
        assertEquals(215.0, hits.first().newValuation, 0.01)
    }

    @Test
    fun setupCard_armsAlertWithDefaultOrCustomThreshold() {
        var armedThreshold: Double? = null
        composeRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                PriceDropAlertSetupCard(
                    itemName = "Pyrex Turquoise Butterprint 404",
                    currentMarketValue = 100.0,
                    alreadyArmed = false,
                    onArmAlert = { threshold -> armedThreshold = threshold }
                )
            }
        }

        composeRule.onNodeWithTag("card_price_drop_setup").assertIsDisplayed()
        composeRule.onNodeWithTag("input_price_drop_threshold").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_arm_price_drop_alert").performClick()

        assertEquals(85.0, armedThreshold ?: 0.0, 0.01)
    }

    @Test
    fun monitorCardAndBanner_displayAndTriggerCallbacks() {
        var toggledState: Boolean? = null
        var testedDropValuation: Double? = null
        var viewAlertsTapped = false

        val alert = PriceDropAlert(
            id = "pda_pyrex",
            userId = "u1",
            itemName = "Pyrex Turquoise Butterprint 404",
            brand = "Corning",
            category = "Ceramics & Glass",
            baselineMarketValue = 120.0,
            currentMarketValue = 90.0,
            targetThresholdPrice = 95.0,
            fcmTopic = "price_drop_u1",
            enabled = true,
            triggered = true,
            triggeredCount = 1,
            status = PriceDropAlertStatus.THRESHOLD_HIT.wireValue
        )

        val pushMessage = PriceDropPushMessage(
            alertId = alert.id,
            itemName = alert.itemName,
            currentValuation = 90.0,
            targetThreshold = 95.0,
            title = "Price Drop Alert: ${alert.itemName}",
            body = "Dropped to $90.00",
            viaFcmRemote = true
        )
        PriceDropPushBus.emitIncoming(pushMessage)
        assertFalse(PriceDropPushBus.latestPushMessage.value == null)

        composeRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                androidx.compose.foundation.layout.Column {
                    PriceDropTriggeredBanner(
                        alert = alert,
                        pushMessage = pushMessage,
                        onViewAlerts = { viewAlertsTapped = true },
                        onDismiss = {}
                    )
                    PriceDropAlertMonitorCard(
                        alert = alert,
                        onToggleEnabled = { toggledState = it },
                        onUpdateThreshold = {},
                        onTestThresholdDrop = { testedDropValuation = it },
                        onDelete = {}
                    )
                }
            }
        }

        composeRule.onNodeWithTag("price_drop_triggered_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_view_price_drop_alerts").performClick()
        assertTrue(viewAlertsTapped)

        composeRule.onNodeWithTag("card_price_drop_alert_pda_pyrex").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_test_price_drop_pda_pyrex").performClick()
        assertTrue((testedDropValuation ?: 0.0) < alert.targetThresholdPrice)

        composeRule.onNodeWithTag("switch_price_drop_pda_pyrex").performClick()
        assertEquals(false, toggledState)
    }
}
