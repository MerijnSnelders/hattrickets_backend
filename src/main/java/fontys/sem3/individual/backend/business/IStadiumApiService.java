package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;

import java.util.List;

public interface IStadiumApiService {
    SearchStadiumResponse searchStadiums(String search, int page, int size);
}
