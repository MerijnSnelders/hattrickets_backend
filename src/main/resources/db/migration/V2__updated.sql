ALTER TABLE hattrickets.`Match`
    ADD api_id BIGINT NULL;

ALTER TABLE hattrickets.Stadium
    ADD api_id BIGINT NULL;

ALTER TABLE hattrickets.Team
    ADD api_id BIGINT NULL;

ALTER TABLE hattrickets.`Match`
    MODIFY away_team_id BIGINT NULL;

ALTER TABLE hattrickets.`Match`
    MODIFY date datetime NULL;

ALTER TABLE hattrickets.User
    MODIFY email VARCHAR(255) NULL;

ALTER TABLE hattrickets.`Match`
    MODIFY home_team_id BIGINT NULL;

ALTER TABLE hattrickets.Stadium
    MODIFY image VARCHAR(255);

ALTER TABLE hattrickets.Team
    MODIFY logo VARCHAR(255);

ALTER TABLE hattrickets.Ticket
    MODIFY match_id BIGINT NULL;

ALTER TABLE hattrickets.Stadium
    MODIFY name VARCHAR(255) NULL;

ALTER TABLE hattrickets.Team
    MODIFY name VARCHAR(255) NULL;

ALTER TABLE hattrickets.User
    MODIFY password VARCHAR(255) NULL;

ALTER TABLE hattrickets.Ticket
    MODIFY price DECIMAL;

ALTER TABLE hattrickets.Ticket
    MODIFY price DECIMAL NULL;

ALTER TABLE hattrickets.User
    DROP COLUMN `role`;

ALTER TABLE hattrickets.User
    ADD `role` SMALLINT NULL;

ALTER TABLE hattrickets.User
    MODIFY `role` SMALLINT NULL;

ALTER TABLE hattrickets.`Match`
    MODIFY stadium_id BIGINT NULL;

ALTER TABLE hattrickets.Ticket
    MODIFY user_id BIGINT NULL;