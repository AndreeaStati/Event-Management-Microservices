USE event_manager_db;

CREATE TABLE IF NOT EXISTS events (
    event_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL DEFAULT 1,
    name VARCHAR(255) NOT NULL UNIQUE,
    location VARCHAR(255) DEFAULT NULL,
    description TEXT DEFAULT NULL,
    seats INT DEFAULT NULL,
    INDEX idx_owner (owner_id),
    INDEX idx_name (name),
    INDEX idx_location (location)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS packets (
    packet_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL DEFAULT 1,
    name VARCHAR(255) NOT NULL UNIQUE,
    location VARCHAR(255) DEFAULT NULL,
    description TEXT DEFAULT NULL,
    seats INT DEFAULT NULL,
    INDEX idx_owner (owner_id),
    INDEX idx_name (name)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS event_packets (
    packet_id INT NOT NULL,
    event_id INT NOT NULL,
    PRIMARY KEY (packet_id, event_id),
    FOREIGN KEY (packet_id) REFERENCES packets(packet_id),
    FOREIGN KEY (event_id) REFERENCES events(event_id),
    INDEX idx_packet (packet_id),
    INDEX idx_event (event_id)
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS tickets (
    code VARCHAR(50) PRIMARY KEY,
    packet_id INT DEFAULT NULL,
    event_id INT DEFAULT NULL,
    FOREIGN KEY (packet_id) REFERENCES packets(packet_id) ,
    FOREIGN KEY (event_id) REFERENCES events(event_id) ,
    INDEX idx_packet (packet_id),
    INDEX idx_event (event_id),
    CONSTRAINT chk_ticket_target CHECK (
        (packet_id IS NOT NULL AND event_id IS NULL) OR 
        (packet_id IS NULL AND event_id IS NOT NULL)
    )
) ENGINE=InnoDB;
