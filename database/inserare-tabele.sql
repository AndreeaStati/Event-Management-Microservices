-- evenimente
INSERT INTO events (name, location, description, seats)
VALUES
('Tech Conference 2025', 'Iasi, Palas Congress Hall', 'Conferinta dedicata noilor tendinte in tehnologie si AI.', 300),
('Summer Music Fest', 'Cluj-Napoca, Arena', 'Festival de muzica cu artisti internationali.', 5000),
('Startup Pitch Day', 'Bucuresti, Impact Hub', 'Eveniment dedicat startup-urilor tech care isi prezinta ideile.', 200),
('Art Expo 2025', 'Timisoara, Galeria Centrala', 'Expozitie de arta contemporana si digitala.', 150),
('Robotics Challenge', 'Iasi, Facultatea de Automatica si Calculatoare', 'Competitie nationala de robotica pentru studenti.', 100);

-- pachete
INSERT INTO packets (name, location, description)
VALUES
('Standard Pass', 'Online', 'Acces general la eveniment.'),
('VIP Pass', 'Online', 'Include locuri rezervate si acces la zona VIP.'),
('Student Pass', 'Online', 'Reducere pentru studeti, cu acces complet.'),
('Team Pack', 'Online', 'Pachet pentru echipe de pana la 5 persoane.'),
('Exhibitor Pack', 'On-site', 'Pachet dedicat expozantilor si partenerilor.');

-- leg pachetele de evenimente (cu locuri disponibile pentru fiecare)
INSERT INTO event_packets (packet_id, event_id, seats)
VALUES
(1, 1, 200),  -- Standard Pass pentru Tech Conference
(2, 1, 50),   -- VIP Pass pentru Tech Conference
(3, 1, 50),   -- Student Pass pentru Tech Conference
(1, 2, 3000), -- Standard Pass pentru Summer Music Fest
(2, 2, 500),  -- VIP Pass pentru Summer Music Fest
(3, 5, 40),   -- Student Pass pentru Robotics Challenge
(4, 5, 20),   -- Team Pack pentru Robotics Challenge
(5, 4, 10);   -- Exhibitor Pack pentru Art Expo



