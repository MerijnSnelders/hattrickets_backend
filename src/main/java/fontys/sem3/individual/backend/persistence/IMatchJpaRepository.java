package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IMatchJpaRepository extends JpaRepository<MatchEntity, Long> {
    Optional<MatchEntity> findByApiId(Long apiId);
}
