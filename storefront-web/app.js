import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import {
  getAuth,
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signInWithRedirect,
  signOut
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getFirestore,
  onSnapshot,
  orderBy,
  query,
  serverTimestamp,
  setDoc,
  Timestamp,
  updateDoc,
  where,
  writeBatch
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

// ============================================================================
// FIREBASE CONFIGURATION (Shared live backend with Android app & Admin Panel)
// ============================================================================
const FIREBASE_CONFIG = {
  apiKey: "AIzaSyB4h_wxOQIPrNF9oSP6C0tUB72gXQ9y_1c",
  authDomain: "gen-lang-client-0124116212.firebaseapp.com",
  projectId: "gen-lang-client-0124116212",
  storageBucket: "gen-lang-client-0124116212.firebasestorage.app",
  messagingSenderId: "858013198367",
  appId: "1:858013198367:web:voidlabelstore"
};

const FIRESTORE_DATABASE_ID =
  "ai-studio-android-thevoidl-f914b57e-53ac-4c67-90c9-71488433c757";

const app = initializeApp(FIREBASE_CONFIG);
const auth = getAuth(app);
const db = getFirestore(app, FIRESTORE_DATABASE_ID);

// ============================================================================
// PRODUCT MEDIA & SIZE CHART RESOLVER (Parity with Android ProductCatalogResolver)
// ============================================================================
const LEGACY_DUPLICATED_URLS = new Set([
  "https://lh3.googleusercontent.com/aida/ALJJyrCASipl3ixyuD98bUbIKNUF_hxIEfpD1JtNtTYum10pYZ0arSAATJo1gM3yYymlTchwaEZpU_-JswDf8jkYr98S8vWwAVoZwyR0y4zIiHUnevpMBY5YQbVXXPtplYuIWUi1Am7TldhAucE4-9gVWaJbKK2gBs5Gu61LIhaldHUBKaZ8xK9wvY8kqfiTxKHzQ5JQnyeZxDcOZUWQNuvukR7FvDpsCNM8bRtZHlmj-pLoWMaiHZV_is37akw",
  "https://lh3.googleusercontent.com/aida/ALJJyrAB0IqG1Q0WjnJXIiOZ9VOxmFNAUqZlu39pzs2ypy8nvlnIFAXpP7TshllEdiEwP1fVHXV0wuyWZTSpDoyC6JI3o-6mKWO3zzl1os44Y4RZt0gdZytbFhfVkoni7QwvdBd0L0eq__lBGi49MNflNMMVjzIHyWc57VW1gePu_TNNnNltI3Gt54pcdZvwmYkTmgTTibHIh1o61iSVV1stJVOtv7oKfL8DGEWCKwFBxDTO3xzY4XBt01pF6qb7RUXM"
]);

const STUDIO_ASSET_MAP = {
  hoodie_obsidian: [
    { url: "./assets/img_hoodie_obsidian_1796746515576.jpg", caption: "OBSIDIAN · FRONT VIEW" },
    { url: "./assets/img_hoodie_obsidian_back_1796749930742.jpg", caption: "OBSIDIAN · BACK VIEW" },
    { url: "./assets/img_hoodie_obsidian_detail_1796749932701.jpg", caption: "OBSIDIAN · 520 GSM FABRIC DETAIL" }
  ],
  graphic_tee_obsidian: [
    { url: "./assets/img_graphic_tee_obsidian_front_1796749933336.jpg", caption: "OBSIDIAN · FRONT VIEW" },
    { url: "./assets/img_graphic_tee_obsidian_1796746517149.jpg", caption: "OBSIDIAN · BACK PRINT DETAIL" }
  ],
  oversized_tee_stone: [
    { url: "./assets/img_oversized_tee_stone_1796746517251.jpg", caption: "STONE · STUDIO VIEW" }
  ],
  basic_tee_ivory: [
    { url: "./assets/img_basic_tee_ivory_1796746515669.jpg", caption: "IVORY · STUDIO VIEW" }
  ],
  sweatshirt_charcoal: [
    { url: "./assets/img_void_sweatshirt_charcoal_1796744167405.jpg", caption: "CHARCOAL · STUDIO VIEW" }
  ],
  trouser_obsidian: [
    { url: "./assets/img_trouser_obsidian_1796657968055.jpg", caption: "OBSIDIAN · FULL LENGTH VIEW" },
    { url: "./assets/img_trouser_obsidian_detail_1796749933445.jpg", caption: "OBSIDIAN · PLEAT & DRAPE DETAIL" }
  ],
  overshirt_stone: [
    { url: "./assets/img_overshirt_stone_1796657968746.jpg", caption: "STONE · STUDIO VIEW" }
  ],
  sweater_charcoal: [
    { url: "./assets/img_sweater_charcoal_1796746517202.jpg", caption: "CHARCOAL · STUDIO VIEW" }
  ]
};

const QIKINK_PRESETS = {
  REGULAR_TEE: {
    fitType: "Regular Fit",
    fitNote: "Classic Indian round-neck cut. Take your true size for a clean shoulder line, or size up one for a looser drape.",
    sourceLabel: "Source: Qikink Official Unisex T-shirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "36\"", shoulderIn: "16\"", lengthIn: "25\"" },
      { size: "S", chestIn: "38\"", shoulderIn: "17\"", lengthIn: "26\"", sleeveIn: "7.5\"" },
      { size: "M", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "26.5\"", sleeveIn: "8\"" },
      { size: "L", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "27\"", sleeveIn: "8.5\"" },
      { size: "XL", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "27.5\"", sleeveIn: "9\"" },
      { size: "XXL", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "28\"", sleeveIn: "9.5\"" },
      { size: "3XL", chestIn: "48\"", lengthIn: "28.5\"", sleeveIn: "10\"" }
    ]
  },
  OVERSIZED_TEE: {
    fitType: "Oversized Fit",
    fitNote: "Dropped-shoulder boxy streetwear cut with generous chest width and elongated half-sleeves. Take your true size for the intended oversized silhouette.",
    sourceLabel: "Source: Qikink Official Unisex Oversized T-shirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "27\"" },
      { size: "S", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "28\"" },
      { size: "M", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "29\"" },
      { size: "L", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "30\"" },
      { size: "XL", chestIn: "48\"", shoulderIn: "22\"", lengthIn: "31\"" },
      { size: "XXL", chestIn: "50\"", shoulderIn: "23\"", lengthIn: "32\"" }
    ]
  },
  OVERSIZED_HOODIE: {
    fitType: "Oversized Fit",
    fitNote: "Heavyweight drop-shoulder hoodie cut for a roomy torso and structured hood drape. Shoulder width is integrated into the drop-shoulder pattern.",
    sourceLabel: "Source: Qikink Official Oversized Hoodie Spec (±0.5\" tolerance)",
    rows: [
      { size: "S", chestIn: "40\"", lengthIn: "27\"" },
      { size: "M", chestIn: "42\"", lengthIn: "28\"" },
      { size: "L", chestIn: "44\"", lengthIn: "29\"" },
      { size: "XL", chestIn: "46\"", lengthIn: "30\"" },
      { size: "XXL", chestIn: "48\"", lengthIn: "31\"" },
      { size: "3XL", chestIn: "50\"", lengthIn: "32\"" }
    ]
  },
  UNISEX_SWEATSHIRT: {
    fitType: "Relaxed Fit",
    fitNote: "Structured crewneck fleece sweatshirt with ribbed cuffs and hem. True to size for a relaxed everyday silhouette; size up for a boxier layer.",
    sourceLabel: "Source: Qikink Official Unisex Sweatshirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "38\"", lengthIn: "25\"" },
      { size: "S", chestIn: "40\"", lengthIn: "26\"" },
      { size: "M", chestIn: "42\"", lengthIn: "27\"" },
      { size: "L", chestIn: "44\"", lengthIn: "28\"" },
      { size: "XL", chestIn: "46\"", lengthIn: "29\"" },
      { size: "XXL", chestIn: "48\"", lengthIn: "30\"" },
      { size: "3XL", chestIn: "50\"", lengthIn: "31\"" }
    ]
  },
  JOGGERS_PANTS: {
    fitType: "Relaxed Fit",
    fitNote: "Sized by relaxed garment waist and full outseam length. Drawcord waistband accommodates subtle waist adjustment.",
    sourceLabel: "Source: Qikink Official Unisex Joggers Spec (±0.5\" tolerance)",
    rows: [
      { size: "S", waistIn: "30\"", outseamIn: "38\"" },
      { size: "M", waistIn: "32\"", outseamIn: "38\"" },
      { size: "L", waistIn: "34\"", outseamIn: "40\"" },
      { size: "XL", waistIn: "36\"", outseamIn: "41\"" },
      { size: "XXL", waistIn: "38\"", outseamIn: "42\"" }
    ]
  },
  VARSITY_JACKET: {
    fitType: "Relaxed Layering Fit",
    fitNote: "Cut with room across the chest and sleeves for layering over tees or midweight sweatshirts.",
    sourceLabel: "Source: Qikink Official Varsity Jacket Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "38\"", shoulderIn: "17\"", lengthIn: "25\"", sleeveIn: "21.5\"" },
      { size: "S", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "26\"", sleeveIn: "22.5\"" },
      { size: "M", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "27\"", sleeveIn: "23.5\"" },
      { size: "L", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "28\"", sleeveIn: "24.5\"" },
      { size: "XL", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "29\"", sleeveIn: "25.5\"" },
      { size: "XXL", chestIn: "48\"", shoulderIn: "22\"", lengthIn: "30\"", sleeveIn: "26.5\"" },
      { size: "3XL", chestIn: "50\"", shoulderIn: "23\"", lengthIn: "31\"", sleeveIn: "27.5\"" }
    ]
  }
};

const DEFAULT_CONFIG = {
  announcementText: "AW26 DROP LIVE · BUILT FOR THE UNSEEN · FREE PAN-INDIA SHIPPING",
  announcementActive: true,
  heroHeadline: "BUILT FOR THE UNSEEN.",
  heroSubheadline: "Streetwear without boundaries.",
  storyHeadline: "ENGINEERED IN SILENCE. WORN IN THE VOID.",
  storyBody:
    "THE VOID LABEL crafts architectural Indian streetwear in heavyweight combed cottons and structured brushed fleece. Designed for permanence, movement, and restraint.",
  codEnabled: false,
  merchantUpiId: "",
  merchantPayeeName: "NorthStar Devs",
  cardPaymentLinkUrl: "",
  cardCheckoutEnabled: true,
  shippingFeeInr: 0,
  freeShippingThresholdInr: 0,
  taxRatePercent: 12,
  supportEmailPlaceholder: "concierge@thevoidlabel.in"
};

const DEFAULT_COLLECTIONS = [
  { id: "graphic-t-shirts", name: "Graphic T-shirts", slug: "graphic-t-shirts", description: "Heavyweight printed silhouettes", displayOrder: 1, active: true },
  { id: "oversized-t-shirts", name: "Oversized T-shirts", slug: "oversized-t-shirts", description: "Drop-shoulder boxy jersey cuts", displayOrder: 2, active: true },
  { id: "basic-t-shirts", name: "Basic T-shirts", slug: "basic-t-shirts", description: "Architectural monochrome essentials", displayOrder: 3, active: true },
  { id: "hoodies", name: "Hoodies", slug: "hoodies", description: "520 GSM French terry fleece", displayOrder: 4, active: true },
  { id: "sweatshirts", name: "Sweatshirts", slug: "sweatshirts", description: "Structured pigment-dyed crewnecks", displayOrder: 5, active: true },
  { id: "pants-joggers", name: "Pants & Joggers", slug: "pants-joggers", description: "Wide-leg tailored & utility bottoms", displayOrder: 6, active: true },
  { id: "sweaters", name: "Sweaters", slug: "sweaters", description: "Heavy gauge cotton & wool knits", displayOrder: 7, active: true },
  { id: "jackets", name: "Jackets", slug: "jackets", description: "Outerwear & structured overshirts", displayOrder: 8, active: true }
];

