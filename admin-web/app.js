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
  updateDoc
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";

// ============================================================================
// FIREBASE CONFIGURATION (Synced with app/google-services.json & strings.xml)
// ============================================================================
const FIREBASE_CONFIG = {
  apiKey: "AIzaSyB4h_wxOQIPrNF9oSP6C0tUB72gXQ9y_1c",
  authDomain: "gen-lang-client-0124116212.firebaseapp.com",
  projectId: "gen-lang-client-0124116212",
  storageBucket: "gen-lang-client-0124116212.firebasestorage.app",
  messagingSenderId: "858013198367",
  appId: "1:858013198367:web:voidlabeladmin"
};

const FIRESTORE_DATABASE_ID =
  "ai-studio-android-thevoidl-f914b57e-53ac-4c67-90c9-71488433c757";
const DESIGNATED_OWNER_EMAIL = "randomguyxd26@gmail.com";

const app = initializeApp(FIREBASE_CONFIG);
const auth = getAuth(app);
const db = getFirestore(app, FIRESTORE_DATABASE_ID);

// ============================================================================
// QIKINK MANUFACTURER SIZE SPEC PRESETS & DEFAULT SEED CATALOG
// ============================================================================
const QIKINK_PRESETS = {
  REGULAR_TEE: {
    label: "Qikink Regular T-shirt",
    fitType: "Regular Fit",
    fitNote:
      "Classic Indian round-neck cut. Take your true size for a clean shoulder line, or size up one for a looser drape.",
    sourceLabel: "Source: Qikink Official Unisex T-shirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "36\"", shoulderIn: "16\"", lengthIn: "25\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "S", chestIn: "38\"", shoulderIn: "17\"", lengthIn: "26\"", sleeveIn: "7.5\"", waistIn: "", outseamIn: "" },
      { size: "M", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "26.5\"", sleeveIn: "8\"", waistIn: "", outseamIn: "" },
      { size: "L", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "27\"", sleeveIn: "8.5\"", waistIn: "", outseamIn: "" },
      { size: "XL", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "27.5\"", sleeveIn: "9\"", waistIn: "", outseamIn: "" },
      { size: "XXL", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "28\"", sleeveIn: "9.5\"", waistIn: "", outseamIn: "" },
      { size: "3XL", chestIn: "48\"", shoulderIn: "", lengthIn: "28.5\"", sleeveIn: "10\"", waistIn: "", outseamIn: "" }
    ]
  },
  OVERSIZED_TEE: {
    label: "Qikink Oversized T-shirt",
    fitType: "Oversized Fit",
    fitNote:
      "Dropped-shoulder boxy streetwear cut with generous chest width and elongated half-sleeves. Take your true size for the intended oversized silhouette.",
    sourceLabel: "Source: Qikink Official Unisex Oversized T-shirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "27\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "S", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "28\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "M", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "29\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "L", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "30\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XL", chestIn: "48\"", shoulderIn: "22\"", lengthIn: "31\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XXL", chestIn: "50\"", shoulderIn: "23\"", lengthIn: "32\"", sleeveIn: "", waistIn: "", outseamIn: "" }
    ]
  },
  OVERSIZED_HOODIE: {
    label: "Qikink Oversized Hoodie",
    fitType: "Oversized Fit",
    fitNote:
      "Heavyweight drop-shoulder hoodie cut for a roomy torso and structured hood drape. Shoulder width is integrated into the drop-shoulder pattern.",
    sourceLabel: "Source: Qikink Official Oversized Hoodie Spec (±0.5\" tolerance)",
    rows: [
      { size: "S", chestIn: "40\"", shoulderIn: "", lengthIn: "27\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "M", chestIn: "42\"", shoulderIn: "", lengthIn: "28\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "L", chestIn: "44\"", shoulderIn: "", lengthIn: "29\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XL", chestIn: "46\"", shoulderIn: "", lengthIn: "30\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XXL", chestIn: "48\"", shoulderIn: "", lengthIn: "31\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "3XL", chestIn: "50\"", shoulderIn: "", lengthIn: "32\"", sleeveIn: "", waistIn: "", outseamIn: "" }
    ]
  },
  UNISEX_SWEATSHIRT: {
    label: "Qikink Unisex Sweatshirt",
    fitType: "Relaxed Fit",
    fitNote:
      "Structured crewneck fleece sweatshirt with ribbed cuffs and hem. True to size for a relaxed everyday silhouette; size up for a boxier layer.",
    sourceLabel: "Source: Qikink Official Unisex Sweatshirt Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "38\"", shoulderIn: "", lengthIn: "25\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "S", chestIn: "40\"", shoulderIn: "", lengthIn: "26\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "M", chestIn: "42\"", shoulderIn: "", lengthIn: "27\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "L", chestIn: "44\"", shoulderIn: "", lengthIn: "28\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XL", chestIn: "46\"", shoulderIn: "", lengthIn: "29\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "XXL", chestIn: "48\"", shoulderIn: "", lengthIn: "30\"", sleeveIn: "", waistIn: "", outseamIn: "" },
      { size: "3XL", chestIn: "50\"", shoulderIn: "", lengthIn: "31\"", sleeveIn: "", waistIn: "", outseamIn: "" }
    ]
  },
  JOGGERS_PANTS: {
    label: "Qikink Unisex Joggers / Bottoms",
    fitType: "Relaxed Fit",
    fitNote:
      "Sized by relaxed garment waist and full outseam length. Drawcord waistband accommodates subtle waist adjustment.",
    sourceLabel: "Source: Qikink Official Unisex Joggers Spec (±0.5\" tolerance)",
    rows: [
      { size: "S", chestIn: "", shoulderIn: "", lengthIn: "", sleeveIn: "", waistIn: "30\"", outseamIn: "38\"" },
      { size: "M", chestIn: "", shoulderIn: "", lengthIn: "", sleeveIn: "", waistIn: "32\"", outseamIn: "38\"" },
      { size: "L", chestIn: "", shoulderIn: "", lengthIn: "", sleeveIn: "", waistIn: "34\"", outseamIn: "40\"" },
      { size: "XL", chestIn: "", shoulderIn: "", lengthIn: "", sleeveIn: "", waistIn: "36\"", outseamIn: "41\"" },
      { size: "XXL", chestIn: "", shoulderIn: "", lengthIn: "", sleeveIn: "", waistIn: "38\"", outseamIn: "42\"" }
    ]
  },
  VARSITY_JACKET: {
    label: "Qikink Varsity Outerwear Jacket",
    fitType: "Relaxed Layering Fit",
    fitNote: "Cut with room across the chest and sleeves for layering over tees or midweight sweatshirts.",
    sourceLabel: "Source: Qikink Official Varsity Jacket Spec (±0.5\" tolerance)",
    rows: [
      { size: "XS", chestIn: "38\"", shoulderIn: "17\"", lengthIn: "25\"", sleeveIn: "21.5\"", waistIn: "", outseamIn: "" },
      { size: "S", chestIn: "40\"", shoulderIn: "18\"", lengthIn: "26\"", sleeveIn: "22.5\"", waistIn: "", outseamIn: "" },
      { size: "M", chestIn: "42\"", shoulderIn: "19\"", lengthIn: "27\"", sleeveIn: "23.5\"", waistIn: "", outseamIn: "" },
      { size: "L", chestIn: "44\"", shoulderIn: "20\"", lengthIn: "28\"", sleeveIn: "24.5\"", waistIn: "", outseamIn: "" },
      { size: "XL", chestIn: "46\"", shoulderIn: "21\"", lengthIn: "29\"", sleeveIn: "25.5\"", waistIn: "", outseamIn: "" },
      { size: "XXL", chestIn: "48\"", shoulderIn: "22\"", lengthIn: "30\"", sleeveIn: "26.5\"", waistIn: "", outseamIn: "" },
      { size: "3XL", chestIn: "50\"", shoulderIn: "23\"", lengthIn: "31\"", sleeveIn: "27.5\"", waistIn: "", outseamIn: "" }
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
  supportEmailPlaceholder: "concierge@thevoidlabel.in (Owner placeholder)"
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

const PAYMENT_LABELS = {
  PENDING_VERIFICATION: "Pending Verification",
  COD_PENDING: "COD Pending",
  PAID: "Payment Confirmed",
  FAILED: "Failed",
  CANCELLED: "Cancelled",
  REFUNDED: "Refunded"
};

const FULFILLMENT_LABELS = {
  ORDER_CONFIRMED: "Order placed",
  PAYMENT_VERIFIED: "Payment confirmed",
  SUBMITTED_TO_FULFILMENT: "Submitted to fulfilment",
  IN_PRODUCTION: "In production",
  SHIPPED: "Shipped",
  OUT_FOR_DELIVERY: "Out for delivery",
  DELIVERED: "Delivered",
  CANCELLED: "Cancelled"
};

const QIKINK_LABELS = {
  NOT_SUBMITTED: "Not Submitted",
  QUEUED: "Queued for Qikink",
  FAILED: "Sync Failed"
};

const STOREFRONT_STUDIO_ORIGIN = "https://thevoidlabel.web.app/assets";
const STUDIO_PREVIEW_MAP = {
  hoodie_obsidian: {
    label: "Unseen Heavyweight Hoodie (Obsidian · 3 views)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_hoodie_obsidian_1796746515576.jpg`
  },
  graphic_tee_obsidian: {
    label: "Monolith Graphic T-shirt (Obsidian · 2 views)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_graphic_tee_obsidian_front_1796749933336.jpg`
  },
  oversized_tee_stone: {
    label: "Void Boxy Oversized Tee (Stone)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_oversized_tee_stone_1796746517251.jpg`
  },
  basic_tee_ivory: {
    label: "Core 260 GSM Basic Tee (Ivory)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_basic_tee_ivory_1796746515669.jpg`
  },
  sweatshirt_charcoal: {
    label: "Charcoal Atelier Sweatshirt (Charcoal)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_void_sweatshirt_charcoal_1796744167405.jpg`
  },
  trouser_obsidian: {
    label: "Pleated Architectural Pant (Obsidian · 2 views)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_trouser_obsidian_1796657968055.jpg`
  },
  overshirt_stone: {
    label: "Stone Wool Overshirt Jacket (Stone)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_overshirt_stone_1796657968746.jpg`
  },
  sweater_charcoal: {
    label: "Monolith Ribbed Knit Sweater (Charcoal)",
    url: `${STOREFRONT_STUDIO_ORIGIN}/img_sweater_charcoal_1796746517202.jpg`
  }
};

function resolveAdminProductThumb(p) {
  if (Array.isArray(p.imageUrls) && p.imageUrls.length > 0 && p.imageUrls[0]) {
    return p.imageUrls[0];
  }
  if (p.colorImages && typeof p.colorImages === "object") {
    for (const urls of Object.values(p.colorImages)) {
      if (Array.isArray(urls) && urls[0]) return urls[0];
    }
  }
  const key = String(p.fallbackKey || "").trim();
  if (STUDIO_PREVIEW_MAP[key]) return STUDIO_PREVIEW_MAP[key].url;
  const fallbackById = {
    "unseen-heavy-hoodie": "hoodie_obsidian",
    "monolith-graphic-tee": "graphic_tee_obsidian",
    "void-oversized-drop-tee": "oversized_tee_stone",
    "core-heavy-basic-tee": "basic_tee_ivory",
    "charcoal-atelier-crewneck": "sweatshirt_charcoal",
    "pleated-wide-trouser": "trouser_obsidian",
    "brushed-wool-overshirt": "overshirt_stone",
    "ribbed-merino-knit": "sweater_charcoal"
  };
  const inferred = fallbackById[p.id];
  return inferred && STUDIO_PREVIEW_MAP[inferred] ? STUDIO_PREVIEW_MAP[inferred].url : "";
}

// ============================================================================
// APPLICATION STATE
// ============================================================================
const state = {
  user: null,
  ownerRecord: null,
  activeTab: "overview",
  config: { ...DEFAULT_CONFIG },
  collections: [],
  products: [],
  orders: [],
  customers: [],
  subscribers: [],
  auditLogs: [],
  unsubscribers: [],
  filters: {
    orderQuery: "",
    orderRange: "ALL",
    orderPay: "ALL",
    orderFulfill: "ALL",
    podFilter: "ALL",
    productQuery: "",
    productCategory: "ALL",
    customerQuery: "",
    fundsQuery: "",
    fundsMethod: "ALL"
  },
  expandedCustomerIds: new Set(),
  editingSizeMeasurements: [],
  editingProductSpecSource: "",
  editingColors: [],
  editingSizes: [],
  editingImageUrls: [],
  editingColorImages: {},
  slugManuallyEdited: false,
  qikinkRelayUrl: localStorage.getItem("void_qikink_relay_url") || "",
  dispatchingOrderId: null,
  orderDispatchStatus: {},
  toastTimer: null
};

// ============================================================================
// DOM HELPERS
// ============================================================================
const $ = (id) => document.getElementById(id);

function showView(viewId) {
  ["view-loading", "view-login", "view-owner-setup", "view-denied", "view-dashboard"].forEach((id) => {
    $(id).classList.toggle("hidden", id !== viewId);
  });
}

function showToast(message) {
  const el = $("toast");
  el.textContent = message;
  el.classList.remove("hidden");
  clearTimeout(state.toastTimer);
  state.toastTimer = setTimeout(() => el.classList.add("hidden"), 4200);
}

function showDashboardError(msg) {
  const el = $("dashboard-error");
  if (!msg) {
    el.classList.add("hidden");
    el.textContent = "";
  } else {
    el.classList.remove("hidden");
    el.textContent = msg;
    showToast(msg);
  }
}

function showModalError(boxId, msg) {
  const el = $(boxId);
  if (el) {
    if (!msg) {
      el.classList.add("hidden");
      el.textContent = "";
    } else {
      el.classList.remove("hidden");
      el.textContent = msg;
    }
  }
  if (msg) showToast(msg);
}

function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

function formatInr(amount) {
  const n = Math.round(Number(amount || 0));
  return "₹" + n.toLocaleString("en-IN");
}

function tsToMillis(ts) {
  if (!ts) return 0;
  if (typeof ts.toMillis === "function") return ts.toMillis();
  if (typeof ts.seconds === "number") return ts.seconds * 1000;
  return 0;
}

function formatTimestamp(ts) {
  const ms = tsToMillis(ts);
  if (!ms) return "—";
  return new Date(ms).toLocaleString("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });
}

function slugifyId(raw) {
  const cleaned = String(raw || "")
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 64);
  return cleaned || `item-${Date.now()}`;
}

function badgeClassForPayment(status) {
  if (status === "PAID") return "badge-paid";
  if (status === "PENDING_VERIFICATION" || status === "COD_PENDING") return "badge-pending";
  if (status === "FAILED" || status === "CANCELLED") return "badge-failed";
  return "badge-neutral";
}

function badgeClassForFulfillment(status) {
  if (status === "DELIVERED") return "badge-delivered";
  if (status === "SHIPPED" || status === "OUT_FOR_DELIVERY") return "badge-blue";
  if (status === "CANCELLED") return "badge-cancelled";
  if (status === "IN_PRODUCTION" || status === "SUBMITTED_TO_FULFILMENT" || status === "PAYMENT_VERIFIED") {
    return "badge-queued";
  }
  return "badge-neutral";
}

// ============================================================================
// AUDIT LOGGING & ADMIN DATA STREAMING
// ============================================================================
async function recordAuditLog(action, targetType, targetId, summary) {
  if (!state.user) return;
  try {
    const logId = `log_${Date.now()}_${Math.random().toString(36).slice(2, 8)}`;
    await setDoc(doc(db, "admin_audit_logs", logId), {
      actorUid: state.user.uid,
      actorEmail: String(state.user.email || DESIGNATED_OWNER_EMAIL).slice(0, 120),
      action: String(action).slice(0, 64),
      targetType: String(targetType).slice(0, 64),
      targetId: String(targetId || "system").slice(0, 128),
      summary: String(summary || action).slice(0, 300),
      createdAt: serverTimestamp()
    });
  } catch (err) {
    console.warn("Audit log write skipped:", err);
  }
}

function stopAdminStreams() {
  state.unsubscribers.forEach((fn) => {
    try {
      fn();
    } catch (_) {}
  });
  state.unsubscribers = [];
}

function startAdminStreams() {
  stopAdminStreams();
  showDashboardError("");

  const handleErr = (label) => (err) => {
    console.error(`Listener error (${label}):`, err);
    showDashboardError(`Firestore sync error (${label}): ${err.message}`);
  };

  state.unsubscribers.push(
    onSnapshot(
      doc(db, "store_config", "main"),
      (snap) => {
        if (snap.exists()) {
          state.config = { ...DEFAULT_CONFIG, ...snap.data() };
          populateStorefrontForm();
        }
      },
      handleErr("store_config")
    ),

    onSnapshot(
      query(collection(db, "collections"), orderBy("displayOrder", "asc")),
      (snap) => {
        state.collections = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAll();
      },
      handleErr("collections")
    ),

    onSnapshot(
      query(collection(db, "products"), orderBy("popularityScore", "desc")),
      (snap) => {
        state.products = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAll();
      },
      handleErr("products")
    ),

    onSnapshot(
      query(collection(db, "orders"), orderBy("createdAt", "desc")),
      (snap) => {
        state.orders = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAll();
      },
      handleErr("orders")
    ),

    onSnapshot(
      query(collection(db, "users"), orderBy("createdAt", "desc")),
      (snap) => {
        state.customers = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAll();
      },
      handleErr("users")
    ),

    onSnapshot(
      query(collection(db, "newsletter_subscribers"), orderBy("createdAt", "desc")),
      (snap) => {
        state.subscribers = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAll();
      },
      handleErr("newsletter_subscribers")
    ),

    onSnapshot(
      query(collection(db, "admin_audit_logs"), orderBy("createdAt", "desc")),
      (snap) => {
        state.auditLogs = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
        renderAuditTab();
      },
      handleErr("admin_audit_logs")
    )
  );
}

// ============================================================================
// AUTHENTICATION & OWNER VERIFICATION
// ============================================================================
async function verifyAdminSession(user) {
  state.user = user;
  if (!user) {
    stopAdminStreams();
    showView("view-login");
    return;
  }

  showView("view-loading");
  try {
    const adminRef = doc(db, "admins", user.uid);
    const adminSnap = await getDoc(adminRef);
    const emailMatchesOwner =
      (user.email || "").toLowerCase() === DESIGNATED_OWNER_EMAIL.toLowerCase() && user.emailVerified;

    if (adminSnap.exists()) {
      state.ownerRecord = { id: adminSnap.id, ...adminSnap.data() };
      enterDashboard();
      return;
    }

    if (emailMatchesOwner) {
      $("setup-email").textContent = user.email;
      $("setup-error").classList.add("hidden");
      showView("view-owner-setup");
      return;
    }

    $("denied-email").textContent = user.email || user.uid;
    showView("view-denied");
  } catch (err) {
    console.error("Admin check failed:", err);
    $("login-error").textContent = `Verification error: ${err.message}`;
    $("login-error").classList.remove("hidden");
    showView("view-login");
  }
}

async function completeOwnerSetup() {
  const user = state.user;
  if (!user) return;
  const errBox = $("setup-error");
  errBox.classList.add("hidden");
  try {
    const payload = {
      userId: user.uid,
      email: user.email || DESIGNATED_OWNER_EMAIL,
      role: "OWNER",
      recoveryHint:
        "Recover primary Google owner account at accounts.google.com/signin/recovery or re-bind owner UID in Firebase Console admins/{uid}.",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    };
    await setDoc(doc(db, "admins", user.uid), payload);
    state.ownerRecord = { id: user.uid, ...payload };
    await recordAuditLog("OWNER_ROLE_INITIALIZED", "ADMIN", user.uid, `Initialized owner record for ${user.email}`);
    enterDashboard();
  } catch (err) {
    errBox.textContent = `Owner setup failed: ${err.message}`;
    errBox.classList.remove("hidden");
  }
}

function enterDashboard() {
  $("admin-owner-email").textContent = state.user?.email || DESIGNATED_OWNER_EMAIL;
  showView("view-dashboard");
  startAdminStreams();
  populateStorefrontForm();
  renderAll();
  recordAuditLog(
    "ADMIN_PORTAL_ACCESS",
    "PORTAL",
    "web_admin",
    `Owner signed in to THE VOID LABEL Web Admin Portal (${state.user?.email || ""})`
  );
}

async function handleGoogleSignIn() {
  const errEl = $("login-error");
  errEl.classList.add("hidden");
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: "select_account", login_hint: DESIGNATED_OWNER_EMAIL });
  try {
    await signInWithPopup(auth, provider);
  } catch (err) {
    if (err.code === "auth/popup-blocked" || err.code === "auth/operation-not-supported-in-this-environment") {
      try {
        await signInWithRedirect(auth, provider);
      } catch (redirErr) {
        errEl.textContent = `Sign-in error: ${redirErr.message}`;
        errEl.classList.remove("hidden");
      }
    } else {
      errEl.textContent = `Google Sign-In error (${err.code || "auth"}): ${err.message}`;
      errEl.classList.remove("hidden");
    }
  }
}

