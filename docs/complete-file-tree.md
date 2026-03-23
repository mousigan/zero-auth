# AntiGravity Project File Tree

```text
AntiGravity/
├── .env.template
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── scripts/
│   └── generate-certs.sh
├── nginx/
│   ├── Dockerfile
│   └── nginx.conf
├── anomaly_service/
│   ├── Dockerfile
│   ├── app.py
│   ├── model_store.py
│   └── requirements.txt
├── src/
│   └── main/
│       ├── java/com/zeroauth/
│       │   ├── AntiGravityApplication.java
│       │   ├── behavioral/
│       │   │   └── KeystrokeDynamicsAnalyzer.java
│       │   ├── config/
│       │   │   ├── RedisConfig.java
│       │   │   ├── SchedulingConfig.java
│       │   │   ├── SecurityConfig.java
│       │   │   └── SslConfig.java
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── CertificateManagementController.java
│       │   │   ├── MtlsEnrollController.java
│       │   │   └── PolicyExplainController.java
│       │   ├── dto/
│       │   │   └── (Auth, Policy, mTLS DTOs...)
│       │   ├── event/
│       │   │   ├── CertificateRevokedEvent.java
│       │   │   └── PolicyDecisionEvent.java
│       │   ├── filter/
│       │   │   ├── ContinuousAuthenticationFilter.java
│       │   │   ├── JwtAuthenticationFilter.java
│       │   │   └── MtlsPreAuthFilter.java
│       │   ├── model/
│       │   │   ├── BehaviorData.java
│       │   │   ├── DeviceCertificate.java
│       │   │   ├── User.java
│       │   │   └── PolicyAuditLog.java
│       │   ├── mtls/
│       │   │   └── MtlsCertificateExtractor.java
│       │   ├── repository/
│       │   │   └── (User, Cert, Audit Repos...)
│       │   ├── risk/
│       │   │   └── RiskEngineService.java
│       │   ├── service/
│       │   │   ├── AuthService.java
│       │   │   ├── BehaviorEmbeddingService.java
│       │   │   ├── BehaviorProfileService.java
│       │   │   ├── CertificateIssuanceService.java
│       │   │   ├── CertificateRevocationService.java
│       │   │   └── PolicyAuditService.java
│       │   └── ztna/
│       │       ├── PolicyDecisionPoint.java
│       │       ├── ResourcePolicy.java
│       │       └── SessionWindowEvaluator.java
│       └── resources/
│           ├── application.properties
│           ├── db/migration/
│           │   ├── V1__init.sql
│           │   ├── V2__behavioral.sql
│           │   ├── V3__certificates.sql
│           │   └── V4__audit.sql
│           └── static/js/
│               ├── KeystrokeCollector.js
│               ├── mtls-fetch.js
│               └── MtlsEnrollmentFlow.js
└── docs/
    ├── testing-guide.md
    └── complete-file-tree.md
```
