@echo off
set OPENSSL="C:\Program Files\Git\usr\bin\openssl.exe"
set CERTS_DIR=e:\AntiGravity\certs
set NGINX_DIR=e:\AntiGravity\nginx
set SRC_RESOURCES=e:\AntiGravity\src\main\resources

echo Generating CA...
%OPENSSL% genrsa -out %CERTS_DIR%\ca.key 4096
%OPENSSL% req -new -x509 -days 1825 -key %CERTS_DIR%\ca.key -out %CERTS_DIR%\ca.crt -subj "/C=IN/ST=TamilNadu/O=AntiGravity/CN=AntiGravity-Root-CA"

echo Generating Server Cert...
%OPENSSL% genrsa -out %CERTS_DIR%\server.key 2048
%OPENSSL% req -new -key %CERTS_DIR%\server.key -out %CERTS_DIR%\server.csr -subj "/C=IN/ST=TamilNadu/O=AntiGravity/CN=localhost"

echo [req] > %CERTS_DIR%\server-ext.cnf
echo req_extensions = SAN >> %CERTS_DIR%\server-ext.cnf
echo [SAN] >> %CERTS_DIR%\server-ext.cnf
echo subjectAltName=DNS:localhost,DNS:antigravity-app,IP:127.0.0.1 >> %CERTS_DIR%\server-ext.cnf

%OPENSSL% x509 -req -days 365 -in %CERTS_DIR%\server.csr -CA %CERTS_DIR%\ca.crt -CAkey %CERTS_DIR%\ca.key -CAcreateserial -out %CERTS_DIR%\server.crt -extfile %CERTS_DIR%\server-ext.cnf -extensions SAN

echo Generating Keystore...
%OPENSSL% pkcs12 -export -in %CERTS_DIR%\server.crt -inkey %CERTS_DIR%\server.key -certfile %CERTS_DIR%\ca.crt -out %SRC_RESOURCES%\keystore.p12 -name antigravity-server -passout pass:changeit

echo Generating Truststore (this might need keytool)...
rem Using openssl for truststore is not ideal, but let's see if keytool is available.
where keytool >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    keytool -importcert -noprompt -alias antigravity-ca -file %CERTS_DIR%\ca.crt -keystore %SRC_RESOURCES%\truststore.p12 -storetype PKCS12 -storepass changeit
) else (
    echo keytool not found, skipping truststore generation.
)

echo Copying CA to Nginx...
copy %CERTS_DIR%\ca.crt %NGINX_DIR%\ca.crt

echo Done.
