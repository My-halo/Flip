const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp() {
  return new Date(Date.now() - 2000);
}

function validProfilePayload(uid, code = "TG-1001") {
  return {
    userId: uid,
    memberCodeId: code,
    displayHandle: "RusticCollector",
    locationPrivacyMode: "ZONE_ONLY",
    preferredZone: "Northside Thrift District",
    likes: ["90s Band Tees", "Pyrex"],
    favoriteStores: ["Old Mill Thrift"],
    fleaMarkets: ["Sunday Heritage Flea"],
    learnedAffinities: { "Vintage Clothing": 12 },
    linkedApps: ["ebay:@rustic_vault"],
    alertsEnabled: true,
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
  };
}

function validAlertPayload(uid, visibility = "AREA_MEMBERS") {
  return {
    finderUid: uid,
    finderCodeId: "TG-1001",
    visibility,
    itemName: "1993 Nirvana In Utero Tee",
    brand: "Giant",
    category: "Vintage Clothing",
    estimatedPrice: 280.0,
    askingPrice: 210.0,
    isForSale: true,
    rarityScore: 95,
    venueType: "LOCAL_SHOP",
    venueName: "Old Mill Thrift",
    locationPrivacyMode: "ZONE_ONLY",
    areaZoneLabel: "Northside Thrift District",
    mapX: 0.42,
    mapY: 0.61,
    latitude: 45.52,
    longitude: -122.67,
    preExistingDamageNotes: "Small pinhole near lower hem.",
    damageLoggedMillis: 1731600000000,
    status: "ACTIVE",
    linkedListingUrl: "https://ebay.com/itm/123",
    keywords: ["nirvana", "band tee"],
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
  };
}

function validNegotiationPayload(alertId, sellerUid, buyerUid) {
  return {
    alertId,
    itemTitle: "1993 Nirvana In Utero Tee",
    sellerUid,
    sellerCodeId: "TG-1001",
    buyerUid,
    buyerCodeId: "TG-2002",
    participantUids: [sellerUid, buyerUid],
    askingPrice: 210.0,
    currentOfferPrice: 185.0,
    lastOfferByUid: buyerUid,
    agreedPrice: 0.0,
    status: "OFFER_PENDING",
    fulfillmentMethod: "BLIND_PO_SHIPPING",
    shippingInsuranceRequested: true,
    localShippingPartner: "ParcelGuard Local Relay",
    notaryRequested: true,
    localNotaryPartner: "Alder Street Mobile Notary",
    preExistingDamageNotes: "Small pinhole near lower hem.",
    damageAcknowledgedByBuyer: true,
    damageAcknowledgedBySeller: false,
    lastMessagePreview: "Offered $185 with blind P.O. shipping",
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("member_profiles").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("area_alerts").where("visibility", "==", "AREA_MEMBERS").get());
  await assertFails(unauthDb.collection("negotiations").where("participantUids", "array-contains", ALICE_UID).get());
});

test("MemberProfile: owner can create & update; cross-user & ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("member_profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("member_profiles").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("member_profiles").doc(ALICE_UID).update({ preferredZone: "Hacked" }));

  // Owner cannot change memberCodeId or inject ghost field
  await assertFails(
    aliceDb.collection("member_profiles").doc(ALICE_UID).update({
      memberCodeId: "TG-9999",
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(
    aliceDb.collection("member_profiles").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastTimestamp(),
    })
  );

  // Valid owner update passes
  await assertSucceeds(
    aliceDb.collection("member_profiles").doc(ALICE_UID).update({
      preferredZone: "Downtown Antique Row",
      updatedAt: pastTimestamp(),
    })
  );
});

