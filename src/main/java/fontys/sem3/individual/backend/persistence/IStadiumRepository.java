package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IStadiumRepository extends JpaRepository<StadiumEntity, Long> {
    Optional<StadiumEntity> getStadiumByApiId(Long apiId);
    @Query(value = """
        SELECT AVG(m.soldTickets)
        FROM MatchEntity m
        GROUP BY m.stadium.id
    """)
    List<Double> getAllAverageTicketsPerStadium();
}
