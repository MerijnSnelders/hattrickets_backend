ALTER TABLE hattrickets.User
    DROP COLUMN `role`;

ALTER TABLE hattrickets.User
    ADD `role` VARCHAR(255) NOT NULL;

ALTER TABLE hattrickets.User
    MODIFY `role` VARCHAR(255) NOT NULL;