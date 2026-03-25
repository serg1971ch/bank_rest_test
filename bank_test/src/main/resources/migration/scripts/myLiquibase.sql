-- liquibase formatted sql

-- changeset author:1
CREATE TABLE users (
                       id SERIAL  PRIMARY KEY,
                       username VARCHAR(50) NOT NULL,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       CONSTRAINT chk_username_length CHECK (CHAR_LENGTH(username) BETWEEN 2 AND 50),
                       CONSTRAINT chk_password_length CHECK (CHAR_LENGTH(password) >= 6)
);

-- changeset author:2
CREATE TABLE cards (
                       id SERIAL  PRIMARY KEY,
                       card_number VARCHAR(255) NOT NULL,
                       owner_id BIGINT NOT NULL,
                       expiration_date VARCHAR(5) NOT NULL,
                       status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
                       balance BIGINT NOT NULL DEFAULT 0.0,
                       FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE,
                       CONSTRAINT chk_status CHECK (status IN ('ACTIVE', 'BLOCKED', 'EXPIRED'))
);

-- changeset author:4
CREATE TABLE transfers (
                           id SERIAL  PRIMARY KEY,
                           from_card_id BIGINT NOT NULL,
                           to_card_id BIGINT NOT NULL,
                           amount BIGINT NOT NULL,
                           transfer_date TIMESTAMP NOT NULL,
                           FOREIGN KEY (from_card_id) REFERENCES cards(id) ON DELETE CASCADE,
                           FOREIGN KEY (to_card_id) REFERENCES cards(id) ON DELETE CASCADE
);

-- changeset author:5
CREATE INDEX idx_cards_owner ON cards(owner_id);
CREATE INDEX idx_transfers_from ON transfers(from_card_id);
CREATE INDEX idx_transfers_to ON transfers(to_card_id);