const DEFAULT_PRODUCTS = [
  {
    id: "unseen-heavy-hoodie",
    name: "Unseen Heavyweight Hoodie",
    category: "Hoodies",
    description:
      "Boxy drop-shoulder silhouette cut from 520 GSM organic loop-back French terry with double-lined architectural hood and concealed side-seam pockets.",
    fitType: "Oversized Fit",
    fitNote: QIKINK_PRESETS.OVERSIZED_HOODIE.fitNote,
    sizeChartSource: QIKINK_PRESETS.OVERSIZED_HOODIE.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.OVERSIZED_HOODIE.rows.filter((r) => ["S", "M", "L", "XL"].includes(r.size)),
    priceInr: 1999,
    compareAtPriceInr: 2499,
    colors: ["Obsidian", "Charcoal"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 28,
    imageUrls: [],
    fallbackKey: "hoodie_obsidian",
    featured: true,
    newArrival: true,
    popularityScore: 98,
    qikinkSkuPrefix: "TVL-HD-520",
    qikinkDesignId: "DES-HD-001",
    active: true
  },
  {
    id: "monolith-graphic-tee",
    name: "Monolith Graphic T-shirt",
    category: "Graphic T-shirts",
    description:
      "Structured relaxed-fit tee crafted in crisp 290 GSM dry-hand cotton with tonal puff-ink back typography and dense ribbed collar.",
    fitType: "Relaxed Fit",
    fitNote: "Cut with a relaxed streetwear block and thick ribbed collar so the back architectural puff-ink print drapes cleanly.",
    sizeChartSource: QIKINK_PRESETS.OVERSIZED_TEE.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.OVERSIZED_TEE.rows.filter((r) => ["S", "M", "L", "XL", "XXL"].includes(r.size)),
    priceInr: 999,
    compareAtPriceInr: null,
    colors: ["Obsidian", "Ivory"],
    sizes: ["S", "M", "L", "XL", "XXL"],
    stockCount: 45,
    imageUrls: [],
    fallbackKey: "graphic_tee_obsidian",
    featured: true,
    newArrival: true,
    popularityScore: 94,
    qikinkSkuPrefix: "TVL-GT-290",
    qikinkDesignId: "DES-GT-002",
    active: true
  },
  {
    id: "void-oversized-drop-tee",
    name: "Void Boxy Oversized Tee",
    category: "Oversized T-shirts",
    description: "Ultra-wide architectural block tee with elongated half-sleeves and raw minimal chest seam tab.",
    fitType: "Oversized Fit",
    fitNote: QIKINK_PRESETS.OVERSIZED_TEE.fitNote,
    sizeChartSource: QIKINK_PRESETS.OVERSIZED_TEE.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.OVERSIZED_TEE.rows.filter((r) => ["S", "M", "L", "XL"].includes(r.size)),
    priceInr: 899,
    compareAtPriceInr: 1199,
    colors: ["Stone", "Obsidian", "Charcoal"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 36,
    imageUrls: [],
    fallbackKey: "oversized_tee_stone",
    featured: false,
    newArrival: true,
    popularityScore: 88,
    qikinkSkuPrefix: "TVL-OT-280",
    qikinkDesignId: "DES-OT-003",
    active: true
  },
  {
    id: "core-heavy-basic-tee",
    name: "Core 260 GSM Basic Tee",
    category: "Basic T-shirts",
    description: "Everyday architectural staple in pre-shrunk ring-spun combed cotton with reinforced shoulder tape.",
    fitType: "Regular Fit",
    fitNote: QIKINK_PRESETS.REGULAR_TEE.fitNote,
    sizeChartSource: QIKINK_PRESETS.REGULAR_TEE.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.REGULAR_TEE.rows.filter((r) => ["S", "M", "L", "XL"].includes(r.size)),
    priceInr: 699,
    compareAtPriceInr: null,
    colors: ["Ivory", "Obsidian", "Charcoal"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 60,
    imageUrls: [],
    fallbackKey: "basic_tee_ivory",
    featured: false,
    newArrival: false,
    popularityScore: 84,
    qikinkSkuPrefix: "TVL-BT-260",
    qikinkDesignId: "DES-BT-004",
    active: true
  },
  {
    id: "charcoal-atelier-crewneck",
    name: "Charcoal Atelier Sweatshirt",
    category: "Sweatshirts",
    description: "Heavyweight 460 GSM garment-washed crewneck sweatshirt in deep charcoal with reverse-weave side gussets.",
    fitType: "Relaxed Fit",
    fitNote: QIKINK_PRESETS.UNISEX_SWEATSHIRT.fitNote,
    sizeChartSource: QIKINK_PRESETS.UNISEX_SWEATSHIRT.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.UNISEX_SWEATSHIRT.rows.filter((r) => ["S", "M", "L", "XL"].includes(r.size)),
    priceInr: 1599,
    compareAtPriceInr: null,
    colors: ["Charcoal", "Obsidian"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 22,
    imageUrls: [],
    fallbackKey: "sweatshirt_charcoal",
    featured: true,
    newArrival: true,
    popularityScore: 91,
    qikinkSkuPrefix: "TVL-SW-460",
    qikinkDesignId: "DES-SW-005",
    active: true
  },
  {
    id: "pleated-wide-trouser",
    name: "Pleated Architectural Pant",
    category: "Pants & Joggers",
    description: "Full-length wide-leg trouser featuring deep double front pleats, concealed drawcord waist, and fluid drape.",
    fitType: "Tailored Wide Fit",
    fitNote: "Tailored wide-leg cut with concealed interior drawcord. Waist and outseam dimensions align with Qikink unisex bottomwear sizing.",
    sizeChartSource: QIKINK_PRESETS.JOGGERS_PANTS.sourceLabel,
    sizeMeasurements: QIKINK_PRESETS.JOGGERS_PANTS.rows.filter((r) => ["S", "M", "L", "XL"].includes(r.size)),
    priceInr: 1799,
    compareAtPriceInr: 2199,
    colors: ["Obsidian", "Charcoal"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 19,
    imageUrls: [],
    fallbackKey: "trouser_obsidian",
    featured: true,
    newArrival: false,
    popularityScore: 86,
    qikinkSkuPrefix: "TVL-PT-340",
    qikinkDesignId: "DES-PT-006",
    active: true
  },
  {
    id: "brushed-wool-overshirt",
    name: "Stone Wool Overshirt Jacket",
    category: "Jackets",
    description:
      "Unstructured architectural overshirt jacket tailored in brushed wool-blend twill with concealed placket and utility chest pocket.",
    fitType: "Relaxed Layering Fit",
    fitNote:
      "Cut with structured layering room over tees or midweight sweatshirts. Exact laid-flat garment measurements are published once mill spec is attached.",
    sizeChartSource: "Supplier/manufacturer mill measurement sheet pending upload",
    sizeMeasurements: [],
    priceInr: 2499,
    compareAtPriceInr: 2999,
    colors: ["Stone", "Obsidian"],
    sizes: ["S", "M", "L", "XL"],
    stockCount: 14,
    imageUrls: [],
    fallbackKey: "overshirt_stone",
    featured: true,
    newArrival: true,
    popularityScore: 95,
    qikinkSkuPrefix: "TVL-JK-410",
    qikinkDesignId: "DES-JK-007",
    active: true
  },
  {
    id: "ribbed-merino-knit",
    name: "Monolith Ribbed Knit Sweater",
    category: "Sweaters",
    description: "Heavy-gauge 5GG cotton-merino fisherman knit sweater with boxy cropped hem and drop shoulders.",
    fitType: "Boxy Cropped Fit",
    fitNote: "Heavy-gauge 5GG fisherman rib with natural elasticity and a slightly cropped boxy waist. Exact mill measurements pending upload.",
    sizeChartSource: "Supplier/manufacturer knitwear measurement sheet pending upload",
    sizeMeasurements: [],
    priceInr: 1999,
    compareAtPriceInr: 2499,
    colors: ["Charcoal", "Stone"],
    sizes: ["S", "M", "L"],
    stockCount: 12,
    imageUrls: [],
    fallbackKey: "sweater_charcoal",
    featured: false,
    newArrival: true,
    popularityScore: 80,
    qikinkSkuPrefix: "TVL-KT-500",
    qikinkDesignId: "DES-KT-008",
    active: true
  }
];

const TRACKING_STAGES = [
  { key: "ORDER_CONFIRMED", label: "1. Order placed", field: "createdAt" },
  { key: "PAYMENT_VERIFIED", label: "2. Payment confirmed", field: "paymentVerifiedAt" },
  { key: "SUBMITTED_TO_FULFILMENT", label: "3. Submitted to fulfilment", field: "submittedToFulfilmentAt" },
  { key: "IN_PRODUCTION", label: "4. In production", field: "inProductionAt" },
  { key: "SHIPPED", label: "5. Shipped", field: "shippedAt" },
  { key: "OUT_FOR_DELIVERY", label: "6. Out for delivery", field: "outForDeliveryAt" },
  { key: "DELIVERED", label: "7. Delivered", field: "deliveredAt" }
];

const PAYMENT_STATUS_LABELS = {
  PENDING_VERIFICATION: "Pending Verification",
  COD_PENDING: "COD Pending Collection",
  PAID: "Payment Confirmed",
  FAILED: "Payment Failed",
  CANCELLED: "Payment Cancelled",
  REFUNDED: "Refunded"
};

const POLICY_COPY = {
  about: {
    title: "ABOUT THE VOID LABEL",
    body: "THE VOID LABEL is an Indian architectural streetwear house built around restraint, heavyweight fabrics, and monochrome silhouettes. Tagline: BUILT FOR THE UNSEEN."
  },
  contact: {
    title: "CLIENT CONCIERGE",
    body: "For order support, sizing advice, or dispatch inquiries, contact our client desk listed in your About & Disclosures section or reply with your TVL order number."
  },
  faq: {
    title: "FREQUENTLY ASKED QUESTIONS",
    body: "1. How do sizes run? Every product includes its exact garment fit type and manufacturer measurements when available.\n2. How do I track my order? Open Account → My Orders for live 7-stage tracking from placement to delivery."
  },
  shipping: {
    title: "SHIPPING POLICY",
    body: "Orders dispatch across India via partner couriers once production is completed. Real-time courier names and AWB tracking numbers appear automatically inside My Orders once dispatched."
  },
  returns: {
    title: "RETURNS & EXCHANGES",
    body: "Unworn pieces with original tags intact may be requested for size exchange within 7 days of confirmed delivery, subject to studio quality inspection."
  },
  privacy: {
    title: "PRIVACY POLICY",
    body: "Your profile, delivery addresses, shopping bag, and order history are stored securely under your Google-authenticated Firebase account and remain strictly private to you."
  },
  terms: {
    title: "TERMS & CONDITIONS",
    body: "All prices are in INR inclusive of applicable taxes calculated at checkout. Pending orders may be cancelled prior to payment verification."
  }
};

// ============================================================================
// STOREFRONT STATE
// ============================================================================
const GUEST_CART_KEY = "tvl_guest_cart";
const GUEST_WISHLIST_KEY = "tvl_guest_wishlist";
const GUEST_PROMO_KEY = "tvl_guest_promo";

const state = {
  route: "home",
  selectedProductId: null,
  selectedColor: null,
  selectedSize: null,
  selectedGalleryIndex: 0,
  selectedOrderId: null,
  accountTab: "orders",
  authReason: "CHECKOUT",
  pendingPostAuthRoute: null,

  user: null,
  profile: null,
  addresses: [],
  cartItems: [],
  wishlist: [],
  orders: [],

  config: { ...DEFAULT_CONFIG },
  collections: [...DEFAULT_COLLECTIONS],
  products: [...DEFAULT_PRODUCTS],

  shopFilters: {
    query: "",
    category: "ALL",
    size: "ALL",
    sort: "NEWEST"
  },
  promoCode: loadGuestPromo(),
  checkoutForm: {
    fullName: "",
    email: "",
    phone: "",
    streetAddress: "",
    city: "",
    stateName: "",
    pinCode: "",
    deliveryInstructions: "",
    paymentMethod: "UPI",
    upiApp: "GPAY",
    paymentReference: "",
    paymentConfirmed: false
  },
  isSubmittingOrder: false,
  checkoutError: "",
  syncErrors: {},
  userUnsubs: [],
  toastTimer: null
};

const $ = (id) => document.getElementById(id);

function escapeHtml(val) {
  return String(val ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatInr(amount) {
  return "₹" + Math.round(Number(amount || 0)).toLocaleString("en-IN");
}

function tsToMillis(ts) {
  if (!ts) return 0;
  if (typeof ts.toMillis === "function") return ts.toMillis();
  if (typeof ts.seconds === "number") return ts.seconds * 1000;
  return 0;
}

function formatTimestamp(ts) {
  const ms = tsToMillis(ts);
  if (!ms) return "Pending";
  return new Date(ms).toLocaleString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });
}

function showToast(msg) {
  const el = $("toast");
  el.textContent = msg;
  el.classList.remove("hidden");
  clearTimeout(state.toastTimer);
  state.toastTimer = setTimeout(() => el.classList.add("hidden"), 3800);
}

function renderStoreSyncBanner() {
  const banner = $("store-sync-banner");
  if (!banner) return;
  const msgs = Object.values(state.syncErrors).filter(Boolean);
  if (msgs.length === 0) {
    banner.classList.add("hidden");
    banner.textContent = "";
  } else {
    banner.classList.remove("hidden");
    banner.textContent = `Live catalog sync issue (${msgs.join(" | ")}). Refresh or check Firebase Rules / connection.`;
  }
}

function showStoreSyncError(label, err) {
  console.error(`Storefront Firestore listener failed (${label}):`, err);
  state.syncErrors[label] = `${label}: ${err?.code || err?.message || "sync error"}`;
  renderStoreSyncBanner();
}

function clearStoreSyncError(label) {
  if (state.syncErrors[label]) {
    delete state.syncErrors[label];
    renderStoreSyncBanner();
  }
}

function isSafeHttpUrl(raw) {
  return /^https?:\/\//i.test(String(raw || "").trim());
}

function buildUpiPaymentUri(config, amountInr, note = "THE VOID LABEL Order") {
  const pa = String(config?.merchantUpiId || "").trim();
  if (!pa) return "";
  const pn = String(config?.merchantPayeeName || "NorthStar Devs").trim() || "NorthStar Devs";
  const am = Math.max(1, Number(amountInr || 0)).toFixed(2);
  const tn = String(note || "THE VOID LABEL").trim().slice(0, 50);
  const enc = (v) => encodeURIComponent(String(v)).replace(/%20/g, "%20");
  return `upi://pay?pa=${enc(pa)}&pn=${enc(pn)}&am=${enc(am)}&cu=INR&tn=${enc(tn)}`;
}

let qrLibPromise = null;
async function renderUpiQrIntoElement(container, upiUri) {
  if (!container || !upiUri) return;
  try {
    if (!qrLibPromise) {
      qrLibPromise = import("https://cdn.jsdelivr.net/npm/qrcode@1.5.4/+esm");
    }
    const mod = await qrLibPromise;
    const QRCode = mod.default || mod;
    if (!QRCode?.toDataURL) return;
    const dataUrl = await QRCode.toDataURL(upiUri, {
      width: 196,
      margin: 1,
      color: { dark: "#111111", light: "#FBF9F4" }
    });
    if (document.body.contains(container)) {
      container.innerHTML = `<img src="${dataUrl}" alt="Scan UPI QR to pay" style="width:168px; height:168px; display:block; border:1px solid var(--void-border);" />`;
      container.classList.remove("hidden");
    }
  } catch {
    // Graceful fallback: UPI ID, Copy button, and upi:// app button remain usable even if QR module is blocked
  }
}

function syncCheckoutFormState() {
  const map = {
    "chk-name": "fullName",
    "chk-email": "email",
    "chk-phone": "phone",
    "chk-street": "streetAddress",
    "chk-city": "city",
    "chk-state": "stateName",
    "chk-pin": "pinCode",
    "chk-notes": "deliveryInstructions",
    "chk-pay-ref": "paymentReference"
  };
  Object.entries(map).forEach(([id, key]) => {
    const el = $(id);
    if (el) state.checkoutForm[key] = el.value;
  });
  const confirmEl = $("chk-pay-confirm");
  if (confirmEl) state.checkoutForm.paymentConfirmed = Boolean(confirmEl.checked);
}

// ============================================================================
// GUEST LOCAL STORAGE HELPERS
// ============================================================================
function loadGuestCart() {
  try {
    return JSON.parse(localStorage.getItem(GUEST_CART_KEY) || "[]");
  } catch {
    return [];
  }
}

function saveGuestCart(items) {
  localStorage.setItem(GUEST_CART_KEY, JSON.stringify(items));
}

function loadGuestWishlist() {
  try {
    return JSON.parse(localStorage.getItem(GUEST_WISHLIST_KEY) || "[]");
  } catch {
    return [];
  }
}

function saveGuestWishlist(items) {
  localStorage.setItem(GUEST_WISHLIST_KEY, JSON.stringify(items));
}

function loadGuestPromo() {
  return localStorage.getItem(GUEST_PROMO_KEY) || "";
}

function saveGuestPromo(code) {
  if (code) localStorage.setItem(GUEST_PROMO_KEY, code);
  else localStorage.removeItem(GUEST_PROMO_KEY);
}

// ============================================================================
// PRODUCT MEDIA & SIZE GUIDE RESOLUTION
// ============================================================================
function effectiveFallbackKey(product) {
  const cur = String(product.fallbackKey || "").trim();
  const mapById = {
    "unseen-heavy-hoodie": "hoodie_obsidian",
    "monolith-graphic-tee": "graphic_tee_obsidian",
    "void-oversized-drop-tee": "oversized_tee_stone",
    "core-heavy-basic-tee": "basic_tee_ivory",
    "charcoal-atelier-crewneck": "sweatshirt_charcoal",
    "pleated-wide-trouser": "trouser_obsidian",
    "brushed-wool-overshirt": "overshirt_stone",
    "ribbed-merino-knit": "sweater_charcoal"
  };
  if (!cur || cur.toLowerCase() === "none" || ["hoodie", "tee", "sweatshirt", "trouser", "overshirt"].includes(cur.toLowerCase())) {
    return mapById[product.id] || cur || "none";
  }
  return cur;
}

function primaryStudioColor(product) {
  const mapById = {
    "unseen-heavy-hoodie": "Obsidian",
    "monolith-graphic-tee": "Obsidian",
    "void-oversized-drop-tee": "Stone",
    "core-heavy-basic-tee": "Ivory",
    "charcoal-atelier-crewneck": "Charcoal",
    "pleated-wide-trouser": "Obsidian",
    "brushed-wool-overshirt": "Stone",
    "ribbed-merino-knit": "Charcoal"
  };
  return mapById[product.id] || (product.colors && product.colors[0]) || "";
}

function resolveProductMedia(product, selectedColor = "") {
  const primaryCol = primaryStudioColor(product);
  const chosenCol = selectedColor || primaryCol || (product.colors?.[0] || "");
  const cleanCustom = (product.imageUrls || []).map((u) => String(u).trim()).filter((u) => u && !LEGACY_DUPLICATED_URLS.has(u));

  const colorImages = product.colorImages || {};
  const matchedEntry = Object.entries(colorImages).find(([k]) => k.toLowerCase() === chosenCol.toLowerCase());
  const colorUrls = (matchedEntry?.[1] || []).map((u) => String(u).trim()).filter((u) => u && !LEGACY_DUPLICATED_URLS.has(u));

  if (colorUrls.length > 0) {
    return {
      gallery: colorUrls.map((url, idx) => ({ url, caption: `${chosenCol.toUpperCase()} · VIEW 0${idx + 1}` })),
      primaryColor: chosenCol,
      matchesSelectedColor: true
    };
  }

  const isPrimarySelected = !chosenCol || !primaryCol || chosenCol.toLowerCase() === primaryCol.toLowerCase();
  if (!isPrimarySelected) {
    return { gallery: [], primaryColor: primaryCol, matchesSelectedColor: false };
  }

  if (cleanCustom.length > 0) {
    return {
      gallery: cleanCustom.map((url, idx) => ({
        url,
        caption: `${(primaryCol || "STUDIO").toUpperCase()} · VIEW 0${idx + 1}`
      })),
      primaryColor: primaryCol,
      matchesSelectedColor: true
    };
  }

  const key = effectiveFallbackKey(product);
  const studioGallery = STUDIO_ASSET_MAP[key] || [];
  return {
    gallery: studioGallery,
    primaryColor: primaryCol,
    matchesSelectedColor: true
  };
}

function resolveSizeGuide(product) {
  const cat = String(product.category || "Apparel");
  const normCat = cat.toLowerCase();
  const normName = String(product.name || "").toLowerCase();
  const fitType =
    product.fitType ||
    (normCat.includes("oversized") || normCat.includes("hoodie")
      ? "Oversized Fit"
      : normCat.includes("basic")
        ? "Regular Fit"
        : normCat.includes("sweater")
          ? "Boxy Cropped Fit"
          : normCat.includes("jacket")
            ? "Relaxed Layering Fit"
            : "Relaxed Fit");

  let rows = Array.isArray(product.sizeMeasurements) ? product.sizeMeasurements : [];
  let sourceLabel = product.sizeChartSource || "";
  let fitNote = product.fitNote || "";

  if (rows.length === 0) {
    let preset = null;
    if (normCat.includes("basic")) preset = QIKINK_PRESETS.REGULAR_TEE;
    else if (normCat.includes("oversized") || normCat.includes("graphic")) preset = QIKINK_PRESETS.OVERSIZED_TEE;
    else if (normCat.includes("hoodie")) preset = QIKINK_PRESETS.OVERSIZED_HOODIE;
    else if (normCat.includes("sweatshirt")) preset = QIKINK_PRESETS.UNISEX_SWEATSHIRT;
    else if (normCat.includes("jogger") || normCat.includes("pant")) preset = QIKINK_PRESETS.JOGGERS_PANTS;
    else if (normCat.includes("jacket") && normName.includes("varsity")) preset = QIKINK_PRESETS.VARSITY_JACKET;

    if (preset) {
      rows = preset.rows;
      if (!sourceLabel) sourceLabel = preset.sourceLabel;
      if (!fitNote) fitNote = preset.fitNote;
    }
  }

  const availSizes = (product.sizes || []).map((s) => s.toLowerCase());
  const filteredRows =
    availSizes.length > 0 ? rows.filter((r) => availSizes.includes(String(r.size || "").toLowerCase())) : rows;
  const finalRows = filteredRows.length > 0 ? filteredRows : rows;

  const headers = ["SIZE"];
  if (finalRows.some((r) => r.chestIn)) headers.push("CHEST");
  if (finalRows.some((r) => r.shoulderIn)) headers.push("SHOULDER");
  if (finalRows.some((r) => r.lengthIn)) headers.push("LENGTH");
  if (finalRows.some((r) => r.sleeveIn)) headers.push("SLEEVE");
  if (finalRows.some((r) => r.waistIn)) headers.push("WAIST");
  if (finalRows.some((r) => r.outseamIn)) headers.push("OUTSEAM");

  return {
    fitType,
    category: cat,
    headers,
    rows: finalRows,
    sourceLabel: sourceLabel || "Supplier/manufacturer measurement sheet pending upload",
    fitNote: fitNote || `${fitType} cut to THE VOID LABEL Indian streetwear specifications.`
  };
}

// ============================================================================
// TOTALS & PRICING
// ============================================================================
function computeCartTotals() {
  const subtotal = state.cartItems.reduce((s, i) => s + Number(i.unitPriceInr || 0) * Number(i.quantity || 1), 0);
  const discount = state.promoCode.toUpperCase() === "VOID10" ? Math.round(subtotal * 0.1) : 0;
  const afterDiscount = Math.max(0, subtotal - discount);
  const threshold = Number(state.config.freeShippingThresholdInr ?? 0);
  const fee = Number(state.config.shippingFeeInr ?? 0);
  const shipping = afterDiscount === 0 || afterDiscount >= threshold ? 0 : fee;
  const tax = Math.round((afterDiscount * Number(state.config.taxRatePercent ?? 12)) / 100);
  const total = afterDiscount + shipping + tax;
  return { subtotal, discount, afterDiscount, shipping, tax, total };
}

// ============================================================================
// PUBLIC CATALOG STREAMS
// ============================================================================
function startPublicCatalogStreams() {
  onSnapshot(
    doc(db, "store_config", "main"),
    (snap) => {
      clearStoreSyncError("store_config");
      if (snap.exists()) {
        state.config = { ...DEFAULT_CONFIG, ...snap.data() };
        renderAnnouncementAndBrandCopy();
        if (state.route === "cart") renderCart();
        if (state.route === "checkout") {
          syncCheckoutFormState();
          renderCheckout();
        }
        if (state.route === "about") renderAbout();
      }
    },
    (err) => showStoreSyncError("store_config", err)
  );

  onSnapshot(
    query(collection(db, "collections"), orderBy("displayOrder", "asc")),
    (snap) => {
      clearStoreSyncError("collections");
      const docs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      if (docs.length > 0) state.collections = docs;
      renderCurrentAndHome();
    },
    (err) => showStoreSyncError("collections", err)
  );

  onSnapshot(
    collection(db, "products"),
    (snap) => {
      clearStoreSyncError("products");
      const docs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      if (docs.length > 0) state.products = docs;
      renderCurrentAndHome();
    },
    (err) => showStoreSyncError("products", err)
  );
}

function stopUserStreams() {
  state.userUnsubs.forEach((fn) => {
    try {
      fn();
    } catch {}
  });
  state.userUnsubs = [];
}

async function mergeGuestItemsIntoAccount(uid) {
  const guestCart = loadGuestCart();
  const guestWishlist = loadGuestWishlist();

  for (const item of guestCart) {
    const safeSize = String(item.selectedSize || "M").trim().slice(0, 16);
    const safeColor = String(item.selectedColor || "Obsidian").trim().slice(0, 40);
    const docId = `${item.productId}_${safeSize}_${safeColor}`.replace(/[^a-zA-Z0-9_\-]/g, "_").slice(0, 120);
    const ref = doc(db, "users", uid, "cart", docId);
    const snap = await getDoc(ref);
    if (snap.exists()) {
      const nextQty = Math.min(20, Number(snap.data().quantity || 1) + Number(item.quantity || 1));
      await updateDoc(ref, {
        quantity: nextQty,
        unitPriceInr: Number(item.unitPriceInr || 0),
        updatedAt: serverTimestamp()
      });
    } else {
      const payload = {
        userId: uid,
        productId: item.productId,
        productName: String(item.productName || "").slice(0, 100),
        category: String(item.category || "").slice(0, 60),
        selectedSize: safeSize,
        selectedColor: safeColor,
        unitPriceInr: Number(item.unitPriceInr || 0),
        quantity: Math.min(20, Math.max(1, Math.trunc(Number(item.quantity || 1)))),
        fallbackKey: String(item.fallbackKey || "none").slice(0, 40),
        qikinkSku: String(item.qikinkSku || "").slice(0, 80),
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      };
      if (item.imageUrl) payload.imageUrl = String(item.imageUrl).slice(0, 1000);
      await setDoc(ref, payload);
    }
  }

  for (const w of guestWishlist) {
    if (!w.productId) continue;
    const safeId = String(w.productId).replace(/[^a-zA-Z0-9_\-]/g, "_").slice(0, 120);
    const wRef = doc(db, "users", uid, "wishlist", safeId);
    const snap = await getDoc(wRef);
    if (!snap.exists()) {
      const payload = {
        userId: uid,
        productId: w.productId,
        productName: String(w.productName || "").slice(0, 100),
        priceInr: Number(w.priceInr || 0),
        fallbackKey: String(w.fallbackKey || "none").slice(0, 40),
        createdAt: serverTimestamp()
      };
      if (w.imageUrl) payload.imageUrl = String(w.imageUrl).slice(0, 1000);
      await setDoc(wRef, payload);
    }
  }

  if (guestCart.length > 0) saveGuestCart([]);
  if (guestWishlist.length > 0) saveGuestWishlist([]);
}

async function ensureUserProfileAndStreams(user) {
  stopUserStreams();
  const uid = user.uid;
  const userRef = doc(db, "users", uid);
  const existing = await getDoc(userRef);
  if (!existing.exists()) {
    await setDoc(userRef, {
      userId: uid,
      displayName: String(user.displayName || "Member").trim().slice(0, 80) || "Member",
      email: String(user.email || "member@thevoidlabel.in").trim().slice(0, 120),
      phone: "",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });
  }

  await mergeGuestItemsIntoAccount(uid);

  state.userUnsubs.push(
    onSnapshot(userRef, (snap) => {
      if (snap.exists()) {
        state.profile = { id: snap.id, ...snap.data() };
        if (!state.checkoutForm.fullName) state.checkoutForm.fullName = state.profile.displayName || "";
        if (!state.checkoutForm.email) state.checkoutForm.email = state.profile.email || "";
        if (!state.checkoutForm.phone) state.checkoutForm.phone = state.profile.phone || "";
        if (state.route === "account") renderAccount();
        if (state.route === "checkout") renderCheckout();
      }
    }),
    onSnapshot(collection(db, "users", uid, "addresses"), (snap) => {
      state.addresses = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      if (state.route === "account") renderAccount();
      if (state.route === "checkout") renderCheckout();
    }),
    onSnapshot(collection(db, "users", uid, "cart"), (snap) => {
      state.cartItems = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      updateHeaderCounts();
      if (state.route === "cart") renderCart();
      if (state.route === "checkout") renderCheckout();
    }),
    onSnapshot(collection(db, "users", uid, "wishlist"), (snap) => {
      state.wishlist = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
      updateHeaderCounts();
      renderCurrentAndHome();
    }),
    onSnapshot(query(collection(db, "orders"), where("userId", "==", uid)), (snap) => {
      state.orders = snap.docs
        .map((d) => ({ id: d.id, ...d.data() }))
        .sort((a, b) => tsToMillis(b.createdAt) - tsToMillis(a.createdAt));
      if (state.route === "account") renderAccount();
      if (state.route === "order-detail") renderOrderDetail();
    })
  );
}

// ============================================================================
// CART & WISHLIST MUTATIONS (GUEST OR SIGNED-IN)
// ============================================================================
async function addToCart(product, size, color, qty = 1) {
  const availableStock = Number(product.stockCount ?? 0);
  if (availableStock <= 0) {
    showToast("This piece is currently sold out");
    return false;
  }

  const safeSize = size || product.sizes?.[0] || "M";
  const safeColor = color || primaryStudioColor(product) || product.colors?.[0] || "Obsidian";
  const prefix = (product.qikinkSkuPrefix || `TVL-${String(product.id || "GEN").slice(0, 6)}`).trim().toUpperCase();
  const sku = `${prefix}-${safeColor.trim().slice(0, 3).toUpperCase()}-${safeSize.trim().toUpperCase()}`;
  const media = resolveProductMedia(product, safeColor);
  const firstImg = media.gallery[0]?.url || null;

  if (!state.user) {
    const items = loadGuestCart();
    const existing = items.find(
      (i) => i.productId === product.id && i.selectedSize === safeSize && i.selectedColor === safeColor
    );
    if (existing) {
      existing.quantity = Math.min(20, Number(existing.quantity || 1) + qty);
      existing.unitPriceInr = Number(product.priceInr);
    } else {
      items.push({
        id: `${product.id}_${safeSize}_${safeColor}`,
        productId: product.id,
        productName: product.name,
        category: product.category,
        selectedSize: safeSize,
        selectedColor: safeColor,
        unitPriceInr: Number(product.priceInr),
        quantity: qty,
        imageUrl: firstImg,
        fallbackKey: effectiveFallbackKey(product),
        qikinkSku: sku
      });
    }
    saveGuestCart(items);
    state.cartItems = items;
    updateHeaderCounts();
    showToast(`Added ${product.name} (${safeSize}) to bag`);
    return true;
  }

  const uid = state.user.uid;
  const docId = `${product.id}_${safeSize}_${safeColor}`.replace(/[^a-zA-Z0-9_\-]/g, "_").slice(0, 120);
  const ref = doc(db, "users", uid, "cart", docId);
  const snap = await getDoc(ref);
  if (snap.exists()) {
    const nextQty = Math.min(20, Number(snap.data().quantity || 1) + qty);
    await updateDoc(ref, { quantity: nextQty, unitPriceInr: Number(product.priceInr), updatedAt: serverTimestamp() });
  } else {
    const payload = {
      userId: uid,
      productId: product.id,
      productName: String(product.name).slice(0, 100),
      category: String(product.category).slice(0, 60),
      selectedSize: safeSize,
      selectedColor: safeColor,
      unitPriceInr: Number(product.priceInr),
      quantity: Math.min(20, Math.max(1, Math.trunc(qty))),
      fallbackKey: effectiveFallbackKey(product).slice(0, 40),
      qikinkSku: sku.slice(0, 80),
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    };
    if (firstImg) payload.imageUrl = String(firstImg).slice(0, 1000);
    await setDoc(ref, payload);
  }
  showToast(`Added ${product.name} (${safeSize}) to bag`);
  return true;
}

async function updateCartQty(itemId, delta) {
  const item = state.cartItems.find((i) => i.id === itemId);
  if (!item) return;
  const nextQty = Number(item.quantity || 1) + delta;
  if (nextQty <= 0) {
    await removeCartItem(itemId);
    return;
  }
  const bounded = Math.min(20, nextQty);
  if (!state.user) {
    const items = loadGuestCart().map((i) => (i.id === itemId ? { ...i, quantity: bounded } : i));
    saveGuestCart(items);
    state.cartItems = items;
    updateHeaderCounts();
    renderCart();
    return;
  }
  await updateDoc(doc(db, "users", state.user.uid, "cart", itemId), {
    quantity: bounded,
    updatedAt: serverTimestamp()
  });
}

async function removeCartItem(itemId) {
  if (!state.user) {
    const items = loadGuestCart().filter((i) => i.id !== itemId);
    saveGuestCart(items);
    state.cartItems = items;
    updateHeaderCounts();
    renderCart();
    return;
  }
  await deleteDoc(doc(db, "users", state.user.uid, "cart", itemId));
}

async function toggleWishlist(product) {
  const isSaved = state.wishlist.some((w) => w.productId === product.id);
  const media = resolveProductMedia(product);
  const firstImg = media.gallery[0]?.url || null;

  if (!state.user) {
    let list = loadGuestWishlist();
    if (isSaved) list = list.filter((w) => w.productId !== product.id);
    else {
      list.push({
        id: product.id,
        productId: product.id,
        productName: product.name,
        priceInr: Number(product.priceInr),
        imageUrl: firstImg,
        fallbackKey: effectiveFallbackKey(product)
      });
    }
    saveGuestWishlist(list);
    state.wishlist = list;
    updateHeaderCounts();
    renderCurrentAndHome();
    showToast(isSaved ? "Removed from wishlist" : "Saved to wishlist");
    return;
  }

  const ref = doc(db, "users", state.user.uid, "wishlist", product.id);
  if (isSaved) {
    await deleteDoc(ref);
    showToast("Removed from wishlist");
  } else {
    const payload = {
      userId: state.user.uid,
      productId: product.id,
      productName: String(product.name).slice(0, 100),
      priceInr: Number(product.priceInr),
      fallbackKey: effectiveFallbackKey(product).slice(0, 40),
      createdAt: serverTimestamp()
    };
    if (firstImg) payload.imageUrl = String(firstImg).slice(0, 1000);
    await setDoc(ref, payload);
    showToast("Saved to wishlist");
  }
}

// ============================================================================
// NAVIGATION & RENDERING
// ============================================================================
function navigate(route, opts = {}) {
  if (opts.category !== undefined) state.shopFilters.category = opts.category;
  if (opts.productId) {
    state.selectedProductId = opts.productId;
    const p = state.products.find((x) => x.id === opts.productId);
    state.selectedColor = p ? primaryStudioColor(p) || p.colors?.[0] || "" : "";
    state.selectedSize = p?.sizes?.[0] || "M";
    state.selectedGalleryIndex = 0;
  }
  if (opts.orderId) state.selectedOrderId = opts.orderId;
  if (opts.acctTab) state.accountTab = opts.acctTab;

  if ((route === "checkout" || route === "account" || route === "order-detail") && !state.user) {
    state.authReason = route === "checkout" ? "CHECKOUT" : "ACCOUNT";
    state.pendingPostAuthRoute = route;
    route = "auth";
  }

  state.route = route;
  document.querySelectorAll(".page-view").forEach((v) => v.classList.toggle("hidden", v.id !== `view-${route}`));
  document.querySelectorAll("[data-route]").forEach((b) => b.classList.toggle("active", b.dataset.route === route));

  window.scrollTo({ top: 0, behavior: "smooth" });
  renderRoute();
}

function updateHeaderCounts() {
  const bagCount = state.cartItems.reduce((s, i) => s + Number(i.quantity || 1), 0);
  $("nav-cart-count").textContent = String(bagCount);
  $("nav-wishlist-count").textContent = String(state.wishlist.length);
  $("btn-nav-account").textContent = state.user ? "ACCOUNT" : "SIGN IN";
  $("btn-drawer-account").textContent = state.user ? "MY ACCOUNT" : "SIGN IN / CREATE ACCOUNT";
}

function renderAnnouncementAndBrandCopy() {
  const cfg = state.config;
  const bar = $("announcement-bar");
  bar.classList.toggle("hidden", !cfg.announcementActive);
  bar.textContent = cfg.announcementText || DEFAULT_CONFIG.announcementText;
  $("hero-headline").textContent = cfg.heroHeadline || DEFAULT_CONFIG.heroHeadline;
  $("hero-subheadline").textContent = cfg.heroSubheadline || DEFAULT_CONFIG.heroSubheadline;
  $("story-headline").textContent = cfg.storyHeadline || DEFAULT_CONFIG.storyHeadline;
  $("story-body").textContent = cfg.storyBody || DEFAULT_CONFIG.storyBody;
}

function renderProductCardHtml(product) {
  const primaryCol = primaryStudioColor(product) || product.colors?.[0] || "";
  const media = resolveProductMedia(product, primaryCol);
  const firstUrl = media.gallery[0]?.url || "";
  const isWish = state.wishlist.some((w) => w.productId === product.id);
  const stock = Number(product.stockCount ?? 0);
  const inStock = stock > 0;
  const stockBadge = !inStock
    ? `<span class="mono" style="position:absolute; top:10px; left:10px; background:#8B2E2E; color:#F5F0E6; padding:3px 8px; font-size:9px; letter-spacing:0.08em;">SOLD OUT</span>`
    : stock <= 5
    ? `<span class="mono" style="position:absolute; top:10px; left:10px; background:rgba(17,17,17,0.85); color:#F5F0E6; padding:3px 8px; font-size:9px; letter-spacing:0.08em;">ONLY ${stock} LEFT</span>`
    : product.newArrival
    ? `<span class="mono" style="position:absolute; top:10px; left:10px; background:rgba(17,17,17,0.82); color:#F5F0E6; padding:3px 8px; font-size:9px; letter-spacing:0.08em;">NEW DROP</span>`
    : "";

  const compare =
    product.compareAtPriceInr && Number(product.compareAtPriceInr) > Number(product.priceInr)
      ? `<span class="muted" style="text-decoration:line-through; margin-left:6px; font-weight:400;">${formatInr(
          product.compareAtPriceInr
        )}</span>`
      : "";
  const defaultSize = product.sizes?.[0] || "M";

  return `
  <article class="product-card">
    <div class="product-img-wrap" data-open-product="${escapeHtml(product.id)}">
      ${
        firstUrl
          ? `<img src="${escapeHtml(firstUrl)}" alt="${escapeHtml(product.name)}" loading="lazy" />`
          : `<div class="img-placeholder"><div class="mono">${escapeHtml(product.category)}</div><div class="mono muted" style="margin-top:4px;">STUDIO PHOTO PENDING</div></div>`
      }
      ${stockBadge}
    </div>
    <div class="product-body">
      <div class="mono muted">${escapeHtml(product.category)} · ${escapeHtml(resolveSizeGuide(product).fitType)}</div>
      <div class="product-title" data-open-product="${escapeHtml(product.id)}">${escapeHtml(product.name)}</div>
      <div style="font-weight:700;">${formatInr(product.priceInr)}${compare}</div>
      <div class="product-swatches">
        ${(product.colors || []).map((c) => `<span class="swatch-pill">${escapeHtml(c)}</span>`).join("")}
      </div>
    </div>
    <div class="product-actions">
      <button class="btn btn-primary btn-sm" style="flex:1;" ${inStock ? "" : "disabled"} data-quick-add="${escapeHtml(product.id)}" data-size="${escapeHtml(
    defaultSize
  )}" data-color="${escapeHtml(primaryCol)}">${inStock ? `ADD TO BAG (${escapeHtml(defaultSize)})` : "SOLD OUT"}</button>
      <button class="btn btn-sm" data-toggle-wish="${escapeHtml(product.id)}" title="Save to wishlist">${
    isWish ? "♥" : "♡"
  }</button>
    </div>
  </article>`;
}

function renderHome() {
  const activeCols = state.collections.filter((c) => c.active).sort((a, b) => Number(a.displayOrder) - Number(b.displayOrder));
  const activeProds = state.products.filter((p) => p.active);

  $("home-collections").innerHTML = activeCols
    .map((c) => {
      const count = activeProds.filter((p) => p.category.toLowerCase() === c.name.toLowerCase()).length;
      const unit = count === 1 ? "PIECE" : "PIECES";
      return `
      <button class="collection-card" data-open-col="${escapeHtml(c.name)}">
        <div class="mono muted">${count} ${unit}</div>
        <h3 style="margin:6px 0 4px;">${escapeHtml(c.name)}</h3>
        <div class="muted" style="font-size:12px;">${escapeHtml(c.description || "")}</div>
      </button>`;
    })
    .join("");

  const newArrivals = activeProds
    .filter((p) => p.newArrival)
    .sort((a, b) => tsToMillis(b.createdAt) - tsToMillis(a.createdAt) || Number(b.popularityScore || 0) - Number(a.popularityScore || 0))
    .slice(0, 4);
  $("home-new-arrivals").innerHTML = newArrivals.map(renderProductCardHtml).join("");

  const bestSellers = [...activeProds].sort((a, b) => Number(b.popularityScore || 0) - Number(a.popularityScore || 0)).slice(0, 4);
  $("home-best-sellers").innerHTML = bestSellers.map(renderProductCardHtml).join("");
}

function renderShop() {
  const activeCols = state.collections.filter((c) => c.active);
  const chips = ["ALL", ...activeCols.map((c) => c.name)];
  $("shop-category-chips").innerHTML = chips
    .map(
      (cat) =>
        `<button class="chip ${state.shopFilters.category === cat ? "active" : ""}" data-shop-cat="${escapeHtml(cat)}">${escapeHtml(
          cat
        )}</button>`
    )
    .join("");

  const q = state.shopFilters.query.trim().toLowerCase();
  const cat = state.shopFilters.category;
  const sz = state.shopFilters.size;
  let list = state.products.filter((p) => {
    if (!p.active) return false;
    if (cat !== "ALL" && p.category.toLowerCase() !== cat.toLowerCase()) return false;
    if (sz !== "ALL" && !(p.sizes || []).includes(sz)) return false;
    if (q) {
      const hay = [p.name, p.category, p.description, ...(p.colors || [])].join(" ").toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });

  if (state.shopFilters.sort === "PRICE_LOW_HIGH") list.sort((a, b) => Number(a.priceInr) - Number(b.priceInr));
  else if (state.shopFilters.sort === "PRICE_HIGH_LOW") list.sort((a, b) => Number(b.priceInr) - Number(a.priceInr));
  else if (state.shopFilters.sort === "POPULARITY") list.sort((a, b) => Number(b.popularityScore || 0) - Number(a.popularityScore || 0));
  else list.sort((a, b) => tsToMillis(b.createdAt) - tsToMillis(a.createdAt));

  $("shop-count-label").textContent = `${list.length} ${list.length === 1 ? "PIECE" : "PIECES"}`;
  $("shop-products-grid").innerHTML =
    list.length === 0
      ? `<div class="panel" style="grid-column:1/-1;"><p class="muted">No products match your filters.</p></div>`
      : list.map(renderProductCardHtml).join("");
}

function renderCollections() {
  const activeCols = state.collections.filter((c) => c.active);
  const activeProds = state.products.filter((p) => p.active);
  $("collections-directory-list").innerHTML = activeCols
    .map((c) => {
      const count = activeProds.filter((p) => p.category.toLowerCase() === c.name.toLowerCase()).length;
      const unit = count === 1 ? "PIECE" : "PIECES";
      return `
      <button class="collection-card" data-open-col="${escapeHtml(c.name)}">
        <div class="mono muted">${count} AVAILABLE ${unit}</div>
        <h3 style="margin:6px 0 4px;">${escapeHtml(c.name)}</h3>
        <div class="muted">${escapeHtml(c.description || "")}</div>
        <div class="mono" style="margin-top:10px;">EXPLORE →</div>
      </button>`;
    })
    .join("");
}

function renderAbout() {
  const cfg = state.config;
  $("about-story-headline").textContent = cfg.storyHeadline || DEFAULT_CONFIG.storyHeadline;
  $("about-story-body").textContent = cfg.storyBody || DEFAULT_CONFIG.storyBody;
  const shippingSummary =
    Number(cfg.shippingFeeInr || 0) <= 0
      ? "Free pan-India shipping on all orders"
      : `Complimentary shipping above ${formatInr(cfg.freeShippingThresholdInr)}; flat ${formatInr(cfg.shippingFeeInr)} otherwise`;
  $("about-disclosures").innerHTML = `
    Support contact: <strong>${escapeHtml(cfg.supportEmailPlaceholder)}</strong><br />
    Shipping &amp; GST: ${shippingSummary}; ${Number(cfg.taxRatePercent)}% GST.<br />
    Fulfilment: Real-time tracking published in My Orders as garments move from production to courier dispatch.
  `;
}

function renderProductDetail() {
  const product = state.products.find((p) => p.id === state.selectedProductId) || state.products[0];
  if (!product) return;

  const chosenColor = state.selectedColor || primaryStudioColor(product) || product.colors?.[0] || "";
  const chosenSize = state.selectedSize || product.sizes?.[0] || "M";
  const media = resolveProductMedia(product, chosenColor);
  const guide = resolveSizeGuide(product);
  const isWish = state.wishlist.some((w) => w.productId === product.id);
  const gallery = media.gallery;
  const activeIdx = Math.min(state.selectedGalleryIndex, Math.max(0, gallery.length - 1));
  const activeImg = gallery[activeIdx];

  const mainFrameHtml = activeImg
    ? `<img src="${escapeHtml(activeImg.url)}" alt="${escapeHtml(product.name)}" />
       <div class="mono" style="position:absolute; bottom:10px; left:10px; background:rgba(17,17,17,0.8); color:#F5F0E6; padding:4px 8px;">${escapeHtml(
         activeImg.caption
       )}</div>`
    : `<div class="img-placeholder">
         <div class="mono">STUDIO PHOTO PENDING FOR ${escapeHtml(chosenColor.toUpperCase())}</div>
         <p class="muted" style="max-width:300px; margin:8px 0;">Dedicated imagery for ${escapeHtml(
           chosenColor
         )} has not been uploaded yet. We never show a different garment or wrong colour photo.</p>
         ${
           media.primaryColor && media.primaryColor.toLowerCase() !== chosenColor.toLowerCase()
             ? `<button class="btn btn-sm" data-pdp-color="${escapeHtml(media.primaryColor)}">VIEW ${escapeHtml(
                 media.primaryColor.toUpperCase()
               )} STUDIO PHOTOS</button>`
             : ""
         }
       </div>`;

  const sizeRowsHtml =
    guide.rows.length === 0
      ? `<p class="muted">${escapeHtml(guide.sourceLabel)}. Refer to the fit guidance below.</p>`
      : `<div class="table-wrap"><table><thead><tr>${guide.headers
          .map((h) => `<th>${escapeHtml(h)}</th>`)
          .join("")}</tr></thead><tbody>${guide.rows
          .map((r) => {
            const cells = [r.size];
            if (guide.headers.includes("CHEST")) cells.push(r.chestIn || "—");
            if (guide.headers.includes("SHOULDER")) cells.push(r.shoulderIn || "—");
            if (guide.headers.includes("LENGTH")) cells.push(r.lengthIn || "—");
            if (guide.headers.includes("SLEEVE")) cells.push(r.sleeveIn || "—");
            if (guide.headers.includes("WAIST")) cells.push(r.waistIn || "—");
            if (guide.headers.includes("OUTSEAM")) cells.push(r.outseamIn || "—");
            return `<tr>${cells.map((c) => `<td>${escapeHtml(c)}</td>`).join("")}</tr>`;
          })
          .join("")}</tbody></table></div>`;

  $("pdp-content").innerHTML = `
    <div class="pdp-grid">
      <div class="pdp-gallery">
        <div class="pdp-main-frame">${mainFrameHtml}</div>
        ${
          gallery.length > 1
            ? `<div class="pdp-thumbs">${gallery
                .map(
                  (g, i) =>
                    `<button class="pdp-thumb ${i === activeIdx ? "active" : ""}" data-pdp-thumb="${i}"><img src="${escapeHtml(
                      g.url
                    )}" alt="${escapeHtml(g.caption)}" /></button>`
                )
                .join("")}</div>`
            : ""
        }
      </div>

      <div>
        <div class="mono muted">${escapeHtml(product.category)} · ${escapeHtml(guide.fitType)}</div>
        <h2 style="font-size:30px; margin:6px 0;">${escapeHtml(product.name)}</h2>
        <div style="display:flex; align-items:center; gap:12px; flex-wrap:wrap; margin-bottom:14px;">
          <span style="font-size:22px; font-weight:700;">
            ${formatInr(product.priceInr)}
            ${
              product.compareAtPriceInr && Number(product.compareAtPriceInr) > Number(product.priceInr)
                ? `<span class="muted" style="text-decoration:line-through; font-size:15px; margin-left:8px; font-weight:400;">${formatInr(
                    product.compareAtPriceInr
                  )}</span>`
                : ""
            }
          </span>
          ${
            Number(product.stockCount ?? 0) <= 0
              ? `<span class="mono" style="color:#8B2E2E; font-weight:700;">SOLD OUT</span>`
              : Number(product.stockCount) <= 5
              ? `<span class="mono" style="color:#8B2E2E;">ONLY ${Number(product.stockCount)} LEFT</span>`
              : `<span class="mono muted">IN STOCK</span>`
          }
        </div>
        <p style="margin:0 0 18px;">${escapeHtml(product.description)}</p>

        <div style="margin-bottom:16px;">
          <label class="field-label">COLOUR: <strong>${escapeHtml(chosenColor)}</strong></label>
          <div class="chip-row">
            ${(product.colors || [])
              .map(
                (c) =>
                  `<button class="chip ${c.toLowerCase() === chosenColor.toLowerCase() ? "active" : ""}" data-pdp-color="${escapeHtml(
                    c
                  )}">${escapeHtml(c)}</button>`
              )
              .join("")}
          </div>
        </div>

        <div style="margin-bottom:20px;">
          <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:6px;">
            <label class="field-label" style="margin:0;">SIZE: <strong>${escapeHtml(chosenSize)}</strong></label>
            <span class="mono muted">${escapeHtml(guide.fitType)}</span>
          </div>
          <div class="chip-row">
            ${(product.sizes || [])
              .map(
                (s) =>
                  `<button class="chip ${s === chosenSize ? "active" : ""}" data-pdp-size="${escapeHtml(s)}">${escapeHtml(s)}</button>`
              )
              .join("")}
          </div>
        </div>

        <div style="display:flex; gap:10px; flex-wrap:wrap; margin-bottom:22px;">
          <button class="btn btn-primary" style="flex:1; min-width:180px;" id="btn-pdp-add" ${
            Number(product.stockCount ?? 0) <= 0 ? "disabled" : ""
          }>${Number(product.stockCount ?? 0) <= 0 ? "SOLD OUT" : "ADD TO BAG"}</button>
          <button class="btn" style="flex:1; min-width:160px;" id="btn-pdp-buy" ${
            Number(product.stockCount ?? 0) <= 0 ? "disabled" : ""
          }>BUY NOW</button>
          <button class="btn" id="btn-pdp-wish">${isWish ? "♥ SAVED" : "♡ WISHLIST"}</button>
        </div>

        <div class="panel" style="margin-bottom:0;">
          <div class="mono muted">PRODUCT-SPECIFIC SIZE &amp; FIT GUIDE (${escapeHtml(guide.category)})</div>
          <h4 style="margin:4px 0 8px;">${escapeHtml(guide.fitType)}</h4>
          <p class="muted" style="margin:0 0 12px;">${escapeHtml(guide.fitNote)}</p>
          ${sizeRowsHtml}
          <div class="mono muted" style="margin-top:10px; text-transform:none;">${escapeHtml(guide.sourceLabel)}</div>
        </div>
      </div>
    </div>
  `;
}

function renderWishlist() {
  const prods = state.wishlist
    .map((w) => state.products.find((p) => p.id === w.productId))
    .filter(Boolean);
  $("wishlist-grid").innerHTML =
    prods.length === 0
      ? `<div class="panel" style="grid-column:1/-1;"><p class="muted">Your wishlist is empty.</p></div>`
      : prods.map(renderProductCardHtml).join("");
}

function renderCart() {
  const container = $("cart-content");
  if (state.cartItems.length === 0) {
    container.innerHTML = `<div class="panel"><p class="muted">Your shopping bag is currently empty.</p><button class="btn btn-primary" data-route="shop">EXPLORE COLLECTION</button></div>`;
    return;
  }

  const totals = computeCartTotals();
  const rowsHtml = state.cartItems
    .map((item) => {
      const prod = state.products.find((p) => p.id === item.productId);
      const fallbackUrl = prod ? resolveProductMedia(prod, item.selectedColor).gallery[0]?.url : "";
      const img = item.imageUrl || fallbackUrl || "";
      return `
      <div class="panel" style="display:flex; gap:14px; align-items:center; justify-content:space-between; flex-wrap:wrap; margin-bottom:12px;">
        <div style="display:flex; gap:14px; align-items:center;">
          ${
            img
              ? `<img src="${escapeHtml(img)}" alt="${escapeHtml(item.productName)}" style="width:70px; height:86px; object-fit:cover; border:1px solid var(--void-border);" />`
              : `<div style="width:70px; height:86px; background:var(--void-paper); border:1px solid var(--void-border);"></div>`
          }
          <div>
            <strong>${escapeHtml(item.productName)}</strong>
            <div class="mono muted">SIZE ${escapeHtml(item.selectedSize)} · ${escapeHtml(item.selectedColor)}</div>
            <div style="margin-top:4px; font-weight:700;">${formatInr(item.unitPriceInr)}</div>
          </div>
        </div>
        <div style="display:flex; gap:8px; align-items:center;">
          <button class="btn btn-sm" data-cart-dec="${escapeHtml(item.id)}">−</button>
          <span class="mono" style="min-width:24px; text-align:center;">${Number(item.quantity)}</span>
          <button class="btn btn-sm" data-cart-inc="${escapeHtml(item.id)}">+</button>
          <button class="btn btn-sm btn-danger" data-cart-del="${escapeHtml(item.id)}">REMOVE</button>
        </div>
      </div>`;
    })
    .join("");

  container.innerHTML = `
    <div class="grid-checkout">
      <div>${rowsHtml}</div>
      <div class="panel">
        <h3 style="margin-bottom:14px;">ORDER SUMMARY</h3>
        <form id="promo-form" style="display:flex; gap:8px; margin-bottom:16px;">
          <input type="text" id="promo-input" placeholder="Promo code (try VOID10)" value="${escapeHtml(state.promoCode)}" />
          <button type="submit" class="btn btn-sm">APPLY</button>
        </form>
        <div style="display:grid; gap:8px; margin-bottom:16px;">
          <div style="display:flex; justify-content:space-between;"><span>Subtotal</span><strong>${formatInr(totals.subtotal)}</strong></div>
          ${
            totals.discount > 0
              ? `<div style="display:flex; justify-content:space-between; color:var(--void-green);"><span>Promo (${escapeHtml(
                  state.promoCode.toUpperCase()
                )})</span><strong>-${formatInr(totals.discount)}</strong></div>`
              : ""
          }
          <div style="display:flex; justify-content:space-between;"><span>Shipping</span><strong>${
            totals.shipping === 0 ? "COMPLIMENTARY" : formatInr(totals.shipping)
          }</strong></div>
          <div style="display:flex; justify-content:space-between;"><span>GST (${Number(
            state.config.taxRatePercent
          )}%)</span><strong>${formatInr(totals.tax)}</strong></div>
          <div style="display:flex; justify-content:space-between; border-top:1px solid var(--void-border); padding-top:10px; font-size:18px;">
            <strong>TOTAL</strong><strong>${formatInr(totals.total)}</strong>
          </div>
        </div>
        <button id="btn-proceed-checkout" class="btn btn-primary" style="width:100%;">PROCEED TO CHECKOUT</button>
        ${
          !state.user
            ? `<div class="mono muted" style="margin-top:8px; text-align:center;">SIGN IN AT NEXT STEP — YOUR BAG IS PRESERVED</div>`
            : ""
        }
      </div>
    </div>
  `;
}

function renderAuthView() {
  const bagCount = state.cartItems.reduce((s, i) => s + Number(i.quantity || 1), 0);
  const totals = computeCartTotals();
  $("auth-heading").textContent =
    state.authReason === "CHECKOUT" ? "SIGN IN OR CREATE ACCOUNT TO CHECKOUT" : "SIGN IN TO YOUR ACCOUNT";
  $("auth-subtext").textContent =
    state.authReason === "CHECKOUT"
      ? "Sign in with Google to save your order to your private My Orders history and complete delivery details. Every item in your bag is preserved."
      : "Sign in with Google to view your profile, saved addresses, and live 7-stage order tracking.";

  const preserved = $("auth-preserved-bag");
  if (bagCount > 0) {
    preserved.classList.remove("hidden");
    preserved.innerHTML = `<div class="mono">PRESERVED BAG: ${bagCount} ITEM(S) · ${formatInr(totals.afterDiscount)}</div>`;
  } else {
    preserved.classList.add("hidden");
  }
}

function renderCheckout() {
  if (!state.user) return;
  if (state.cartItems.length === 0) {
    $("checkout-content").innerHTML = `<div class="panel"><p class="muted">Your bag is empty.</p><button class="btn btn-primary" data-route="shop">RETURN TO SHOP</button></div>`;
    return;
  }

  const totals = computeCartTotals();
  const f = state.checkoutForm;
  if (f.paymentMethod === "CARD" && state.config.cardCheckoutEnabled === false) {
    f.paymentMethod = "UPI";
  }
  if (f.paymentMethod === "COD" && !state.config.codEnabled) {
    f.paymentMethod = "UPI";
  }
  const savedAddressesHtml =
    state.addresses.length > 0
      ? `<div style="margin-bottom:14px;">
           <label class="field-label">PREFILL FROM SAVED ADDRESS</label>
           <div class="chip-row">${state.addresses
             .map(
               (a) =>
                 `<button type="button" class="chip" data-prefill-addr="${escapeHtml(a.id)}">${escapeHtml(a.label)} · ${escapeHtml(
                   a.city
                 )}</button>`
             )
             .join("")}</div>
         </div>`
      : "";

  $("checkout-content").innerHTML = `
    <div class="grid-checkout">
      <form id="checkout-form" class="panel" novalidate>
        <h3 style="margin-bottom:14px;">DELIVERY DETAILS</h3>
        ${savedAddressesHtml}
        <div class="grid-2">
          <div><label class="field-label">FULL NAME *</label><input type="text" id="chk-name" value="${escapeHtml(f.fullName)}" required /></div>
          <div><label class="field-label">EMAIL *</label><input type="email" id="chk-email" value="${escapeHtml(f.email)}" required /></div>
          <div><label class="field-label">PHONE NUMBER *</label><input type="tel" id="chk-phone" value="${escapeHtml(f.phone)}" required /></div>
          <div><label class="field-label">PIN CODE *</label><input type="text" id="chk-pin" value="${escapeHtml(f.pinCode)}" required /></div>
        </div>
        <div style="margin-top:12px;">
          <label class="field-label">STREET ADDRESS *</label>
          <input type="text" id="chk-street" value="${escapeHtml(f.streetAddress)}" required />
        </div>
        <div class="grid-2" style="margin-top:12px;">
          <div><label class="field-label">CITY *</label><input type="text" id="chk-city" value="${escapeHtml(f.city)}" required /></div>
          <div><label class="field-label">STATE *</label><input type="text" id="chk-state" value="${escapeHtml(f.stateName)}" required /></div>
        </div>
        <div style="margin-top:12px;">
          <label class="field-label">DELIVERY INSTRUCTIONS (OPTIONAL)</label>
          <input type="text" id="chk-notes" value="${escapeHtml(f.deliveryInstructions)}" />
        </div>

        <h3 style="margin:22px 0 10px;">PAYMENT METHOD</h3>
        <div class="chip-row" style="margin-bottom:12px;">
          <button type="button" class="chip ${f.paymentMethod === "UPI" ? "active" : ""}" data-pay-method="UPI">UPI</button>
          ${
            state.config.cardCheckoutEnabled !== false
              ? `<button type="button" class="chip ${f.paymentMethod === "CARD" ? "active" : ""}" data-pay-method="CARD">CREDIT / DEBIT CARD</button>`
              : ""
          }
          ${
            state.config.codEnabled
              ? `<button type="button" class="chip ${f.paymentMethod === "COD" ? "active" : ""}" data-pay-method="COD">CASH ON DELIVERY</button>`
              : ""
          }
        </div>
        ${
          f.paymentMethod === "UPI"
            ? (() => {
                const upiId = String(state.config.merchantUpiId || "").trim();
                const payeeName = String(state.config.merchantPayeeName || "NorthStar Devs").trim() || "NorthStar Devs";
                const upiUri = buildUpiPaymentUri(state.config, totals.total, "THE VOID LABEL");
                return `<div style="margin-bottom:14px;">
                  <label class="field-label">PREFERRED UPI APP</label>
                  <div class="chip-row" style="margin-bottom:12px;">
                    ${["GPAY", "PHONEPE", "PAYTM", "FAMAPP"]
                      .map((u) => `<button type="button" class="chip ${f.upiApp === u ? "active" : ""}" data-upi-app="${u}">${u === "FAMAPP" ? "FAMAPP" : u}</button>`)
                      .join("")}
                  </div>
                  ${
                    upiId
                      ? `<div style="border:1px solid var(--void-black); background:var(--void-ivory); padding:14px;">
                           <div class="mono" style="font-weight:700;">PAY VIA UPI · ${escapeHtml(payeeName.toUpperCase())}</div>
                           <div style="display:flex; gap:16px; flex-wrap:wrap; align-items:center; margin-top:10px;">
                             <div id="chk-upi-qr-wrap" class="hidden"></div>
                             <div style="flex:1; min-width:210px;">
                               <div class="mono muted" style="font-size:10px;">UPI ID</div>
                               <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap; margin:4px 0 10px;">
                                 <strong id="chk-upi-id-text" class="mono">${escapeHtml(upiId)}</strong>
                                 <button type="button" class="btn btn-sm" id="btn-copy-upi-id">COPY UPI ID</button>
                               </div>
                               <div class="mono muted" style="font-size:10px;">AMOUNT TO PAY</div>
                               <div style="font-size:18px; font-weight:700; margin-bottom:10px;">${formatInr(totals.total)}</div>
                               <a href="${escapeHtml(upiUri)}" class="btn btn-primary btn-sm" style="text-decoration:none;">OPEN UPI APP TO PAY</a>
                               <div class="muted" style="font-size:11px; margin-top:8px;">Step 1: Complete payment in FamApp / GPay / PhonePe / Paytm.<br/>Step 2: Paste your 12-digit UTR / Transaction ID below to place your order.</div>
                             </div>
                           </div>
                         </div>`
                      : `<div class="error-banner" style="margin:0;">
                           UPI checkout is temporarily unavailable because the store UPI ID is not configured in Admin Settings yet.
                         </div>`
                  }
                </div>`;
              })()
            : ""
        }
        ${
          f.paymentMethod === "CARD"
            ? (() => {
                const cardUrl = String(state.config.cardPaymentLinkUrl || "").trim();
                return isSafeHttpUrl(cardUrl)
                  ? `<div style="border:1px solid var(--void-black); background:var(--void-ivory); padding:14px; margin-bottom:14px;">
                       <div class="mono" style="font-weight:700;">HOSTED CREDIT / DEBIT CARD CHECKOUT</div>
                       <p class="muted" style="font-size:12px; margin:6px 0 10px;">Step 1: Pay <strong>${formatInr(
                         totals.total
                       )}</strong> securely via Visa, Mastercard, or RuPay on our hosted payment page.<br/>Step 2: Paste your payment receipt ID below to confirm your order.</p>
                       <a href="${escapeHtml(cardUrl)}" target="_blank" rel="noopener noreferrer" class="btn btn-primary btn-sm" style="text-decoration:none;">OPEN CARD CHECKOUT (${formatInr(
                      totals.total
                    )}) →</a>
                     </div>`
                  : `<div class="error-banner" style="margin:0 0 14px 0;">
                       Online Credit / Debit Card payments are not linked yet (add your Razorpay / Cashfree link in Admin Store Settings). Please pay via UPI${
                         state.config.codEnabled ? " or Cash on Delivery" : ""
                       }.
                     </div>`;
              })()
            : ""
        }
        ${
          f.paymentMethod === "COD"
            ? `<p class="muted">Cash on Delivery selected — payment will be collected upon delivery.</p>`
            : (() => {
                const upiReady = f.paymentMethod === "UPI" && Boolean(String(state.config.merchantUpiId || "").trim());
                const cardReady = f.paymentMethod === "CARD" && isSafeHttpUrl(state.config.cardPaymentLinkUrl);
                if (!upiReady && !cardReady) return "";
                return `<div>
                  <label class="field-label">${
                    f.paymentMethod === "UPI"
                      ? "12-DIGIT UTR / UPI TRANSACTION ID * (REQUIRED AFTER PAYING)"
                      : "PAYMENT RECEIPT / TRANSACTION ID * (REQUIRED AFTER PAYING)"
                  }</label>
                  <input type="text" id="chk-pay-ref" required minlength="${f.paymentMethod === "UPI" ? "10" : "6"}" maxlength="64" placeholder="${
                  f.paymentMethod === "UPI" ? "e.g. 432198765432 (after paying via UPI)" : "e.g. pay_... (after paying on card page)"
                }" value="${escapeHtml(f.paymentReference)}" />
                  <label style="display:flex; gap:10px; align-items:flex-start; margin-top:12px; padding:10px 12px; border:1px solid var(--void-border); background:var(--void-ivory); cursor:pointer; font-size:12px;">
                    <input type="checkbox" id="chk-pay-confirm" ${f.paymentConfirmed ? "checked" : ""} style="width:auto; min-height:auto; margin-top:3px;" />
                    <span>I have completed the ${
                      f.paymentMethod === "UPI" ? "UPI payment" : "card payment"
                    } and entered my genuine ${
                  f.paymentMethod === "UPI" ? "UTR / Transaction ID" : "Payment Receipt ID"
                } above.</span>
                  </label>
                </div>`;
              })()
        }

        <div id="chk-error" class="error-banner ${state.checkoutError ? "" : "hidden"}" style="margin-top:12px;">${escapeHtml(
          state.checkoutError || ""
        )}</div>

        ${(() => {
          const canPay =
            f.paymentMethod === "COD" ||
            (f.paymentMethod === "UPI" && Boolean(String(state.config.merchantUpiId || "").trim())) ||
            (f.paymentMethod === "CARD" && isSafeHttpUrl(state.config.cardPaymentLinkUrl));
          const btnText = state.isSubmittingOrder
            ? "PLACING ORDER..."
            : !canPay
            ? f.paymentMethod === "CARD"
              ? "CARD GATEWAY NOT LINKED — CHOOSE UPI"
              : "UPI NOT CONFIGURED YET"
            : f.paymentMethod === "COD"
            ? `PLACE COD ORDER · ${formatInr(totals.total)}`
            : f.paymentMethod === "CARD"
            ? `VERIFY RECEIPT & PLACE ORDER · ${formatInr(totals.total)}`
            : `VERIFY UTR & PLACE ORDER · ${formatInr(totals.total)}`;
          return `<button type="submit" class="btn btn-primary" style="width:100%; margin-top:18px;" ${
            state.isSubmittingOrder || !canPay ? "disabled" : ""
          }>${btnText}</button>`;
        })()}
      </form>

      <div class="panel">
        <h3 style="margin-bottom:12px;">BAG (${state.cartItems.reduce((s, i) => s + Number(i.quantity || 1), 0)})</h3>
        ${state.cartItems
          .map(
            (i) =>
              `<div style="display:flex; justify-content:space-between; margin-bottom:8px;"><span>${escapeHtml(i.productName)} (${escapeHtml(
                i.selectedSize
              )} · ×${Number(i.quantity)})</span><strong>${formatInr(Number(i.unitPriceInr) * Number(i.quantity))}</strong></div>`
          )
          .join("")}
        <hr style="border:none; border-top:1px solid var(--void-border); margin:12px 0;" />
        <div style="display:grid; gap:6px;">
          <div style="display:flex; justify-content:space-between;"><span>Subtotal</span><span>${formatInr(totals.subtotal)}</span></div>
          ${totals.discount > 0 ? `<div style="display:flex; justify-content:space-between;"><span>Discount</span><span>-${formatInr(totals.discount)}</span></div>` : ""}
          <div style="display:flex; justify-content:space-between;"><span>Shipping</span><span>${totals.shipping === 0 ? "FREE" : formatInr(totals.shipping)}</span></div>
          <div style="display:flex; justify-content:space-between;"><span>GST</span><span>${formatInr(totals.tax)}</span></div>
          <div style="display:flex; justify-content:space-between; font-size:18px; font-weight:700; margin-top:6px;"><span>Total</span><span>${formatInr(totals.total)}</span></div>
        </div>
      </div>
    </div>
  `;

  if (f.paymentMethod === "UPI" && state.config.merchantUpiId) {
    const qrEl = $("chk-upi-qr-wrap");
    const upiUri = buildUpiPaymentUri(state.config, totals.total, "THE VOID LABEL");
    renderUpiQrIntoElement(qrEl, upiUri);
  }
}

function renderAccount() {
  if (!state.user) return;
  $("account-greeting").textContent = `WELCOME, ${(state.profile?.displayName || state.user.displayName || "MEMBER").toUpperCase()}`;
  document.querySelectorAll("[data-acct-tab]").forEach((b) => b.classList.toggle("active", b.dataset.acctTab === state.accountTab));
  $("acct-tab-orders").classList.toggle("hidden", state.accountTab !== "orders");
  $("acct-tab-profile").classList.toggle("hidden", state.accountTab !== "profile");

  if (state.orders.length === 0) {
    $("acct-tab-orders").innerHTML = `<div class="panel"><p class="muted">You haven't placed any orders yet.</p><button class="btn btn-primary" data-route="shop">START SHOPPING</button></div>`;
  } else {
    $("acct-tab-orders").innerHTML = state.orders
      .map(
        (o) => `
      <div class="panel" style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:12px;">
        <div>
          <div class="mono muted">${formatTimestamp(o.createdAt)} · ${escapeHtml(o.id)}</div>
          <h3 style="margin:4px 0;">${escapeHtml(o.orderNumber)} — ${formatInr(o.totalInr)}</h3>
          <div class="muted">${(o.items || []).length} item(s) · ${escapeHtml(o.paymentMethod)}</div>
        </div>
        <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
          <span class="badge badge-neutral">${escapeHtml(PAYMENT_STATUS_LABELS[o.paymentStatus] || o.paymentStatus)}</span>
          <span class="badge badge-paid">${escapeHtml(
            TRACKING_STAGES.find((t) => t.key === o.fulfillmentStatus)?.label || o.fulfillmentStatus
          )}</span>
          <button class="btn btn-primary btn-sm" data-open-order="${escapeHtml(o.id)}">TRACK ORDER</button>
        </div>
      </div>`
      )
      .join("");
  }

  $("acct-tab-profile").innerHTML = `
    <div class="grid-2">
      <form id="profile-form" class="panel">
        <h3 style="margin-bottom:12px;">PROFILE DETAILS</h3>
        <label class="field-label">NAME</label>
        <input type="text" id="prof-name" value="${escapeHtml(state.profile?.displayName || state.user.displayName || "")}" required />
        <label class="field-label" style="margin-top:10px;">EMAIL</label>
        <input type="email" value="${escapeHtml(state.profile?.email || state.user.email || "")}" disabled />
        <label class="field-label" style="margin-top:10px;">PHONE</label>
        <input type="tel" id="prof-phone" value="${escapeHtml(state.profile?.phone || "")}" />
        <button type="submit" class="btn btn-primary" style="margin-top:14px;">SAVE PROFILE</button>
      </form>
      <div class="panel">
        <h3 style="margin-bottom:12px;">SAVED ADDRESSES (${state.addresses.length})</h3>
        ${
          state.addresses.length === 0
            ? `<p class="muted">No saved addresses yet. Add one during checkout.</p>`
            : state.addresses
                .map(
                  (a) => `
              <div style="border:1px solid var(--void-border); padding:10px; margin-bottom:8px; display:flex; justify-content:space-between; gap:10px;">
                <div><strong>${escapeHtml(a.label)}</strong> · ${escapeHtml(a.fullName)}<br /><span class="muted">${escapeHtml(
                    a.streetAddress
                  )}, ${escapeHtml(a.city)}, ${escapeHtml(a.stateName)} ${escapeHtml(a.pinCode)}</span></div>
                <button class="btn btn-sm btn-danger" data-del-addr="${escapeHtml(a.id)}">DELETE</button>
              </div>`
                )
                .join("")
        }
      </div>
    </div>
  `;
}

function renderOrderDetail() {
  const order = state.orders.find((o) => o.id === state.selectedOrderId);
  if (!order) {
    $("order-detail-content").innerHTML = `<div class="panel"><p class="muted">Order not found.</p></div>`;
    return;
  }

  const currentIdx = TRACKING_STAGES.findIndex((s) => s.key === order.fulfillmentStatus);
  const timelineHtml =
    order.fulfillmentStatus === "CANCELLED"
      ? `<div class="error-banner">This order has been cancelled.</div>`
      : `<div class="timeline">${TRACKING_STAGES.map((st, idx) => {
          const ts = order[st.field];
          const isDone = idx < currentIdx || (order.fulfillmentStatus === "DELIVERED" && idx === 6);
          const isCur = idx === currentIdx && order.fulfillmentStatus !== "DELIVERED";
          return `
          <div class="timeline-step ${isCur ? "current" : isDone ? "done" : ""}">
            <strong>${escapeHtml(st.label)}</strong>
            <span class="mono">${ts ? formatTimestamp(ts) : isDone || isCur ? "Recorded" : "Pending"}</span>
          </div>`;
        }).join("")}</div>`;

  $("order-detail-content").innerHTML = `
    <div class="panel">
      <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:12px;">
        <div>
          <div class="mono muted">ORDER ID: ${escapeHtml(order.id)} · PLACED ${formatTimestamp(order.createdAt)}</div>
          <h2 style="margin-top:4px;">${escapeHtml(order.orderNumber)}</h2>
        </div>
        <div style="text-align:right;">
          <div style="font-size:22px; font-weight:700;">${formatInr(order.totalInr)}</div>
          <span class="badge badge-neutral">${escapeHtml(PAYMENT_STATUS_LABELS[order.paymentStatus] || order.paymentStatus)}</span>
        </div>
      </div>

      <h3 style="margin:20px 0 8px;">ORDER TRACKING TIMELINE</h3>
      ${timelineHtml}

      ${
        order.trackingNumber
          ? `<div class="panel" style="margin-top:14px; background:var(--void-paper);">
               <div class="mono">COURIER DISPATCH</div>
               <strong>${escapeHtml(order.courierName || "Courier")}</strong> · Tracking AWB: <code>${escapeHtml(
              order.trackingNumber
            )}</code>
             </div>`
          : ""
      }

      <h3 style="margin:20px 0 10px;">ITEMS &amp; PRICE BREAKDOWN</h3>
      ${(order.items || [])
        .map(
          (i) =>
            `<div style="display:flex; justify-content:space-between; padding:8px 0; border-bottom:1px solid var(--void-border);">
               <span><strong>${escapeHtml(i.productName)}</strong> · Size ${escapeHtml(i.selectedSize)} · ${escapeHtml(
              i.selectedColor
            )} × ${Number(i.quantity)}</span>
               <strong>${formatInr(Number(i.unitPriceInr) * Number(i.quantity))}</strong>
             </div>`
        )
        .join("")}
      <div style="margin-top:12px; display:grid; gap:4px;">
        <div style="display:flex; justify-content:space-between;"><span>Subtotal</span><span>${formatInr(order.subtotalInr)}</span></div>
        ${Number(order.discountInr) > 0 ? `<div style="display:flex; justify-content:space-between;"><span>Discount</span><span>-${formatInr(order.discountInr)}</span></div>` : ""}
        <div style="display:flex; justify-content:space-between;"><span>Shipping</span><span>${formatInr(order.shippingInr)}</span></div>
        <div style="display:flex; justify-content:space-between;"><span>GST / Taxes</span><span>${formatInr(order.taxInr)}</span></div>
        <div style="display:flex; justify-content:space-between; font-weight:700; font-size:17px;"><span>Final Amount Paid</span><span>${formatInr(order.totalInr)}</span></div>
      </div>

      <div style="margin-top:16px;">
        <div class="mono muted">SHIPPING ADDRESS</div>
        <div>${escapeHtml(order.customerName)} · ${escapeHtml(order.customerPhone)}</div>
        <div class="muted">${escapeHtml(order.streetAddress)}, ${escapeHtml(order.city)}, ${escapeHtml(
    order.stateName
  )} ${escapeHtml(order.pinCode)}</div>
      </div>

      ${
        order.paymentStatus === "PENDING_VERIFICATION"
          ? `<button class="btn btn-danger" style="margin-top:18px;" id="btn-cancel-pending-order" data-order-id="${escapeHtml(
              order.id
            )}">CANCEL PENDING ORDER</button>`
          : ""
      }
    </div>
  `;
}

function renderRoute() {
  if (state.route === "home") renderHome();
  else if (state.route === "shop") renderShop();
  else if (state.route === "collections") renderCollections();
  else if (state.route === "about") renderAbout();
  else if (state.route === "product") renderProductDetail();
  else if (state.route === "wishlist") renderWishlist();
  else if (state.route === "cart") renderCart();
  else if (state.route === "auth") renderAuthView();
  else if (state.route === "checkout") renderCheckout();
  else if (state.route === "account") renderAccount();
  else if (state.route === "order-detail") renderOrderDetail();
}

function renderCurrentAndHome() {
  renderHome();
  if (state.route !== "home") renderRoute();
}

// ============================================================================
// CHECKOUT ORDER SUBMISSION & CUSTOMER ACTIONS
// ============================================================================
async function submitCheckoutOrder(e) {
  e.preventDefault();
  if (!state.user || state.isSubmittingOrder || state.cartItems.length === 0) return;

  syncCheckoutFormState();
  state.checkoutError = "";
  const showChkErr = (msg) => {
    state.checkoutError = msg;
    const errEl = $("chk-error");
    if (errEl) {
      errEl.textContent = msg;
      errEl.classList.remove("hidden");
    }
    showToast(msg);
  };

  const name = $("chk-name").value.trim().slice(0, 80);
  const email = $("chk-email").value.trim().slice(0, 120);
  const phone = $("chk-phone").value.trim().slice(0, 20);
  const street = $("chk-street").value.trim().slice(0, 200);
  const city = $("chk-city").value.trim().slice(0, 60);
  const stateName = $("chk-state").value.trim().slice(0, 60);
  const pin = $("chk-pin").value.trim().slice(0, 12);
  const notes = $("chk-notes").value.trim().slice(0, 200);
  const rawPayRef = ($("chk-pay-ref")?.value || "").trim().slice(0, 128);
  const payMethod = state.checkoutForm.paymentMethod;

  if (!name || phone.length < 6 || street.length < 3 || !city || !stateName || pin.length < 4) {
    showChkErr("Please complete all required delivery fields.");
    return;
  }

  let payRef = rawPayRef;
  if (payMethod === "UPI") {
    if (!String(state.config.merchantUpiId || "").trim()) {
      showChkErr("UPI checkout is not configured yet in Admin Settings.");
      return;
    }
    payRef = rawPayRef.replace(/\s+/g, "");
    const looksLikeDummy = /^([a-z0-9])\1+$/i.test(payRef) || /^(01234567|12345678|1234567890|98765432)/.test(payRef);
    if (!/^[A-Za-z0-9]{10,35}$/.test(payRef) || looksLikeDummy) {
      showChkErr("Complete UPI payment first and enter your genuine 12-digit UTR / Transaction ID from your UPI app.");
      return;
    }
    if (!state.checkoutForm.paymentConfirmed) {
      showChkErr("Please tick the confirmation box confirming you completed the UPI payment.");
      return;
    }
  } else if (payMethod === "CARD") {
    if (!isSafeHttpUrl(state.config.cardPaymentLinkUrl)) {
      showChkErr("Online card checkout link is not configured yet. Please select UPI or Cash on Delivery.");
      return;
    }
    if (!/^[A-Za-z0-9_-]{6,64}$/.test(rawPayRef)) {
      showChkErr("Complete card payment on the hosted checkout link first and enter your Payment / Receipt ID.");
      return;
    }
    if (!state.checkoutForm.paymentConfirmed) {
      showChkErr("Please tick the confirmation box confirming you completed the card payment.");
      return;
    }
  } else if (payMethod === "COD") {
    if (!state.config.codEnabled) {
      showChkErr("Cash on Delivery is disabled.");
      return;
    }
  } else {
    showChkErr("Please select a valid payment method.");
    return;
  }

  state.isSubmittingOrder = true;
  renderCheckout();

  try {
    const uid = state.user.uid;
    const totals = computeCartTotals();
    const idempotencyKey = `${uid.slice(0, 8)}_${Date.now()}`;
    const orderId = `ord_${idempotencyKey}`;
    const orderNumber = `TVL-${String(Date.now()).slice(-6)}`;
    const nowTs = Timestamp.fromMillis(Date.now() - 1000);
    const payStatus = state.checkoutForm.paymentMethod === "COD" ? "COD_PENDING" : "PENDING_VERIFICATION";

    const itemMaps = state.cartItems.slice(0, 25).map((item) => {
      const m = {
        productId: item.productId,
        productName: item.productName,
        selectedSize: item.selectedSize,
        selectedColor: item.selectedColor,
        quantity: Number(item.quantity || 1),
        unitPriceInr: Number(item.unitPriceInr || 0),
        fallbackKey: item.fallbackKey || "none",
        qikinkSkuMapping: item.qikinkSku || "",
        qikinkDesignMapping: ""
      };
      if (item.imageUrl) m.imageUrl = item.imageUrl;
      return m;
    });

    await setDoc(doc(db, "orders", orderId), {
      userId: uid,
      orderNumber,
      customerName: name,
      customerEmail: email,
      customerPhone: phone,
      streetAddress: street,
      city,
      stateName,
      pinCode: pin,
      deliveryInstructions: notes,
      items: itemMaps,
      subtotalInr: totals.subtotal,
      shippingInr: totals.shipping,
      taxInr: totals.tax,
      discountInr: totals.discount,
      promoCode: state.promoCode.toUpperCase(),
      totalInr: totals.total,
      paymentMethod: state.checkoutForm.paymentMethod,
      upiApp: state.checkoutForm.paymentMethod === "UPI" ? state.checkoutForm.upiApp : "",
      paymentStatus: payStatus,
      paymentReference: payRef,
      fulfillmentStatus: "ORDER_CONFIRMED",
      qikinkSyncStatus: "NOT_SUBMITTED",
      courierName: "",
      trackingNumber: "",
      idempotencyKey,
      statusHistory: [
        {
          status: "ORDER_CONFIRMED",
          label: "Order placed",
          note: `Order ${orderNumber} placed on web storefront`,
          actorUid: uid,
          occurredAt: nowTs
        }
      ],
      paymentEvents: [
        {
          status: payStatus,
          method: state.checkoutForm.paymentMethod,
          reference: payRef,
          note: PAYMENT_STATUS_LABELS[payStatus],
          occurredAt: nowTs
        }
      ],
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    });

    const batch = writeBatch(db);
    state.cartItems.forEach((item) => {
      batch.delete(doc(db, "users", uid, "cart", item.id));
    });
    await batch.commit();

    saveGuestPromo("");
    state.promoCode = "";
    state.checkoutForm.paymentReference = "";
    state.checkoutForm.paymentConfirmed = false;
    state.selectedOrderId = orderId;
    showToast(`Order ${orderNumber} placed!`);
    navigate("order-detail", { orderId });
  } catch (err) {
    showToast(`Order failed: ${err.message}`);
  } finally {
    state.isSubmittingOrder = false;
  }
}

// ============================================================================
// AUTH ACTIONS & EVENTS
// ============================================================================
async function signInCustomerWithGoogle() {
  $("auth-error").classList.add("hidden");
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account" });
  try {
    await signInWithPopup(auth, provider);
  } catch (err) {
    if (err.code === "auth/popup-blocked" || err.code === "auth/operation-not-supported-in-this-environment") {
      await signInWithRedirect(auth, provider);
    } else {
      $("auth-error").textContent = err.message;
      $("auth-error").classList.remove("hidden");
    }
  }
}

function wireEvents() {
  $("btn-mobile-menu").addEventListener("click", () => $("mobile-drawer").classList.remove("hidden"));
  $("btn-close-drawer").addEventListener("click", () => $("mobile-drawer").classList.add("hidden"));
  $("mobile-drawer").addEventListener("click", (e) => {
    if (e.target === $("mobile-drawer")) $("mobile-drawer").classList.add("hidden");
  });

  $("btn-nav-account").addEventListener("click", () => navigate("account", { acctTab: "orders" }));
  $("btn-drawer-orders").addEventListener("click", () => {
    $("mobile-drawer").classList.add("hidden");
    navigate("account", { acctTab: "orders" });
  });
  $("btn-drawer-account").addEventListener("click", () => {
    $("mobile-drawer").classList.add("hidden");
    navigate("account", { acctTab: "profile" });
  });

  $("btn-pdp-back").addEventListener("click", () => navigate("shop"));
  $("btn-order-back").addEventListener("click", () => navigate("account", { acctTab: "orders" }));
  $("btn-customer-google-signin").addEventListener("click", signInCustomerWithGoogle);
  $("btn-auth-continue-guest").addEventListener("click", () => navigate("home"));
  $("btn-customer-signout").addEventListener("click", async () => {
    await signOut(auth);
    navigate("home");
    showToast("Signed out");
  });

  $("btn-close-info-modal").addEventListener("click", () => $("info-modal").classList.add("hidden"));

  $("newsletter-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = $("newsletter-email").value.trim().toLowerCase();
    if (!state.user) {
      state.authReason = "ACCOUNT";
      state.pendingPostAuthRoute = "home";
      navigate("auth");
      showToast("Sign in with Google to activate dispatches");
      return;
    }
    const safeId = email.replace(/[^a-zA-Z0-9_\-]/g, "_").slice(0, 120);
    await setDoc(doc(db, "newsletter_subscribers", safeId), {
      userId: state.user.uid,
      email,
      createdAt: serverTimestamp()
    });
    $("newsletter-email").value = "";
    showToast("Subscribed to THE VOID LABEL dispatches");
  });

  $("shop-search").addEventListener("input", (e) => {
    state.shopFilters.query = e.target.value;
    renderShop();
  });
  $("shop-sort").addEventListener("change", (e) => {
    state.shopFilters.sort = e.target.value;
    renderShop();
  });
  $("shop-size-filter").addEventListener("change", (e) => {
    state.shopFilters.size = e.target.value;
    renderShop();
  });

  document.body.addEventListener("click", async (e) => {
    const routeBtn = e.target.closest("[data-route]");
    if (routeBtn) {
      if (routeBtn.dataset.route === "shop" && routeBtn.id === "btn-nav-search") {
        state.shopFilters.category = "ALL";
      }
      navigate(routeBtn.dataset.route);
      return;
    }

    const drawerRoute = e.target.closest("[data-drawer-route]");
    if (drawerRoute) {
      $("mobile-drawer").classList.add("hidden");
      navigate(drawerRoute.dataset.drawerRoute);
      return;
    }

    const colBtn = e.target.closest("[data-open-col]");
    if (colBtn) {
      navigate("shop", { category: colBtn.dataset.openCol });
      return;
    }

    const shopCat = e.target.closest("[data-shop-cat]");
    if (shopCat) {
      state.shopFilters.category = shopCat.dataset.shopCat;
      renderShop();
      return;
    }

    const prodOpen = e.target.closest("[data-open-product]");
    if (prodOpen) {
      navigate("product", { productId: prodOpen.dataset.openProduct });
      return;
    }

    const quickAdd = e.target.closest("[data-quick-add]");
    if (quickAdd) {
      const p = state.products.find((x) => x.id === quickAdd.dataset.quickAdd);
      if (p) await addToCart(p, quickAdd.dataset.size, quickAdd.dataset.color, 1);
      return;
    }

    const wishBtn = e.target.closest("[data-toggle-wish]");
    if (wishBtn) {
      const p = state.products.find((x) => x.id === wishBtn.dataset.toggleWish);
      if (p) await toggleWishlist(p);
      return;
    }

    const pdpColor = e.target.closest("[data-pdp-color]");
    if (pdpColor) {
      state.selectedColor = pdpColor.dataset.pdpColor;
      state.selectedGalleryIndex = 0;
      renderProductDetail();
      return;
    }

    const pdpSize = e.target.closest("[data-pdp-size]");
    if (pdpSize) {
      state.selectedSize = pdpSize.dataset.pdpSize;
      renderProductDetail();
      return;
    }

    const pdpThumb = e.target.closest("[data-pdp-thumb]");
    if (pdpThumb) {
      state.selectedGalleryIndex = Number(pdpThumb.dataset.pdpThumb);
      renderProductDetail();
      return;
    }

    if (e.target.id === "btn-pdp-add") {
      const p = state.products.find((x) => x.id === state.selectedProductId);
      if (p) await addToCart(p, state.selectedSize, state.selectedColor, 1);
      return;
    }

    if (e.target.id === "btn-pdp-buy") {
      const p = state.products.find((x) => x.id === state.selectedProductId);
      if (p) {
        const added = await addToCart(p, state.selectedSize, state.selectedColor, 1);
        if (added) navigate("checkout");
      }
      return;
    }

    if (e.target.id === "btn-pdp-wish") {
      const p = state.products.find((x) => x.id === state.selectedProductId);
      if (p) await toggleWishlist(p);
      return;
    }

    const decBtn = e.target.closest("[data-cart-dec]");
    if (decBtn) return updateCartQty(decBtn.dataset.cartDec, -1);

    const incBtn = e.target.closest("[data-cart-inc]");
    if (incBtn) return updateCartQty(incBtn.dataset.cartInc, 1);

    const delBtn = e.target.closest("[data-cart-del]");
    if (delBtn) return removeCartItem(delBtn.dataset.cartDel);

    if (e.target.id === "btn-proceed-checkout") {
      navigate("checkout");
      return;
    }

    const prefillAddr = e.target.closest("[data-prefill-addr]");
    if (prefillAddr) {
      const a = state.addresses.find((x) => x.id === prefillAddr.dataset.prefillAddr);
      if (a) {
        Object.assign(state.checkoutForm, {
          fullName: a.fullName || "",
          phone: a.phone || "",
          streetAddress: a.streetAddress || "",
          city: a.city || "",
          stateName: a.stateName || "",
          pinCode: a.pinCode || "",
          deliveryInstructions: a.deliveryInstructions || ""
        });
        renderCheckout();
      }
      return;
    }

    const payMethod = e.target.closest("[data-pay-method]");
    if (payMethod) {
      syncCheckoutFormState();
      state.checkoutError = "";
      state.checkoutForm.paymentMethod = payMethod.dataset.payMethod;
      state.checkoutForm.paymentConfirmed = false;
      renderCheckout();
      return;
    }

    const upiBtn = e.target.closest("[data-upi-app]");
    if (upiBtn) {
      syncCheckoutFormState();
      state.checkoutForm.upiApp = upiBtn.dataset.upiApp;
      renderCheckout();
      return;
    }

    if (e.target.id === "btn-copy-upi-id") {
      const upiId = String(state.config.merchantUpiId || "").trim();
      if (upiId && navigator.clipboard?.writeText) {
        await navigator.clipboard.writeText(upiId);
        showToast(`Copied UPI ID: ${upiId}`);
      }
      return;
    }

    const acctTab = e.target.closest("[data-acct-tab]");
    if (acctTab) {
      state.accountTab = acctTab.dataset.acctTab;
      renderAccount();
      return;
    }

    const openOrder = e.target.closest("[data-open-order]");
    if (openOrder) {
      navigate("order-detail", { orderId: openOrder.dataset.openOrder });
      return;
    }

    const delAddr = e.target.closest("[data-del-addr]");
    if (delAddr && state.user) {
      await deleteDoc(doc(db, "users", state.user.uid, "addresses", delAddr.dataset.delAddr));
      showToast("Address deleted");
      return;
    }

    if (e.target.id === "btn-cancel-pending-order" && state.user) {
      const oid = e.target.dataset.orderId;
      await updateDoc(doc(db, "orders", oid), {
        paymentStatus: "CANCELLED",
        fulfillmentStatus: "CANCELLED",
        updatedAt: serverTimestamp()
      });
      showToast("Pending order cancelled");
      return;
    }

    const policyBtn = e.target.closest("[data-policy]");
    if (policyBtn) {
      const p = POLICY_COPY[policyBtn.dataset.policy];
      if (p) {
        $("info-modal-title").textContent = p.title;
        $("info-modal-body").innerHTML = `<p style="white-space:pre-line; margin:0;">${escapeHtml(p.body)}</p>`;
        $("info-modal").classList.remove("hidden");
      }
    }
  });

  document.body.addEventListener("submit", async (e) => {
    if (e.target.id === "promo-form") {
      e.preventDefault();
      const code = $("promo-input").value.trim().toUpperCase();
      if (code === "VOID10" || code === "") {
        state.promoCode = code;
        saveGuestPromo(code);
        renderCart();
        showToast(code ? "VOID10 applied (10% off)" : "Promo cleared");
      } else {
        showToast("Invalid promo code (try VOID10)");
      }
    } else if (e.target.id === "checkout-form") {
      await submitCheckoutOrder(e);
    } else if (e.target.id === "profile-form" && state.user) {
      e.preventDefault();
      await updateDoc(doc(db, "users", state.user.uid), {
        displayName: $("prof-name").value.trim().slice(0, 80),
        phone: $("prof-phone").value.trim().slice(0, 20),
        updatedAt: serverTimestamp()
      });
      showToast("Profile updated");
    }
  });
}

// ============================================================================
// BOOTSTRAP
// ============================================================================
wireEvents();
startPublicCatalogStreams();

onAuthStateChanged(auth, async (user) => {
  state.user = user;
  if (!user) {
    stopUserStreams();
    state.profile = null;
    state.addresses = [];
    state.orders = [];
    state.cartItems = loadGuestCart();
    state.wishlist = loadGuestWishlist();
    updateHeaderCounts();
    renderAnnouncementAndBrandCopy();
    renderRoute();
    return;
  }

  updateHeaderCounts();
  await ensureUserProfileAndStreams(user);
  if (state.pendingPostAuthRoute) {
    const target = state.pendingPostAuthRoute;
    state.pendingPostAuthRoute = null;
    navigate(target);
  } else if (state.route === "auth") {
    navigate("account", { acctTab: "orders" });
  } else {
    renderRoute();
  }
});
