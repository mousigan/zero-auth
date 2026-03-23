# AntiGravity Testing Guide

## 1. mTLS Enrollment
1. Register/Login via `/auth/register` and `/auth/login`.
2. Get JWT.
3. POST `/auth/mtls/enroll` (Header: `Authorization: Bearer <JWT>`).
4. Download `.p12` and install in browser.

## 2. Continuous Authentication
1. Access `/api/some-endpoint` via Nginx (Port 443).
2. Include the following headers:
   - `Authorization: Bearer <JWT>`
   - `X-Behavior-Data: <Base64 encoded JSON>`
3. Check `X-AG-Risk-Score` in response headers.

## 3. Risk Scenarios
- **Unknown IP**: Access from a different IP to see risk score increase.
- **Keystroke Anomaly**: Simulate rapid typing or unusual delay (via `frontend/KeystrokeCollector.js`).
- **No Cert**: Access via Nginx without a client cert; Nginx should block the connection.

## 4. Admin Dashboard (Audit)
- GET `/api/audit/my-decisions` to see recent policy evaluations and signal breakdowns.
