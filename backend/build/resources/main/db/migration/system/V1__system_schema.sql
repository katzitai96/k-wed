-- System schema: created at app bootstrap via Flyway

CREATE TABLE IF NOT EXISTS users (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  phone VARCHAR(40) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(40) NOT NULL DEFAULT 'USER',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS events (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id BIGINT NOT NULL,
  name VARCHAR(160) NOT NULL,
  date DATE,
  time TIME,
  location VARCHAR(255),
  status VARCHAR(40) DEFAULT 'ACTIVE',
  template_id BIGINT,
  wizard_status_json JSONB,
  planned_messages_timing JSONB,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS message_templates (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name VARCHAR(120) NOT NULL UNIQUE,
  content TEXT NOT NULL,
  type VARCHAR(60) NOT NULL,
  default_timing JSONB
);

INSERT INTO message_templates (name, content, type)
VALUES
  ('Invitation', 'Hi {name}, you are invited! RSVP: {rsvp_url}', 'INVITE'),
  ('Reminder', 'Reminder: please confirm your attendance. RSVP: {rsvp_url}', 'REMINDER')
ON CONFLICT (name) DO NOTHING;

-- Create default admin user
-- Password: Admin123!
-- BCrypt hash with strength 10
INSERT INTO users (name, email, phone, password_hash, role)
VALUES (
  'Admin User',
  'admin@kwed.com',
  '+1234567890',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
  'ADMIN'
)
ON CONFLICT (email) DO NOTHING;


