import http from "node:http";
import admin from "firebase-admin";

const PORT = Number(process.env.PORT || 8080);
const PROJECT_ID = process.env.FIREBASE_PROJECT_ID || "gen-lang-client-0124116212";
const FIRESTORE_DATABASE_ID =
  process.env.FIRESTORE_DATABASE_ID || "ai-studio-android-thevoidl-f914b57e-53ac-4c67-90c9-71488433c757";
const DESIGNATED_OWNER_EMAIL = "randomguyxd26@gmail.com";
const ALLOWED_ORIGINS = new Set([
  "https://gen-lang-client-0124116212.web.app",
  "https://gen-lang-client-0124116212.firebaseapp.com",
  "http://localhost:5000",
  "http://127.0.0.1:5000"
]);

const QIKINK_SANDBOX = String(process.env.QIKINK_SANDBOX_MODE || "true").toLowerCase() === "true";
const QIKINK_BASE_URL = QIKINK_SANDBOX ? "https://sandbox.qikink.com" : "https://api.qikink.com";
const QIKINK_CLIENT_ID = (process.env.QIKINK_CLIENT_ID || "").trim();
const QIKINK_CLIENT_SECRET = (process.env.QIKINK_CLIENT_SECRET || "").trim();
const QIKINK_SANDBOX_SKU = (process.env.QIKINK_SANDBOX_SKU || "USs-Wh-M").trim();
const SANDBOX_FALLBACK_IMAGE_URL = "https://thevoidlabel.web.app/assets/img_basic_tee_ivory_1796746515669.jpg";

function loadServiceAccountCredential() {
  const raw = (process.env.FIREBASE_SERVICE_ACCOUNT_JSON || "").trim();
  if (!raw) return null;
  const jsonText = raw.startsWith("{") ? raw : Buffer.from(raw, "base64").toString("utf8");
  return admin.credential.cert(JSON.parse(jsonText));
}

const serviceAccountCred = loadServiceAccountCredential();
if (!admin.apps.length) {
  admin.initializeApp(
    serviceAccountCred
      ? { credential: serviceAccountCred, projectId: PROJECT_ID }
      : { projectId: PROJECT_ID }
  );
}

const db = admin.firestore();
if (typeof db.settings === "function") {
  try {
    db.settings({ databaseId: FIRESTORE_DATABASE_ID });
  } catch {
    // Ignore if already initialized
  }
}

let cachedToken = null;
let cachedTokenExpiryMs = 0;

function corsHeaders(origin) {
  const allowed = origin && ALLOWED_ORIGINS.has(origin) ? origin : "https://gen-lang-client-0124116212.web.app";
  return {
    "Access-Control-Allow-Origin": allowed,
    "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, Authorization",
    "Vary": "Origin"
  };
}

function sendJson(res, status, data, origin) {
  res.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    ...corsHeaders(origin)
  });
  res.end(JSON.stringify(data));
}

async function readJsonBody(req) {
  const chunks = [];
  let size = 0;
  for await (const chunk of req) {
    size += chunk.length;
    if (size > 512 * 1024) throw new Error("Payload too large");
    chunks.push(chunk);
  }
  const text = Buffer.concat(chunks).toString("utf8").trim();
  return text ? JSON.parse(text) : {};
}

async function verifyAdminCaller(req) {
  const authHeader = String(req.headers.authorization || "");
  if (!authHeader.startsWith("Bearer ")) {
    const err = new Error("Missing Firebase ID token");
    err.status = 401;
    throw err;
  }
  const idToken = authHeader.slice(7).trim();
  const decoded = await admin.auth().verifyIdToken(idToken);
  const isDesignatedOwner = decoded.email_verified === true && decoded.email === DESIGNATED_OWNER_EMAIL;
  if (!isDesignatedOwner) {
    const adminSnap = await db.collection("admins").doc(decoded.uid).get();
    if (!adminSnap.exists) {
      const err = new Error("Forbidden: admin privileges required");
      err.status = 403;
      throw err;
    }
  }
  return decoded;
}

async function fetchQikinkAccessToken(forceRefresh = false) {
  if (!QIKINK_CLIENT_ID || !QIKINK_CLIENT_SECRET) {
    throw new Error("QIKINK_CLIENT_ID and QIKINK_CLIENT_SECRET environment variables are not set on the relay server.");
  }
  if (!forceRefresh && cachedToken && Date.now() < cachedTokenExpiryMs) {
    return cachedToken;
  }

  const form = new URLSearchParams();
  form.set("ClientId", QIKINK_CLIENT_ID);
  form.set("client_secret", QIKINK_CLIENT_SECRET);

  const resp = await fetch(`${QIKINK_BASE_URL}/api/token`, {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: form.toString()
  });

  const payload = await resp.json().catch(() => ({}));
  const token = payload?.Accesstoken || payload?.access_token || payload?.data?.Accesstoken;
  if (!resp.ok || !token) {
    throw new Error(`Qikink /api/token failed (${resp.status}): ${JSON.stringify(payload)}`);
  }

  cachedToken = String(token);
  const expiresInSec = Number(payload?.expires_in || 3000);
  cachedTokenExpiryMs = Date.now() + Math.max(60, expiresInSec - 120) * 1000;
  return cachedToken;
}