test("Wishlists subcollection: owner CRUD works with tags; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const wRef = aliceDb.collection("member_profiles").doc(ALICE_UID).collection("wishlists").doc("w1");
  await assertSucceeds(
    wRef.set({
      userId: ALICE_UID,
      keyword: "Pyrex",
      tags: ["Pyrex", "Butterprint", "Turquoise"],
      category: "Ceramics & Glass",
      maxPrice: 90.0,
      preferredFulfillment: "ANY",
      notifyEnabled: true,
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    wRef.update({
      tags: ["Pyrex", "Butterprint", "Milk Glass"],
      notifyEnabled: false,
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(aliceDb.collection("member_profiles").doc(ALICE_UID).collection("wishlists").get());
  await assertFails(bobDb.collection("member_profiles").doc(ALICE_UID).collection("wishlists").get());
});

test("AreaAlerts: unfiltered list fails, visibility filter succeeds, private isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("area_alerts").doc("alert_pub").set(validAlertPayload(ALICE_UID, "AREA_MEMBERS")));
  await assertSucceeds(aliceDb.collection("area_alerts").doc("alert_priv").set(validAlertPayload(ALICE_UID, "PRIVATE")));

  // Unfiltered list query MUST fail (rules are not filters)
  await assertFails(bobDb.collection("area_alerts").get());

  // Filtered AREA_MEMBERS query succeeds
  await assertSucceeds(bobDb.collection("area_alerts").where("visibility", "==", "AREA_MEMBERS").get());

  // Bob cannot read Alice's PRIVATE alert or update her public alert
  await assertFails(bobDb.collection("area_alerts").doc("alert_priv").get());
  await assertFails(bobDb.collection("area_alerts").doc("alert_pub").update({ askingPrice: 1.0, updatedAt: pastTimestamp() }));
});

test("Negotiations & Messages: two participants chat, counter-offer, agree, and lock after IN_ESCROW", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();

  await assertSucceeds(aliceDb.collection("area_alerts").doc("alert_1").set(validAlertPayload(ALICE_UID, "AREA_MEMBERS")));

  // Bob initiates negotiation
  await assertSucceeds(
    bobDb.collection("negotiations").doc("neg_1").set(validNegotiationPayload("alert_1", ALICE_UID, BOB_UID))
  );

  // Reading a non-existent negotiation doc (idempotency check) should succeed without Null value error
  await assertSucceeds(bobDb.collection("negotiations").doc("neg_nonexistent_check").get());

  // Outsider Charlie denied get, list, and message creation
  await assertFails(charlieDb.collection("negotiations").doc("neg_1").get());
  await assertFails(charlieDb.collection("negotiations").where("participantUids", "array-contains", BOB_UID).get());
  await assertFails(
    charlieDb.collection("negotiations").doc("neg_1").collection("messages").doc("m0").set({
      negotiationId: "neg_1",
      participantUids: [ALICE_UID, BOB_UID],
      senderUid: CHARLIE_UID,
      senderCodeId: "TG-9999",
      type: "TEXT",
      text: "Intruder message",
      offerAmount: 0,
      createdAt: pastTimestamp(),
    })
  );

  // Bob sends message & seller Alice counters then agrees
  await assertSucceeds(
    bobDb.collection("negotiations").doc("neg_1").collection("messages").doc("m1").set({
      negotiationId: "neg_1",
      participantUids: [ALICE_UID, BOB_UID],
      senderUid: BOB_UID,
      senderCodeId: "TG-2002",
      type: "OFFER",
      text: "Will you do $185 via blind P.O. shipping with notary?",
      offerAmount: 185.0,
      createdAt: pastTimestamp(),
    })
  );

  // Messages are immutable (append-only)
  await assertFails(bobDb.collection("negotiations").doc("neg_1").collection("messages").doc("m1").update({ text: "Tampered" }));

  // Skipping straight to IN_ESCROW before AGREED must fail
  await assertFails(
    aliceDb.collection("negotiations").doc("neg_1").update({
      status: "IN_ESCROW",
      lastMessagePreview: "Skipped",
      updatedAt: pastTimestamp(),
    })
  );

  // Accept offer -> AGREED
  await assertSucceeds(
    aliceDb.collection("negotiations").doc("neg_1").update({
      status: "AGREED",
      agreedPrice: 185.0,
      lastMessagePreview: "Deal agreed at $185",
      updatedAt: pastTimestamp(),
    })
  );

  // Transition AGREED -> IN_ESCROW succeeds, then terminal lock blocks further updates
  await assertSucceeds(
    bobDb.collection("negotiations").doc("neg_1").update({
      status: "IN_ESCROW",
      lastMessagePreview: "Moved to Blind Vault Escrow",
      updatedAt: pastTimestamp(),
    })
  );

  await assertFails(
    bobDb.collection("negotiations").doc("neg_1").update({
      agreedPrice: 5.0,
      status: "AGREED",
      lastMessagePreview: "Revert price",
      updatedAt: pastTimestamp(),
    })
  );
});

test("PriceDropAlerts & FcmTokens: owner CRUD and threshold triggers work; cross-user & ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const tokenRef = aliceDb.collection("member_profiles").doc(ALICE_UID).collection("fcm_tokens").doc("primary");
  await assertSucceeds(
    tokenRef.set({
      userId: ALICE_UID,
      token: "fcm_token_alice_xyz123",
      platform: "android",
      updatedAt: pastTimestamp(),
    })
  );
  await assertSucceeds(
    tokenRef.update({
      token: "fcm_token_alice_refreshed",
      platform: "android",
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(
    bobDb.collection("member_profiles").doc(ALICE_UID).collection("fcm_tokens").doc("primary").get()
  );

  const alertRef = aliceDb.collection("member_profiles").doc(ALICE_UID).collection("price_drop_alerts").doc("pda_1");
  await assertSucceeds(
    alertRef.set({
      userId: ALICE_UID,
      itemName: "1993 Nirvana In Utero Tee",
      brand: "Giant",
      category: "Vintage Clothing",
      baselineMarketValue: 280.0,
      currentMarketValue: 280.0,
      targetThresholdPrice: 220.0,
      fcmToken: "fcm_token_alice_refreshed",
      fcmTopic: `price_drop_${ALICE_UID}`,
      enabled: true,
      triggered: false,
      triggeredCount: 0,
      status: "MONITORING",
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    alertRef.update({
      currentMarketValue: 210.0,
      triggered: true,
      triggeredCount: 1,
      status: "THRESHOLD_HIT",
      updatedAt: pastTimestamp(),
    })
  );

  // Ghost field & ownership tamper must fail
  await assertFails(
    alertRef.update({
      userId: BOB_UID,
      updatedAt: pastTimestamp(),
    })
  );
  await assertFails(
    bobDb.collection("member_profiles").doc(ALICE_UID).collection("price_drop_alerts").get()
  );
});

test("CollectorCollections: owner CRUD with linked pieces & ROI works; cross-user & ghost fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const colRef = aliceDb.collection("member_profiles").doc(ALICE_UID).collection("collections").doc("col_pyrex_1");
  await assertSucceeds(
    colRef.set({
      userId: ALICE_UID,
      collectionName: "Pyrex Butterprint 4-Pc Set",
      category: "Ceramics & Glass",
      eraOrMaker: "Pyrex 1957",
      targetSlotLabels: ["401 Small Bowl", "402 Medium Bowl", "403 Large Bowl", "404 Mixing Bowl"],
      ownedPieces: [
        {
          slotLabel: "401 Small Bowl",
          title: "Pyrex Butterprint 401 Turquoise",
          imageUrl: "",
          sourceType: "SCAN_LOG",
          sourceId: "1",
          estimatedValue: 28.0,
          buyCost: 6.0,
        },
      ],
      estimatedSumOfParts: 28.0,
      estimatedCompleteSetValue: 185.0,
      completionUpliftAmount: 45.0,
      completionUpliftPercent: 32.0,
      projectedRoiPercent: 210.0,
      syncMissingToWishlist: true,
      createdAt: pastTimestamp(),
      updatedAt: pastTimestamp(),
    })
  );

  await assertSucceeds(
    colRef.update({
      estimatedCompleteSetValue: 205.0,
      completionUpliftAmount: 55.0,
      updatedAt: pastTimestamp(),
    })
  );

  // Cross-user read & ghost fields rejected
  await assertFails(bobDb.collection("member_profiles").doc(ALICE_UID).collection("collections").get());
  await assertFails(
    colRef.update({
      isAdminOverride: true,
      updatedAt: pastTimestamp(),
    })
  );
});

test("RefurbishShops: partner signup & active query work; unverified flag enforced and cross-user tampering blocked", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const shopRef = aliceDb.collection("refurbish_shops").doc("shop_alder_1");
  const validShop = {
    ownerUid: ALICE_UID,
    ownerCodeId: "TG-1001",
    shopName: "Alder & Brass Restoration",
    headlinePitch: "Heirloom brass polishing, lamp rewiring, and walnut veneer repair.",
    contactHandle: "alderbrass.example.com",
    craftSpecialties: ["Brass, Silver & Metalwork", "Furniture & Woodwork"],
    serviceZone: "Northside Thrift District",
    startingRateUsd: 45.0,
    turnaroundDays: 5,
    partnerCommissionPercent: 15.0,
    partnerTier: "FEATURED_PARTNER",
    partnerAgreementAccepted: true,
    verifiedPartner: false,
    active: true,
    createdAt: pastTimestamp(),
    updatedAt: pastTimestamp(),
  };

  // Unauthenticated denied
  await assertFails(unauthDb.collection("refurbish_shops").where("active", "==", true).get());

  // Self-verifying on create must fail
  await assertFails(shopRef.set({ ...validShop, verifiedPartner: true }));

  // Valid partner signup succeeds
  await assertSucceeds(shopRef.set(validShop));

  // Unfiltered list fails, active-filtered list succeeds for signed-in Bob
  await assertFails(bobDb.collection("refurbish_shops").get());
  await assertSucceeds(bobDb.collection("refurbish_shops").where("active", "==", true).get());

  // Bob cannot modify or delete Alice's shop listing
  await assertFails(bobDb.collection("refurbish_shops").doc("shop_alder_1").update({ startingRateUsd: 1.0, updatedAt: pastTimestamp() }));
  await assertFails(bobDb.collection("refurbish_shops").doc("shop_alder_1").delete());

  // Alice can update her own rates, but cannot self-verify
  await assertSucceeds(shopRef.update({ startingRateUsd: 50.0, updatedAt: pastTimestamp() }));
  await assertFails(shopRef.update({ verifiedPartner: true, updatedAt: pastTimestamp() }));
});
