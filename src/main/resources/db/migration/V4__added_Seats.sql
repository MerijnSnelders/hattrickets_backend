CREATE TABLE hattrickets.Seat
(
    id          BIGINT AUTO_INCREMENT NOT NULL,
    match_id    BIGINT                NOT NULL,
    seat_number VARCHAR(255)          NULL,
    is_reserved BIT(1)                NOT NULL,
    ticket_id   BIGINT                NULL,
    CONSTRAINT pk_seat PRIMARY KEY (id)
);

ALTER TABLE hattrickets.Seat
    ADD CONSTRAINT FK_SEAT_ON_MATCH FOREIGN KEY (match_id) REFERENCES hattrickets.`Match` (id);

ALTER TABLE hattrickets.Seat
    ADD CONSTRAINT FK_SEAT_ON_TICKET FOREIGN KEY (ticket_id) REFERENCES hattrickets.Ticket (id);