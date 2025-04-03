package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;

public interface ITeamApiService {

    SearchTeamResponse searchTeams(String search, int page, int size);
}
