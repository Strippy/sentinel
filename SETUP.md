# Sentinel B2B Payment — Integration Guide

## 1  Stripe Setup (5 minutes)

1. Create a free account at https://dashboard.stripe.com
2. Go to **Developers → API keys**
3. Copy your **Publishable key** (`pk_test_...`) → paste into `app/build.gradle.kts`:
   ```
   buildConfigField("String", "STRIPE_PUBLISHABLE_KEY", "\"pk_test_YOUR_KEY\"")
   ```
4. Copy your **Secret key** (`sk_test_...`) → paste into `sentinel_b2b_backend/.env`:
   ```
   STRIPE_SECRET_KEY=sk_test_YOUR_KEY
   ```
5. In the Stripe Dashboard → **Developers → Webhooks → Add endpoint**
   - URL: `https://your-api-gateway-url/api/webhook`
   - Events: `payment_intent.succeeded`, `payment_intent.payment_failed`, `charge.dispute.created`
   - Copy the signing secret → `.env`:
     ```
     STRIPE_WEBHOOK_SECRET=whsec_YOUR_SECRET
     ```

---

## 2  Backend Setup

```bash
cd sentinel_b2b_backend
cp .env.example .env          # fill in all values
npm install
npm run dev                   # starts on http://localhost:3000
```

Test it:
```bash
curl http://localhost:3000/health
# → {"status":"ok","ts":"..."}
```

---

## 3  AWS Infrastructure (for production)

### S3 Bucket
```bash
aws s3 mb s3://sentinel-invoices-prod --region ap-southeast-2
aws s3api put-bucket-encryption \
  --bucket sentinel-invoices-prod \
  --server-side-encryption-configuration '{
    "Rules": [{"ApplyServerSideEncryptionByDefault":{"SSEAlgorithm":"aws:kms","KMSMasterKeyID":"YOUR_KMS_KEY_ARN"}}]}'
aws s3api put-public-access-block \
  --bucket sentinel-invoices-prod \
  --public-access-block-configuration "BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true"
```

### KMS Key
```bash
aws kms create-key --description "Sentinel invoice encryption" --region ap-southeast-2
# Copy the KeyArn → .env KMS_KEY_ARN
```

### API Gateway + Lambda (optional — can run Node directly on EC2/ECS)
Deploy the Node.js app to your preferred compute and point
`API_BASE_URL` in `build.gradle.kts` at the public URL.

---

## 4  Android ABN Test Values

| ABN              | Status  |
|-----------------|---------|
| 51 824 753 556   | ✓ Valid |
| 53 004 085 616   | ✓ Valid |
| 00 000 000 000   | ✗ Invalid |

---

## 5  Stripe Test Cards

| Card number          | Result                    |
|---------------------|---------------------------|
| 4242 4242 4242 4242  | ✅ Success                 |
| 4000 0025 0000 3155  | 3D Secure required         |
| 4000 0000 0000 9995  | ❌ Insufficient funds      |
| 4100 0000 0000 0019  | ❌ Blocked (fraud signals) |

Use **any future expiry** and **any 3-digit CVC**.

---

## 6  Payment Flow Walkthrough

```
Android                         Backend                        Stripe
──────────────────────────────────────────────────────────────────────
1. User fills form (ABN, name,
   email, package)
2. Taps "Pay Securely"
3. POST /api/b2b/create-payment ──►  Validate ABN (server-side)
                                     Look up price (server-authoritative)
                                     ──► stripe.paymentIntents.create()
                                 ◄──  { client_secret, payment_intent_id }
4. Launch Stripe PaymentSheet
   (card entry — PCI compliant)
5. User enters card → Stripe SDK
   tokenises card → confirms PI ─────────────────────────────────────►
6. PaymentSheet returns SUCCESS ◄────────────────────────────────────
7. POST /api/b2b/confirm-order ──►  stripe.paymentIntents.retrieve()
                                     Verify status === 'succeeded'
                                     generateInvoicePdf()
                                     uploadToS3() with KMS
                                     sendInvoiceEmail()
                                 ◄──  { order_id, invoice_url }
8. Show InvoiceSuccessScreen
```

---

## 7  GST Invoice Compliance

The generated PDF meets ATO requirements:
- ✓ "Tax Invoice" heading
- ✓ Supplier name + ABN
- ✓ Buyer name + ABN  
- ✓ Date of issue + unique invoice number
- ✓ Description of supply
- ✓ GST amount shown separately
- ✓ Total price including GST

---

## 8  Commission Model

| Component            | Calculation              | Example ($199 package) |
|---------------------|--------------------------|------------------------|
| Package price ex-GST | —                        | $199.00                |
| GST (10%)            | price × 0.10             | $19.90                 |
| **Total charged**    | price + GST              | **$218.90**            |
| Platform commission  | price × 0.15             | $29.85                 |
| **Net settlement**   | price − commission       | **$169.15**            |

Commission is deducted before Stripe payouts via Stripe Connect (or manually).