async function handleSignOut() {
  stopAdminStreams();
  await signOut(auth);
  state.user = null;
  state.ownerRecord = null;
  showView("view-login");
}

// ============================================================================
// SEED / SYNC CATALOG DEFAULTS
// ============================================================================
async function seedOrSyncStoreDefaults() {
  const btn = $("btn-seed-sync");
  btn.disabled = true;
  try {
    const cfgSnap = await getDoc(doc(db, "store_config", "main"));
    if (!cfgSnap.exists()) {
      await setDoc(doc(db, "store_config", "main"), {
        ...DEFAULT_CONFIG,
        updatedAt: serverTimestamp()
      });
    }

    for (const col of DEFAULT_COLLECTIONS) {
      const colRef = doc(db, "collections", col.id);
      const existing = await getDoc(colRef);
      if (!existing.exists()) {
        await setDoc(colRef, {
          name: col.name,
          slug: col.slug,
          description: col.description,
          displayOrder: col.displayOrder,
          active: col.active,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      }
    }

    for (const prod of DEFAULT_PRODUCTS) {
      const prodRef = doc(db, "products", prod.id);
      const existing = await getDoc(prodRef);
      if (!existing.exists()) {
        await setDoc(prodRef, {
          name: prod.name,
          category: prod.category,
          description: prod.description,
          fitType: prod.fitType,
          fitNote: prod.fitNote,
          sizeChartSource: prod.sizeChartSource,
          sizeMeasurements: prod.sizeMeasurements,
          priceInr: prod.priceInr,
          compareAtPriceInr: prod.compareAtPriceInr,
          colors: prod.colors,
          colorImages: {},
          sizes: prod.sizes,
          stockCount: prod.stockCount,
          imageUrls: prod.imageUrls,
          fallbackKey: prod.fallbackKey,
          featured: prod.featured,
          newArrival: prod.newArrival,
          popularityScore: prod.popularityScore,
          qikinkSkuPrefix: prod.qikinkSkuPrefix,
          qikinkDesignId: prod.qikinkDesignId,
          active: prod.active,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      }
    }

    await recordAuditLog("STORE_SEED_SYNC", "CATALOG", "defaults", "Verified & synced default storefront config, 8 collections, and 8 products");
    showToast("Store config, collections & catalog verified");
  } catch (err) {
    showDashboardError(`Seed/Sync failed: ${err.message}`);
  } finally {
    btn.disabled = false;
  }
}

async function applyStandardPricing() {
  if (
    !confirm(
      "Update live catalog prices (₹699–₹2,499) and enable FREE pan-India shipping across Firestore?"
    )
  ) {
    return;
  }
  const btn = $("btn-apply-standard-pricing");
  btn.disabled = true;
  let updatedCount = 0;
  try {
    const cfgRef = doc(db, "store_config", "main");
    const cfgSnap = await getDoc(cfgRef);
    if (cfgSnap.exists()) {
      await updateDoc(cfgRef, {
        announcementText: DEFAULT_CONFIG.announcementText,
        shippingFeeInr: DEFAULT_CONFIG.shippingFeeInr,
        freeShippingThresholdInr: DEFAULT_CONFIG.freeShippingThresholdInr,
        updatedAt: serverTimestamp()
      });
    } else {
      await setDoc(cfgRef, {
        ...DEFAULT_CONFIG,
        updatedAt: serverTimestamp()
      });
    }

    for (const prod of DEFAULT_PRODUCTS) {
      const prodRef = doc(db, "products", prod.id);
      const existing = await getDoc(prodRef);
      if (existing.exists()) {
        const cur = existing.data() || {};
        try {
          await updateDoc(prodRef, {
            priceInr: prod.priceInr,
            compareAtPriceInr: prod.compareAtPriceInr,
            updatedAt: serverTimestamp()
          });
        } catch {
          await setDoc(prodRef, {
            name: cur.name || prod.name,
            category: cur.category || prod.category,
            description: cur.description ?? prod.description,
            fitType: cur.fitType || prod.fitType,
            fitNote: cur.fitNote || prod.fitNote,
            sizeChartSource: cur.sizeChartSource || prod.sizeChartSource,
            sizeMeasurements: Array.isArray(cur.sizeMeasurements) ? cur.sizeMeasurements : prod.sizeMeasurements,
            priceInr: prod.priceInr,
            compareAtPriceInr: prod.compareAtPriceInr,
            colors: Array.isArray(cur.colors) && cur.colors.length ? cur.colors : prod.colors,
            colorImages: cur.colorImages && typeof cur.colorImages === "object" ? cur.colorImages : {},
            sizes: Array.isArray(cur.sizes) && cur.sizes.length ? cur.sizes : prod.sizes,
            stockCount: Number.isFinite(Number(cur.stockCount)) ? Math.trunc(Number(cur.stockCount)) : prod.stockCount,
            imageUrls: Array.isArray(cur.imageUrls) ? cur.imageUrls : prod.imageUrls,
            fallbackKey: cur.fallbackKey || prod.fallbackKey,
            featured: typeof cur.featured === "boolean" ? cur.featured : prod.featured,
            newArrival: typeof cur.newArrival === "boolean" ? cur.newArrival : prod.newArrival,
            popularityScore: Number.isFinite(Number(cur.popularityScore)) ? Math.trunc(Number(cur.popularityScore)) : prod.popularityScore,
            qikinkSkuPrefix: cur.qikinkSkuPrefix ?? prod.qikinkSkuPrefix,
            qikinkDesignId: cur.qikinkDesignId ?? prod.qikinkDesignId,
            active: typeof cur.active === "boolean" ? cur.active : prod.active,
            createdAt: cur.createdAt || serverTimestamp(),
            updatedAt: serverTimestamp()
          });
        }
      } else {
        await setDoc(prodRef, {
          name: prod.name,
          category: prod.category,
          description: prod.description,
          fitType: prod.fitType,
          fitNote: prod.fitNote,
          sizeChartSource: prod.sizeChartSource,
          sizeMeasurements: prod.sizeMeasurements,
          priceInr: prod.priceInr,
          compareAtPriceInr: prod.compareAtPriceInr,
          colors: prod.colors,
          colorImages: {},
          sizes: prod.sizes,
          stockCount: prod.stockCount,
          imageUrls: prod.imageUrls,
          fallbackKey: prod.fallbackKey,
          featured: prod.featured,
          newArrival: prod.newArrival,
          popularityScore: prod.popularityScore,
          qikinkSkuPrefix: prod.qikinkSkuPrefix,
          qikinkDesignId: prod.qikinkDesignId,
          active: prod.active,
          createdAt: serverTimestamp(),
          updatedAt: serverTimestamp()
        });
      }
      updatedCount += 1;
    }

    await recordAuditLog(
      "STANDARD_PRICING_APPLIED",
      "CATALOG",
      "pricing",
      `Applied standard Indian streetwear pricing (₹699–₹2,499) across ${updatedCount} products with free pan-India shipping`
    );
    showToast(`Updated ${updatedCount} products & free shipping live`);
  } catch (err) {
    showDashboardError(`Failed to apply standard pricing: ${err.message}`);
  } finally {
    btn.disabled = false;
  }
}

// ============================================================================
// RENDERING: ALL SECTIONS
// ============================================================================
function renderAll() {
  if (!state.user) return;
  renderOverviewTab();
  renderOrdersTab();
  renderFundsRaisedTab();
  renderFulfilmentTab();
  renderProductsTab();
  renderCustomersTab();
  renderAuditTab();
}

function renderOverviewTab() {
  const orders = state.orders;
  const activeOrders = orders.filter((o) => o.paymentStatus !== "CANCELLED" && o.fulfillmentStatus !== "CANCELLED");
  const paidRevenue = orders
    .filter((o) => o.paymentStatus === "PAID")
    .reduce((sum, o) => sum + Number(o.totalInr || 0), 0);
  const pendingReview = orders.filter(
    (o) =>
      o.paymentStatus === "PENDING_VERIFICATION" ||
      o.paymentStatus === "COD_PENDING" ||
      (o.fulfillmentStatus === "ORDER_CONFIRMED" && o.paymentStatus !== "CANCELLED")
  ).length;
  const podQueue = orders.filter(
    (o) =>
      o.fulfillmentStatus !== "CANCELLED" &&
      o.fulfillmentStatus !== "DELIVERED" &&
      (o.qikinkSyncStatus === "QUEUED" ||
        o.fulfillmentStatus === "SUBMITTED_TO_FULFILMENT" ||
        o.fulfillmentStatus === "IN_PRODUCTION")
  ).length;
  const activeProducts = state.products.filter((p) => p.active).length;

  const kpis = [
    { label: "TOTAL ORDERS", value: String(orders.length), sub: `${activeOrders.length} active` },
    { label: "CONFIRMED REVENUE", value: formatInr(paidRevenue), sub: "Paid orders (INR)" },
    { label: "NEEDS REVIEW", value: String(pendingReview), sub: "Pending verification / confirm" },
    { label: "POD IN FULFILMENT", value: String(podQueue), sub: "Queued or in production" },
    { label: "ACTIVE CATALOG SKUS", value: String(activeProducts), sub: `${state.collections.length} collections` },
    { label: "CUSTOMERS & SUBS", value: `${state.customers.length} / ${state.subscribers.length}`, sub: "Accounts / Newsletter" }
  ];

  $("overview-kpis").innerHTML = kpis
    .map(
      (k) => `
      <div class="kpi-card">
        <div class="mono muted">${escapeHtml(k.label)}</div>
        <div class="kpi-value">${escapeHtml(k.value)}</div>
        <div class="mono muted" style="margin-top:4px;">${escapeHtml(k.sub)}</div>
      </div>`
    )
    .join("");

  const recent = orders.slice(0, 6);
  $("overview-recent-orders").innerHTML =
    recent.length === 0
      ? `<p class="muted">No orders placed yet.</p>`
      : recent
          .map(
            (o) => `
        <div class="order-item-row" style="margin-bottom:8px;">
          <div>
            <strong>${escapeHtml(o.orderNumber)}</strong> · ${escapeHtml(o.customerName)}<br />
            <span class="mono muted">${formatTimestamp(o.createdAt)} · ${escapeHtml(o.paymentMethod)}</span>
          </div>
          <div style="text-align:right;">
            <strong>${formatInr(o.totalInr)}</strong><br />
            <span class="badge ${badgeClassForFulfillment(o.fulfillmentStatus)}">${escapeHtml(
              FULFILLMENT_LABELS[o.fulfillmentStatus] || o.fulfillmentStatus
            )}</span>
          </div>
        </div>`
          )
          .join("");

  const lowStock = state.products.filter((p) => Number(p.stockCount || 0) <= 15);
  const failedSync = orders.filter((o) => o.qikinkSyncStatus === "FAILED");
  let alertsHtml = "";
  if (failedSync.length > 0) {
    alertsHtml += `<div class="error-banner" style="margin-top:0;">${failedSync.length} order(s) have Qikink sync FAILED and require attention.</div>`;
  }
  if (lowStock.length === 0) {
    alertsHtml += `<p class="muted">All products currently have healthy stock (> 15 units).</p>`;
  } else {
    alertsHtml += lowStock
      .map(
        (p) => `
      <div class="order-item-row" style="margin-bottom:8px;">
        <div>
          <strong>${escapeHtml(p.name)}</strong><br />
          <span class="mono muted">${escapeHtml(p.category)} · ${escapeHtml(p.qikinkSkuPrefix || "No SKU")}</span>
        </div>
        <span class="badge ${Number(p.stockCount) === 0 ? "badge-failed" : "badge-pending"}">${Number(
          p.stockCount || 0
        )} LEFT</span>
      </div>`
      )
      .join("");
  }
  $("overview-alerts").innerHTML = alertsHtml;
}

function getFilteredOrders() {
  const q = state.filters.orderQuery.trim().toLowerCase();
  const pay = state.filters.orderPay;
  const fulfill = state.filters.orderFulfill;
  const range = state.filters.orderRange;
  const now = Date.now();
  const rangeWindowMs =
    range === "24H"
      ? 24 * 3600 * 1000
      : range === "7D"
        ? 7 * 24 * 3600 * 1000
        : range === "30D"
          ? 30 * 24 * 3600 * 1000
          : null;

  return state.orders.filter((o) => {
    if (pay !== "ALL" && o.paymentStatus !== pay) return false;
    if (fulfill !== "ALL" && o.fulfillmentStatus !== fulfill) return false;
    if (rangeWindowMs !== null) {
      const created = tsToMillis(o.createdAt);
      if (created > 0 && now - created > rangeWindowMs) return false;
    }
    if (q) {
      const haystack = [
        o.orderNumber,
        o.customerName,
        o.customerEmail,
        o.customerPhone,
        o.pinCode,
        o.city,
        o.trackingNumber,
        o.courierName
      ]
        .join(" ")
        .toLowerCase();
      if (!haystack.includes(q)) return false;
    }
    return true;
  });
}

function renderOrdersTab() {
  const filtered = getFilteredOrders();
  $("orders-count-label").textContent = `${filtered.length} OF ${state.orders.length} ORDERS`;
  const listEl = $("orders-list");
  if (filtered.length === 0) {
    listEl.innerHTML = `<div class="panel"><p class="muted">No orders match your current search or filter selection.</p></div>`;
    return;
  }

  listEl.innerHTML = filtered
    .map((o) => {
      const itemsHtml = (o.items || [])
        .map(
          (item) => `
          <div class="order-item-row">
            <div>
              <strong>${escapeHtml(item.productName)}</strong> · Size ${escapeHtml(item.selectedSize)} · ${escapeHtml(
            item.selectedColor
          )} × ${Number(item.quantity || 1)}<br />
              <span class="mono muted">SKU: ${escapeHtml(item.qikinkSkuMapping || "—")} · Design: ${escapeHtml(
            item.qikinkDesignMapping || "—"
          )}</span>
            </div>
            <strong>${formatInr(Number(item.unitPriceInr || 0) * Number(item.quantity || 1))}</strong>
          </div>`
        )
        .join("");

      const discountText = Number(o.discountInr || 0) > 0 ? ` · Discount -${formatInr(o.discountInr)}` : "";
      const trackingText = o.trackingNumber
        ? `${escapeHtml(o.courierName || "Courier")} · AWB ${escapeHtml(o.trackingNumber)}`
        : "Tracking not assigned";

      return `
      <article class="order-card">
        <div class="order-card-head">
          <div>
            <div class="mono muted">PLACED ${formatTimestamp(o.createdAt)} · ID ${escapeHtml(o.id)}</div>
            <h3 style="margin-top:2px;">${escapeHtml(o.orderNumber)} — ${escapeHtml(o.customerName)}</h3>
            <div class="muted">${escapeHtml(o.customerEmail)} · ${escapeHtml(o.customerPhone)}</div>
            <div class="muted">${escapeHtml(o.streetAddress)}, ${escapeHtml(o.city)}, ${escapeHtml(o.stateName)} ${escapeHtml(
        o.pinCode
      )}</div>
          </div>
          <div style="text-align:right;">
            <div style="font-size:20px; font-weight:700;">${formatInr(o.totalInr)}</div>
            <div class="mono muted">Subtotal ${formatInr(o.subtotalInr)}${discountText} · Ship ${formatInr(
        o.shippingInr
      )} · Tax ${formatInr(o.taxInr)}</div>
            <div style="margin-top:8px; display:flex; gap:6px; justify-content:flex-end; flex-wrap:wrap;">
              <span class="badge ${badgeClassForPayment(o.paymentStatus)}">${escapeHtml(
        PAYMENT_LABELS[o.paymentStatus] || o.paymentStatus
      )}</span>
              <span class="badge ${badgeClassForFulfillment(o.fulfillmentStatus)}">${escapeHtml(
        FULFILLMENT_LABELS[o.fulfillmentStatus] || o.fulfillmentStatus
      )}</span>
              <span class="badge badge-neutral">POD: ${escapeHtml(QIKINK_LABELS[o.qikinkSyncStatus] || o.qikinkSyncStatus)}</span>
            </div>
          </div>
        </div>
        <div class="order-items-list">${itemsHtml}</div>
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px; margin-top:12px;">
          <div class="mono muted">
            METHOD: ${escapeHtml(o.paymentMethod)}${o.upiApp ? ` (${escapeHtml(o.upiApp)})` : ""} · REF: ${escapeHtml(
        o.paymentReference || "NONE"
      )} · ${trackingText}
          </div>
          <button class="btn btn-primary btn-sm" data-manage-order="${escapeHtml(o.id)}">MANAGE ORDER &amp; TRACKING</button>
        </div>
      </article>`;
    })
    .join("");
}

function getFilteredPaidOrders() {
  const q = String(state.filters.fundsQuery || "").trim().toLowerCase();
  const method = state.filters.fundsMethod || "ALL";
  return state.orders.filter((o) => {
    if (o.paymentStatus !== "PAID") return false;
    if (method !== "ALL" && String(o.paymentMethod || "").toUpperCase() !== method) return false;
    if (q) {
      const hay = [
        o.customerName,
        o.customerEmail,
        o.customerPhone,
        o.orderNumber,
        o.paymentReference,
        o.paymentMethod
      ]
        .filter(Boolean)
        .join(" ")
        .toLowerCase();
      if (!hay.includes(q)) return false;
    }
    return true;
  });
}

function renderFundsRaisedTab() {
  const kpiEl = $("funds-kpis");
  if (!kpiEl) return;

  const allPaid = state.orders.filter((o) => o.paymentStatus === "PAID");
  const filteredPaid = getFilteredPaidOrders();
  const pendingOrders = state.orders.filter((o) => o.paymentStatus === "PENDING_VERIFICATION");

  const totalRaisedAll = allPaid.reduce((sum, o) => sum + Number(o.totalInr || 0), 0);
  const totalRaisedFiltered = filteredPaid.reduce((sum, o) => sum + Number(o.totalInr || 0), 0);
  const pendingTotal = pendingOrders.reduce((sum, o) => sum + Number(o.totalInr || 0), 0);

  const buyerKeyFor = (o) => {
    const email = String(o.customerEmail || "").trim().toLowerCase();
    if (email) return `email:${email}`;
    const phone = String(o.customerPhone || "").replace(/\D/g, "");
    if (phone.length >= 10) return `phone:${phone.slice(-10)}`;
    const uid = String(o.userId || "").trim();
    if (uid) return `uid:${uid}`;
    return `name:${String(o.customerName || "Unknown").trim().toLowerCase()}`;
  };

  const allPeopleKeys = new Set(allPaid.map(buyerKeyFor));

  const peopleMap = new Map();
  filteredPaid.forEach((o) => {
    const key = buyerKeyFor(o);
    const amount = Number(o.totalInr || 0);
    const ts = o.paymentVerifiedAt || o.createdAt;
    const ms = tsToMillis(ts);
    const existing = peopleMap.get(key);
    if (!existing) {
      peopleMap.set(key, {
        key,
        name: String(o.customerName || "Customer").trim(),
        email: String(o.customerEmail || "").trim(),
        phone: String(o.customerPhone || "").trim(),
        orderCount: 1,
        totalInr: amount,
        lastPaidTs: ts,
        lastPaidMs: ms
      });
    } else {
      existing.orderCount += 1;
      existing.totalInr += amount;
      if (ms > existing.lastPaidMs) {
        existing.lastPaidMs = ms;
        existing.lastPaidTs = ts;
      }
      if (!existing.name && o.customerName) existing.name = String(o.customerName).trim();
      if (!existing.email && o.customerEmail) existing.email = String(o.customerEmail).trim();
      if (!existing.phone && o.customerPhone) existing.phone = String(o.customerPhone).trim();
    }
  });

  const people = Array.from(peopleMap.values()).sort((a, b) => b.totalInr - a.totalInr || b.lastPaidMs - a.lastPaidMs);

  const upiCount = allPaid.filter((o) => String(o.paymentMethod || "").toUpperCase() === "UPI").length;
  const cardCount = allPaid.filter((o) => String(o.paymentMethod || "").toUpperCase() === "CARD").length;
  const codCount = allPaid.filter((o) => String(o.paymentMethod || "").toUpperCase() === "COD").length;

  const isFiltered = Boolean(String(state.filters.fundsQuery || "").trim()) || state.filters.fundsMethod !== "ALL";
  const kpis = [
    {
      label: "TOTAL FUNDS RAISED",
      value: formatInr(isFiltered ? totalRaisedFiltered : totalRaisedAll),
      sub: isFiltered ? `Showing filtered (All time ${formatInr(totalRaisedAll)})` : "Confirmed real-money orders"
    },
    {
      label: "PAYING PEOPLE",
      value: String(allPeopleKeys.size),
      sub: "Unique buyers confirmed"
    },
    {
      label: "VERIFIED PAID ORDERS",
      value: String(allPaid.length),
      sub: `${upiCount} UPI · ${cardCount} Card · ${codCount} COD`
    },
    {
      label: "AWAITING VERIFICATION",
      value: formatInr(pendingTotal),
      sub: `${pendingOrders.length} order(s) not counted yet`
    }
  ];

  kpiEl.innerHTML = kpis
    .map(
      (k) => `
      <div class="kpi-card">
        <div class="mono muted">${escapeHtml(k.label)}</div>
        <div class="kpi-value">${escapeHtml(k.value)}</div>
        <div class="mono muted" style="margin-top:4px;">${escapeHtml(k.sub)}</div>
      </div>`
    )
    .join("");

  const pendingPanel = $("funds-pending-panel");
  if (pendingPanel) {
    pendingPanel.classList.toggle("hidden", pendingOrders.length === 0);
    $("funds-pending-count").textContent = String(pendingOrders.length);
    $("funds-pending-list").innerHTML = pendingOrders
      .slice(0, 10)
      .map(
        (o) => `
        <div class="order-item-row" style="margin-bottom:8px;">
          <div>
            <strong>${escapeHtml(o.customerName || "Customer")}</strong> · ${escapeHtml(o.orderNumber)}<br />
            <span class="mono muted">${escapeHtml(o.paymentMethod || "UPI")} · Ref: ${escapeHtml(
          o.paymentReference || "NONE"
        )} · ${formatTimestamp(o.createdAt)}</span>
          </div>
          <div style="display:flex; gap:10px; align-items:center; flex-wrap:wrap;">
            <strong>${formatInr(o.totalInr)}</strong>
            <button type="button" class="btn btn-primary btn-sm" data-manage-order="${escapeHtml(o.id)}">VERIFY PAYMENT</button>
          </div>
        </div>`
      )
      .join("");
  }

  $("funds-people-count").textContent = String(people.length);
  $("funds-people-tbody").innerHTML =
    people.length === 0
      ? `<tr><td colspan="5" class="muted">No confirmed real-money payments yet. Once you confirm a payment (Payment Status → Payment Confirmed), the buyer's name and amount appear here automatically.</td></tr>`
      : people
          .map(
            (p) => `
        <tr>
          <td><strong>${escapeHtml(p.name)}</strong></td>
          <td class="mono muted">${escapeHtml(p.email || "—")}${p.phone ? `<br />${escapeHtml(p.phone)}` : ""}</td>
          <td class="mono">${p.orderCount}</td>
          <td class="mono muted">${formatTimestamp(p.lastPaidTs)}</td>
          <td style="text-align:right;"><strong>${formatInr(p.totalInr)}</strong></td>
        </tr>`
          )
          .join("");

  $("funds-orders-count").textContent = String(filteredPaid.length);
  const sortedPaid = [...filteredPaid].sort(
    (a, b) => tsToMillis(b.paymentVerifiedAt || b.createdAt) - tsToMillis(a.paymentVerifiedAt || a.createdAt)
  );
  $("funds-orders-tbody").innerHTML =
    sortedPaid.length === 0
      ? `<tr><td colspan="5" class="muted">No matching confirmed payments.</td></tr>`
      : sortedPaid
          .map(
            (o) => `
        <tr>
          <td class="mono muted">${formatTimestamp(o.paymentVerifiedAt || o.createdAt)}</td>
          <td class="mono"><strong>${escapeHtml(o.orderNumber)}</strong></td>
          <td><strong>${escapeHtml(o.customerName || "Customer")}</strong></td>
          <td class="mono muted">${escapeHtml(o.paymentMethod || "—")}${
              o.paymentReference ? `<br />Ref: ${escapeHtml(o.paymentReference)}` : ""
            }</td>
          <td style="text-align:right;"><strong>${formatInr(o.totalInr)}</strong></td>
        </tr>`
          )
          .join("");
}

function exportFundsRaisedCsv() {
  const rowsData = getFilteredPaidOrders();
  if (rowsData.length === 0) {
    showToast("No confirmed payments to export yet.");
    return;
  }
  const csvEsc = (v) => {
    const raw = String(v ?? "");
    const safe = /^[=+\-@\t\r]/.test(raw) ? `'${raw}` : raw;
    return `"${safe.replace(/"/g, '""')}"`;
  };
  const rows = [["date_verified", "order_number", "name", "email", "phone", "method", "payment_reference", "amount_inr"].join(",")];
  rowsData.forEach((o) => {
    rows.push(
      [
        formatTimestamp(o.paymentVerifiedAt || o.createdAt),
        o.orderNumber,
        o.customerName,
        o.customerEmail,
        o.customerPhone,
        o.paymentMethod,
        o.paymentReference,
        Math.round(Number(o.totalInr || 0))
      ]
        .map(csvEsc)
        .join(",")
    );
  });
  const blob = new Blob([rows.join("\n")], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "the_void_label_funds_raised.csv";
  a.click();
  URL.revokeObjectURL(url);
  showToast(`Exported ${rowsData.length} confirmed payment(s) to CSV`);
}

function isOrderPaymentEligibleForPod(order) {
  return order.paymentStatus === "PAID" || order.paymentStatus === "COD_PENDING";
}

function buildQikinkApiPayload(order) {
  const rawOrderNum = String(order.orderNumber || order.id || "").replace(/[^A-Za-z0-9]/g, "").toUpperCase();
  const orderNumber = (rawOrderNum.length > 15
    ? `${rawOrderNum.slice(0, 3)}${rawOrderNum.slice(-12)}`
    : rawOrderNum || `TVL${String(Date.now()).slice(-12)}`
  ).slice(0, 15);
  const fullName = String(order.customerName || "Customer").trim();
  const parts = fullName.split(/\s+/);
  const firstName = parts[0] || "Customer";
  const lastName = parts.slice(1).join(" ") || "";
  const digits = String(order.customerPhone || "").replace(/\D/g, "");
  const phone10 = digits.length >= 10 ? digits.slice(-10) : digits;

  return {
    order_number: orderNumber,
    qikink_shipping: "1",
    gateway: order.paymentMethod === "COD" ? "COD" : "Prepaid",
    total_order_value: String(Math.max(1, Math.round(Number(order.totalInr || 0)))),
    line_items: (order.items || []).map((item) => ({
      search_from_my_products: 1,
      sku: String(item.qikinkSkuMapping || "").trim(),
      quantity: String(Math.max(1, Math.trunc(Number(item.quantity || 1)))),
      price: String(Math.max(1, Math.round(Number(item.unitPriceInr || 0))))
    })),
    shipping_address: {
      first_name: firstName,
      last_name: lastName,
      address1: String(order.streetAddress || "").trim(),
      address2: String(order.deliveryInstructions || "").trim(),
      phone: phone10,
      email: String(order.customerEmail || "").trim(),
      city: String(order.city || "").trim(),
      zip: String(order.pinCode || "").trim(),
      province: String(order.stateName || "").trim(),
      country_code: "IN"
    }
  };
}

function renderQikinkSetupPanel() {
  const relayInput = $("qikink-relay-url");
  if (relayInput && document.activeElement !== relayInput) {
    relayInput.value = state.qikinkRelayUrl || "";
  }
  const relayBadge = $("qikink-relay-status");
  if (relayBadge) {
    if (state.qikinkRelayUrl) {
      relayBadge.textContent = "RELAY URL CONFIGURED";
      relayBadge.className = "badge badge-paid";
    } else {
      relayBadge.textContent = "MANUAL JSON / CSV MODE";
      relayBadge.className = "badge badge-neutral";
    }
  }

  const readinessEl = $("qikink-sku-readiness");
  if (!readinessEl) return;

  const activeProducts = state.products.filter((p) => p.active !== false);
  const mappedProducts = activeProducts.filter((p) => String(p.qikinkSkuPrefix || "").trim().length > 0);
  const unmappedProducts = activeProducts.filter((p) => !String(p.qikinkSkuPrefix || "").trim());
  const readyOrders = state.orders.filter(
    (o) => isOrderPaymentEligibleForPod(o) && o.qikinkSyncStatus === "NOT_SUBMITTED" && o.fulfillmentStatus !== "CANCELLED"
  );

  const missingHtml =
    unmappedProducts.length > 0
      ? `<div style="margin-top:8px; display:flex; flex-wrap:wrap; gap:6px; align-items:center;">
           <span class="mono" style="color:var(--void-amber);">MISSING QIKINK SKU:</span>
           ${unmappedProducts
             .slice(0, 8)
             .map(
               (p) =>
                 `<button type="button" class="btn btn-sm" data-edit-prod="${escapeHtml(p.id)}">EDIT SKU: ${escapeHtml(
                   p.name
                 )}</button>`
             )
             .join("")}
         </div>`
      : `<div style="margin-top:6px; color:var(--void-green);" class="mono">ALL ACTIVE PRODUCTS HAVE QIKINK SKU PREFIXES ASSIGNED.</div>`;

  readinessEl.innerHTML = `
    <div style="display:flex; justify-content:space-between; flex-wrap:wrap; gap:10px;">
      <div><strong>SKU MAPPING:</strong> ${mappedProducts.length} / ${activeProducts.length} active products have Qikink SKUs</div>
      <div><strong>READY TO DISPATCH:</strong> ${readyOrders.length} verified order(s) awaiting Qikink</div>
    </div>
    <div class="muted" style="font-size:12px; margin-top:4px;">
      Step 1: In <strong>my.qikink.com → Products</strong>, create each garment with your print artwork and copy its SKU prefix into Catalog → Edit Product.<br />
      Step 2: Confirm customer payment on an order (or COD), then click <strong>COPY QIKINK JSON</strong>, <strong>EXPORT QIKINK CSV</strong>, or <strong>SEND TO QIKINK API</strong>.
    </div>
    ${missingHtml}
  `;
}

function renderFulfilmentTab() {
  renderQikinkSetupPanel();

  const f = state.filters.podFilter;
  const filtered = state.orders.filter((o) => {
    if (f === "AWAITING") return o.qikinkSyncStatus === "NOT_SUBMITTED" && o.fulfillmentStatus !== "CANCELLED";
    if (f === "QUEUED") return o.qikinkSyncStatus === "QUEUED";
    if (f === "PRODUCTION") return o.fulfillmentStatus === "IN_PRODUCTION" || o.fulfillmentStatus === "SUBMITTED_TO_FULFILMENT";
    if (f === "SHIPPED") {
      return ["SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED"].includes(o.fulfillmentStatus);
    }
    if (f === "FAILED") return o.qikinkSyncStatus === "FAILED";
    return true;
  });

  const el = $("fulfilment-list");
  if (filtered.length === 0) {
    el.innerHTML = `<div class="panel"><p class="muted">No orders in this fulfilment queue.</p></div>`;
    return;
  }

  const hasRelay = /^https?:\/\//i.test(String(state.qikinkRelayUrl || "").trim());

  el.innerHTML = filtered
    .map((o) => {
      const skuSummary = (o.items || [])
        .map(
          (i) =>
            `${escapeHtml(i.qikinkSkuMapping || "UNMAPPED")} (${escapeHtml(i.qikinkDesignMapping || "NO-DESIGN")}) ×${Number(
              i.quantity || 1
            )}`
        )
        .join(" | ");
      const payEligible = isOrderPaymentEligibleForPod(o);
      const canQueue =
        payEligible &&
        o.qikinkSyncStatus !== "QUEUED" &&
        o.fulfillmentStatus !== "CANCELLED" &&
        o.fulfillmentStatus !== "DELIVERED";

      const isDispatching = state.dispatchingOrderId === o.id;
      const inlineNote = state.orderDispatchStatus[o.id];
      const persistedErr = o.qikinkSyncStatus === "FAILED" && o.qikinkLastError ? String(o.qikinkLastError) : "";
      const cardStatusHtml = inlineNote
        ? `<div class="mono" style="margin-top:8px; padding:8px 10px; border-radius:4px; font-size:12px; border:1px solid ${
            inlineNote.type === "error"
              ? "var(--void-red)"
              : inlineNote.type === "success"
              ? "var(--void-green)"
              : "var(--void-border)"
          }; color:${
            inlineNote.type === "error"
              ? "var(--void-red)"
              : inlineNote.type === "success"
              ? "var(--void-green)"
              : "var(--void-ink)"
          };">${escapeHtml(inlineNote.text)}</div>`
        : persistedErr
        ? `<div class="mono" style="margin-top:8px; padding:8px 10px; border-radius:4px; font-size:12px; border:1px solid var(--void-red); color:var(--void-red);">QIKINK ERROR: ${escapeHtml(
            persistedErr
          )}</div>`
        : "";

      return `
      <div class="order-card">
        <div class="order-card-head">
          <div>
            <div class="mono muted">${escapeHtml(o.orderNumber)} · ${formatTimestamp(o.createdAt)}</div>
            <h3>${escapeHtml(o.customerName)} — ${escapeHtml(o.city)}, ${escapeHtml(o.pinCode)}</h3>
            <div class="mono muted" style="margin-top:4px;">SKUS: ${skuSummary}</div>
          </div>
          <div style="display:flex; gap:6px; flex-wrap:wrap;">
            <span class="badge ${badgeClassForPayment(o.paymentStatus)}">${escapeHtml(
        PAYMENT_LABELS[o.paymentStatus] || o.paymentStatus
      )}</span>
            <span class="badge ${badgeClassForFulfillment(o.fulfillmentStatus)}">${escapeHtml(
        FULFILLMENT_LABELS[o.fulfillmentStatus] || o.fulfillmentStatus
      )}</span>
            <span class="badge ${o.qikinkSyncStatus === "FAILED" ? "badge-failed" : "badge-queued"}">${escapeHtml(
        QIKINK_LABELS[o.qikinkSyncStatus] || o.qikinkSyncStatus
      )}</span>
          </div>
        </div>
        <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
          <div class="mono muted">
            COURIER: ${escapeHtml(o.courierName || "NOT ASSIGNED")} · AWB: ${escapeHtml(o.trackingNumber || "NOT ASSIGNED")}
          </div>
          <div style="display:flex; gap:8px; flex-wrap:wrap;">
            <button class="btn btn-sm" data-copy-qikink-json="${escapeHtml(o.id)}">COPY QIKINK JSON</button>
            ${
              hasRelay && canQueue
                ? `<button class="btn btn-primary btn-sm" data-dispatch-qikink="${escapeHtml(o.id)}" ${
                    isDispatching ? "disabled" : ""
                  }>${isDispatching ? "SENDING TO QIKINK..." : "SEND TO QIKINK API"}</button>`
                : ""
            }
            ${
              canQueue
                ? `<button class="btn btn-sm" data-queue-pod="${escapeHtml(o.id)}">MARK QUEUED</button>`
                : !payEligible && o.fulfillmentStatus !== "CANCELLED"
                ? `<span class="mono muted" style="align-self:center; font-size:10px;">VERIFY PAYMENT FIRST</span>`
                : ""
            }
            <button class="btn btn-primary btn-sm" data-manage-order="${escapeHtml(o.id)}">UPDATE SHIPMENT</button>
          </div>
        </div>
        ${cardStatusHtml}
      </div>`;
    })
    .join("");
}

function renderProductsTab() {
  // Collections table
  $("collections-count").textContent = String(state.collections.length);
  $("collections-tbody").innerHTML =
    state.collections.length === 0
      ? `<tr><td colspan="5" class="muted">No collections found. Click "SEED / SYNC CATALOG" or "+ NEW COLLECTION".</td></tr>`
      : state.collections
          .map(
            (c) => `
        <tr>
          <td class="mono">${Number(c.displayOrder || 0)}</td>
          <td><strong>${escapeHtml(c.name)}</strong><br /><span class="mono muted">/${escapeHtml(c.slug)}</span></td>
          <td>${escapeHtml(c.description || "—")}</td>
          <td><span class="badge ${c.active ? "badge-active" : "badge-inactive"}">${c.active ? "ACTIVE" : "HIDDEN"}</span></td>
          <td>
            <div style="display:flex; gap:6px;">
              <button class="btn btn-sm" data-edit-col="${escapeHtml(c.id)}">EDIT</button>
              <button class="btn btn-danger btn-sm" data-del-col="${escapeHtml(c.id)}">DELETE</button>
            </div>
          </td>
        </tr>`
          )
          .join("");

  // Category filter options + datalist
  const catSelect = $("products-cat-filter");
  const currentCat = state.filters.productCategory;
  const catNames = [...new Set(state.collections.map((c) => c.name).concat(state.products.map((p) => p.category)).filter(Boolean))];
  catSelect.innerHTML =
    `<option value="ALL">ALL CATEGORIES</option>` +
    catNames.map((name) => `<option value="${escapeHtml(name)}">${escapeHtml(name)}</option>`).join("");
  catSelect.value = catNames.includes(currentCat) ? currentCat : "ALL";

  $("category-datalist").innerHTML = catNames.map((n) => `<option value="${escapeHtml(n)}"></option>`).join("");

  // Products grid
  const pq = state.filters.productQuery.trim().toLowerCase();
  const pCat = state.filters.productCategory;
  const filtered = state.products.filter((p) => {
    if (pCat !== "ALL" && p.category !== pCat) return false;
    if (pq) {
      const hay = [p.name, p.category, p.qikinkSkuPrefix, p.qikinkDesignId, p.fitType, p.id].join(" ").toLowerCase();
      if (!hay.includes(pq)) return false;
    }
    return true;
  });

  const grid = $("products-grid");
  if (filtered.length === 0) {
    grid.innerHTML = `<div class="panel"><p class="muted">No products match this filter.</p></div>`;
    return;
  }

  grid.innerHTML = filtered
    .map((p) => {
      const firstUrl = resolveAdminProductThumb(p);
      const thumb = firstUrl
        ? `<img class="product-thumb" src="${escapeHtml(firstUrl)}" alt="${escapeHtml(p.name)}" onerror="this.style.display='none'" />`
        : `<div class="product-thumb-placeholder"><span class="mono muted">${escapeHtml(p.fallbackKey || "STUDIO")}</span></div>`;
      const compareHtml =
        p.compareAtPriceInr && Number(p.compareAtPriceInr) > Number(p.priceInr)
          ? `<span class="muted" style="text-decoration:line-through; margin-left:6px;">${formatInr(p.compareAtPriceInr)}</span>`
          : "";
      const pid = escapeHtml(p.id);

      return `
      <div class="product-card" data-prod-card="${pid}">
        <div>
          <div style="display:flex; gap:12px; align-items:flex-start;">
            ${thumb}
            <div style="flex:1; min-width:0;">
              <div class="mono muted">${escapeHtml(p.category)} · ${escapeHtml(p.fitType || "Fit unset")}</div>
              <h3 style="margin-top:2px;">${escapeHtml(p.name)}</h3>
              <div style="margin-top:4px; font-weight:700;">${formatInr(p.priceInr)}${compareHtml}</div>
            </div>
          </div>

          <div style="margin-top:10px; display:flex; gap:6px; flex-wrap:wrap;">
            <button type="button" class="toggle-pill ${p.active ? "on-active" : ""}" data-toggle-prod-flag="active" data-prod-id="${pid}" title="Toggle Live/Hidden">${p.active ? "● ACTIVE" : "○ HIDDEN"}</button>
            <button type="button" class="toggle-pill ${p.featured ? "on-featured" : ""}" data-toggle-prod-flag="featured" data-prod-id="${pid}" title="Toggle Featured">${p.featured ? "★ FEATURED" : "FEATURE"}</button>
            <button type="button" class="toggle-pill ${p.newArrival ? "on-new" : ""}" data-toggle-prod-flag="newArrival" data-prod-id="${pid}" title="Toggle New Arrival">${p.newArrival ? "✦ NEW" : "SET NEW"}</button>
            <span class="badge ${Number(p.stockCount || 0) <= 10 ? "badge-pending" : "badge-neutral"}">STOCK: ${Number(p.stockCount || 0)}</span>
          </div>

          <div class="quick-edit-strip" style="margin-top:10px;">
            <div>
              <label>PRICE ₹</label>
              <input type="number" class="quick-price-input" min="1" max="500000" step="1" value="${Number(p.priceInr || 0)}" />
            </div>
            <div>
              <label>MRP ₹</label>
              <input type="number" class="quick-compare-input" min="0" max="500000" step="1" value="${p.compareAtPriceInr ?? ""}" placeholder="—" />
            </div>
            <div>
              <label>STOCK</label>
              <input type="number" class="quick-stock-input" min="0" max="100000" step="1" value="${Number(p.stockCount || 0)}" />
            </div>
            <button type="button" class="btn btn-sm btn-primary quick-save-btn" data-quick-save-prod="${pid}">SAVE</button>
          </div>

          <div class="mono muted" style="margin-top:8px;">
            COLOURS: ${(p.colors || []).join(", ")}<br />
            SIZES: ${(p.sizes || []).join(", ")} · SPEC ROWS: ${(p.sizeMeasurements || []).length}<br />
            QIKINK: ${escapeHtml(p.qikinkSkuPrefix || "—")} / ${escapeHtml(p.qikinkDesignId || "—")}
          </div>
        </div>
        <div style="display:flex; gap:6px; justify-content:flex-end; flex-wrap:wrap; border-top:1px solid var(--void-border); padding-top:10px;">
          <button type="button" class="btn btn-sm" data-dup-prod="${pid}">DUPLICATE</button>
          <button type="button" class="btn btn-sm" data-edit-prod="${pid}">EDIT ALL</button>
          <button type="button" class="btn btn-danger btn-sm" data-del-prod="${pid}">DELETE</button>
        </div>
      </div>`;
    })
    .join("");
}

function renderCustomersTab() {
  const q = state.filters.customerQuery.trim().toLowerCase();
  const filtered = state.customers.filter((c) => {
    if (!q) return true;
    return [c.displayName, c.email, c.phone, c.userId].join(" ").toLowerCase().includes(q);
  });

  const el = $("customers-list");
  if (filtered.length === 0) {
    el.innerHTML = `<p class="muted">No customers match this query.</p>`;
  } else {
    el.innerHTML = filtered
      .map((c) => {
        const custOrders = state.orders.filter((o) => o.userId === (c.userId || c.id));
        const totalSpend = custOrders
          .filter((o) => o.paymentStatus !== "CANCELLED" && o.fulfillmentStatus !== "CANCELLED")
          .reduce((s, o) => s + Number(o.totalInr || 0), 0);
        const isExpanded = state.expandedCustomerIds.has(c.id);
        const ordersDetail = isExpanded
          ? `<div style="margin-top:10px; border-top:1px solid var(--void-border); padding-top:10px;">
              ${
                custOrders.length === 0
                  ? `<div class="muted">No orders placed yet.</div>`
                  : custOrders
                      .map(
                        (o) => `
                  <div class="order-item-row" style="margin-bottom:6px;">
                    <div>
                      <strong>${escapeHtml(o.orderNumber)}</strong> · ${formatTimestamp(o.createdAt)} · ${escapeHtml(
                          FULFILLMENT_LABELS[o.fulfillmentStatus] || o.fulfillmentStatus
                        )}
                    </div>
                    <div style="display:flex; gap:8px; align-items:center;">
                      <strong>${formatInr(o.totalInr)}</strong>
                      <button class="btn btn-sm" data-manage-order="${escapeHtml(o.id)}">OPEN</button>
                    </div>
                  </div>`
                      )
                      .join("")
              }
            </div>`
          : "";

        return `
        <div class="order-card">
          <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:10px;">
            <div>
              <strong>${escapeHtml(c.displayName || "Unnamed Customer")}</strong><br />
              <span class="muted">${escapeHtml(c.email)} · ${escapeHtml(c.phone || "No phone")}</span>
            </div>
            <div style="display:flex; gap:12px; align-items:center;">
              <div style="text-align:right;">
                <strong>${custOrders.length} ORDERS</strong><br />
                <span class="mono muted">LTV ${formatInr(totalSpend)}</span>
              </div>
              <button class="btn btn-sm" data-toggle-cust="${escapeHtml(c.id)}">${
          isExpanded ? "HIDE ORDERS" : "VIEW ORDERS"
        }</button>
            </div>
          </div>
          ${ordersDetail}
        </div>`;
      })
      .join("");
  }

  // Subscribers table
  $("subscribers-count").textContent = String(state.subscribers.length);
  $("subscribers-tbody").innerHTML =
    state.subscribers.length === 0
      ? `<tr><td colspan="3" class="muted">No newsletter subscribers yet.</td></tr>`
      : state.subscribers
          .map(
            (s) => `
        <tr>
          <td><strong>${escapeHtml(s.email)}</strong></td>
          <td class="mono muted">${escapeHtml(s.userId)}</td>
          <td class="mono muted">${formatTimestamp(s.createdAt)}</td>
        </tr>`
          )
          .join("");
}

function populateStorefrontForm() {
  const cfg = state.config;
  $("cfg-announcement").value = cfg.announcementText || "";
  $("cfg-announcement-active").checked = Boolean(cfg.announcementActive);
  $("cfg-hero-headline").value = cfg.heroHeadline || "";
  $("cfg-hero-subheadline").value = cfg.heroSubheadline || "";
  $("cfg-story-headline").value = cfg.storyHeadline || "";
  $("cfg-story-body").value = cfg.storyBody || "";
  $("cfg-shipping-fee").value = Number(cfg.shippingFeeInr ?? 0);
  $("cfg-free-threshold").value = Number(cfg.freeShippingThresholdInr ?? 0);
  $("cfg-tax-rate").value = Number(cfg.taxRatePercent ?? 12);
  $("cfg-support-email").value = cfg.supportEmailPlaceholder || "";
  $("cfg-merchant-upi-id").value = cfg.merchantUpiId || "";
  $("cfg-merchant-payee-name").value = cfg.merchantPayeeName || "NorthStar Devs";
  $("cfg-card-link-url").value = cfg.cardPaymentLinkUrl || "";
  $("cfg-card-enabled").checked = cfg.cardCheckoutEnabled !== false;
  $("cfg-cod-enabled").checked = Boolean(cfg.codEnabled);
}

function renderAuditTab() {
  const ownerUid = state.user?.uid || "—";
  const ownerEmail = state.user?.email || DESIGNATED_OWNER_EMAIL;
  $("owner-recovery-details").innerHTML = `
    <div><strong>ROLE:</strong> ${escapeHtml(state.ownerRecord?.role || "OWNER")}</div>
    <div><strong>AUTHENTICATED EMAIL:</strong> ${escapeHtml(ownerEmail)}</div>
    <div><strong>ADMIN UID:</strong> <code>${escapeHtml(ownerUid)}</code></div>
    <div><strong>FIRESTORE DATABASE:</strong> <code>${escapeHtml(FIRESTORE_DATABASE_ID)}</code></div>
    <div><strong>FIREBASE HOSTING URL:</strong> <code>https://${escapeHtml(FIREBASE_CONFIG.projectId)}.web.app</code></div>
    <div style="margin-top:6px;"><strong>RECOVERY HINT:</strong> ${escapeHtml(
      state.ownerRecord?.recoveryHint ||
        "Recover primary Google owner account at accounts.google.com/signin/recovery or re-bind admins/{uid} in Firebase Console."
    )}</div>
  `;

  $("audit-logs-tbody").innerHTML =
    state.auditLogs.length === 0
      ? `<tr><td colspan="5" class="muted">No audit events recorded yet.</td></tr>`
      : state.auditLogs
          .map(
            (log) => `
        <tr>
          <td class="mono muted">${formatTimestamp(log.createdAt)}</td>
          <td><span class="badge badge-neutral">${escapeHtml(log.action)}</span></td>
          <td class="mono">${escapeHtml(log.targetType)} · ${escapeHtml(log.targetId)}</td>
          <td>${escapeHtml(log.summary)}</td>
          <td class="mono muted">${escapeHtml(log.actorEmail)}</td>
        </tr>`
          )
          .join("");
}

// ============================================================================
// ORDER MANAGEMENT MODAL
// ============================================================================
function openOrderModal(orderId) {
  const order = state.orders.find((o) => o.id === orderId);
  if (!order) return;

  $("ord-id").value = order.id;
  $("modal-order-title").textContent = `${order.orderNumber} — ${order.customerName}`;
  $("ord-payment-status").value = order.paymentStatus || "PENDING_VERIFICATION";
  $("ord-fulfillment-status").value = order.fulfillmentStatus || "ORDER_CONFIRMED";
  $("ord-qikink-sync").value = order.qikinkSyncStatus || "NOT_SUBMITTED";
  $("ord-courier-name").value = order.courierName || "";
  $("ord-tracking-number").value = order.trackingNumber || "";
  $("ord-note").value = "";

  $("modal-order-summary").innerHTML = `
    <div><strong>TOTAL:</strong> ${formatInr(order.totalInr)} (${escapeHtml(order.paymentMethod)}${
    order.paymentReference ? ` · Ref: ${escapeHtml(order.paymentReference)}` : ""
  })</div>
    <div><strong>ADDRESS:</strong> ${escapeHtml(order.streetAddress)}, ${escapeHtml(order.city)}, ${escapeHtml(
    order.stateName
  )} ${escapeHtml(order.pinCode)} · Tel ${escapeHtml(order.customerPhone)}</div>
  `;

  $("modal-order-milestones").innerHTML = `
    <div class="mono" style="margin-bottom:6px;">RECORDED MILESTONE TIMESTAMPS</div>
    <div class="mono muted" style="text-transform:none;">
      Payment Verified: ${formatTimestamp(order.paymentVerifiedAt)}<br />
      Submitted to Fulfilment: ${formatTimestamp(order.submittedToFulfilmentAt)}<br />
      In Production: ${formatTimestamp(order.inProductionAt)}<br />
      Shipped: ${formatTimestamp(order.shippedAt)}<br />
      Out for Delivery: ${formatTimestamp(order.outForDeliveryAt)}<br />
      Delivered: ${formatTimestamp(order.deliveredAt)}
    </div>
  `;

  showModalError("modal-order-error", "");
  $("modal-order").classList.remove("hidden");
}

async function saveOrderUpdate(e) {
  e.preventDefault();
  const orderId = $("ord-id").value;
  const order = state.orders.find((o) => o.id === orderId);
  if (!order) return;

  const newPay = $("ord-payment-status").value;
  const newFulfill = $("ord-fulfillment-status").value;
  const newSync = $("ord-qikink-sync").value;
  const courier = $("ord-courier-name").value.trim().slice(0, 80);
  const tracking = $("ord-tracking-number").value.trim().slice(0, 80);
  const note = $("ord-note").value.trim().slice(0, 180);

  const clientSafeNow = Timestamp.fromMillis(Date.now() - 1000);
  const statusHistory = Array.isArray(order.statusHistory) ? [...order.statusHistory] : [];
  const paymentEvents = Array.isArray(order.paymentEvents) ? [...order.paymentEvents] : [];

  if (newFulfill !== order.fulfillmentStatus || note) {
    statusHistory.push({
      status: newFulfill,
      label: FULFILLMENT_LABELS[newFulfill] || newFulfill,
      note:
        note ||
        (tracking
          ? `Courier ${courier || "Assigned"} · Tracking ${tracking}`
          : `Updated to ${FULFILLMENT_LABELS[newFulfill] || newFulfill} via Web Admin`),
      actorUid: state.user?.uid || "admin",
      occurredAt: clientSafeNow
    });
  }

  if (newPay !== order.paymentStatus) {
    paymentEvents.push({
      status: newPay,
      method: order.paymentMethod || "UPI",
      reference: order.paymentReference || "",
      note: note || `Payment marked ${PAYMENT_LABELS[newPay] || newPay}`,
      occurredAt: clientSafeNow
    });
  }

  const stageRank = {
    ORDER_CONFIRMED: 0,
    PAYMENT_VERIFIED: 1,
    SUBMITTED_TO_FULFILMENT: 2,
    IN_PRODUCTION: 3,
    SHIPPED: 4,
    OUT_FOR_DELIVERY: 5,
    DELIVERED: 6
  };
  const rank = stageRank[newFulfill] ?? -1;

  const updatePayload = {
    paymentStatus: newPay,
    fulfillmentStatus: newFulfill,
    qikinkSyncStatus: newSync,
    courierName: courier,
    trackingNumber: tracking,
    paymentVerifiedAt:
      order.paymentVerifiedAt || (newPay === "PAID" || rank >= 1 ? serverTimestamp() : null),
    submittedToFulfilmentAt:
      order.submittedToFulfilmentAt || (rank >= 2 ? serverTimestamp() : null),
    inProductionAt: order.inProductionAt || (rank >= 3 ? serverTimestamp() : null),
    shippedAt: order.shippedAt || (rank >= 4 ? serverTimestamp() : null),
    outForDeliveryAt: order.outForDeliveryAt || (rank >= 5 ? serverTimestamp() : null),
    deliveredAt: order.deliveredAt || (rank >= 6 ? serverTimestamp() : null),
    statusHistory: statusHistory.slice(-40),
    paymentEvents: paymentEvents.slice(-40),
    updatedAt: serverTimestamp()
  };

  try {
    await updateDoc(doc(db, "orders", orderId), updatePayload);
    await recordAuditLog(
      "ORDER_UPDATED",
      "ORDER",
      orderId,
      `Order ${order.orderNumber}: pay=${newPay}, stage=${newFulfill}, qikink=${newSync}${
        tracking ? `, AWB=${tracking}` : ""
      }`
    );
    $("modal-order").classList.add("hidden");
    showToast(`Order ${order.orderNumber} updated`);
  } catch (err) {
    showModalError("modal-order-error", `Failed to update order: ${err.message}`);
    showDashboardError(`Failed to update order: ${err.message}`);
  }
}

async function quickQueueOrderForPod(orderId) {
  const order = state.orders.find((o) => o.id === orderId);
  if (!order) return;
  if (!isOrderPaymentEligibleForPod(order)) {
    showDashboardError(`Cannot queue ${order.orderNumber} before payment verification (current: ${order.paymentStatus}).`);
    return;
  }
  const nextStage =
    order.fulfillmentStatus === "ORDER_CONFIRMED" || order.fulfillmentStatus === "PAYMENT_VERIFIED"
      ? "SUBMITTED_TO_FULFILMENT"
      : order.fulfillmentStatus;
  const clientSafeNow = Timestamp.fromMillis(Date.now() - 1000);
  const statusHistory = Array.isArray(order.statusHistory) ? [...order.statusHistory] : [];
  statusHistory.push({
    status: nextStage,
    label: FULFILLMENT_LABELS[nextStage] || nextStage,
    note: "Queued for Qikink POD via Web Admin Console",
    actorUid: state.user?.uid || "admin",
    occurredAt: clientSafeNow
  });

  try {
    await updateDoc(doc(db, "orders", orderId), {
      qikinkSyncStatus: "QUEUED",
      fulfillmentStatus: nextStage,
      submittedToFulfilmentAt: order.submittedToFulfilmentAt || serverTimestamp(),
      statusHistory: statusHistory.slice(-40),
      updatedAt: serverTimestamp()
    });
    await recordAuditLog("ORDER_POD_QUEUED", "ORDER", orderId, `Queued ${order.orderNumber} for Qikink POD`);
    showToast(`${order.orderNumber} queued for Qikink POD`);
  } catch (err) {
    showDashboardError(`Failed to queue order: ${err.message}`);
  }
}

async function copyQikinkOrderJson(orderId) {
  const order = state.orders.find((o) => o.id === orderId);
  if (!order) return;
  const payload = buildQikinkApiPayload(order);
  const json = JSON.stringify(payload, null, 2);
  try {
    if (navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(json);
      showToast(`Copied Qikink JSON for ${order.orderNumber}`);
    } else {
      window.prompt(`Copy Qikink JSON for ${order.orderNumber}:`, json);
    }
  } catch (err) {
    showDashboardError(`Could not copy JSON: ${err.message}`);
  }
}

function saveQikinkRelayUrl() {
  const raw = ($("qikink-relay-url")?.value || "").trim().replace(/\/+$/, "");
  if (raw && !/^https?:\/\//i.test(raw)) {
    showDashboardError("Relay URL must start with https:// or http:// (or leave blank for manual JSON/CSV mode).");
    return "";
  }
  state.qikinkRelayUrl = raw;
  localStorage.setItem("void_qikink_relay_url", raw);
  renderFulfilmentTab();
  showToast(raw ? "Saved Qikink Relay URL" : "Cleared Qikink Relay URL (Manual mode active)");
  return raw;
}

async function testQikinkRelayConnection() {
  const baseUrl = saveQikinkRelayUrl();
  if (!baseUrl) return;
  const msgEl = $("qikink-relay-msg");
  const badgeEl = $("qikink-relay-status");
  const testBtn = $("btn-test-qikink-relay");
  if (!state.user) return;

  if (testBtn) {
    testBtn.disabled = true;
    testBtn.textContent = "CONNECTING...";
  }
  if (msgEl) {
    msgEl.textContent = "Connecting to Qikink relay (first request on free hosting can take ~30s)...";
  }

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 60000);

  try {
    const idToken = await state.user.getIdToken();
    const resp = await fetch(`${baseUrl}/qikink/test-connection`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${idToken}`
      },
      signal: controller.signal
    });
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok || !data.ok) {
      throw new Error(data.error || `HTTP ${resp.status}`);
    }
    if (badgeEl) {
      badgeEl.textContent = `CONNECTED (${data.environment || "QIKINK"})`;
      badgeEl.className = "badge badge-paid";
    }
    if (msgEl) {
      msgEl.textContent = data.message || `Connected to ${baseUrl}`;
    }
    showToast(data.message || "Qikink API connected!");
  } catch (err) {
    const errText = err?.name === "AbortError" ? "Request timed out after 60s (Render may still be waking up — tap TEST CONNECTION again)." : err.message;
    if (badgeEl) {
      badgeEl.textContent = "RELAY ERROR";
      badgeEl.className = "badge badge-failed";
    }
    if (msgEl) {
      msgEl.textContent = `Connection failed: ${errText}`;
    }
    showDashboardError(`Qikink test failed: ${errText}`);
  } finally {
    clearTimeout(timeoutId);
    if (testBtn) {
      testBtn.disabled = false;
      testBtn.textContent = "TEST CONNECTION";
    }
  }
}

async function dispatchOrderToQikinkRelay(orderId) {
  const baseUrl = String(state.qikinkRelayUrl || "").trim().replace(/\/+$/, "");
  const order = state.orders.find((o) => o.id === orderId);
  if (!state.user || !order) return;
  if (!baseUrl) {
    showDashboardError("Qikink Relay URL is not saved. Paste your Render URL above and click SAVE URL.");
    return;
  }
  if (!isOrderPaymentEligibleForPod(order)) {
    showDashboardError(`Confirm payment (or COD) for ${order.orderNumber} before sending to Qikink.`);
    return;
  }
  if (state.dispatchingOrderId) {
    showToast("Already sending an order to Qikink — please wait...");
    return;
  }

  showDashboardError("");
  state.dispatchingOrderId = orderId;
  state.orderDispatchStatus[orderId] = {
    type: "pending",
    text: "Sending to Qikink API... (if Render just woke up, this can take ~30–45s)"
  };
  const msgEl = $("qikink-relay-msg");
  if (msgEl) {
    msgEl.textContent = `Sending ${order.orderNumber} to Qikink API...`;
  }
  renderFulfilmentTab();
  showToast(`Sending ${order.orderNumber} to Qikink...`);

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), 60000);

  try {
    const idToken = await state.user.getIdToken();
    const resp = await fetch(`${baseUrl}/qikink/submit-order`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${idToken}`
      },
      body: JSON.stringify({ orderId }),
      signal: controller.signal
    });
    const data = await resp.json().catch(() => ({}));
    if (!resp.ok || !data.ok) {
      throw new Error(data.error || `HTTP ${resp.status}`);
    }
    const okMsg = `${order.orderNumber} sent to Qikink (${data.environment}): Ref ${data.externalOrderRef}`;
    state.orderDispatchStatus[orderId] = { type: "success", text: okMsg };
    if (msgEl) msgEl.textContent = okMsg;
    showToast(okMsg);
  } catch (err) {
    const errText =
      err?.name === "AbortError"
        ? "Timed out after 60s (Render may still be waking up — wait 10s and try again)."
        : err.message;
    const fullErr = `Qikink dispatch failed: ${errText}`;
    state.orderDispatchStatus[orderId] = { type: "error", text: fullErr };
    if (msgEl) msgEl.textContent = fullErr;
    if (state.filters.podFilter === "AWAITING") {
      state.filters.podFilter = "ALL";
      document.querySelectorAll("#fulfilment-filter-chips .chip").forEach((chip) => {
        chip.classList.toggle("active", chip.dataset.pod === "ALL");
      });
    }
    showDashboardError(fullErr);
  } finally {
    clearTimeout(timeoutId);
    state.dispatchingOrderId = null;
    renderFulfilmentTab();
  }
}

function exportQikinkOrdersCsv() {
  const eligible = state.orders.filter(
    (o) => isOrderPaymentEligibleForPod(o) && o.fulfillmentStatus !== "CANCELLED"
  );
  if (eligible.length === 0) {
    showToast("No payment-verified or COD orders ready to export for Qikink.");
    return;
  }
  const csvEsc = (v) => `"${String(v ?? "").replace(/"/g, '""')}"`;
  const rows = [
    [
      "order_number",
      "gateway",
      "total_order_value",
      "sku",
      "design_id",
      "quantity",
      "unit_price",
      "customer_name",
      "phone",
      "email",
      "address1",
      "city",
      "state",
      "pin_code"
    ].join(",")
  ];

  eligible.forEach((o) => {
    const payload = buildQikinkApiPayload(o);
    (o.items || []).forEach((item, idx) => {
      const li = payload.line_items[idx] || {};
      rows.push(
        [
          payload.order_number,
          payload.gateway,
          payload.total_order_value,
          li.sku || item.qikinkSkuMapping || "",
          item.qikinkDesignMapping || "",
          li.quantity || "1",
          li.price || String(item.unitPriceInr || 0),
          o.customerName,
          payload.shipping_address.phone,
          o.customerEmail,
          payload.shipping_address.address1,
          payload.shipping_address.city,
          payload.shipping_address.province,
          payload.shipping_address.zip
        ]
          .map(csvEsc)
          .join(",")
      );
    });
  });

  const blob = new Blob([rows.join("\n")], { type: "text/csv;charset=utf-8;" });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(blob);
  a.download = `thevoidlabel-qikink-orders-${new Date().toISOString().slice(0, 10)}.csv`;
  a.click();
  URL.revokeObjectURL(a.href);
  showToast(`Exported ${eligible.length} verified order(s) for Qikink`);
}

// ============================================================================
// PRODUCT CONTROL CENTER & INLINE QUICK ACTIONS
// ============================================================================
async function quickSaveProductPricingStock(productId) {
  const card = document.querySelector(`[data-prod-card="${CSS.escape(productId)}"]`);
  const prod = state.products.find((p) => p.id === productId);
  if (!card || !prod) return;

  const priceVal = Number(card.querySelector(".quick-price-input")?.value);
  const compareRaw = String(card.querySelector(".quick-compare-input")?.value ?? "").trim();
  const stockVal = Math.trunc(Number(card.querySelector(".quick-stock-input")?.value ?? 0));

  if (!Number.isFinite(priceVal) || priceVal <= 0 || priceVal > 500000) {
    showToast("Price must be between ₹1 and ₹5,00,000");
    return;
  }
  if (!Number.isFinite(stockVal) || stockVal < 0 || stockVal > 100000) {
    showToast("Stock must be between 0 and 1,00,000");
    return;
  }

  let compareAtPriceInr = null;
  if (compareRaw !== "") {
    const num = Number(compareRaw);
    if (!Number.isFinite(num) || num < 0 || num > 500000) {
      showToast("Compare-at price must be between 0 and ₹5,00,000");
      return;
    }
    compareAtPriceInr = num;
  }

  try {
    await updateDoc(doc(db, "products", productId), {
      priceInr: priceVal,
      compareAtPriceInr,
      stockCount: stockVal,
      updatedAt: serverTimestamp()
    });
    await recordAuditLog(
      "PRODUCT_QUICK_UPDATED",
      "PRODUCT",
      productId,
      `${prod.name}: ${formatInr(priceVal)}${compareAtPriceInr ? ` (MRP ${formatInr(compareAtPriceInr)})` : ""}, stock=${stockVal}`
    );
    showToast(`Saved ${prod.name}: ${formatInr(priceVal)} · Stock ${stockVal}`);
  } catch (err) {
    showDashboardError(`Quick save failed: ${err.message}`);
  }
}

async function quickToggleProductFlag(productId, flag) {
  if (!["active", "featured", "newArrival"].includes(flag)) return;
  const prod = state.products.find((p) => p.id === productId);
  if (!prod) return;
  const nextVal = !Boolean(prod[flag]);
  try {
    await updateDoc(doc(db, "products", productId), {
      [flag]: nextVal,
      updatedAt: serverTimestamp()
    });
    await recordAuditLog("PRODUCT_FLAG_TOGGLED", "PRODUCT", productId, `${prod.name}: ${flag}=${nextVal}`);
    showToast(`${prod.name}: ${flag} = ${nextVal ? "ON" : "OFF"}`);
  } catch (err) {
    showDashboardError(`Toggle failed: ${err.message}`);
  }
}

function renderDiscountPreview() {
  const price = Number($("prod-price").value || 0);
  const compare = Number($("prod-compare-price").value || 0);
  const el = $("prod-discount-preview");
  if (price > 0 && compare > price) {
    const pct = Math.round(((compare - price) / compare) * 100);
    el.textContent = `${pct}% OFF STRIKETHROUGH`;
    el.className = "badge badge-paid";
    el.classList.remove("hidden");
  } else {
    el.classList.add("hidden");
  }
}

function renderColorChipsEditor() {
  const cols = state.editingColors;
  $("prod-colors").value = cols.join(", ");
  $("prod-colors-chips").innerHTML =
    cols.length === 0
      ? `<span class="muted">No colours added yet.</span>`
      : cols
          .map(
            (c, idx) =>
              `<span class="variant-chip">${escapeHtml(c)}<button type="button" data-remove-color="${idx}" aria-label="Remove colour">×</button></span>`
          )
          .join("");
  renderColorImagesEditor();
  renderSkuPreview();
}

function addColorToEditor(rawColor) {
  const clean = String(rawColor || "").trim().slice(0, 32);
  if (!clean) return;
  if (state.editingColors.length >= 10) {
    showToast("Maximum 10 colours per product.");
    return;
  }
  if (!state.editingColors.some((c) => c.toLowerCase() === clean.toLowerCase())) {
    state.editingColors.push(clean);
  }
  renderColorChipsEditor();
}

function renderSizeTogglesEditor() {
  const sizes = state.editingSizes;
  $("prod-sizes").value = sizes.join(", ");
  $("prod-size-toggles")
    .querySelectorAll("[data-toggle-size]")
    .forEach((btn) => {
      const sz = btn.dataset.toggleSize;
      btn.classList.toggle("active", sizes.some((s) => s.toUpperCase() === sz.toUpperCase()));
    });
  const customSizes = sizes.filter((s) => !["XS", "S", "M", "L", "XL", "XXL", "3XL"].includes(s.toUpperCase()));
  $("prod-sizes-selected").textContent =
    sizes.length === 0
      ? "SELECT AT LEAST 1 SIZE"
      : `SELECTED ORDER: ${sizes.join(" · ")}${customSizes.length ? ` (CUSTOM: ${customSizes.join(", ")})` : ""}`;
  renderSkuPreview();
}

function toggleSizeInEditor(sz) {
  const idx = state.editingSizes.findIndex((s) => s.toUpperCase() === sz.toUpperCase());
  if (idx >= 0) {
    state.editingSizes.splice(idx, 1);
  } else {
    if (state.editingSizes.length >= 10) {
      showToast("Maximum 10 sizes per product.");
      return;
    }
    state.editingSizes.push(sz);
  }
  renderSizeTogglesEditor();
}

function addCustomSizeToEditor(rawSize) {
  const clean = String(rawSize || "").trim().toUpperCase().slice(0, 16);
  if (!clean) return;
  if (state.editingSizes.length >= 10) {
    showToast("Maximum 10 sizes per product.");
    return;
  }
  if (!state.editingSizes.some((s) => s.toUpperCase() === clean)) {
    state.editingSizes.push(clean);
  }
  renderSizeTogglesEditor();
}

function renderStudioAssetPreview() {
  const key = $("prod-fallback-key").value;
  const info = STUDIO_PREVIEW_MAP[key];
  const box = $("prod-studio-preview");
  if (!info) {
    box.innerHTML = `<div class="mono muted">NO BUILT-IN STUDIO PHOTO SELECTED — CUSTOM IMAGE URLS WILL BE USED</div>`;
    return;
  }
  box.innerHTML = `
    <img src="${escapeHtml(info.url)}" alt="${escapeHtml(info.label)}" onerror="this.style.display='none'" />
    <div>
      <div class="mono">BUILT-IN ASSET: ${escapeHtml(key)}</div>
      <div class="muted" style="font-size:12px;">${escapeHtml(info.label)}</div>
    </div>`;
}

function renderGalleryImagesEditor() {
  const urls = state.editingImageUrls;
  $("prod-image-urls").value = urls.join("\n");
  const grid = $("prod-gallery-preview-grid");
  if (urls.length === 0) {
    grid.innerHTML = `<div class="mono muted" style="grid-column:1/-1;">No custom gallery URLs yet — built-in studio asset will be used if selected above.</div>`;
    return;
  }
  grid.innerHTML = urls
    .map(
      (url, idx) => `
    <div class="media-preview-card">
      <img src="${escapeHtml(url)}" alt="View ${idx + 1}" onerror="this.alt='Broken URL'" />
      <div class="mono muted" style="font-size:9px; overflow:hidden; text-overflow:ellipsis; white-space:nowrap;">VIEW 0${idx + 1}</div>
      <div style="display:flex; gap:4px; justify-content:space-between;">
        <button type="button" class="btn btn-sm" data-move-gallery="${idx}:-1" ${idx === 0 ? "disabled" : ""} style="padding:3px 7px;">←</button>
        <button type="button" class="btn btn-sm" data-move-gallery="${idx}:1" ${idx === urls.length - 1 ? "disabled" : ""} style="padding:3px 7px;">→</button>
        <button type="button" class="btn btn-danger btn-sm" data-remove-gallery="${idx}" style="padding:3px 7px;">×</button>
      </div>
    </div>`
    )
    .join("");
}

function addGalleryUrlsFromInput(raw) {
  const incoming = String(raw || "")
    .split(/[\r\n,]+/)
    .map((u) => u.trim())
    .filter(Boolean);
  for (const url of incoming) {
    if (state.editingImageUrls.length >= 8) {
      showToast("Maximum 8 gallery photos per product.");
      break;
    }
    if (!state.editingImageUrls.includes(url)) state.editingImageUrls.push(url);
  }
  renderGalleryImagesEditor();
}

function renderColorImagesEditor() {
  const select = $("prod-color-img-select");
  const curSelected = select.value;
  const allColors = [...new Set([...state.editingColors, ...Object.keys(state.editingColorImages)])];
  select.innerHTML =
    allColors.length === 0
      ? `<option value="">Add a colour above first</option>`
      : allColors.map((c) => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
  if (allColors.includes(curSelected)) select.value = curSelected;

  const lines = Object.entries(state.editingColorImages)
    .filter(([, arr]) => Array.isArray(arr) && arr.length > 0)
    .map(([col, arr]) => `${col}: ${arr.join(", ")}`);
  $("prod-color-images").value = lines.join("\n");

  const entries = Object.entries(state.editingColorImages).filter(([, arr]) => Array.isArray(arr) && arr.length > 0);
  const listEl = $("prod-color-images-list");
  if (entries.length === 0) {
    listEl.innerHTML = `<div class="mono muted">No colour-specific images attached yet.</div>`;
    return;
  }
  listEl.innerHTML = entries
    .map(
      ([col, urls]) => `
    <div style="border:1px solid var(--void-border); padding:10px; margin-bottom:8px; background:var(--void-ivory-soft);">
      <div class="mono" style="margin-bottom:6px;">${escapeHtml(col)} (${urls.length})</div>
      <div class="media-preview-grid" style="margin-top:0;">
        ${urls
          .map(
            (u, idx) => `
          <div class="media-preview-card">
            <img src="${escapeHtml(u)}" alt="${escapeHtml(col)} ${idx + 1}" />
            <button type="button" class="btn btn-danger btn-sm" data-remove-color-img="${escapeHtml(col)}:${idx}">REMOVE</button>
          </div>`
          )
          .join("")}
      </div>
    </div>`
    )
    .join("");
}

function renderSizeSpecPreview() {
  const rows = state.editingSizeMeasurements || [];
  const wrap = $("prod-size-table-wrap");
  if (rows.length === 0) {
    wrap.innerHTML = `<div class="info-box" style="margin:6px 0 0 0;"><span class="muted">No custom measurement rows. Click a Qikink spec preset above or "+ ADD SIZE ROW" to define exact inch measurements.</span></div>`;
    return;
  }
  wrap.innerHTML = `
    <table style="margin-top:6px;">
      <thead>
        <tr>
          <th>SIZE</th>
          <th>CHEST</th>
          <th>SHOULDER</th>
          <th>LENGTH</th>
          <th>SLEEVE</th>
          <th>WAIST</th>
          <th>OUTSEAM</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        ${rows
          .map(
            (r, idx) => `
          <tr data-size-row="${idx}">
            <td><input type="text" class="size-table-input" data-size-field="size" value="${escapeHtml(r.size || "")}" placeholder="M" /></td>
            <td><input type="text" class="size-table-input" data-size-field="chestIn" value="${escapeHtml(r.chestIn || "")}" placeholder='42"' /></td>
            <td><input type="text" class="size-table-input" data-size-field="shoulderIn" value="${escapeHtml(r.shoulderIn || "")}" placeholder='19"' /></td>
            <td><input type="text" class="size-table-input" data-size-field="lengthIn" value="${escapeHtml(r.lengthIn || "")}" placeholder='28"' /></td>
            <td><input type="text" class="size-table-input" data-size-field="sleeveIn" value="${escapeHtml(r.sleeveIn || "")}" placeholder='8.5"' /></td>
            <td><input type="text" class="size-table-input" data-size-field="waistIn" value="${escapeHtml(r.waistIn || "")}" placeholder='32"' /></td>
            <td><input type="text" class="size-table-input" data-size-field="outseamIn" value="${escapeHtml(r.outseamIn || "")}" placeholder='40"' /></td>
            <td><button type="button" class="btn btn-danger btn-sm" data-del-size-row="${idx}" style="padding:3px 8px;">×</button></td>
          </tr>`
          )
          .join("")}
      </tbody>
    </table>`;
}

function renderSkuPreview() {
  const prefix = ($("prod-qikink-sku").value || "TVL").trim().toUpperCase();
  const design = ($("prod-qikink-design").value || "NO-DESIGN").trim().toUpperCase();
  const sampleCol = (state.editingColors[0] || "OBS").slice(0, 3).toUpperCase();
  const sampleSize = (state.editingSizes[0] || "M").toUpperCase();
  $("prod-sku-preview").textContent = `SAMPLE VARIANT SKU: ${prefix}-${sampleCol}-${sampleSize} · DESIGN: ${design}`;
}

function openProductModal(productId = null, duplicateFromId = null) {
  const sourceProd = duplicateFromId
    ? state.products.find((p) => p.id === duplicateFromId)
    : productId
      ? state.products.find((p) => p.id === productId)
      : null;
  const isDuplicate = Boolean(duplicateFromId && sourceProd);
  const isEdit = Boolean(productId && sourceProd && !isDuplicate);

  $("modal-product-title").textContent = isEdit
    ? `EDIT: ${sourceProd.name}`
    : isDuplicate
      ? `DUPLICATE FROM: ${sourceProd.name}`
      : "NEW PRODUCT";
  $("prod-id").value = isEdit ? sourceProd.id : "";
  $("btn-modal-duplicate-product").classList.toggle("hidden", !isEdit);
  $("btn-modal-duplicate-product").dataset.dupSource = isEdit ? sourceProd.id : "";

  const slugInput = $("prod-slug");
  slugInput.value = isEdit ? sourceProd.id : isDuplicate ? `${sourceProd.id}-copy` : "";
  slugInput.disabled = isEdit;
  state.slugManuallyEdited = isEdit || isDuplicate;

  $("prod-name").value = sourceProd ? (isDuplicate ? `${sourceProd.name} (Copy)` : sourceProd.name) : "";
  $("prod-category").value = sourceProd?.category || state.collections[0]?.name || "Hoodies";
  $("prod-description").value = sourceProd?.description || "";
  $("prod-price").value = sourceProd?.priceInr ?? 999;
  $("prod-compare-price").value = sourceProd?.compareAtPriceInr ?? "";
  $("prod-stock").value = sourceProd?.stockCount ?? 25;
  $("prod-popularity").value = sourceProd?.popularityScore ?? 60;

  const fallbackSelect = $("prod-fallback-key");
  const fbKey = sourceProd?.fallbackKey || "none";
  if ([...fallbackSelect.options].some((o) => o.value === fbKey)) {
    fallbackSelect.value = fbKey;
  } else {
    fallbackSelect.value = "none";
  }

  $("prod-qikink-sku").value = sourceProd?.qikinkSkuPrefix || "";
  $("prod-qikink-design").value = sourceProd?.qikinkDesignId || "";
  $("prod-fit-type").value = sourceProd?.fitType || "";
  $("prod-size-source").value = sourceProd?.sizeChartSource || "";
  $("prod-fit-note").value = sourceProd?.fitNote || "";

  $("prod-active").checked = sourceProd ? Boolean(sourceProd.active) : true;
  $("prod-featured").checked = Boolean(sourceProd?.featured);
  $("prod-new-arrival").checked = Boolean(sourceProd?.newArrival);

  state.editingColors = Array.isArray(sourceProd?.colors) && sourceProd.colors.length > 0 ? [...sourceProd.colors] : ["Obsidian"];
  state.editingSizes = Array.isArray(sourceProd?.sizes) && sourceProd.sizes.length > 0 ? [...sourceProd.sizes] : ["S", "M", "L", "XL"];
  state.editingImageUrls = Array.isArray(sourceProd?.imageUrls) ? [...sourceProd.imageUrls] : [];
  const ci = {};
  Object.entries(sourceProd?.colorImages || {}).forEach(([k, v]) => {
    if (Array.isArray(v) && v.length > 0) ci[k] = [...v];
  });
  state.editingColorImages = ci;

  state.editingSizeMeasurements = Array.isArray(sourceProd?.sizeMeasurements)
    ? sourceProd.sizeMeasurements.map((r) => ({ ...r }))
    : [];
  state.editingProductSpecSource = sourceProd?.sizeChartSource || "";

  $("prod-add-color-input").value = "";
  $("prod-add-size-input").value = "";
  $("prod-add-gallery-url").value = "";
  $("prod-add-color-img-url").value = "";

  renderDiscountPreview();
  renderColorChipsEditor();
  renderSizeTogglesEditor();
  renderStudioAssetPreview();
  renderGalleryImagesEditor();
  renderSizeSpecPreview();
  renderSkuPreview();

  showModalError("modal-product-error", "");
  $("modal-product").classList.remove("hidden");
}

function applyQikinkPreset(presetKey) {
  if (presetKey === "CLEAR") {
    state.editingSizeMeasurements = [];
    state.editingProductSpecSource = "Supplier/manufacturer measurement sheet pending upload";
    $("prod-size-source").value = state.editingProductSpecSource;
    renderSizeSpecPreview();
    return;
  }
  const preset = QIKINK_PRESETS[presetKey];
  if (!preset) return;
  $("prod-fit-type").value = preset.fitType;
  $("prod-fit-note").value = preset.fitNote;
  $("prod-size-source").value = preset.sourceLabel;
  state.editingProductSpecSource = preset.sourceLabel;
  state.editingSizeMeasurements = preset.rows.map((r) => ({ ...r }));
  renderSizeSpecPreview();
}

async function saveProductForm(e) {
  e.preventDefault();
  showModalError("modal-product-error", "");
  const existingId = $("prod-id").value.trim();
  const existing = existingId ? state.products.find((p) => p.id === existingId) : null;
  const name = $("prod-name").value.trim();
  const category = $("prod-category").value.trim().slice(0, 60);
  const rawSlug = $("prod-slug").value.trim();
  const productId = existingId || slugifyId(rawSlug || name).slice(0, 128);

  const pendingGalleryInput = $("prod-add-gallery-url").value.trim();
  if (pendingGalleryInput) {
    addGalleryUrlsFromInput(pendingGalleryInput);
    $("prod-add-gallery-url").value = "";
  }
  const pendingColorUrl = $("prod-add-color-img-url").value.trim();
  const pendingColorKey = $("prod-color-img-select").value;
  if (pendingColorUrl && pendingColorKey) {
    if (!Array.isArray(state.editingColorImages[pendingColorKey])) state.editingColorImages[pendingColorKey] = [];
    if (state.editingColorImages[pendingColorKey].length < 8 && !state.editingColorImages[pendingColorKey].includes(pendingColorUrl)) {
      state.editingColorImages[pendingColorKey].push(pendingColorUrl);
    }
    $("prod-add-color-img-url").value = "";
    renderColorImagesEditor();
  }

  const colors = state.editingColors.map((s) => s.trim()).filter(Boolean).slice(0, 10);
  const sizes = state.editingSizes.map((s) => s.trim()).filter(Boolean).slice(0, 10);

  if (!name || !category || !productId || colors.length === 0 || sizes.length === 0) {
    showModalError("modal-product-error", "Product name, category, ID/slug, at least 1 colour, and 1 size are required.");
    return;
  }

  const priceInr = Number($("prod-price").value);
  if (!Number.isFinite(priceInr) || priceInr <= 0 || priceInr > 500000) {
    showModalError("modal-product-error", "Selling price must be between ₹1 and ₹5,00,000.");
    return;
  }

  const imageUrls = state.editingImageUrls.map((s) => s.trim()).filter(Boolean).slice(0, 8);
  const colorImages = {};
  Object.entries(state.editingColorImages).forEach(([col, urls]) => {
    const clean = (urls || []).map((u) => String(u).trim()).filter(Boolean).slice(0, 8);
    if (col && clean.length > 0 && Object.keys(colorImages).length < 10) {
      colorImages[col] = clean;
    }
  });

  const cleanedSizeRows = state.editingSizeMeasurements
    .map((r) => ({
      size: String(r.size || "").trim().slice(0, 16),
      chestIn: String(r.chestIn || "").trim().slice(0, 16),
      shoulderIn: String(r.shoulderIn || "").trim().slice(0, 16),
      lengthIn: String(r.lengthIn || "").trim().slice(0, 16),
      sleeveIn: String(r.sleeveIn || "").trim().slice(0, 16),
      waistIn: String(r.waistIn || "").trim().slice(0, 16),
      outseamIn: String(r.outseamIn || "").trim().slice(0, 16)
    }))
    .filter((r) => r.size)
    .slice(0, 12);

  const compareRaw = $("prod-compare-price").value.trim();
  const compareAtPriceInr = compareRaw === "" ? null : Number(compareRaw);
  if (compareAtPriceInr !== null && (!Number.isFinite(compareAtPriceInr) || compareAtPriceInr < 0 || compareAtPriceInr > 500000)) {
    showModalError("modal-product-error", "Compare-at price must be between 0 and ₹5,00,000.");
    return;
  }

  const payload = {
    name: name.slice(0, 100),
    category,
    description: $("prod-description").value.trim().slice(0, 1200),
    fitType: $("prod-fit-type").value.trim().slice(0, 60),
    fitNote: $("prod-fit-note").value.trim().slice(0, 500),
    sizeChartSource: $("prod-size-source").value.trim().slice(0, 160),
    sizeMeasurements: cleanedSizeRows,
    priceInr,
    compareAtPriceInr,
    colors,
    colorImages,
    sizes,
    stockCount: Math.max(0, Math.min(100000, Math.trunc(Number($("prod-stock").value || 0)))),
    imageUrls,
    fallbackKey: ($("prod-fallback-key").value.trim() || "none").slice(0, 40),
    featured: $("prod-featured").checked,
    newArrival: $("prod-new-arrival").checked,
    popularityScore: Math.max(0, Math.min(1000000, Math.trunc(Number($("prod-popularity").value || 0)))),
    qikinkSkuPrefix: $("prod-qikink-sku").value.trim().slice(0, 64),
    qikinkDesignId: $("prod-qikink-design").value.trim().slice(0, 64),
    active: $("prod-active").checked,
    createdAt: existing?.createdAt || serverTimestamp(),
    updatedAt: serverTimestamp()
  };

  try {
    await setDoc(doc(db, "products", productId), payload);
    await recordAuditLog(
      existing ? "PRODUCT_UPDATED" : "PRODUCT_CREATED",
      "PRODUCT",
      productId,
      `${existing ? "Updated" : "Created"} product ${payload.name} (${formatInr(payload.priceInr)})`
    );
    $("modal-product").classList.add("hidden");
    showToast(`Saved product ${payload.name}`);
  } catch (err) {
    showModalError("modal-product-error", `Failed to save product: ${err.message}`);
    showDashboardError(`Failed to save product: ${err.message}`);
  }
}

async function deleteProductById(productId) {
  const prod = state.products.find((p) => p.id === productId);
  if (!confirm(`Delete product "${prod?.name || productId}" permanently from catalog?`)) return;
  try {
    await deleteDoc(doc(db, "products", productId));
    await recordAuditLog("PRODUCT_DELETED", "PRODUCT", productId, `Deleted product ${prod?.name || productId}`);
    showToast("Product deleted");
  } catch (err) {
    showDashboardError(`Failed to delete product: ${err.message}`);
  }
}

// ============================================================================
// COLLECTION EDITOR MODAL
// ============================================================================
function openCollectionModal(colId = null) {
  const col = colId ? state.collections.find((c) => c.id === colId) : null;
  $("modal-collection-title").textContent = col ? `EDIT COLLECTION: ${col.name}` : "NEW COLLECTION";
  $("col-id").value = col ? col.id : "";
  $("col-name").value = col?.name || "";
  $("col-slug").value = col?.slug || "";
  $("col-description").value = col?.description || "";
  $("col-order").value = col?.displayOrder ?? state.collections.length + 1;
  $("col-active").checked = col ? Boolean(col.active) : true;
  showModalError("modal-collection-error", "");
  $("modal-collection").classList.remove("hidden");
}

async function saveCollectionForm(e) {
  e.preventDefault();
  showModalError("modal-collection-error", "");
  const existingId = $("col-id").value.trim();
  const existing = existingId ? state.collections.find((c) => c.id === existingId) : null;
  const name = $("col-name").value.trim().slice(0, 60);
  const slug = slugifyId($("col-slug").value.trim() || name).slice(0, 60);
  const colId = existingId || slug;
  if (!name || !slug) {
    showModalError("modal-collection-error", "Collection name and slug are required.");
    return;
  }

  const payload = {
    name,
    slug,
    description: $("col-description").value.trim().slice(0, 300),
    displayOrder: Math.max(0, Math.min(1000, Math.trunc(Number($("col-order").value || 0)))),
    active: $("col-active").checked,
    createdAt: existing?.createdAt || serverTimestamp(),
    updatedAt: serverTimestamp()
  };

  try {
    await setDoc(doc(db, "collections", colId), payload);
    await recordAuditLog(
      existing ? "COLLECTION_UPDATED" : "COLLECTION_CREATED",
      "COLLECTION",
      colId,
      `${existing ? "Updated" : "Created"} collection ${name}`
    );
    $("modal-collection").classList.add("hidden");
    showToast(`Saved collection ${name}`);
  } catch (err) {
    showModalError("modal-collection-error", `Failed to save collection: ${err.message}`);
    showDashboardError(`Failed to save collection: ${err.message}`);
  }
}

async function deleteCollectionById(colId) {
  const col = state.collections.find((c) => c.id === colId);
  if (!confirm(`Delete collection "${col?.name || colId}"?`)) return;
  try {
    await deleteDoc(doc(db, "collections", colId));
    await recordAuditLog("COLLECTION_DELETED", "COLLECTION", colId, `Deleted collection ${col?.name || colId}`);
    showToast("Collection deleted");
  } catch (err) {
    showDashboardError(`Failed to delete collection: ${err.message}`);
  }
}

// ============================================================================
// STOREFRONT CONFIG SAVE & NEWSLETTER CSV EXPORT
// ============================================================================
async function saveStorefrontConfigForm(e) {
  e.preventDefault();
  const statusEl = $("cfg-save-status");
  const okEl = $("cfg-save-ok");
  const btn = $("btn-save-storefront-config");
  if (statusEl) {
    statusEl.classList.add("hidden");
    statusEl.textContent = "";
  }
  if (okEl) okEl.classList.add("hidden");

  const showCfgErr = (msg) => {
    if (statusEl) {
      statusEl.textContent = msg;
      statusEl.classList.remove("hidden");
    }
    showToast(msg);
  };

  const heroHeadline = $("cfg-hero-headline").value.trim().slice(0, 120);
  if (!heroHeadline) {
    showCfgErr("Hero headline cannot be blank.");
    return;
  }

  let cardLinkRaw = $("cfg-card-link-url").value.trim().slice(0, 500);
  if (cardLinkRaw && !/^https?:\/\//i.test(cardLinkRaw)) {
    if (/^[a-z0-9.-]+\.[a-z]{2,}(\/|$)/i.test(cardLinkRaw)) {
      cardLinkRaw = `https://${cardLinkRaw}`;
      $("cfg-card-link-url").value = cardLinkRaw;
    } else {
      showCfgErr("Card payment link must start with https:// or http://");
      return;
    }
  }

  const shippingFeeInr = Number($("cfg-shipping-fee").value || 0);
  const freeShippingThresholdInr = Number($("cfg-free-threshold").value || 0);
  const taxRatePercent = Number($("cfg-tax-rate").value || 0);
  if (!Number.isFinite(shippingFeeInr) || shippingFeeInr < 0 || shippingFeeInr > 5000) {
    showCfgErr("Shipping fee must be between ₹0 and ₹5,000.");
    return;
  }
  if (!Number.isFinite(freeShippingThresholdInr) || freeShippingThresholdInr < 0 || freeShippingThresholdInr > 100000) {
    showCfgErr("Free shipping threshold must be between ₹0 and ₹1,00,000.");
    return;
  }
  if (!Number.isFinite(taxRatePercent) || taxRatePercent < 0 || taxRatePercent > 40) {
    showCfgErr("GST / tax rate must be between 0% and 40%.");
    return;
  }

  const payload = {
    announcementText: $("cfg-announcement").value.trim().slice(0, 200),
    announcementActive: $("cfg-announcement-active").checked,
    heroHeadline,
    heroSubheadline: $("cfg-hero-subheadline").value.trim().slice(0, 200),
    storyHeadline: $("cfg-story-headline").value.trim().slice(0, 120),
    storyBody: $("cfg-story-body").value.trim().slice(0, 1500),
    codEnabled: $("cfg-cod-enabled").checked,
    merchantUpiId: $("cfg-merchant-upi-id").value.trim().slice(0, 100),
    merchantPayeeName: ($("cfg-merchant-payee-name").value.trim() || "NorthStar Devs").slice(0, 80),
    cardPaymentLinkUrl: cardLinkRaw,
    cardCheckoutEnabled: $("cfg-card-enabled").checked,
    shippingFeeInr,
    freeShippingThresholdInr,
    taxRatePercent,
    supportEmailPlaceholder: $("cfg-support-email").value.trim().slice(0, 160),
    updatedAt: serverTimestamp()
  };

  if (btn) {
    btn.disabled = true;
    btn.textContent = "SAVING...";
  }
  try {
    await setDoc(doc(db, "store_config", "main"), payload);
    await recordAuditLog(
      "STORE_CONFIG_UPDATED",
      "STORE_CONFIG",
      "main",
      `Updated storefront config (UPI=${payload.merchantUpiId || "unset"}, Payee=${payload.merchantPayeeName}, Card=${payload.cardCheckoutEnabled}, COD=${payload.codEnabled})`
    );
    if (okEl) {
      okEl.textContent = `SAVED LIVE AT ${new Date().toLocaleTimeString("en-IN", { hour: "2-digit", minute: "2-digit" })}`;
      okEl.classList.remove("hidden");
    }
    showToast("Storefront configuration saved live");
  } catch (err) {
    showCfgErr(`Failed to save storefront config: ${err.message}`);
    showDashboardError(`Failed to save storefront config: ${err.message}`);
  } finally {
    if (btn) {
      btn.disabled = false;
      btn.textContent = "SAVE STOREFRONT CONFIGURATION";
    }
  }
}

function exportSubscribersCsv() {
  if (state.subscribers.length === 0) {
    showToast("No subscribers to export.");
    return;
  }
  const lines = ["email,userId,createdAt"];
  state.subscribers.forEach((s) => {
    const dt = tsToMillis(s.createdAt) ? new Date(tsToMillis(s.createdAt)).toISOString() : "";
    lines.push(`"${String(s.email || "").replace(/"/g, '""')}","${String(s.userId || "")}","${dt}"`);
  });
  const blob = new Blob([lines.join("\n")], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "the_void_label_subscribers.csv";
  a.click();
  URL.revokeObjectURL(url);
}

// ============================================================================
// NAVIGATION & EVENT WIRING
// ============================================================================
function switchTab(tabKey) {
  state.activeTab = tabKey;
  document.querySelectorAll(".tab-btn").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.tab === tabKey);
  });
  document.querySelectorAll(".tab-panel").forEach((panel) => {
    panel.classList.toggle("hidden", panel.id !== `tab-${tabKey}`);
  });
}

function wireEvents() {
  $("btn-google-signin").addEventListener("click", handleGoogleSignIn);
  $("btn-complete-owner-setup").addEventListener("click", completeOwnerSetup);
  $("btn-setup-signout").addEventListener("click", handleSignOut);
  $("btn-denied-signout").addEventListener("click", handleSignOut);
  $("btn-signout").addEventListener("click", handleSignOut);
  $("btn-seed-sync").addEventListener("click", seedOrSyncStoreDefaults);

  // Tab navigation
  $("admin-tabs").addEventListener("click", (e) => {
    const btn = e.target.closest(".tab-btn");
    if (btn?.dataset.tab) switchTab(btn.dataset.tab);
  });
  document.body.addEventListener("click", (e) => {
    const jump = e.target.closest("[data-jump-tab]");
    if (jump) switchTab(jump.dataset.jumpTab);

    const manageOrderBtn = e.target.closest("[data-manage-order]");
    if (manageOrderBtn) openOrderModal(manageOrderBtn.dataset.manageOrder);

    const queuePodBtn = e.target.closest("[data-queue-pod]");
    if (queuePodBtn) quickQueueOrderForPod(queuePodBtn.dataset.queuePod);

    const copyQkBtn = e.target.closest("[data-copy-qikink-json]");
    if (copyQkBtn) copyQikinkOrderJson(copyQkBtn.dataset.copyQikinkJson);

    const dispatchQkBtn = e.target.closest("[data-dispatch-qikink]");
    if (dispatchQkBtn) dispatchOrderToQikinkRelay(dispatchQkBtn.dataset.dispatchQikink);

    const editProdBtn = e.target.closest("[data-edit-prod]");
    if (editProdBtn) openProductModal(editProdBtn.dataset.editProd);

    const dupProdBtn = e.target.closest("[data-dup-prod]");
    if (dupProdBtn) openProductModal(null, dupProdBtn.dataset.dupProd);

    const quickSaveProdBtn = e.target.closest("[data-quick-save-prod]");
    if (quickSaveProdBtn) quickSaveProductPricingStock(quickSaveProdBtn.dataset.quickSaveProd);

    const toggleFlagBtn = e.target.closest("[data-toggle-prod-flag]");
    if (toggleFlagBtn) {
      quickToggleProductFlag(toggleFlagBtn.dataset.prodId, toggleFlagBtn.dataset.toggleProdFlag);
    }

    const delProdBtn = e.target.closest("[data-del-prod]");
    if (delProdBtn) deleteProductById(delProdBtn.dataset.delProd);

    const remColorBtn = e.target.closest("[data-remove-color]");
    if (remColorBtn) {
      const idx = Number(remColorBtn.dataset.removeColor);
      if (state.editingColors.length <= 1) {
        showToast("Keep at least 1 colour.");
      } else {
        state.editingColors.splice(idx, 1);
        renderColorChipsEditor();
      }
    }

    const quickColorBtn = e.target.closest("[data-quick-color]");
    if (quickColorBtn) addColorToEditor(quickColorBtn.dataset.quickColor);

    const toggleSizeBtn = e.target.closest("[data-toggle-size]");
    if (toggleSizeBtn) toggleSizeInEditor(toggleSizeBtn.dataset.toggleSize);

    const moveGalleryBtn = e.target.closest("[data-move-gallery]");
    if (moveGalleryBtn) {
      const [idxStr, dirStr] = moveGalleryBtn.dataset.moveGallery.split(":");
      const idx = Number(idxStr);
      const next = idx + Number(dirStr);
      if (next >= 0 && next < state.editingImageUrls.length) {
        const tmp = state.editingImageUrls[idx];
        state.editingImageUrls[idx] = state.editingImageUrls[next];
        state.editingImageUrls[next] = tmp;
        renderGalleryImagesEditor();
      }
    }

    const remGalleryBtn = e.target.closest("[data-remove-gallery]");
    if (remGalleryBtn) {
      state.editingImageUrls.splice(Number(remGalleryBtn.dataset.removeGallery), 1);
      renderGalleryImagesEditor();
    }

    const remColImgBtn = e.target.closest("[data-remove-color-img]");
    if (remColImgBtn) {
      const colonIdx = remColImgBtn.dataset.removeColorImg.lastIndexOf(":");
      const col = remColImgBtn.dataset.removeColorImg.slice(0, colonIdx);
      const idx = Number(remColImgBtn.dataset.removeColorImg.slice(colonIdx + 1));
      if (Array.isArray(state.editingColorImages[col])) {
        state.editingColorImages[col].splice(idx, 1);
        if (state.editingColorImages[col].length === 0) delete state.editingColorImages[col];
        renderColorImagesEditor();
      }
    }

    const delSizeRowBtn = e.target.closest("[data-del-size-row]");
    if (delSizeRowBtn) {
      state.editingSizeMeasurements.splice(Number(delSizeRowBtn.dataset.delSizeRow), 1);
      renderSizeSpecPreview();
    }

    const editColBtn = e.target.closest("[data-edit-col]");
    if (editColBtn) openCollectionModal(editColBtn.dataset.editCol);

    const delColBtn = e.target.closest("[data-del-col]");
    if (delColBtn) deleteCollectionById(delColBtn.dataset.delCol);

    const toggleCustBtn = e.target.closest("[data-toggle-cust]");
    if (toggleCustBtn) {
      const cid = toggleCustBtn.dataset.toggleCust;
      if (state.expandedCustomerIds.has(cid)) state.expandedCustomerIds.delete(cid);
      else state.expandedCustomerIds.add(cid);
      renderCustomersTab();
    }
  });

  // Filters
  $("orders-search").addEventListener("input", (e) => {
    state.filters.orderQuery = e.target.value;
    renderOrdersTab();
  });
  $("orders-pay-filter").addEventListener("change", (e) => {
    state.filters.orderPay = e.target.value;
    renderOrdersTab();
  });
  $("orders-fulfill-filter").addEventListener("change", (e) => {
    state.filters.orderFulfill = e.target.value;
    renderOrdersTab();
  });
  $("orders-date-chips").addEventListener("click", (e) => {
    const chip = e.target.closest("[data-range]");
    if (!chip) return;
    state.filters.orderRange = chip.dataset.range;
    $("orders-date-chips")
      .querySelectorAll(".chip")
      .forEach((c) => c.classList.toggle("active", c === chip));
    renderOrdersTab();
  });

  $("funds-search").addEventListener("input", (e) => {
    state.filters.fundsQuery = e.target.value;
    renderFundsRaisedTab();
  });
  $("funds-method-chips").addEventListener("click", (e) => {
    const chip = e.target.closest("[data-funds-method]");
    if (!chip) return;
    state.filters.fundsMethod = chip.dataset.fundsMethod;
    $("funds-method-chips")
      .querySelectorAll(".chip")
      .forEach((c) => c.classList.toggle("active", c === chip));
    renderFundsRaisedTab();
  });

  $("fulfilment-filter-chips").addEventListener("click", (e) => {
    const chip = e.target.closest("[data-pod]");
    if (!chip) return;
    state.filters.podFilter = chip.dataset.pod;
    $("fulfilment-filter-chips")
      .querySelectorAll(".chip")
      .forEach((c) => c.classList.toggle("active", c === chip));
    renderFulfilmentTab();
  });

  $("products-search").addEventListener("input", (e) => {
    state.filters.productQuery = e.target.value;
    renderProductsTab();
  });
  $("products-cat-filter").addEventListener("change", (e) => {
    state.filters.productCategory = e.target.value;
    renderProductsTab();
  });
  $("customers-search").addEventListener("input", (e) => {
    state.filters.customerQuery = e.target.value;
    renderCustomersTab();
  });

  // Modals & Forms
  $("btn-close-order-modal").addEventListener("click", () => $("modal-order").classList.add("hidden"));
  $("btn-cancel-order-modal").addEventListener("click", () => $("modal-order").classList.add("hidden"));
  $("form-order-update").addEventListener("submit", saveOrderUpdate);

  $("btn-apply-standard-pricing").addEventListener("click", applyStandardPricing);
  $("btn-new-product").addEventListener("click", () => openProductModal(null));
  $("btn-modal-duplicate-product").addEventListener("click", () => {
    const src = $("btn-modal-duplicate-product").dataset.dupSource;
    if (src) openProductModal(null, src);
  });
  $("btn-close-product-modal").addEventListener("click", () => $("modal-product").classList.add("hidden"));
  $("btn-cancel-product-modal").addEventListener("click", () => $("modal-product").classList.add("hidden"));
  $("form-product-save").addEventListener("submit", saveProductForm);

  $("prod-name").addEventListener("input", (e) => {
    if (!$("prod-id").value && !state.slugManuallyEdited) {
      $("prod-slug").value = slugifyId(e.target.value).slice(0, 128);
    }
  });
  $("prod-slug").addEventListener("input", () => {
    state.slugManuallyEdited = true;
  });
  $("prod-price").addEventListener("input", renderDiscountPreview);
  $("prod-compare-price").addEventListener("input", renderDiscountPreview);
  $("prod-fallback-key").addEventListener("change", renderStudioAssetPreview);
  $("prod-qikink-sku").addEventListener("input", renderSkuPreview);
  $("prod-qikink-design").addEventListener("input", renderSkuPreview);

  $("btn-add-color").addEventListener("click", () => {
    addColorToEditor($("prod-add-color-input").value);
    $("prod-add-color-input").value = "";
  });
  $("btn-add-size").addEventListener("click", () => {
    addCustomSizeToEditor($("prod-add-size-input").value);
    $("prod-add-size-input").value = "";
  });
  $("btn-add-gallery-url").addEventListener("click", () => {
    addGalleryUrlsFromInput($("prod-add-gallery-url").value);
    $("prod-add-gallery-url").value = "";
  });
  $("btn-add-color-img-url").addEventListener("click", () => {
    const col = $("prod-color-img-select").value;
    const url = $("prod-add-color-img-url").value.trim();
    if (!col || !url) {
      showToast("Pick a colour and paste an image URL first.");
      return;
    }
    if (!Array.isArray(state.editingColorImages[col])) state.editingColorImages[col] = [];
    if (state.editingColorImages[col].length >= 8) {
      showToast(`Maximum 8 images for ${col}.`);
      return;
    }
    if (!state.editingColorImages[col].includes(url)) state.editingColorImages[col].push(url);
    $("prod-add-color-img-url").value = "";
    renderColorImagesEditor();
  });

  $("btn-add-size-row").addEventListener("click", () => {
    if (state.editingSizeMeasurements.length >= 12) {
      showToast("Maximum 12 size chart rows per product.");
      return;
    }
    state.editingSizeMeasurements.push({
      size: "",
      chestIn: "",
      shoulderIn: "",
      lengthIn: "",
      sleeveIn: "",
      waistIn: "",
      outseamIn: ""
    });
    renderSizeSpecPreview();
  });

  $("prod-size-table-wrap").addEventListener("input", (e) => {
    const input = e.target.closest("[data-size-field]");
    const rowEl = e.target.closest("[data-size-row]");
    if (!input || !rowEl) return;
    const idx = Number(rowEl.dataset.sizeRow);
    const field = input.dataset.sizeField;
    if (state.editingSizeMeasurements[idx]) {
      state.editingSizeMeasurements[idx][field] = input.value;
    }
  });

  $("fit-type-chips").addEventListener("click", (e) => {
    const chip = e.target.closest("[data-fit]");
    if (chip) $("prod-fit-type").value = chip.dataset.fit;
  });
  $("qikink-preset-buttons").addEventListener("click", (e) => {
    const chip = e.target.closest("[data-preset]");
    if (chip) applyQikinkPreset(chip.dataset.preset);
  });

  $("btn-new-collection").addEventListener("click", () => openCollectionModal(null));
  $("btn-close-collection-modal").addEventListener("click", () => $("modal-collection").classList.add("hidden"));
  $("btn-cancel-collection-modal").addEventListener("click", () => $("modal-collection").classList.add("hidden"));
  $("form-collection-save").addEventListener("submit", saveCollectionForm);

  $("storefront-config-form").addEventListener("submit", saveStorefrontConfigForm);
  $("btn-export-subscribers").addEventListener("click", exportSubscribersCsv);
  $("btn-export-funds-csv").addEventListener("click", exportFundsRaisedCsv);
  $("btn-export-qikink-csv").addEventListener("click", exportQikinkOrdersCsv);
  $("btn-save-qikink-relay").addEventListener("click", saveQikinkRelayUrl);
  $("btn-test-qikink-relay").addEventListener("click", testQikinkRelayConnection);
}

wireEvents();
onAuthStateChanged(auth, verifyAdminSession);
