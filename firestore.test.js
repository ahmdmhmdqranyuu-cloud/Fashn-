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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function sampleProduct(userId, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId,
    categoryId: "CLOTHES",
    title: "جاكيت جينز كاجوال",
    subtitle: "خامة ممتازة",
    description: "جاكيت مناسب لفصلي الخريف والشتاء",
    merchant: "بوتيك ستايل - الفشن",
    price: 590,
    oldPrice: 720,
    stockQty: 15,
    artType: "CLOTHES_JEANS",
    variants: ["M", "L", "XL"],
    colors: ["كحلي", "أسود"],
    featuredOffer: true,
    bestSeller: false,
    rating: 4.8,
    reviewCount: 12,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function sampleOrder(userId, overrides = {}) {
  const now = new Date(Date.now() - 5000);
  return {
    userId,
    orderNumber: "FSN-1234",
    customerName: "أحمد محمد",
    customerPhone: "01012345678",
    deliveryAddress: "الفشن - شارع الجيش",
    paymentMethod: "الدفع عند الاستلام",
    subtotal: 490,
    discountAmount: 49,
    deliveryFee: 25,
    totalAmount: 466,
    itemCount: 2,
    itemsSummary: "تيشيرت قطن ×2",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("products").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("favorites").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Cross-user access is strictly denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).collection("products").doc("prod_1").set(sampleProduct(BOB_UID));
    await db.collection("users").doc(BOB_UID).collection("orders").doc("ord_1").set(sampleOrder(BOB_UID));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(alice.collection("users").doc(BOB_UID).collection("products").get());
  await assertFails(alice.collection("users").doc(BOB_UID).collection("products").doc("prod_1").update({
    title: "Hacked",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(alice.collection("users").doc(BOB_UID).collection("orders").doc("ord_1").get());
});

test("Owner can manage products with full schema validation and reject ghost/bad fields", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const prodRef = alice.collection("users").doc(ALICE_UID).collection("products").doc("prod_101");

  await assertSucceeds(prodRef.set(sampleProduct(ALICE_UID)));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("products").get());

  // Partial update allowed
  await assertSucceeds(prodRef.update({
    price: 550,
    stockQty: 10,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Immutable createdAt mutation rejected
  await assertFails(prodRef.update({
    createdAt: new Date(Date.now() - 500),
    updatedAt: new Date(Date.now() - 500),
  }));

  // Shadow/ghost field rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("products").doc("prod_bad").set({
      ...sampleProduct(ALICE_UID),
      isAdminVerified: true,
    })
  );

  // @DocumentId 'id' inside payload rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("products").doc("prod_id_bad").set({
      ...sampleProduct(ALICE_UID),
      id: "prod_id_bad",
    })
  );

  // Delete allowed
  await assertSucceeds(prodRef.delete());
});

