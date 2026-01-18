USE users_db;

INSERT INTO users (email, password, role)
VALUES
  ('service@eventmanager.local', 'service_pass', 'ADMIN'),
  ('owner1@eventmanager.local', 'owner_pass', 'OWNER_EVENT'),
  ('client1@eventmanager.local', 'client_pass', 'CLIENT')
ON DUPLICATE KEY UPDATE
  password = VALUES(password),
  role = VALUES(role);

