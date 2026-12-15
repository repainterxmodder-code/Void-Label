# THE VOID LABEL — Qikink API Relay

Keeps your `QIKINK_CLIENT_ID` and `QIKINK_CLIENT_SECRET` strictly server-side (never exposed in browser JS, Firestore, or the customer Android APK) and forwards verified admin dispatch requests from `https://gen-lang-client-0124116212.web.app` to Qikink Sandbox or Live API.

## Deploy to Cloud Run (Free Tier Eligible)

```bash
gcloud run deploy void-qikink-relay \
  --source . \
  --project gen-lang-client-0124116212 \
  --region asia-south1 \
  --allow-unauthenticated \
  --set-env-vars QIKINK_SANDBOX_MODE=true,QIKINK_CLIENT_ID=YOUR_CLIENT_ID,QIKINK_CLIENT_SECRET=YOUR_SANDBOX_SECRET
```

Then paste the Cloud Run URL into **Admin Console → Fulfilment → Qikink API Relay** and click **SAVE & TEST CONNECTION**.
Switch `QIKINK_SANDBOX_MODE=false` with your live `QIKINK_CLIENT_SECRET` once Qikink approves your production API access.
