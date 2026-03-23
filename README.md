# 🛡️ ZeroAuth — AI Zero-Trust Continuous Authentication

zero-auth is a production-grade Zero Trust architecture implementing multi-layered authentication and real-time behavioral biometrics.

## 🛡️ Security Architecture
1. **mTLS (Layer 0)**: Nginx terminates mTLS. Certificates are bound to specific users and devices.
2. **JWT (Layer 1)**: Stateless session management with strict expiration.
3. **Dual-Binding (Layer 2)**: Continuous cross-validation of mTLS fingerprints and JWT subjects.
4. **Behavioral AI (Layer 3)**: 
    - **Embeddings**: Vector similarity of session behavior via Spring AI + OpenAI.
    - **Drift**: 30-day centroid tracking for identity persistence.
    - **Keystrokes**: Dwell/Flight time analysis.
    - **Isolation Forest**: Python microservice for unlabelled anomaly detection.
5. **ZTNA PDP (Layer 4)**: Policy Decision Point fusing all signals into ALLOW/STEP_UP/BLOCK decisions.

## 🚀 Quick Start
```bash
./scripts/generate-certs.sh
docker-compose up --build
```

## 📈 Research Hypothesis
Traditional authentication is a point-in-time event. AntiGravity hypothesizes that identity must be a continuous probability function derived from hardware posture, network context, and behavioral biometrics.

## 🛠️ Tech Stack
- **Backend**: Spring Boot 3.2.4 (Java 17)
- **AI**: Spring AI, OpenAI Embeddings, Redis Vector Store, Scikit-learn
- **Data**: PostgreSQL 15, Redis 7
- **Security**: Spring Security 6, JWT, Bouncy Castle (PKI)
- **Infrastructure**: Nginx (mTLS Proxy), Docker
