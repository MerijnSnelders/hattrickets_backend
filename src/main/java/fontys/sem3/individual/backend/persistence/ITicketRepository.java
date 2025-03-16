package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TicketEntity;

import java.util.Optional;

public interface ITicketRepository {
    Long buyTicket(TicketEntity ticket);
    Optional<TicketEntity> getTicket(Long id);
}
