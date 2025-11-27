-- Event schema DDL (to be run when creating a new event schema)
-- Tables are scoped to the event schema; no event_id column is needed

CREATE TABLE IF NOT EXISTS messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  content TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS guests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  phone VARCHAR(40) NOT NULL,
  group_name VARCHAR(80),
  status VARCHAR(20) DEFAULT 'PENDING',
  transportation VARCHAR(40),
  food VARCHAR(80),
  notes VARCHAR(500),
  rsvp_token VARCHAR(64) UNIQUE,
  party_size INT DEFAULT 1,
  updated_at TIMESTAMP NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS planned_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  guest_id BIGINT NOT NULL,
  status_to_send_to VARCHAR(20),
  planned_time TIMESTAMP NOT NULL,
  message_id BIGINT,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (guest_id) REFERENCES guests(id),
  FOREIGN KEY (message_id) REFERENCES messages(id)
);

CREATE TABLE IF NOT EXISTS sent_messages (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  guest_id BIGINT NOT NULL,
  content TEXT NOT NULL,
  sent_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  status VARCHAR(40) NOT NULL,
  provider_message_id VARCHAR(120),
  FOREIGN KEY (guest_id) REFERENCES guests(id)
);

CREATE TABLE IF NOT EXISTS webhook_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  message_id VARCHAR(120),
  event VARCHAR(120),
  payload JSON,
  received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);


