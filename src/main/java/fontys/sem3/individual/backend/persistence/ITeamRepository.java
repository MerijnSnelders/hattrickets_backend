package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TeamEntity;

import java.util.Optional;

public interface ITeamRepository {
    Optional<TeamEntity> getTeamById(Long id);
    Optional<TeamEntity> getTeamByApiId(Long apiId);
    void saveTeam(TeamEntity team);
}
