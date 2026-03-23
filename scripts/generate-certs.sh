#!/bin/bash
set -e

mkdir -p certs/clients nginx

# Step 1: Root CA
if [ ! -f certs/ca.key ]; then
  openssl genrsa -out certs/ca.key 4096
  openssl req -new -x509 -days 1825 -key certs/ca.key -out certs/ca.crt \
    -subj "/C=IN/ST=TamilNadu/O=AntiGravity/CN=AntiGravity-Root-CA"
fi

# Step 2: Server cert with SAN
if [ ! -f certs/server.key ]; then
  openssl genrsa -out certs/server.key 2048
  openssl req -new -key certs/server.key -out certs/server.csr \
    -subj "/C=IN/ST=TamilNadu/O=AntiGravity/CN=localhost"
  
  cat > certs/server-ext.cnf <<EOF
[req]
req_extensions = SAN
[SAN]
subjectAltName=DNS:localhost,DNS:antigravity-app,IP:127.0.0.1
EOF

  openssl x509 -req -days 365 -in certs/server.csr \
    -CA certs/ca.crt -CAkey certs/ca.key -CAcreateserial \
    -out certs/server.crt -extfile certs/server-ext.cnf -extensions SAN
fi

# Step 3: keystore.p12
if [ ! -f src/main/resources/keystore.p12 ]; then
  openssl pkcs12 -export -in certs/server.crt -inkey certs/server.key \
    -certfile certs/ca.crt -out src/main/resources/keystore.p12 \
    -name antigravity-server -passout pass:changeit
fi

# Step 4: truststore.p12
if [ ! -f src/main/resources/truststore.p12 ]; then
  keytool -importcert -noprompt -alias antigravity-ca -file certs/ca.crt \
    -keystore src/main/resources/truststore.p12 \
    -storetype PKCS12 -storepass changeit
fi

# Step 5: Copy CA cert for Nginx
cp certs/ca.crt nginx/ca.crt

# Step 6: Print SHA-256 fingerprint
openssl x509 -fingerprint -sha256 -noout -in certs/ca.crt
echo "Certificate generation complete."
