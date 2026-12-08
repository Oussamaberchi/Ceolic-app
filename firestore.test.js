const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_dz_101";
const BOB_UID = "bob_dz_202";
const CHARLIE_UID = "charlie_dz_303";
const DINA_UID = "dina_dz_404";
const EMAD_UID = "emad_dz_505";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function buildProfilePayload(uid, referralCode = "DZ-ALICE1") {
  const ts = pastDate();
  return {
    userId: uid,
    displayName: "أمينة بن علي",
    wilayaCode: 16,
    wilayaName: "الجزائر",
    roleTag: "parent",
    referralCode,
    invitedCount: 0,
    verifiedShopsCount: 0,
    adFreeUntilMillis: 0,
    blockedUserIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildShopPayload(creatorUid) {
  const ts = pastDate();
  return {
    name: "مخبزة النور بدون غلوتين",
    category: "bakery",
    wilayaCode: 16,
    wilayaName: "الجزائر",
    address: "حي حيدرة، الجزائر العاصمة",
    latitude: 36.7435,
    longitude: 3.0355,
    availableItems: "خبز، بيتزا، حلويات تقليدية خالية من الغلوتين",
    status: "pending",
    confirmationsCount: 1,
    createdBy: creatorUid,
    createdByName: "أمينة بن علي",
    visibility: "public",
    createdAt: ts,
    updatedAt: ts,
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

test("Unauthenticated users are blocked from all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("shops").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("products").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("communityPosts").where("visibility", "==", "public").get());
  await assertFails(unauth.collection("shops").doc("shop_1").set(buildShopPayload(ALICE_UID)));
});

test("Users can manage their own profile & private health subcollections, but not others", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(buildProfilePayload(ALICE_UID))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Cross-user PII read/write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" })
  );

  // Reject ghost field & immutable referralCode change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      referralCode: "HACKED99",
      updatedAt: pastDate(1000),
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      wilayaCode: 31,
      wilayaName: "وهران",
      blockedUserIds: [BOB_UID],
      updatedAt: pastDate(1000),
    })
  );

  // Weight logs subcollection
  const weightPayload = {
    weightKg: 58.5,
    note: "تحسن مستمر",
    loggedDateMillis: Date.now(),
    createdAt: pastDate(),
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weightLogs").doc("w1").set(weightPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("weightLogs").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("weightLogs").get()
  );

  // Vitamins subcollection
  const vitPayload = {
    nameAr: "فيتامين د (Vitamin D)",
    dosage: "1000 وحدة دولية",
    frequency: "daily",
    takenToday: false,
    reminderEnabled: true,
    reminderHour: 9,
    lastTakenDateKey: "",
    createdAt: pastDate(),
    updatedAt: pastDate(),
  };
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vitamins").doc("vit_d").set(vitPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vitamins").doc("vit_d").update({
      takenToday: true,
      lastTakenDateKey: "2026-12-08",
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("vitamins").doc("vit_d").get()
  );
});

test("Shops enforce 5-confirmation verification engine and reject state shortcutting", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const dinaDb = testEnv.authenticatedContext(DINA_UID).firestore();
  const emadDb = testEnv.authenticatedContext(EMAD_UID).firestore();

  // State shortcutting: cannot create directly as verified
  await assertFails(
    aliceDb.collection("shops").doc("shop_bad").set({
      ...buildShopPayload(ALICE_UID),
      status: "verified",
      confirmationsCount: 5,
    })
  );

  // Valid batch creation by Alice (count=1, status=pending + creator confirmation doc)
  const createBatch = aliceDb.batch();
  const shopRef = aliceDb.collection("shops").doc("shop_algiers_1");
  createBatch.set(shopRef, buildShopPayload(ALICE_UID));
  createBatch.set(shopRef.collection("confirmations").doc(ALICE_UID), {
    userId: ALICE_UID,
    shopId: "shop_algiers_1",
    createdAt: pastDate(),
  });
  await assertSucceeds(createBatch.commit());

  // Unfiltered list rejected; visibility=='public' query succeeds
  await assertFails(bobDb.collection("shops").get());
  await assertSucceeds(bobDb.collection("shops").where("visibility", "==", "public").get());

  // Alice cannot double-confirm her own shop
  const doubleBatch = aliceDb.batch();
  doubleBatch.set(shopRef.collection("confirmations").doc(ALICE_UID), {
    userId: ALICE_UID,
    shopId: "shop_algiers_1",
    createdAt: pastDate(1000),
  });
  doubleBatch.update(shopRef, {
    confirmationsCount: 2,
    status: "pending",
    updatedAt: pastDate(1000),
  });
  await assertFails(doubleBatch.commit());

  // Helper to confirm shop by a distinct user
  async function confirmAs(db, uid, nextCount, expectedStatus) {
    const ref = db.collection("shops").doc("shop_algiers_1");
    const batch = db.batch();
    batch.set(ref.collection("confirmations").doc(uid), {
      userId: uid,
      shopId: "shop_algiers_1",
      createdAt: pastDate(1000),
    });
    batch.update(ref, {
      confirmationsCount: nextCount,
      status: expectedStatus,
      updatedAt: pastDate(1000),
    });
    return batch.commit();
  }

  // Bob cannot jump to verified at count 2
  await assertFails(confirmAs(bobDb, BOB_UID, 2, "verified"));

  // Confirmations 2, 3, 4 remain pending
  await assertSucceeds(confirmAs(bobDb, BOB_UID, 2, "pending"));
  await assertSucceeds(confirmAs(charlieDb, CHARLIE_UID, 3, "pending"));
  await assertSucceeds(confirmAs(dinaDb, DINA_UID, 4, "pending"));

  // 5th confirmation MUST transition status to verified
  await assertFails(confirmAs(emadDb, EMAD_UID, 5, "pending"));
  await assertSucceeds(confirmAs(emadDb, EMAD_UID, 5, "verified"));
});

