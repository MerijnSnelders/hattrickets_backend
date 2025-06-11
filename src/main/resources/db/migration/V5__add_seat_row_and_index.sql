CREATE TABLE IF NOT EXISTS Seat (
    id BIGINT AUTO_INCREMENT NOT NULL,
    match_id BIGINT NOT NULL,
    seat_row CHAR(1) NOT NULL,
    seat_index INT NOT NULL,
    is_reserved BIT(1) NOT NULL DEFAULT 0,
    ticket_id BIGINT NULL,
    CONSTRAINT pk_seat PRIMARY KEY (id),
    CONSTRAINT fk_seat_match FOREIGN KEY (match_id) REFERENCES `Match` (id),
    CONSTRAINT fk_seat_ticket FOREIGN KEY (ticket_id) REFERENCES `Ticket` (id),
    CONSTRAINT uc_seat_unique UNIQUE (match_id, seat_row, seat_index)
);