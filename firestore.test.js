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
const ADMIN_UID = "admin_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 1000) {
  return new Date(Date.now() - ms);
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

test("Guest visitors can read public catalog only, cannot write catalog, and cannot read or write orders, customer accounts, or admin collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = nowMinus(5000);

  // Guests can browse public non-PII catalog
  await assertSucceeds(unauthDb.collection("products").get());
  await assertSucceeds(unauthDb.collection("collections").get());
  await assertSucceeds(unauthDb.collection("store_config").doc("main").get());

  // Guests can NEVER write to catalog
  await assertFails(
    unauthDb.collection("products").doc("guest_hack").set({
      name: "Tampered Hoodie",
      category: "Hoodies",
      priceInr: 1,
      colors: ["Obsidian"],
      sizes: ["M"],
      stockCount: 10,
      imageUrls: [],
      fallbackKey: "none",
      featured: false,
      newArrival: false,
      popularityScore: 0,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Guests can NEVER read or write customer profiles, carts, orders, or admin collections
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").doc("guest_order").set({ userId: ALICE_UID }));
  await assertFails(unauthDb.collection("admin_audit_logs").get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      createdAt: nowMinus(),
      updatedAt: nowMinus(),
    })
  );
});

test("Authenticated customer isolation: own profile/address/cart/wishlist allowed, other customers and admin collections denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowMinus(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Rao",
      email: "alice@example.com",
      phone: "+919876543210",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Customer cannot inject admin/role field on own profile
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "OWNER",
      updatedAt: nowMinus(500),
    })
  );

  // Customer cannot assign themselves owner record in /admins
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      userId: ALICE_UID,
      email: "alice@example.com",
      role: "OWNER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      label: "Home",
      fullName: "Alice Rao",
      phone: "+919876543210",
      streetAddress: "14 Indiranagar 100ft Rd",
      city: "Bengaluru",
      stateName: "Karnataka",
      pinCode: "560038",
      defaultAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1_M_Obsidian").set({
      userId: ALICE_UID,
      productId: "prod_1",
      productName: "Void Heavyweight Hoodie",
      category: "Hoodies",
      selectedSize: "M",
      selectedColor: "Obsidian",
      unitPriceInr: 3499,
      quantity: 1,
      fallbackKey: "hoodie",
      qikinkSku: "TVL-HOOD-M",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("wishlist").doc("prod_1").set({
      userId: ALICE_UID,
      productId: "prod_1",
      productName: "Void Heavyweight Hoodie",
      priceInr: 3499,
      fallbackKey: "hoodie",
      createdAt: ts,
    })
  );

  // Cross-user and admin collection isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("wishlist").get());
  await assertFails(aliceDb.collection("admin_audit_logs").get());
});

test("Orders prevent fake PAID, fake deliveredAt/trackingNumber, cross-user reads, and allow owner-only cancellation of pending orders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = nowMinus(5000);

  const baseOrder = {
    userId: ALICE_UID,
    orderNumber: "TVL-1001",
    customerName: "Alice Rao",
    customerEmail: "alice@example.com",
    customerPhone: "+919876543210",
    streetAddress: "14 Indiranagar 100ft Rd",
    city: "Bengaluru",
    stateName: "Karnataka",
    pinCode: "560038",
    items: [
      {
        productId: "prod_1",
        productName: "Void Heavyweight Hoodie",
        selectedSize: "M",
        selectedColor: "Obsidian",
        quantity: 1,
        unitPriceInr: 3499,
        fallbackKey: "hoodie",
        qikinkSkuMapping: "TVL-HOOD-M",
        qikinkDesignMapping: "DES-001",
      },
    ],
    subtotalInr: 3499,
    shippingInr: 0,
    taxInr: 419.88,
    discountInr: 0,
    totalInr: 3918.88,
    paymentMethod: "UPI",
    upiApp: "GPAY",
    paymentStatus: "PENDING_VERIFICATION",
    paymentReference: "432198765432",
    fulfillmentStatus: "ORDER_CONFIRMED",
    qikinkSyncStatus: "NOT_SUBMITTED",
    courierName: "",
    trackingNumber: "",
    idempotencyKey: "idem_1001",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(aliceDb.collection("orders").doc("ord_idem_1001").set(baseOrder));

  // Duplicate order submission using the same idempotency document ID is rejected by backend rules
  await assertFails(aliceDb.collection("orders").doc("ord_idem_1001").set(baseOrder));

  // Client cannot fabricate PAID, trackingNumber, or deliveredAt on create
  await assertFails(
    aliceDb.collection("orders").doc("order_fake_paid").set({
      ...baseOrder,
      paymentStatus: "PAID",
      idempotencyKey: "idem_fake",
    })
  );
  await assertFails(
    aliceDb.collection("orders").doc("order_fake_delivered").set({
      ...baseOrder,
      deliveredAt: ts,
      idempotencyKey: "idem_fake_del",
    })
  );
  await assertFails(
    aliceDb.collection("orders").doc("order_fake_track").set({
      ...baseOrder,
      trackingNumber: "BLUEDART-999",
      idempotencyKey: "idem_fake_trk",
    })
  );

  // Client cannot create UPI or CARD order without a valid paymentReference / UTR
  await assertFails(
    aliceDb.collection("orders").doc("order_unpaid_upi").set({
      ...baseOrder,
      paymentReference: "",
      idempotencyKey: "idem_unpaid_upi",
    })
  );
  await assertFails(
    aliceDb.collection("orders").doc("order_unpaid_card").set({
      ...baseOrder,
      paymentMethod: "CARD",
      upiApp: "",
      paymentReference: "",
      idempotencyKey: "idem_unpaid_card",
    })
  );

  // Client cannot self-promote pending order to PAID
  await assertFails(
    aliceDb.collection("orders").doc("ord_idem_1001").update({
      paymentStatus: "PAID",
      updatedAt: nowMinus(500),
    })
  );

  // Client CAN cancel their own pending order
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_idem_1001").update({
      paymentStatus: "CANCELLED",
      fulfillmentStatus: "CANCELLED",
      updatedAt: nowMinus(500),
    })
  );

  // Filtered query succeeds for owner; unfiltered query fails for non-admin; cross-user get fails
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("ord_idem_1001").get());
});

