INSERT INTO events (name, location, description, seats)
VALUES
('Tech Conference 2025', 'Iasi, Palas Congress Hall', 'Conferinta dedicata noilor tendinte in tehnologie si AI.', 300),
('Summer Music Fest', 'Cluj-Napoca, Arena', 'Festival de muzica cu artisti internationali.', 5000),
('Startup Pitch Day', 'Bucuresti, Impact Hub', 'Eveniment dedicat startup-urilor tech care isi prezinta ideile.', 200),
('Art Expo 2025', 'Timisoara, Galeria Centrala', 'Expozitie de arta contemporana si digitala.', 150),
('Robotics Challenge', 'Iasi, Facultatea de Automatica si Calculatoare', 'Competitie nationala de robotica pentru studenti.', 100);

INSERT INTO packets (name, location, description, seats)
VALUES
('Standard Pass', 'Online', 'Acces general la eveniment.', 50),
('VIP Pass', 'Online', 'Include locuri rezervate si acces la zona VIP.', 35),
('Student Pass', 'Online', 'Reducere pentru studeti, cu acces complet.', 200),
('Team Pack', 'Online', 'Pachet pentru echipe de pana la 5 persoane.', 150),
('Exhibitor Pack', 'On-site', 'Pachet dedicat expozantilor si partenerilor.', 100);

INSERT INTO event_packets (packet_id, event_id)
VALUES
(1, 1),  -- Standard Pass pentru Tech Conference
(1, 2),
(1, 3),
(1, 4),
(2, 1),   -- VIP Pass pentru Tech Conference
(2, 2),
(2, 3),
(2, 4),
(3, 1),   -- Student Pass pentru Tech Conference
(3, 2),
(3, 3),
(3, 4),
(4, 1),
(4, 2),
(4, 3),
(4, 4)






