package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.IMatchJpaRepository;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.ITicketJpaRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MatchRepositoryImpl implements IMatchRepository {
    private final IMatchJpaRepository jpaRepository;

    @Override
    public Optional<MatchEntity> getMatch(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<MatchEntity> getMatchByApiId(Long id) {
        return jpaRepository.findByApiId(id);
    }

    @Override
    public void saveMatch(MatchEntity match) {
        jpaRepository.save(match);
    }

}
