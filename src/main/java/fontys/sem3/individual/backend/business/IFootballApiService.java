package fontys.sem3.individual.backend.business;

import com.fasterxml.jackson.databind.JsonNode;
import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.domain.response.MatchResponse;

import java.util.List;

public interface IFootballApiService {
    List<Match> getUpcomingFixtures(int leagueId, int season, int nextMatches);
    MatchResponse getMatchById(Long matchId);
}
