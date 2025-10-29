CREATE TABLE events (
	event_id INT AUTO_INCREMENT PRIMARY KEY,
	owner_id INT NOT NULL DEFAULT 111,
	name VARCHAR(50) NOT NULL UNIQUE,
	location VARCHAR(100) DEFAULT NULL,
	description TEXT DEFAULT NULL,
	seats INT DEFAULT NULL,
	CHECK (seats >= 0)
);

CREATE TABLE packets (
	packet_id INT AUTO_INCREMENT PRIMARY KEY,
	owner_id INT NOT NULL DEFAULT 111,
	name VARCHAR(50) NOT NULL UNIQUE,
	location VARCHAR(100) DEFAULT NULL,
	description TEXT DEFAULT NULL
);

CREATE TABLE tickets (
	code VARCHAR(8) PRIMARY KEY,
	packet_id INT NOT NULL,
	event_id INT NOT NULL,
	CONSTRAINT FK_packetID_packets FOREIGN KEY (packet_id) REFERENCES packets(packet_id),
	CONSTRAINT KF_eventID_events FOREIGN KEY (event_id) REFERENCES events(event_id)
);

CREATE TABLE event_packets (
	packet_id INT NOT NULL,
	event_id INT NOT NULL,
	PRIMARY KEY (packet_id, event_id),
	seats INT DEFAULT NULL,
	CONSTRAINT FK_packetID_packets FOREIGN KEY (packet_id) REFERENCES packets(packet_id),
	CONSTRAINT FK_eventID_events FOREIGN KEY (event_id) REFERENCES events(event_id),
	CHECK (seats >= 0)
);



