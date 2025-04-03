package fontys.sem3.individual.backend.controller;


import fontys.sem3.individual.backend.business.IStadiumApiService;
import fontys.sem3.individual.backend.business.ITeamApiService;
import fontys.sem3.individual.backend.domain.request.SearchStadiumRequest;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teams")
@AllArgsConstructor
public class TeamController {
    private final ITeamApiService teamApiService;

    @GetMapping("/search")
    public ResponseEntity<SearchTeamResponse> searchTeams(@RequestParam String searchQuery,
                                                          @RequestParam int page,
                                                          @RequestParam int size) {
        return ResponseEntity.ok(teamApiService.searchTeams(searchQuery, page, size));
    }
}
