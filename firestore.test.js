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
const ADMIN_UID = "admin_naveen_01";
const ADMIN_EMAIL = "shaiksameer1924@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validProductPayload(overrides = {}) {
  const ts = pastDate(10000);
  return {
    name: "iPhone 16 Pro 256GB",
    productType: "NEW_PHONE",
    brand: "Apple",
    category: "Smartphone",
    price: 129900,
    discountPrice: 121900,
    ram: "8 GB",
    storage: "256 GB",
    condition: "Brand New",
    description: "Titanium flagship with A18 Pro chip and ProMotion OLED display.",
    stockCount: 12,
    imageKey: "phone_apple",
    featuredTag: "NEW_ARRIVAL",
    active: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validOfferPayload(overrides = {}) {
  const ts = pastDate(10000);
  return {
    title: "Grand Opening Sale",
    subtitle: "Extra 10% off up to Rs. 3,000 on orders above Rs. 5,000",
    promoCode: "NAVEEN10",
    discountPercent: 10,
    maxDiscountAmount: 3000,
    minOrderAmount: 5000,
    active: true,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validListingPayload(uid, overrides = {}) {
  const ts = pastDate(10000);
  return {
    userId: uid,
    sellerName: "Alice Kumar",
    sellerPhone: "+919876543210",
    brand: "Samsung",
    model: "Galaxy S24 Ultra",
    ram: "12 GB",
    storage: "256 GB",
    condition: "Like New",
    expectedPrice: 78000,
    imeiNumber: "356938035643809",
    description: "Zero scratches, original box and bill available.",
    photoBase64List: [],
    status: "PENDING",
    adminNotes: "",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validOrderPayload(uid, overrides = {}) {
  const ts = pastDate(10000);
  return {
    userId: uid,
    customerName: "Alice Kumar",
    customerPhone: "+919876543210",
    shippingAddress: "42 MG Road, Tech Plaza, Hyderabad 500001",
    items: [
      {
        productId: "prod_iphone_16",
        name: "iPhone 16 Pro 256GB",
        price: 121900,
        quantity: 1,
        productType: "NEW_PHONE",
        imageKey: "phone_apple",
      },
    ],
    itemCount: 1,
    subtotal: 121900,
    discountAmount: 3000,
    promoCode: "NAVEEN10",
    totalAmount: 118900,
    paymentMethod: "UPI",
    paymentStatus: "PAID",
    upiRefId: "UPI432198765432",
    status: "PLACED",
    trackingNote: "Order received by Naveen Mobiles",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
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

// --- 1. UNAUTHENTICATED ACCESS DENIAL ---

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("offers").where("active", "==", true).get());
  await assertFails(unauthDb.collection("second_hand_listings").get());
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("products").doc("p1").set(validProductPayload()));
});

// --- 2. PRODUCTS & OFFERS (ADMIN WRITE, CUSTOMER FILTERED READ) ---

test("Verified admin can manage products; spoofed/unverified email and regular users cannot", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const aliceDb = testEnv
    .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  // Verified admin creates product
  await assertSucceeds(adminDb.collection("products").doc("prod_1").set(validProductPayload()));

  // Email spoofing attack (unverified email matching admin) MUST FAIL
  await assertFails(
    spoofedAdminDb.collection("products").doc("prod_spoof").set(validProductPayload())
  );

  // Regular customer cannot create/update/delete products
  await assertFails(aliceDb.collection("products").doc("prod_2").set(validProductPayload()));
  await assertFails(
    aliceDb.collection("products").doc("prod_1").update({ price: 1, updatedAt: pastDate(1000) })
  );

  // Regular customer MUST query with active == true (unfiltered list fails)
  await assertSucceeds(aliceDb.collection("products").where("active", "==", true).get());
  await assertFails(aliceDb.collection("products").get());

  // Verified admin can list all products (including inactive) and update price/stock
  await assertSucceeds(adminDb.collection("products").get());
  await assertSucceeds(
    adminDb.collection("products").doc("prod_1").update({
      discountPrice: 118900,
      stockCount: 8,
      updatedAt: pastDate(1000),
    })
  );

  // Shadow update with ghost field rejected even for admin
  await assertFails(
    adminDb.collection("products").doc("prod_1").update({
      ghostField: true,
      updatedAt: pastDate(1000),
    })
  );

  // Admin creates offer
  await assertSucceeds(adminDb.collection("offers").doc("offer_1").set(validOfferPayload()));
  await assertSucceeds(aliceDb.collection("offers").where("active", "==", true).get());
  await assertFails(aliceDb.collection("offers").get());
});

// --- 3. SECOND-HAND PHONE LISTINGS & PRIVATE IMEI ISOLATION ---

test("Second-hand listing IMEI is strictly private to owner and admin; admin can approve/reject", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  // Alice creates a valid second-hand listing (status must be PENDING)
  await assertSucceeds(
    aliceDb.collection("second_hand_listings").doc("list_1").set(validListingPayload(ALICE_UID))
  );

  // Alice cannot self-approve on create
  await assertFails(
    aliceDb
      .collection("second_hand_listings")
      .doc("list_cheat")
      .set(validListingPayload(ALICE_UID, { status: "APPROVED" }))
  );

  // Alice cannot create listing under Bob's UID
  await assertFails(
    aliceDb.collection("second_hand_listings").doc("list_spoof").set(validListingPayload(BOB_UID))
  );

  // Bob CANNOT read Alice's listing (IMEI PII protection) or list all listings
  await assertFails(bobDb.collection("second_hand_listings").doc("list_1").get());
  await assertFails(bobDb.collection("second_hand_listings").get());

  // Alice CAN list her own listings with where("userId", "==", ALICE_UID)
  await assertSucceeds(
    aliceDb.collection("second_hand_listings").where("userId", "==", ALICE_UID).get()
  );

  // Admin can list all submissions and approve Alice's listing
  await assertSucceeds(adminDb.collection("second_hand_listings").get());
  await assertSucceeds(
    adminDb.collection("second_hand_listings").doc("list_1").update({
      status: "APPROVED",
      adminNotes: "IMEI verified clean. Approved for store counter.",
      updatedAt: pastDate(1000),
    })
  );

  // Terminal state lock: once APPROVED, Alice cannot modify her listing
  await assertFails(
    aliceDb.collection("second_hand_listings").doc("list_1").update({
      expectedPrice: 99000,
      updatedAt: pastDate(500),
    })
  );
});

// --- 4. ORDERS, PAYMENT & TRACKING ---

test("Orders are strictly isolated to owner and admin with valid status transitions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_1001").set(validOrderPayload(ALICE_UID))
  );

  // Bob cannot read or modify Alice's order
  await assertFails(bobDb.collection("orders").doc("ord_1001").get());
  await assertFails(bobDb.collection("orders").get());

  // Alice queries her own orders
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());

  // Alice cannot forge status to DELIVERED
  await assertFails(
    aliceDb.collection("orders").doc("ord_1001").update({
      status: "DELIVERED",
      trackingNote: "Fake",
      updatedAt: pastDate(1000),
    })
  );

  // Admin updates status and paymentStatus
  await assertSucceeds(
    adminDb.collection("orders").doc("ord_1001").update({
      status: "SHIPPED",
      paymentStatus: "VERIFIED",
      trackingNote: "Dispatched via BlueDart AWB #BD998811",
      updatedAt: pastDate(1000),
    })
  );

  // Once SHIPPED, Alice cannot cancel the order
  await assertFails(
    aliceDb.collection("orders").doc("ord_1001").update({
      status: "CANCELLED",
      trackingNote: "Cancelled by user",
      updatedAt: pastDate(500),
    })
  );
});

