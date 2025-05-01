package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ITeamRepository extends JpaRepository<TeamEntity, Long> {
  //  Optional<TeamEntity> getTeamById(Long id);
    Optional<TeamEntity> getTeamByApiId(Long apiId);
  //  void saveTeam(TeamEntity team);
}
