CREATE TABLE device_certificates (
  id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id                 VARCHAR(255) NOT NULL,
  device_id               VARCHAR(255) NOT NULL,
  certificate_fingerprint VARCHAR(512) NOT NULL UNIQUE,
  certificate_subject     VARCHAR(500),
  certificate_serial      VARCHAR(255),
  issued_at               TIMESTAMP DEFAULT now(),
  expires_at              TIMESTAMP NOT NULL,
  revoked                 BOOLEAN DEFAULT false,
  revoked_at              TIMESTAMP,
  revocation_reason       VARCHAR(255)
);
CREATE INDEX idx_dc_user_id     ON device_certificates(user_id);
CREATE INDEX idx_dc_fingerprint ON device_certificates(certificate_fingerprint);
CREATE INDEX idx_dc_serial      ON device_certificates(certificate_serial);
