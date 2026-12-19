# THE VOID LABEL — Qikink API Relay

Keeps your `QIKINK_CLIENT_ID` and `QIKINK_CLIENT_SECRET` strictly server-side (never exposed in browser JS, Firestore, or the customer Android APK) and forwards verified admin dispatch requests from `https://gen-lang-client-0124116212.web.app` to Qikink Sandbox or Live API.

## Option A: Deploy Free on Render.com (No Credit Card Required)

1. Generate a Firebase Service Account JSON key in **Firebase Console → Project Settings → Service accounts → Generate new private key**.
2. On **render.com**, click **New + → Web Service**, connect your GitHub repo (`Void-Label`), and set:
   - **Root Directory**: `qikink-relay`
   - **Runtime**: `Node`
   - **Build Command**: `npm install`
   - **Start Command**: `npm start`
   - **Instance Type**: `Free`
3. Add these **Environment Variables** in Render:
   - `QIKINK_SANDBOX_MODE` = `true` (switch to `false` after Live API approval)
   - `QIKINK_CLIENT_ID` = `997809958878044` (or your Live Client ID)
   - `QIKINK_CLIENT_SECRET` = `<your Qikink Client Secret>`
   - `FIREBASE_SERVICE_ACCOUNT_JSON` = `<paste the downloaded JSON key contents>`
4. Copy your `https://xxxx.onrender.com` URL into **Admin Console → Fulfilment → Qikink API Relay URL**, click **SAVE URL**, and click **TEST CONNECTION**.

## Option B: Deploy to Cloud Run (Requires GCP Billing Linked)

```bash
gcloud run deploy void-qikink-relay \
  --source . \
  --project gen-lang-client-0124116212 \
  --region asia-south1 \
  --allow-unauthenticated \
  --set-env-vars QIKINK_SANDBOX_MODE=true,QIKINK_CLIENT_ID=YOUR_CLIENT_ID,QIKINK_CLIENT_SECRET=YOUR_SANDBOX_SECRET
```

