package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;


public interface ITicketRepository extends JpaRepository<TicketEntity, Long> {
    @Query(value = """
        SELECT COALESCE(SUM(t.price), 0)
        FROM TicketEntity t
    """)
    BigDecimal getTotalRevenue();
}
