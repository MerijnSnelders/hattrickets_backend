package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IMatchService;
import fontys.sem3.individual.backend.domain.response.MatchResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("api/auth/matches")
@AllArgsConstructor
public class MatchController {

    private final IMatchService matchService;

    @GetMapping("/fixtures")
    public ResponseEntity<List<MatchResponse>> getUpComingMatches(@RequestParam int leagueId,
                                                          @RequestParam int season,
                                                          @RequestParam int limit)
    {
        List<MatchResponse> foundMatches = matchService.getUpcomingMatches(leagueId, season, limit);
        if (foundMatches.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(foundMatches);
    }
    @GetMapping("/{matchId}")
    public ResponseEntity<MatchResponse> getMatchById(@PathVariable Long matchId){
        return ResponseEntity.ok().body(matchService.getMatchById(matchId));
    }

}