function buildQikinkPayload(order) {
  const rawOrderNum = String(order.orderNumber || order.id || "").replace(/[^A-Za-z0-9]/g, "").toUpperCase();
  const orderNumber = (rawOrderNum.length > 15
    ? `${rawOrderNum.slice(0, 3)}${rawOrderNum.slice(-12)}`
    : rawOrderNum || `TVL${String(Date.now()).slice(-12)}`
  ).slice(0, 15);
  const fullName = String(order.customerName || "Customer").trim();
  const nameParts = fullName.split(/\s+/);
  const firstName = nameParts[0] || "Customer";
  const lastName = nameParts.slice(1).join(" ") || "";
  const digits = String(order.customerPhone || "").replace(/\D/g, "");
  const phone10 = digits.length >= 10 ? digits.slice(-10) : digits;

  const rawItems = Array.isArray(order.items) ? order.items : [];
  const lineItems = rawItems.map((item, idx) => {
    const quantity = String(Math.max(1, Math.trunc(Number(item.quantity || 1))));
    const price = String(Math.max(1, Math.round(Number(item.unitPriceInr || 0))));
    if (QIKINK_SANDBOX) {
      const candidateImg = String(item.imageUrl || item.thumbnailUrl || "").trim();
      const imageUrl = /^https:\/\//i.test(candidateImg) ? candidateImg : SANDBOX_FALLBACK_IMAGE_URL;
      const designCode =
        String(item.qikinkDesignMapping || `TVLSANDBOX${idx + 1}`)
          .replace(/[^A-Za-z0-9]/g, "")
          .slice(0, 24) || `TVLSANDBOX${idx + 1}`;
      return {
        search_from_my_products: 0,
        sku: QIKINK_SANDBOX_SKU,
        quantity,
        price,
        print_type_id: 1,
        designs: [
          {
            design_code: designCode,
            width_inches: "10",
            height_inches: "10",
            placement_sku: "fr",
            design_link: imageUrl,
            mockup_link: imageUrl
          }
        ]
      };
    }
    return {
      search_from_my_products: 1,
      sku: String(item.qikinkSkuMapping || "").trim(),
      quantity,
      price
    };
  });

  if (lineItems.length === 0 || (!QIKINK_SANDBOX && lineItems.some((li) => !li.sku))) {
    throw new Error("Every line item must have a mapped Qikink SKU before dispatching to Qikink.");
  }

  return {
    order_number: orderNumber,
    qikink_shipping: "1",
    gateway: order.paymentMethod === "COD" ? "COD" : "Prepaid",
    total_order_value: String(Math.max(1, Math.round(Number(order.totalInr || 0)))),
    line_items: lineItems,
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

const server = http.createServer(async (req, res) => {
  const origin = req.headers.origin;
  if (req.method === "OPTIONS") {
    res.writeHead(204, corsHeaders(origin));
    res.end();
    return;
  }

  try {
    const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);

    if (req.method === "GET" && (url.pathname === "/" || url.pathname === "/health")) {
      sendJson(res, 200, {
        ok: true,
        service: "void-qikink-relay",
        sandbox: QIKINK_SANDBOX,
        qikinkBaseUrl: QIKINK_BASE_URL,
        credentialsConfigured: Boolean(QIKINK_CLIENT_ID && QIKINK_CLIENT_SECRET),
        firebaseCredentialMode: serviceAccountCred ? "service_account" : "adc"
      }, origin);
      return;
    }

    if (req.method === "POST" && url.pathname === "/qikink/test-connection") {
      await verifyAdminCaller(req);
      await fetchQikinkAccessToken(true);
      sendJson(res, 200, {
        ok: true,
        environment: QIKINK_SANDBOX ? "SANDBOX" : "PRODUCTION",
        baseUrl: QIKINK_BASE_URL,
        message: `Connected to Qikink ${QIKINK_SANDBOX ? "Sandbox" : "Live"} API successfully.`
      }, origin);
      return;
    }

    if (req.method === "POST" && url.pathname === "/qikink/submit-order") {
      const caller = await verifyAdminCaller(req);
      const body = await readJsonBody(req);
      const orderId = String(body.orderId || "").trim();
      if (!orderId) {
        sendJson(res, 400, { ok: false, error: "orderId is required" }, origin);
        return;
      }

      const orderRef = db.collection("orders").doc(orderId);
      const orderSnap = await orderRef.get();
      if (!orderSnap.exists) {
        sendJson(res, 404, { ok: false, error: "Order not found" }, origin);
        return;
      }

      const order = orderSnap.data();
      const paymentEligible = order.paymentStatus === "PAID" || order.paymentStatus === "COD_PENDING";
      if (!paymentEligible) {
        sendJson(res, 400, {
          ok: false,
          error: `Order ${order.orderNumber} paymentStatus is ${order.paymentStatus}. Confirm payment (or COD) before dispatching to Qikink.`
        }, origin);
        return;
      }

      const qikinkPayload = buildQikinkPayload(order);
      const accessToken = await fetchQikinkAccessToken(false);

      const qkResp = await fetch(`${QIKINK_BASE_URL}/api/order/create`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          ClientId: QIKINK_CLIENT_ID,
          Accesstoken: accessToken
        },
        body: JSON.stringify(qikinkPayload)
      });

      const qkData = await qkResp.json().catch(() => ({}));
      const nowTs = admin.firestore.Timestamp.now();
      const history = Array.isArray(order.statusHistory) ? [...order.statusHistory] : [];

      if (!qkResp.ok || qkData?.status === false || qkData?.error) {
        const errMsg = qkData?.message || qkData?.error || `Qikink HTTP ${qkResp.status}`;
        await orderRef.update({
          qikinkSyncStatus: "FAILED",
          qikinkLastError: String(errMsg).slice(0, 300),
          updatedAt: admin.firestore.FieldValue.serverTimestamp()
        });
        await db.collection("admin_audit_logs").add({
          actorUid: caller.uid,
          actorEmail: caller.email || DESIGNATED_OWNER_EMAIL,
          action: "QIKINK_DISPATCH_FAILED",
          targetType: "ORDER",
          targetId: orderId,
          summary: `Qikink rejected ${order.orderNumber}: ${String(errMsg).slice(0, 180)}`,
          createdAt: admin.firestore.FieldValue.serverTimestamp()
        });
        sendJson(res, 502, { ok: false, error: errMsg, qikinkResponse: qkData }, origin);
        return;
      }

      const externalOrderRef = String(qkData?.order_id || qkData?.data?.order_id || qikinkPayload.order_number);
      const nextStage =
        order.fulfillmentStatus === "ORDER_CONFIRMED" || order.fulfillmentStatus === "PAYMENT_VERIFIED"
          ? "SUBMITTED_TO_FULFILMENT"
          : order.fulfillmentStatus;

      history.push({
        status: nextStage,
        label: "Submitted to fulfilment",
        note: `Dispatched to Qikink (${QIKINK_SANDBOX ? "Sandbox" : "Live"}) · Ref ${externalOrderRef}`,
        actorUid: caller.uid,
        occurredAt: nowTs
      });

      await orderRef.update({
        qikinkSyncStatus: "QUEUED",
        qikinkLastError: admin.firestore.FieldValue.delete(),
        fulfillmentStatus: nextStage,
        submittedToFulfilmentAt: order.submittedToFulfilmentAt || admin.firestore.FieldValue.serverTimestamp(),
        statusHistory: history.slice(-40),
        updatedAt: admin.firestore.FieldValue.serverTimestamp()
      });

      await db.collection("admin_audit_logs").add({
        actorUid: caller.uid,
        actorEmail: caller.email || DESIGNATED_OWNER_EMAIL,
        action: "QIKINK_DISPATCH_SUCCESS",
        targetType: "ORDER",
        targetId: orderId,
        summary: `Submitted ${order.orderNumber} to Qikink (${QIKINK_SANDBOX ? "Sandbox" : "Live"}) ref=${externalOrderRef}`,
        createdAt: admin.firestore.FieldValue.serverTimestamp()
      });

      sendJson(res, 200, {
        ok: true,
        environment: QIKINK_SANDBOX ? "SANDBOX" : "PRODUCTION",
        externalOrderRef,
        qikinkResponse: qkData
      }, origin);
      return;
    }

    sendJson(res, 404, { ok: false, error: "Not found" }, origin);
  } catch (err) {
    const status = err.status || 500;
    sendJson(res, status, { ok: false, error: err.message || "Internal server error" }, origin);
  }
});

server.listen(PORT, () => {
  console.log(`VOID LABEL Qikink relay listening on :${PORT} (sandbox=${QIKINK_SANDBOX})`);
});
