package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IMatchService;
import fontys.sem3.individual.backend.domain.response.MatchResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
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
// should be gone
    @GetMapping("/getAllMatches")
    public ResponseEntity<Page<MatchResponse>> getAllMatches(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<MatchResponse> matches = matchService.getAllMatches(PageRequest.of(page, size));
        return ResponseEntity.ok(matches);
    }
    @GetMapping("/filter")
    public ResponseEntity<Page<MatchResponse>> filterMatches(
            @RequestParam(required = false) String teamName,
            @RequestParam(required = false) String stadiumName,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate matchDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return ResponseEntity.ok(matchService.filterMatches(teamName, stadiumName, matchDate, PageRequest.of(page, size)));
    }

}
