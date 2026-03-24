CREATE TABLE policy_audit_log (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id          VARCHAR(255),
  decision         VARCHAR(20) NOT NULL,
  composite_score  FLOAT NOT NULL,
  signal_breakdown JSONB,
  reasons          TEXT[],
  ip_address       VARCHAR(45),
  target_resource  VARCHAR(500),
  evaluated_at     TIMESTAMP DEFAULT now()
);
CREATE INDEX idx_pal_user_id      ON policy_audit_log(user_id);
CREATE INDEX idx_pal_evaluated_at ON policy_audit_log(evaluated_at);

CREATE TABLE mtls_audit_log (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id      VARCHAR(255),
  device_id    VARCHAR(255),
  status       VARCHAR(50) NOT NULL,
  fail_reason  TEXT,
  ip_address   VARCHAR(45),
  evaluated_at TIMESTAMP DEFAULT now()
);
