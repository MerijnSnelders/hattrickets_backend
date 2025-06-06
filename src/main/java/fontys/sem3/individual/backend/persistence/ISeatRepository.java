package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.SeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ISeatRepository extends JpaRepository<SeatEntity, Long> {
    List<SeatEntity> findByMatchId(Long matchId);
    Optional<SeatEntity> findByMatchIdAndSeatNumber(Long matchId, String seatNumber);
}
