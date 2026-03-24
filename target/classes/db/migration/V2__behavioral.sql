CREATE TABLE user_behavior_embeddings (
  id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id    VARCHAR(255) NOT NULL,
  embedding  FLOAT[] NOT NULL,
  session_id VARCHAR(255),
  created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX idx_ube_user_id    ON user_behavior_embeddings(user_id);
CREATE INDEX idx_ube_created_at ON user_behavior_embeddings(created_at);

CREATE TABLE user_behavior_centroids (
  user_id      VARCHAR(255) PRIMARY KEY,
  centroid     FLOAT[],
  sample_count INT DEFAULT 0,
  updated_at   TIMESTAMP DEFAULT now()
);
