# Complete Project File Tree

```text
AntiGravity/
├── .env
├── .env.template
├── AntiGravity_MASTER_BUILD_FINAL.docx
├── Dockerfile
├── README.md
├── anomaly_service/
│   ├── Dockerfile
│   ├── app.py
│   ├── model_store.py
│   ├── models/
│   └── requirements.txt
├── certs/
│   ├── ca.crt
│   ├── ca.key
│   ├── ca.srl
│   ├── server-ext.cnf
│   ├── server.crt
│   ├── server.csr
│   ├── server.key
│   └── clients/
├── docker-compose.yml
├── docs/
│   ├── complete-file-tree.md
│   └── testing-guide.md
├── file-tree.md
├── frontend/
│   ├── EnrollmentFlow.js
│   ├── KeystrokeCollector.js
│   └── ag-fetch.js
├── nginx/
│   ├── Dockerfile
│   ├── ca.crt
│   └── nginx.conf
├── pom.xml
├── scripts/
│   ├── gen-certs-win.bat
│   └── generate-certs.sh
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── zeroauth/
│       │           ├── ZeroAuthApplication.java
│       │           ├── behavioral/
│       │           │   └── KeystrokeDynamicsAnalyzer.java
│       │           ├── config/
│       │           │   ├── RedisConfig.java
│       │           │   ├── SchedulingConfig.java
│       │           │   ├── SecurityConfig.java
│       │           │   └── SslConfig.java
│       │           ├── controller/
│       │           │   ├── AuthController.java
│       │           │   └── DeviceController.java
│       │           ├── dto/
│       │           │   ├── AuthRequest.java
│       │           │   ├── AuthResponse.java
│       │           │   └── DeviceInfo.java
│       │           ├── entity/
│       │           │   ├── Device.java
│       │           │   └── User.java
│       │           ├── repository/
│       │           │   ├── DeviceRepository.java
│       │           │   └── UserRepository.java
│       │           ├── security/
│       │           │   ├── JwtService.java
│       │           │   └── TotpService.java
│       │           ├── service/
│       │           │   ├── AuthService.java
│       │           │   ├── ContinuousAuthService.java
│       │           │   └── RiskEngine.java
│       │           └── util/
│       │               └── EncryptionUtils.java
│       └── resources/
│           ├── application.properties
│           ├── db/
│           │   └── migration/
│           │       └── V1__Init.sql
│           ├── keystore.p12
│           └── truststore.p12
├── target/
└── testing-guide.md
```
