USE users_db;

CREATE TABLE IF NOT EXISTS users (
                                     user_id INT AUTO_INCREMENT PRIMARY KEY,
                                     email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'OWNER_EVENT', 'CLIENT') NOT NULL
    ) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS invalidated_tokens (
                                                  jti VARCHAR(255) PRIMARY KEY,
    invalidated_at DATETIME NOT NULL,
    expires_at DATETIME NOT NULL
    );

