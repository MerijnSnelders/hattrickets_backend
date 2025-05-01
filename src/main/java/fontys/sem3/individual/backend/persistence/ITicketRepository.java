package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ITicketRepository extends JpaRepository<TicketEntity, Long> {
    //Long buyTicket(TicketEntity ticket);
    //Optional<TicketEntity> getTicket(Long id);
}
