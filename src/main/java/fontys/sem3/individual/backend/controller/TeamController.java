package fontys.sem3.individual.backend.controller;


import fontys.sem3.individual.backend.business.ITeamService;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/auth/teams")
@AllArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TeamController {
    private final ITeamService teamApiService;

    @GetMapping("/search")
    public ResponseEntity<SearchTeamResponse> searchTeams(@RequestParam String searchQuery,
                                                          @RequestParam int page,
                                                          @RequestParam int size) {
        return ResponseEntity.ok(teamApiService.searchTeams(searchQuery, page, size));
    }
}