test("Designated Owner setup, RBAC isolation, customer listing, order delivery timestamps, and immutable audit logs", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", { email: "randomguyxd26@gmail.com", email_verified: false }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "randomguyxd26@gmail.com", email_verified: true }).firestore();
  const ts = nowMinus(5000);

  // Spoofed unverified owner email cannot set /admins doc or write products
  await assertFails(
    spoofedAdminDb.collection("admins").doc("spoof_1").set({
      userId: "spoof_1",
      email: "randomguyxd26@gmail.com",
      role: "OWNER",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified designated owner completes initial setup
  await assertSucceeds(
    verifiedAdminDb.collection("admins").doc(ADMIN_UID).set({
      userId: ADMIN_UID,
      email: "randomguyxd26@gmail.com",
      role: "OWNER",
      recoveryHint: "Google account recovery",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Customer creates profile and pending order
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Rao",
      email: "alice@example.com",
      phone: "+919876543210",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("orders").doc("order_live_1").set({
      userId: ALICE_UID,
      orderNumber: "TVL-7777",
      customerName: "Alice Rao",
      customerEmail: "alice@example.com",
      customerPhone: "+919876543210",
      streetAddress: "14 Indiranagar 100ft Rd",
      city: "Bengaluru",
      stateName: "Karnataka",
      pinCode: "560038",
      items: [
        {
          productId: "prod_1",
          productName: "Void Heavyweight Hoodie",
          selectedSize: "M",
          selectedColor: "Obsidian",
          quantity: 1,
          unitPriceInr: 3499,
          fallbackKey: "hoodie",
          qikinkSkuMapping: "TVL-HOOD-M",
          qikinkDesignMapping: "DES-001",
        },
      ],
      subtotalInr: 3499,
      shippingInr: 0,
      taxInr: 419.88,
      discountInr: 0,
      totalInr: 3918.88,
      paymentMethod: "UPI",
      upiApp: "GPAY",
      paymentStatus: "PENDING_VERIFICATION",
      paymentReference: "432198765432",
      fulfillmentStatus: "ORDER_CONFIRMED",
      qikinkSyncStatus: "NOT_SUBMITTED",
      courierName: "",
      trackingNumber: "",
      idempotencyKey: "idem_7777",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified owner can view customers, all orders, and update fulfilment/courier/delivery timestamp
  await assertSucceeds(verifiedAdminDb.collection("users").get());
  await assertSucceeds(verifiedAdminDb.collection("orders").get());
  await assertSucceeds(
    verifiedAdminDb.collection("orders").doc("order_live_1").update({
      paymentStatus: "PAID",
      fulfillmentStatus: "DELIVERED",
      courierName: "Bluedart Air",
      trackingNumber: "BD-98765432",
      deliveredAt: nowMinus(100),
      updatedAt: nowMinus(100),
    })
  );

  // Verified owner can create immutable audit log; customer cannot write/read; nobody can edit/delete log
  await assertFails(
    aliceDb.collection("admin_audit_logs").doc("log_bad").set({
      actorUid: ALICE_UID,
      actorEmail: "alice@example.com",
      action: "TEST",
      targetType: "ORDER",
      targetId: "order_live_1",
      summary: "Attempted log injection",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    verifiedAdminDb.collection("admin_audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: "randomguyxd26@gmail.com",
      action: "ORDER_UPDATED",
      targetType: "ORDER",
      targetId: "order_live_1",
      summary: "Marked TVL-7777 as PAID & DELIVERED via Bluedart Air",
      createdAt: ts,
    })
  );

  await assertFails(
    verifiedAdminDb.collection("admin_audit_logs").doc("log_1").update({
      summary: "Tampered summary",
    })
  );
  await assertFails(verifiedAdminDb.collection("admin_audit_logs").doc("log_1").delete());

  // Product with fitType, sizeMeasurements, and colorImages allowed for owner, denied for customer
  const productPayload = {
    name: "Core 260 GSM Basic Tee",
    category: "Basic T-shirts",
    description: "Pre-shrunk combed cotton.",
    fitType: "Regular Fit",
    fitNote: "True to size.",
    sizeChartSource: "Qikink Official Spec",
    sizeMeasurements: [{ size: "M", chestIn: "40\"", lengthIn: "26.5\"", shoulderIn: "18\"", sleeveIn: "8\"" }],
    priceInr: 1299,
    colors: ["Ivory", "Obsidian"],
    colorImages: { Ivory: ["https://example.com/ivory.jpg"] },
    sizes: ["S", "M", "L", "XL"],
    stockCount: 40,
    imageUrls: [],
    fallbackKey: "basic_tee_ivory",
    featured: false,
    newArrival: true,
    popularityScore: 84,
    active: true,
    createdAt: ts,
    updatedAt: ts,
  };
  await assertFails(aliceDb.collection("products").doc("prod_basic_test").set(productPayload));
  await assertSucceeds(verifiedAdminDb.collection("products").doc("prod_basic_test").set(productPayload));
});