test("Owner can manage cart items and favorites with schema parity", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);
  const cartRef = alice.collection("users").doc(ALICE_UID).collection("cart").doc("cl_1_M");

  await assertSucceeds(cartRef.set({
    userId: ALICE_UID,
    productId: "cl_1",
    selectedVariant: "M",
    selectedColor: "برتقالي",
    quantity: 2,
    createdAt: now,
    updatedAt: now,
  }));

  await assertSucceeds(cartRef.update({
    quantity: 3,
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Quantity bounds enforced
  await assertFails(cartRef.update({
    quantity: 0,
    updatedAt: new Date(Date.now() - 1000),
  }));

  const favRef = alice.collection("users").doc(ALICE_UID).collection("favorites").doc("cl_1");
  await assertSucceeds(favRef.set({
    userId: ALICE_UID,
    productId: "cl_1",
    createdAt: now,
  }));
  await assertFails(favRef.update({ productId: "cl_2" }));
  await assertSucceeds(favRef.delete());
});

test("Orders enforce terminal status locking and forbid delete", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const orderRef = alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_100");

  await assertSucceeds(orderRef.set(sampleOrder(ALICE_UID)));

  // Future timestamp rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("orders").doc("ord_future").set(
      sampleOrder(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Transition to ON_THE_WAY then DELIVERED allowed
  await assertSucceeds(orderRef.update({
    status: "ON_THE_WAY",
    updatedAt: new Date(Date.now() - 1500),
  }));

  await assertSucceeds(orderRef.update({
    status: "DELIVERED",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Subsequent update after terminal state rejected
  await assertFails(orderRef.update({
    status: "PENDING",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Delete forbidden
  await assertFails(orderRef.delete());
});

test("Product reviews allow shared reads by signed-in users and strict author writes", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);
  const reviewRef = alice.collection("productReviews").doc("rev_cl1_alice");

  await assertFails(unauth.collection("productReviews").get());

  await assertSucceeds(reviewRef.set({
    userId: ALICE_UID,
    productId: "cl_1",
    authorName: "أحمد",
    rating: 5,
    comment: "خامة ممتازة جداً والتوصيل سريع",
    createdAt: now,
    updatedAt: now,
  }));

  // Out-of-range rating rejected
  await assertFails(
    alice.collection("productReviews").doc("rev_bad").set({
      userId: ALICE_UID,
      productId: "cl_1",
      authorName: "أحمد",
      rating: 6,
      comment: "سيئ",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can read but cannot edit or delete Alice's review
  await assertSucceeds(bob.collection("productReviews").get());
  await assertFails(bob.collection("productReviews").doc("rev_cl1_alice").update({
    rating: 1,
    comment: "تلاعب",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bob.collection("productReviews").doc("rev_cl1_alice").delete());

  // Alice can update her own review but cannot change productId or createdAt
  await assertSucceeds(reviewRef.update({
    rating: 4,
    comment: "جيد جداً بعد الاستخدام",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(reviewRef.update({
    productId: "cl_2",
    updatedAt: new Date(Date.now() - 500),
  }));

  // Alice can delete her own review
  await assertSucceeds(reviewRef.delete());
});

test("Notifications and Loyalty collections enforce ownership, schema, and ledger immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 4000);

  // Notifications
  const notifRef = alice.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1");
  await assertSucceeds(notifRef.set({
    userId: ALICE_UID,
    type: "ORDER",
    title: "تحديث حالة الطلب",
    body: "طلبك أصبح في الطريق إليك",
    orderNumber: "FSN-9999",
    read: false,
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(notifRef.update({ read: true, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(notifRef.update({ type: "OFFER", updatedAt: new Date(Date.now() - 500) }));
  await assertSucceeds(notifRef.delete());

  // Loyalty summary (only 'summary' doc allowed)
  const summaryRef = alice.collection("users").doc(ALICE_UID).collection("loyalty").doc("summary");
  await assertFails(alice.collection("users").doc(ALICE_UID).collection("loyalty").doc("other").set({
    userId: ALICE_UID,
    balance: 100,
    totalEarned: 100,
    totalRedeemed: 0,
    createdAt: now,
    updatedAt: now,
  }));
  await assertSucceeds(summaryRef.set({
    userId: ALICE_UID,
    balance: 150,
    totalEarned: 200,
    totalRedeemed: 50,
    createdAt: now,
    updatedAt: now,
  }));
  await assertFails(summaryRef.update({ balance: -5, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(summaryRef.delete());

  // Loyalty transactions (immutable ledger)
  const txRef = alice.collection("users").doc(ALICE_UID).collection("loyaltyTransactions").doc("tx_1");
  await assertSucceeds(txRef.set({
    userId: ALICE_UID,
    type: "EARN",
    points: 50,
    title: "مكافأة طلب #FSN-9999",
    orderNumber: "FSN-9999",
    createdAt: now,
  }));
  await assertFails(txRef.update({ points: 9999 }));
  await assertFails(txRef.delete());
});


