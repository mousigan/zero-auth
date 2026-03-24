CREATE TABLE users (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email         VARCHAR(255) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  totp_secret   VARCHAR(255),
  mfa_enabled   BOOLEAN DEFAULT false,
  role          VARCHAR(50) DEFAULT 'ROLE_USER',
  created_at    TIMESTAMP DEFAULT now(),
  last_login    TIMESTAMP
);
CREATE INDEX idx_users_email ON users(email);
