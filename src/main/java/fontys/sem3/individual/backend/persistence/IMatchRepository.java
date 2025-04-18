package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.MatchEntity;

import java.util.Optional;

public interface IMatchRepository {
    Optional<MatchEntity> getMatch(Long id);
    Optional<MatchEntity> getMatchByApiId(Long id);
    void saveMatch(MatchEntity match);
}
