package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.ITeamJpaRepository;
import fontys.sem3.individual.backend.persistence.ITeamRepository;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TeamRepositoryImpl implements ITeamRepository {
    private final ITeamJpaRepository jpaRepository;

    @Override
    public Optional<TeamEntity> getTeamById(Long id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Optional<TeamEntity> getTeamByApiId(Long apiId) {
        return jpaRepository.findByApiId(apiId);
    }

    @Override
    public void saveTeam(TeamEntity team) {
        jpaRepository.save(team);
    }
}
