CREATE TABLE `User` (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        email VARCHAR(255) NOT NULL UNIQUE,
                        password VARCHAR(255) NOT NULL,
                        role ENUM('USER', 'ADMIN') NOT NULL
);

CREATE TABLE `Stadium` (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           capacity BIGINT,
                           image VARCHAR(1000)
);

CREATE TABLE `Team` (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        logo VARCHAR(1000)
);

CREATE TABLE `Match` (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         home_team_id BIGINT NOT NULL,
                         away_team_id BIGINT NOT NULL,
                         stadium_id BIGINT NOT NULL,
                         sold_tickets BIGINT,
                         date DATETIME NOT NULL,
                         CONSTRAINT fk_match_home_team FOREIGN KEY (home_team_id) REFERENCES `Team`(id),
                         CONSTRAINT fk_match_away_team FOREIGN KEY (away_team_id) REFERENCES `Team`(id),
                         CONSTRAINT fk_match_stadium FOREIGN KEY (stadium_id) REFERENCES `Stadium`(id)
);

CREATE TABLE `Ticket` (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          user_id BIGINT NOT NULL,
                          match_id BIGINT NOT NULL,
                          price DECIMAL(10,2) NOT NULL,
                          purchase_date DATETIME NOT NULL,
                          CONSTRAINT fk_ticket_user FOREIGN KEY (user_id) REFERENCES `User`(id),
                          CONSTRAINT fk_ticket_match FOREIGN KEY (match_id) REFERENCES `Match`(id)
);