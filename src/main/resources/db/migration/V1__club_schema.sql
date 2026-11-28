CREATE TABLE members (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 member_name VARCHAR(100) NOT NULL,
 member_address VARCHAR(255) NOT NULL,
 member_email VARCHAR(254) NOT NULL,
 member_phone_number VARCHAR(30) NOT NULL,
 membership_start_date DATE NOT NULL,
 membership_type ENUM('MONTHLY','ANNUAL','LIFETIME') NOT NULL,
 CONSTRAINT uk_member_email UNIQUE (member_email),
 CONSTRAINT ck_membership_type CHECK (membership_type IN ('MONTHLY','ANNUAL','LIFETIME'))
);
CREATE TABLE tournaments (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 start_date DATE NOT NULL,
 end_date DATE NOT NULL,
 location VARCHAR(150) NOT NULL,
 entry_fee DECIMAL(12,2) NOT NULL,
 cash_prize_amount DECIMAL(12,2) NOT NULL,
 CONSTRAINT ck_tournament_dates CHECK (end_date >= start_date),
 CONSTRAINT ck_tournament_money CHECK (entry_fee >= 0 AND cash_prize_amount >= 0)
);
CREATE TABLE member_tournaments (
 member_id BIGINT NOT NULL,
 tournament_id BIGINT NOT NULL,
 PRIMARY KEY (member_id, tournament_id),
 CONSTRAINT fk_registration_member FOREIGN KEY (member_id) REFERENCES members(id),
 CONSTRAINT fk_registration_tournament FOREIGN KEY (tournament_id) REFERENCES tournaments(id)
);
CREATE INDEX idx_tournament_start ON tournaments(start_date);
CREATE INDEX idx_member_type ON members(membership_type);
CREATE INDEX idx_registration_tournament ON member_tournaments(tournament_id);