// --- 5. USER PROFILE, CART & WISHLIST SUBCOLLECTIONS ---

test("User profile, cart, and wishlist are strictly owner-scoped", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  // Profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Kumar",
      email: "alice@example.com",
      phone: "+919876543210",
      address: "42 MG Road, Hyderabad",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get()); // list users forbidden

  // Cart item create, list, update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").set({
      productId: "prod_1",
      name: "iPhone 16 Pro 256GB",
      brand: "Apple",
      productType: "NEW_PHONE",
      price: 129900,
      discountPrice: 121900,
      quantity: 1,
      imageKey: "phone_apple",
      ram: "8 GB",
      storage: "256 GB",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").update({
      quantity: 2,
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());

  // Wishlist item create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("prod_1").set({
      productId: "prod_1",
      name: "iPhone 16 Pro 256GB",
      brand: "Apple",
      productType: "NEW_PHONE",
      price: 129900,
      discountPrice: 121900,
      imageKey: "phone_apple",
      createdAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
});

// --- 6. FUTURE TIMESTAMP & EXTRA ID FIELD REJECTION ---

test("Rejects future tampered timestamps and redundant id field", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();

  const future = new Date(Date.now() + 60000);
  await assertFails(
    adminDb
      .collection("products")
      .doc("prod_future")
      .set(validProductPayload({ createdAt: future, updatedAt: future }))
  );

  await assertFails(
    adminDb
      .collection("products")
      .doc("prod_id")
      .set(validProductPayload({ id: "prod_id" }))
  );
});
