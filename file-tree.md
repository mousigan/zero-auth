ZeroAuth/
├── .env.template
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── testing-guide.md
├── scripts/
│   └── generate-certs.sh
├── nginx/
│   ├── Dockerfile
│   └── nginx.conf
├── anomaly_service/
│   ├── app.py
│   ├── model_store.py
│   ├── requirements.txt
│   └── Dockerfile
├── frontend/
│   ├── KeystrokeCollector.js
│   ├── ag-fetch.js
│   └── EnrollmentFlow.js
└── src/
    ├── main/
    │   ├── java/com/zeroauth/
    │   │   ├── AntiGravityApplication.java
    │   │   ├── config/
    │   │   │   ├── RedisConfig.java
    │   │   │   ├── SchedulingConfig.java
    │   │   │   ├── SecurityConfig.java
    │   │   │   └── SslConfig.java
    │   │   ├── controller/
    │   │   │   ├── AuthController.java
    │   │   │   ├── CertificateManagementController.java
    │   │   │   ├── MtlsEnrollController.java
    │   │   │   └── PolicyExplainController.java
    │   │   ├── dto/ ...
    │   │   ├── event/ ...
    │   │   ├── filter/
    │   │   │   ├── ContinuousAuthenticationFilter.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   └── MtlsPreAuthFilter.java
    │   │   ├── model/ ...
    │   │   ├── mtls/
    │   │   │   └── MtlsCertificateExtractor.java
    │   │   ├── repository/ ...
    │   │   ├── risk/
    │   │   │   └── RiskEngineService.java
    │   │   ├── security/
    │   │   │   └── JwtService.java
    │   │   ├── service/ ...
    │   │   └── ztna/
    │   │       ├── PolicyDecisionPoint.java
    │   │       ├── ResourcePolicy.java
    │   │       └── SessionWindowEvaluator.java
    │   └── resources/
    │       ├── application.properties
    │       └── db/migration/V1..V4
