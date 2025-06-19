package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface IMatchRepository extends JpaRepository<MatchEntity, Long> {
    Optional<MatchEntity> getMatchByApiId(Long id);
    @Query("""
    SELECT m FROM MatchEntity m
    WHERE (:teamName IS NULL OR LOWER(m.homeTeam.name) LIKE LOWER(CONCAT('%', :teamName, '%'))
           OR LOWER(m.awayTeam.name) LIKE LOWER(CONCAT('%', :teamName, '%')))
      AND (:stadiumName IS NULL OR LOWER(m.stadium.name) LIKE LOWER(CONCAT('%', :stadiumName, '%')))
      AND (cast(:date as date) IS NULL OR cast(m.date as date) = cast(:date as date))
""")
    Page<MatchEntity> filterMatches(
            @Param("teamName") String teamName,
            @Param("stadiumName") String stadiumName,
            @Param("date") LocalDate matchDate,
            Pageable pageable
    );
    @Query(value = """
        SELECT new MatchEntity (
            m.id,
            m.apiId,
            m.homeTeam,
            m.awayTeam,
            m.stadium,
            m.soldTickets,
            m.date
        )
        FROM MatchEntity m
        ORDER BY m.soldTickets DESC
        LIMIT 1
    """)
    Optional<MatchEntity> getMostPopularMatch();
}
