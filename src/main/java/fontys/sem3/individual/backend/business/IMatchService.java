package fontys.sem3.individual.backend.business;


import fontys.sem3.individual.backend.domain.response.MatchResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface IMatchService {
    MatchResponse getMatchById(Long id);
    MatchResponse getMatchByApiId(Long apiId);
    List<MatchResponse> getUpcomingMatches(int leagueId, int season, int limit);
    // should be gone
    Page<MatchResponse> getAllMatches(Pageable pageable);
    Page<MatchResponse> filterMatches(String teamName, String stadiumName, LocalDate matchDate, Pageable pageable);
}
