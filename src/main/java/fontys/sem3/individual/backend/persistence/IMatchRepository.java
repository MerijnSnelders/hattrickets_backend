package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IMatchRepository extends JpaRepository<MatchEntity, Long> {
    //Optional<MatchEntity> findById(Long id);
    Optional<MatchEntity> getMatchByApiId(Long id);
   // void saveMatch(MatchEntity match);
}
