-- System schema: created at app bootstrap via Flyway

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  phone VARCHAR(40) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(40) NOT NULL DEFAULT 'USER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS events (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  date DATE,
  time TIME,
  location VARCHAR(255),
  status VARCHAR(40) DEFAULT 'ACTIVE',
  template_id BIGINT,
  wizard_status_json JSON,
  planned_messages_timing JSON,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS message_templates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  content TEXT NOT NULL,
  type VARCHAR(60) NOT NULL,
  default_timing JSON
);

INSERT INTO message_templates (name, content, type)
VALUES
  ('Invitation', 'Hi {name}, you are invited! RSVP: {rsvp_url}', 'INVITE'),
  ('Reminder', 'Reminder: please confirm your attendance. RSVP: {rsvp_url}', 'REMINDER')
ON DUPLICATE KEY UPDATE name = VALUES(name);


