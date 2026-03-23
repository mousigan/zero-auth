# AntiGravity Testing & Verification Guide

Follow these steps to verify the Zero-Trust Continuous Authentication system.

## 1. Environment Setup
```bash
# Generate all PKI assets (CA, Server, Keystores)
./scripts/generate-certs.sh

# Start the full stack
docker-compose up --build -d
```

## 2. Phase 1: Identity Bootstrap (JWT)
Register a new user and login to receive the initial Bearer token.
```bash
# Register
curl -X POST https://localhost/auth/register -k -H "Content-Type: application/json" \
  -d '{"email":"test@example.com", "password":"Password123!", "confirmPassword":"Password123!"}'

# Login
curl -i -X POST https://localhost/auth/login -k -H "Content-Type: application/json" \
  -d '{"email":"test@example.com", "password":"Password123!"}'
# COPY THE 'token' FROM RESPONSE
```

## 3. Phase 2: Trusted Device Enrollment (mTLS)
Download the PKCS12 certificate using your JWT.
```bash
# Audit Fix 10: Note the X-Cert-Password header in the -i output
curl -i -X POST https://localhost/auth/mtls/enroll -k \
  -H "Authorization: Bearer <YOUR_JWT>" \
  -H "X-Device-ID: my-macbook-pro" \
  --output device.p12

# CHECK THE TERMINAL OUTPUT FOR 'X-Cert-Password'
```

## 4. Phase 3: Accessing Protected API
Now access the protected API using BOTH the JWT and the mTLS certificate.
```bash
# Convert p12 to PEM for curl
openssl pkcs12 -in device.p12 -out device.pem -nodes -passin pass:<X-Cert-Password>

# Access with Dual-Binding (JWT + mTLS + Behavioral Data)
curl -X GET https://localhost/api/protected -k \
  --cert device.pem \
  -H "Authorization: Bearer <YOUR_JWT>" \
  -H "X-Behavior-Data: eyJ1c2VySWQiOiJ0ZXN0IiwiZXZlbnRzIjpbXX0=" \
  -v
```

## 5. Security Test 1: Dual-Binding Failure
Attempt to use a valid JWT with NO mTLS certificate (Nginx will block or Filter will mismatch).
```bash
curl -i -X GET https://localhost/api/protected -k \
  -H "Authorization: Bearer <YOUR_JWT>"
# Expected: 403 Forbidden (DUAL_BINDING_FAILURE)
```

## 6. Security Test 2: Anomaly Detection
Simulate a high-risk request (high request rate, no keystrokes).
```bash
# X-Behavior-Data indicating 100 requests per minute
# Base64: {"userId":"test","requestsPerMinute":100} -> eyJ1c2VySWQiOiJ0ZXN0IiwicmVxdWVzdHNQZXJNaW51dGUiOjEwMH0=
curl -X GET https://localhost/api/protected -k \
  --cert device.pem \
  -H "Authorization: Bearer <YOUR_JWT>" \
  -H "X-Behavior-Data: eyJ1c2VySWQiOiJ0ZXN0IiwicmVxdWVzdHNQZXJNaW51dGUiOjEwMH0="
# Expected: 403 (BLOCK) or 401 (STEP_UP_MFA)
```

## 7. Audit Log API
```bash
curl -X GET https://localhost/api/audit/my-decisions -k \
  -H "Authorization: Bearer <YOUR_JWT>"
```
