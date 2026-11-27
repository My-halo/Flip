package com.example.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ui.screens.SafeDropScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SafeDropWorkflowTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun safeDropScreen_managesPostOfficeToggleConditionChecklistAndInsuranceSelection() {
        val viewModel = MainViewModel(ApplicationProvider.getApplicationContext())
        val initialShipmentsCount = viewModel.vaultShipments.value.size

        composeRule.setContent {
            MyApplicationTheme(darkTheme = true) {
                SafeDropScreen(viewModel = viewModel)
            }
        }

        // Verify local post-office pickup toggle starts ON with barcode preview visible
        composeRule.onNodeWithTag("toggle_local_po_pickup").performScrollTo().assertIsOn()
        composeRule.onNodeWithTag("safe_drop_barcode_preview").performScrollTo().assertIsDisplayed()

        // Submit button is disabled until condition notes & protection checkboxes are confirmed
        composeRule.onNodeWithTag("btn_submit_safe_drop").performScrollTo().assertIsNotEnabled()

        // Toggle local post-office pickup OFF and verify barcode preview hides
        composeRule.onNodeWithTag("toggle_local_po_pickup").performScrollTo().performClick()
        composeRule.onNodeWithTag("toggle_local_po_pickup").assertIsOff()
        composeRule.onNodeWithTag("safe_drop_barcode_preview").assertDoesNotExist()

        // Confirm all item condition notes checkboxes
        composeRule.onNodeWithTag("chk_condition_notes_accurate").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_condition_seal_baseline").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_condition_bilateral_lock").performScrollTo().performClick()

        // Switch insurance selection to $2,500 tier, then test waiving and re-enabling
        composeRule.onNodeWithTag("chk_insurance_tier_2500").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_insurance_waive").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_insurance_waive").assertIsOn()
        composeRule.onNodeWithTag("chk_insurance_include").assertIsOff()

        // Re-enable insurance at $500 tier and confirm barcode protection ack
        composeRule.onNodeWithTag("chk_insurance_include").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_insurance_tier_500").performScrollTo().performClick()
        composeRule.onNodeWithTag("chk_company_protection_ack").performScrollTo().performClick()

        // Toggle local post-office pickup back ON for blind barcode escrow
        composeRule.onNodeWithTag("toggle_local_po_pickup").performScrollTo().performClick()
        composeRule.onNodeWithTag("toggle_local_po_pickup").assertIsOn()

        // Submit button is now enabled and creates a new Safe Drop shipment
        composeRule.onNodeWithTag("btn_submit_safe_drop").performScrollTo().assertIsEnabled()
        composeRule.onNodeWithTag("btn_submit_safe_drop").performClick()

        composeRule.waitForIdle()
        val updatedShipments = viewModel.vaultShipments.value
        assertEquals(initialShipmentsCount + 1, updatedShipments.size)

        val created = updatedShipments.first()
        assertTrue(created.routing.privacyProtectionEnabled)
        assertTrue(created.insurance.insuranceEnabled)
        assertEquals(500.0, created.insurance.coverageAmount, 0.01)
        assertFalse(created.damageRecord.receiverSigned)
    }
}
