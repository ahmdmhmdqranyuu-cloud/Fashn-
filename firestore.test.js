const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SUPER_ADMIN_UID = "super_admin_1";
const HERBS_MGR_UID = "herbs_mgr_2";
const CUSTOMER_UID = "customer_3";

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

async function seedAdmins() {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("admins").doc(SUPER_ADMIN_UID).set({
      displayName: "المدير العام",
      role: "SUPER_ADMIN",
      assignedCategories: ["PHARMACY", "FOOD", "CLOTHES", "MOBILE_ACCESSORIES", "HOME_APPLIANCES", "PERFUMES", "DETERGENTS", "COSMETICS", "HERBS_SPICES", "TRANSPORT"],
      canManageDiscounts: true,
      canManageSubcategories: true,
      canManageOrders: true,
      active: true,
      createdAt: past,
      updatedAt: past,
    });
    await db.collection("admins").doc(HERBS_MGR_UID).set({
      displayName: "مدير العطارة",
      role: "CATEGORY_MANAGER",
      assignedCategories: ["HERBS_SPICES"],
      canManageDiscounts: false,
      canManageSubcategories: true,
      canManageOrders: false,
      active: true,
      createdAt: past,
      updatedAt: past,
    });
  });
}

test("Unauthenticated user cannot read admins/users or write catalog/settings", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertSucceeds(unauth.collection("catalogProducts").get());
  await assertSucceeds(unauth.collection("catalogSubcategories").get());
  await assertSucceeds(unauth.collection("discountBanners").get());
  await assertSucceeds(unauth.collection("transportServices").get());
  await assertSucceeds(unauth.collection("storeSettings").doc("whatsapp").get());
  await assertSucceeds(unauth.collection("storeSettings").doc("telegram").get());
  await assertFails(unauth.collection("admins").doc(SUPER_ADMIN_UID).get());
  await assertFails(unauth.collection("admins").get());
  await assertFails(
    unauth.collection("storeSettings").doc("whatsapp").set({
      defaultNumber: "201554867720",
      updatedBy: "anon",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauth.collection("catalogProducts").doc("p_unauth").set({
      categoryId: "CLOTHES",
      title: "Bad",
      merchant: "Bad",
      price: 100,
      stockQty: 5,
      artType: "CLOTHES_TSHIRT",
      variants: ["M"],
      colors: [],
      featuredOffer: false,
      bestSeller: false,
      rating: 4.5,
      reviewCount: 1,
      requiresPrescription: false,
      visible: true,
      updatedBy: "anon",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Customer cannot self-escalate to admin or mutate shared catalog", async () => {
  await seedAdmins();
  const past = new Date(Date.now() - 2000);
  const customer = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  await assertFails(
    customer.collection("admins").doc(CUSTOMER_UID).set({
      displayName: "Fake Admin",
      role: "SUPER_ADMIN",
      assignedCategories: ["CLOTHES"],
      canManageDiscounts: true,
      canManageSubcategories: true,
      canManageOrders: true,
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Customer can read shared catalog when signed in
  await assertSucceeds(customer.collection("catalogProducts").get());

  // Customer cannot write to shared catalog
  await assertFails(
    customer.collection("catalogProducts").doc("p_bad").set({
      categoryId: "CLOTHES",
      title: "Hijack",
      merchant: "Bad",
      price: 100,
      stockQty: 5,
      artType: "CLOTHES_TSHIRT",
      variants: ["M"],
      colors: ["أسود"],
      featuredOffer: false,
      bestSeller: false,
      rating: 5,
      reviewCount: 1,
      requiresPrescription: false,
      visible: true,
      updatedBy: CUSTOMER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Category manager can manage ONLY assigned category and permitted actions", async () => {
  await seedAdmins();
  const past = new Date(Date.now() - 2000);
  const mgr = testEnv.authenticatedContext(HERBS_MGR_UID).firestore();

  // Allowed: HERBS_SPICES product
  await assertSucceeds(
    mgr.collection("catalogProducts").doc("hb_new").set({
      categoryId: "HERBS_SPICES",
      subcategoryId: "sub_hb_spices",
      title: "كمون بلدي طازج",
      subtitle: "250 جم",
      description: "كمون مصري مطحون طازج",
      merchant: "عطارة الفشن",
      price: 65,
      oldPrice: 80,
      stockQty: 20,
      artType: "HERBS_SPICES_JAR",
      variants: ["250 جم"],
      colors: [],
      featuredOffer: true,
      bestSeller: false,
      rating: 4.9,
      reviewCount: 2,
      requiresPrescription: false,
      visible: true,
      updatedBy: HERBS_MGR_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Denied: CLOTHES product (outside assignedCategories)
  await assertFails(
    mgr.collection("catalogProducts").doc("cl_bad").set({
      categoryId: "CLOTHES",
      title: "قميص غير مصرح",
      merchant: "Test",
      price: 200,
      stockQty: 5,
      artType: "CLOTHES_TSHIRT",
      variants: ["L"],
      colors: ["أسود"],
      featuredOffer: false,
      bestSeller: false,
      rating: 4.5,
      reviewCount: 1,
      requiresPrescription: false,
      visible: true,
      updatedBy: HERBS_MGR_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Allowed: HERBS_SPICES subcategory (canManageSubcategories == true)
  await assertSucceeds(
    mgr.collection("catalogSubcategories").doc("sub_hb_new").set({
      categoryId: "HERBS_SPICES",
      title: "توابل فاخرة",
      sortOrder: 10,
      updatedBy: HERBS_MGR_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Denied: discountBanner (canManageDiscounts == false)
  await assertFails(
    mgr.collection("discountBanners").doc("bn_hb_bad").set({
      categoryId: "HERBS_SPICES",
      title: "بنر غير مصرح",
      description: "",
      configuredDiscountPercent: 20,
      colorPreset: "amber",
      startDateMillis: Date.now() - 1000,
      endDateMillis: Date.now() + 86400000,
      enabled: true,
      showInMainBanner: true,
      sortOrder: 1,
      updatedBy: HERBS_MGR_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Denied: TRANSPORT service (not assigned TRANSPORT)
  await assertFails(
    mgr.collection("transportServices").doc("tr_bad").set({
      subcategoryId: "sub_tr_local",
      providerName: "Unauthorized Driver",
      vehicleType: "تاكسي",
      route: "A - B",
      phone: "+201554867720",
      tripPrice: 30,
      available: true,
      updatedBy: HERBS_MGR_UID,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Super admin can manage transport services, discount banners, admins, and all 10 categories", async () => {
  await seedAdmins();
  const past = new Date(Date.now() - 2000);
  const superDb = testEnv.authenticatedContext(SUPER_ADMIN_UID).firestore();

  await assertSucceeds(
    superDb.collection("transportServices").doc("tr_ok").set({
      subcategoryId: "sub_tr_local",
      providerName: "خط الفشن السريع",
      vehicleType: "ميكروباص",
      route: "ميدان المحطة - المستشفى",
      phone: "+201554867720",
      tripPrice: 15,
      scheduleNote: "كل 10 دقائق",
      available: true,
      updatedBy: SUPER_ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    superDb.collection("discountBanners").doc("bn_ok").set({
      categoryId: "HERBS_SPICES",
      title: "خصومات العطارة",
      description: "توابل طازجة",
      configuredDiscountPercent: 25,
      colorPreset: "amber",
      startDateMillis: Date.now() - 1000,
      endDateMillis: Date.now() + 86400000,
      enabled: true,
      showInMainBanner: true,
      sortOrder: 0,
      updatedBy: SUPER_ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(superDb.collection("admins").get());
  await assertSucceeds(
    superDb.collection("admins").doc("mgr_new").set({
      displayName: "مدير الملابس",
      email: "clothes@example.com",
      role: "CATEGORY_MANAGER",
      assignedCategories: ["CLOTHES"],
      canManageDiscounts: true,
      canManageSubcategories: true,
      canManageOrders: true,
      active: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject invalid future timestamp
  await assertFails(
    superDb.collection("catalogSubcategories").doc("sub_future").set({
      categoryId: "CLOTHES",
      title: "Future",
      sortOrder: 1,
      updatedBy: SUPER_ADMIN_UID,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Approved verified super admin email has full access and rejects unverified or other emails", async () => {
  const past = new Date(Date.now() - 2000);
  const approvedDb = testEnv.authenticatedContext("owner_google_uid", {
    email: "ahmdmhmdqranyu@gmail.com",
    email_verified: true,
  }).firestore();

  const unverifiedDb = testEnv.authenticatedContext("unverified_uid", {
    email: "ahmdmhmdqranyu@gmail.com",
    email_verified: false,
  }).firestore();

  const otherDb = testEnv.authenticatedContext("other_uid", {
    email: "someoneelse@gmail.com",
    email_verified: true,
  }).firestore();

  // Approved verified email can write WhatsApp settings & product with imageUrl + whatsappNumber
  await assertSucceeds(
    approvedDb.collection("storeSettings").doc("whatsapp").set({
      defaultNumber: "201554867720",
      updatedBy: "owner_google_uid",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    approvedDb.collection("catalogProducts").doc("prod_cloud_img").set({
      categoryId: "CLOTHES",
      title: "قميص كلاسيك",
      merchant: "متجر الفشن",
      price: 350,
      stockQty: 12,
      artType: "CLOTHES_TSHIRT",
      variants: ["L"],
      colors: ["أبيض"],
      featuredOffer: false,
      bestSeller: true,
      rating: 4.9,
      reviewCount: 4,
      requiresPrescription: false,
      visible: true,
      imageUrl: "https://alfashn-telegram-proxy.example.workers.dev/image/AgACAgIAAxkBAAIB_test_file_id_1234",
      telegramFileId: "AgACAgIAAxkBAAIB_test_file_id_1234",
      whatsappNumber: "201012345678",
      updatedBy: "owner_google_uid",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Approved super admin can configure Telegram proxy URL; unauthenticated can read it
  await assertSucceeds(
    approvedDb.collection("storeSettings").doc("telegram").set({
      proxyUrl: "https://alfashn-telegram-proxy.example.workers.dev",
      updatedBy: "owner_google_uid",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    testEnv.unauthenticatedContext().firestore().collection("storeSettings").doc("telegram").get()
  );
  await assertFails(
    approvedDb.collection("storeSettings").doc("telegram").set({
      proxyUrl: "http://insecure.example.com",
      updatedBy: "owner_google_uid",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject non-https imageUrl
  await assertFails(
    approvedDb.collection("catalogProducts").doc("prod_bad_img").set({
      categoryId: "CLOTHES",
      title: "Bad Image",
      merchant: "متجر الفشن",
      price: 100,
      stockQty: 1,
      artType: "CLOTHES_TSHIRT",
      variants: ["L"],
      colors: [],
      featuredOffer: false,
      bestSeller: false,
      rating: 4.5,
      reviewCount: 1,
      requiresPrescription: false,
      visible: true,
      imageUrl: "/data/user/0/local.jpg",
      updatedBy: "owner_google_uid",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Unverified email and different email are strictly denied
  await assertFails(
    unverifiedDb.collection("storeSettings").doc("whatsapp").set({
      defaultNumber: "201099999999",
      updatedBy: "unverified_uid",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    otherDb.collection("storeSettings").doc("whatsapp").set({
      defaultNumber: "201088888888",
      updatedBy: "other_uid",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(otherDb.collection("storeSettings").doc("telegram").set({
    proxyUrl: "https://evil.example.workers.dev",
    updatedBy: "other_uid",
    createdAt: past,
    updatedAt: past,
  }));
  await assertFails(otherDb.collection("admins").get());
});

