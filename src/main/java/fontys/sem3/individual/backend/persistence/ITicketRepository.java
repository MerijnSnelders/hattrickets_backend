package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ITicketRepository extends JpaRepository<TicketEntity, Long> {
}
