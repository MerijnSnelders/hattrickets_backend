package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IFootballApiService;
import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.domain.Ticket;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

//@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/matches")
@AllArgsConstructor
public class MatchController {

    private final IFootballApiService footballApiService;

    @GetMapping("/fixtures")
    public ResponseEntity<List<Match>> getUpComingMatches(@RequestParam int leagueId,
                                                          @RequestParam int season,
                                                          @RequestParam int limit)
    {
        List<Match> foundMatches = footballApiService.getUpcomingFixtures(leagueId, season, limit);
        if (foundMatches.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(foundMatches);
    }

}
