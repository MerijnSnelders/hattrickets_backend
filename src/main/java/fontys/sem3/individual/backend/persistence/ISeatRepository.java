package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.SeatEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ISeatRepository extends JpaRepository<SeatEntity, Long> {
    List<SeatEntity> findByMatchId(Long matchId);
//    Optional<SeatEntity> findByMatchIdAndSeatNumber(Long matchId, String seatNumber);
//
//    List<SeatEntity> findAllByMatch_Id(Long matchId);
    Page<SeatEntity> findByMatch_IdAndRow(Long matchId, String row, Pageable pageable);

    Optional<SeatEntity> findByMatch_IdAndRowAndSeatIndex(Long matchId, String row, int seatIndex);
    Page<SeatEntity> findByMatch_Id(Long matchId, Pageable pageable);
}
