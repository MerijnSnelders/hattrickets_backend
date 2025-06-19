ALTER TABLE hattrickets.Seat
    ADD seat_index INT NULL;

ALTER TABLE hattrickets.Seat
    ADD seat_row VARCHAR(255) NULL;

ALTER TABLE hattrickets.Seat
    DROP COLUMN seat_number;

ALTER TABLE hattrickets.Seat
    MODIFY is_reserved BIT(1) NULL;