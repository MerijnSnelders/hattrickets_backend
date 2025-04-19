package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import fontys.sem3.individual.backend.domain.response.TeamResponse;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;

public interface ITeamService {
    TeamResponse getTeamById(Long id);
    TeamResponse getTeamByApiId(Long apiId);
    void saveTeam(TeamEntity team);
    SearchTeamResponse searchTeams(String search, int page, int size);
}
