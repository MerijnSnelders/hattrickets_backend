package fontys.sem3.individual.backend.business;


import fontys.sem3.individual.backend.domain.response.MatchResponse;

import java.util.List;

public interface IMatchService {
    MatchResponse getMatchById(Long id);
    MatchResponse getMatchByApiId(Long apiId);
    List<MatchResponse> getUpcomingMatches(int leagueId, int season, int limit);
}
