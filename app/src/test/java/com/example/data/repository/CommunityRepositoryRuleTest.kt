package com.example.data.repository

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.model.AlertVenueType
import com.example.data.model.AreaAlert
import com.example.data.model.FulfillmentOption
import com.example.data.model.LocationPrivacyChoice
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.UUID

class CommunityRepositoryRuleTest : FirestoreEmulatorTestBase() {

    @Test
    fun profileAndLearnedAffinity_ownerCanCreateUpdateAndObserve() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val repo = CommunityRepository(firestore, auth)

        val profile = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.ensureMyProfile().getOrThrow()
        }
        assertEquals(aliceUid, profile.userId)
        assertTrue(profile.memberCodeId.startsWith("TG-"))

        val affinityRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            repo.recordLearnedAffinity("Vintage Clothing", listOf("Nirvana", "Brockum"))
        }
        assertTrue(affinityRes.isSuccess)

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            repo.observeMyProfile(aliceUid).first { it != null && (it.learnedAffinities["Nirvana"] ?: 0L) > 0L }
        }
        assertNotNull(observed)
        assertTrue((observed!!.learnedAffinities["Nirvana"] ?: 0L) >= 2L)
    }

    @Test
    fun wishlist_ownerTagCrudAndCrossUserReadRejected() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = CommunityRepository(firestore, auth)
        val wishlistId = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.addWishlistRule(
                keyword = "Pyrex",
                category = "Ceramics & Glass",
                maxPrice = 95.0,
                preferredFulfillment = "ANY",
                tags = listOf("Pyrex", "Butterprint")
            ).getOrThrow()
        }
        assertTrue(wishlistId.startsWith("wl_"))

        val createdList = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeMyWishlists(aliceUid).first { list -> list.any { it.id == wishlistId } }
        }
        val created = createdList.first { it.id == wishlistId }
        assertTrue(created.effectiveTags().containsAll(listOf("Pyrex", "Butterprint")))
        assertTrue(created.notifyEnabled)

        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.updateWishlistTags(wishlistId, listOf("Pyrex", "Butterprint", "Turquoise")).getOrThrow()
            aliceRepo.updateWishlistNotify(wishlistId, false).getOrThrow()
        }

        val updatedList = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeMyWishlists(aliceUid).first { list ->
                val target = list.firstOrNull { it.id == wishlistId }
                target != null && !target.notifyEnabled && target.tags.contains("Turquoise")
            }
        }
        val updated = updatedList.first { it.id == wishlistId }
        assertEquals(listOf("Pyrex", "Butterprint", "Turquoise"), updated.tags)
        assertEquals(false, updated.notifyEnabled)

        signInTestUser(BOB_EMAIL)
        val bobRepo = CommunityRepository(firestore, auth)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeMyWishlists(aliceUid).first()
            }
            fail("Expected cross-user wishlist read to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val firestoreError = checkNotNull(e.unwrapFirestoreException()) {
                "Expected FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreError.code)
        }
    }

    @Test
    fun areaAlerts_unauthenticatedCallerFailsWithPermissionDenied() = runBlocking {
        auth.signOut()
        val repo = CommunityRepository(firestore, auth)

        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                repo.observeAreaAlerts("anon_probe").first()
            }
            fail("Expected unauthenticated area alerts list to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val firestoreError = checkNotNull(e.unwrapFirestoreException()) {
                "Expected FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreError.code)
        }
    }

    @Test
    fun areaAlerts_publishAndRealtimeListAlignment() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = CommunityRepository(firestore, auth)
        val uniqueAlertId = "alt_${UUID.randomUUID().toString().replace("-", "").take(12)}"

        val alert = AreaAlert(
            id = uniqueAlertId,
            finderUid = aliceUid,
            finderCodeId = "TG-ALICE1",
            visibility = "AREA_MEMBERS",
            itemName = "1957 Turquoise Pyrex Butterprint Bowl",
            brand = "Corning Pyrex",
            category = "Ceramics & Glass",
            estimatedPrice = 85.0,
            askingPrice = 65.0,
            isForSale = true,
            rarityScore = 88.0,
            venueType = AlertVenueType.YARD_SALE.wireValue,
            venueName = "Sunrise Hills Yard Sale",
            locationPrivacyMode = LocationPrivacyChoice.EXACT_VENUE.wireValue,
            areaZoneLabel = "Sunrise Hills",
            mapX = 0.42,
            mapY = 0.37,
            preExistingDamageNotes = "Minor surface utensil mark on interior.",
            damageLoggedMillis = System.currentTimeMillis(),
            keywords = listOf("Pyrex", "Butterprint")
        )

        val publishRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.publishAreaAlert(alert)
        }
        assertTrue(publishRes.isSuccess)

        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = CommunityRepository(firestore, auth)
        val emitted = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeAreaAlerts(bobUid).first { list -> list.any { it.id == uniqueAlertId } }
        }
        val found = emitted.first { it.id == uniqueAlertId }
        assertTrue(found.isForSale)
        assertEquals(65.0, found.askingPrice, 0.01)
    }

    @Test
    fun negotiations_fullFlowChatOfferTermsEscrowLockAndOutsiderIsolation() = runBlocking {
        // 1. Alice publishes an area alert
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = CommunityRepository(firestore, auth)
        val alertId = "alt_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val alert = AreaAlert(
            id = alertId,
            finderUid = aliceUid,
            finderCodeId = "TG-ALICE1",
            itemName = "Carhartt J97 Detroit Jacket",
            brand = "Carhartt",
            category = "Vintage Clothing",
            estimatedPrice = 175.0,
            askingPrice = 140.0,
            isForSale = true,
            venueType = AlertVenueType.FLEA_MARKET.wireValue,
            venueName = "Sunday Heritage Flea",
            locationPrivacyMode = LocationPrivacyChoice.ZONE_ONLY.wireValue,
            areaZoneLabel = "Northside",
            preExistingDamageNotes = "Faded honey patina on cuffs; brass zip intact.",
            damageLoggedMillis = System.currentTimeMillis()
        )
        withTimeout(DEFAULT_TIMEOUT_MS) { aliceRepo.publishAreaAlert(alert).getOrThrow() }

        // 2. Bob starts negotiation with initial offer + notary/insurance preference
        val bobUid = signInTestUser(BOB_EMAIL)
        val bobRepo = CommunityRepository(firestore, auth)
        val threadId = withTimeout(DEFAULT_TIMEOUT_MS) {
            bobRepo.startOrGetNegotiation(
                alert = alert,
                buyerCodeId = "TG-BOB2",
                initialOfferPrice = 115.0,
                fulfillmentMethod = FulfillmentOption.BLIND_PO_SHIPPING.wireValue,
                insuranceRequested = true,
                localShippingPartner = "ParcelGuard Local Relay",
                notaryRequested = true,
                localNotaryPartner = "Alder Street Local Notary Guild"
            ).getOrThrow()
        }

        val bobMessages = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeMessages(threadId, bobUid).first { it.isNotEmpty() }
        }
        assertEquals(1, bobMessages.size)
        assertEquals("OFFER", bobMessages.first().type)

        // 3. Alice counter-offers & acknowledges damage notes
        signInTestUser(ALICE_EMAIL)
        val threadSnapshot = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeNegotiation(threadId, aliceUid).first { it != null }
        }!!
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.sendOfferOrCounter(threadSnapshot, "TG-ALICE1", 125.0, "Meet in the middle + notary included").getOrThrow()
        }
        val updatedAfterCounter = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeNegotiation(threadId, aliceUid).first { it?.currentOfferPrice == 125.0 }
        }!!
        withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.updateNegotiationTerms(
                thread = updatedAfterCounter,
                actorCodeId = "TG-ALICE1",
                fulfillmentMethod = FulfillmentOption.BLIND_PO_SHIPPING.wireValue,
                insuranceRequested = true,
                localShippingPartner = "ParcelGuard Local Relay",
                notaryRequested = true,
                localNotaryPartner = "Alder Street Local Notary Guild",
                acknowledgeDamage = true
            ).getOrThrow()
        }

        // 4. Bob accepts deal & promotes to IN_ESCROW (terminal state lock)
        signInTestUser(BOB_EMAIL)
        val threadForAccept = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeNegotiation(threadId, bobUid).first { it != null && it.damageAcknowledgedBySeller }
        }!!
        withTimeout(DEFAULT_TIMEOUT_MS) {
            bobRepo.acceptNegotiationOffer(threadForAccept, "TG-BOB2").getOrThrow()
        }
        val agreedThread = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeNegotiation(threadId, bobUid).first { it?.status == "AGREED" }
        }!!
        assertEquals(125.0, agreedThread.agreedPrice, 0.01)

        withTimeout(DEFAULT_TIMEOUT_MS) {
            bobRepo.markNegotiationInEscrow(agreedThread).getOrThrow()
        }
        val escrowedThread = withTimeout(FLOW_TIMEOUT_MS) {
            bobRepo.observeNegotiation(threadId, bobUid).first { it?.status == "IN_ESCROW" }
        }!!

        // Verify post-IN_ESCROW chat message is rejected by terminal lock
        val blockedMsg = withTimeout(DEFAULT_TIMEOUT_MS) {
            bobRepo.sendChatMessage(escrowedThread, "TG-BOB2", "Late change?")
        }
        assertTrue(blockedMsg.isFailure)

        // 5. Charlie (outsider) cannot read thread doc or unfiltered messages; Charlie-scoped query returns 0 docs
        val charlieUid = signInTestUser(CHARLIE_EMAIL)
        val charlieRepo = CommunityRepository(firestore, auth)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                charlieRepo.observeNegotiation(threadId, charlieUid).first()
            }
            fail("Expected outsider access to negotiation thread to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val firestoreError = checkNotNull(e.unwrapFirestoreException()) {
                "Expected FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreError.code)
        }

        val charlieScopedMessages = withTimeout(FLOW_TIMEOUT_MS) {
            charlieRepo.observeMessages(threadId, charlieUid).first()
        }
        assertTrue(charlieScopedMessages.isEmpty())
    }

    @Test
    fun priceDropAlert_ownerCrudThresholdTriggerAndCrossUserDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceRepo = CommunityRepository(firestore, auth)

        // 1. Store FCM device token
        val tokenRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.upsertFcmDeviceToken("fcm_test_token_alice_001")
        }
        assertTrue(tokenRes.isSuccess)

        // 2. Arm a Price Drop Alert above threshold (monitoring)
        val created = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.createPriceDropAlert(
                itemName = "1993 Nirvana In Utero Tee",
                brand = "Giant",
                category = "Vintage Clothing",
                baselineMarketValue = 280.0,
                targetThresholdPrice = 220.0,
                fcmToken = "fcm_test_token_alice_001"
            ).getOrThrow()
        }
        assertEquals("MONITORING", created.status)
        assertEquals(false, created.triggered)

        // 3. Valuation drops below threshold -> update status to THRESHOLD_HIT
        val updRes = withTimeout(DEFAULT_TIMEOUT_MS) {
            aliceRepo.updatePriceDropAlert(
                alertId = created.id,
                currentMarketValue = 205.0,
                targetThresholdPrice = 220.0,
                enabled = true,
                triggered = true,
                triggeredCount = 1,
                status = "THRESHOLD_HIT",
                fcmToken = "fcm_test_token_alice_001",
                fcmTopic = created.fcmTopic
            )
        }
        assertTrue(updRes.isSuccess)

        val observed = withTimeout(FLOW_TIMEOUT_MS) {
            aliceRepo.observeMyPriceDropAlerts(aliceUid).first { list ->
                list.any { it.id == created.id && it.triggered && it.status == "THRESHOLD_HIT" }
            }
        }
        val hitAlert = observed.first { it.id == created.id }
        assertEquals(205.0, hitAlert.currentMarketValue, 0.01)
        assertEquals(1, hitAlert.triggeredCount)

        // 4. Cross-user Bob denied
        signInTestUser(BOB_EMAIL)
        val bobRepo = CommunityRepository(firestore, auth)
        try {
            withTimeout(FLOW_TIMEOUT_MS) {
                bobRepo.observeMyPriceDropAlerts(aliceUid).first()
            }
            fail("Expected cross-user price drop alert read to fail with PERMISSION_DENIED")
        } catch (e: Exception) {
            val firestoreError = checkNotNull(e.unwrapFirestoreException()) {
                "Expected FirebaseFirestoreException, got $e"
            }
            assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, firestoreError.code)
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice_tg@test.com"
        const val BOB_EMAIL = "bob_tg@test.com"
        const val CHARLIE_EMAIL = "charlie_tg@test.com"
        const val DEFAULT_TIMEOUT_MS = 6000L
        const val FLOW_TIMEOUT_MS = 4000L
    }
}