test("Products, Community Posts, Atomic Likes, Comments, Reports, and Referrals enforce security rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate();

  // Product suggestion
  await assertSucceeds(
    aliceDb.collection("products").doc("prod_1").set({
      nameAr: "كوكا كولا عادي",
      brand: "Coca-Cola Algeria",
      category: "sodas",
      safetyStatus: "safe",
      verificationStatus: "suggested",
      lastVerifiedDate: "2026-12-08",
      notesAr: "خالٍ من الغلوتين حسب الملصق الرسمي",
      submittedBy: ALICE_UID,
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(bobDb.collection("products").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("products").get());

  // Community post + atomic like + comment
  const postRefAlice = aliceDb.collection("communityPosts").doc("post_1");
  await assertSucceeds(
    postRefAlice.set({
      authorId: ALICE_UID,
      authorName: "أمينة بن علي",
      authorWilaya: "الجزائر",
      authorBadge: "verified_contributor",
      category: "recipe",
      title: "وصفة كسرة بدون غلوتين ناجحة",
      body: "استعملت دقيق الذرة والأرز مع ملعقة صغيرة زيت زيتون والنتيجة رائعة.",
      likesCount: 0,
      commentsCount: 0,
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Bob likes Alice's post atomically
  const postRefBob = bobDb.collection("communityPosts").doc("post_1");
  const likeBatch = bobDb.batch();
  likeBatch.set(postRefBob.collection("likes").doc(BOB_UID), {
    userId: BOB_UID,
    createdAt: pastDate(1000),
  });
  likeBatch.update(postRefBob, {
    likesCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(likeBatch.commit());

  // Bob comments on Alice's post
  const commentBatch = bobDb.batch();
  commentBatch.set(postRefBob.collection("comments").doc("c_1"), {
    postId: "post_1",
    authorId: BOB_UID,
    authorName: "كريم",
    authorBadge: "none",
    body: "بارك الله فيك على الوصفة!",
    visibility: "public",
    createdAt: pastDate(1000),
  });
  commentBatch.update(postRefBob, {
    commentsCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(commentBatch.commit());

  // Bob submits a moderation report
  await assertSucceeds(
    bobDb.collection("reports").doc("rep_1").set({
      reporterId: BOB_UID,
      targetType: "post",
      targetId: "post_1",
      targetAuthorId: ALICE_UID,
      reason: "معلومات طبية غير دقيقة",
      details: "يرجى المراجعة",
      status: "open",
      createdAt: pastDate(1000),
    })
  );
  await assertFails(aliceDb.collection("reports").doc("rep_1").get());

  // Referral creation by Alice & redemption by Bob
  await assertSucceeds(
    aliceDb.collection("referrals").doc("DZ-ALICE1").set({
      inviterId: ALICE_UID,
      inviterDisplayName: "أمينة بن علي",
      referralCode: "DZ-ALICE1",
      redeemedCount: 0,
      visibility: "public",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice cannot self-redeem
  const selfRedeem = aliceDb.batch();
  selfRedeem.set(aliceDb.collection("referrals").doc("DZ-ALICE1").collection("redemptions").doc(ALICE_UID), {
    redeemerId: ALICE_UID,
    referralCode: "DZ-ALICE1",
    createdAt: pastDate(1000),
  });
  selfRedeem.update(aliceDb.collection("referrals").doc("DZ-ALICE1"), {
    redeemedCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertFails(selfRedeem.commit());

  // Bob redeems Alice's referral atomically
  const bobRedeem = bobDb.batch();
  bobRedeem.set(bobDb.collection("referrals").doc("DZ-ALICE1").collection("redemptions").doc(BOB_UID), {
    redeemerId: BOB_UID,
    referralCode: "DZ-ALICE1",
    createdAt: pastDate(1000),
  });
  bobRedeem.update(bobDb.collection("referrals").doc("DZ-ALICE1"), {
    redeemedCount: 1,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(bobRedeem.commit());
});
