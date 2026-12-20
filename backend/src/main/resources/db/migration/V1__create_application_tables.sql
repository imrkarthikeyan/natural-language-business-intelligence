CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  company_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE nlpd_prompt (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  company_id BIGINT NOT NULL,
  prompt TEXT NOT NULL,
  dashboard_type VARCHAR(30),
  generated_sql TEXT,
  is_satisfied BOOLEAN NULL,
  feedback TEXT NULL,
  create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_prompt_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE saved_dashboards (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  original_prompt TEXT NOT NULL,
  dashboard_type VARCHAR(30) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  dashboard_json JSON NULL,
  CONSTRAINT fk_saved_user FOREIGN KEY (user_id) REFERENCES users(id)
);
