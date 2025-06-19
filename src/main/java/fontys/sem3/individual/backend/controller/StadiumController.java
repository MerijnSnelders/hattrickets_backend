package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IStadiumService;
import fontys.sem3.individual.backend.domain.request.SearchStadiumRequest;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

//@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("api/auth/stadiums")
@AllArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class StadiumController {
    private final IStadiumService stadiumService;

    @GetMapping("/search")
    public ResponseEntity<SearchStadiumResponse> searchTeams(@RequestParam String searchQuery,
                                                             @RequestParam int page,
                                                             @RequestParam int size) {
        SearchStadiumRequest searchStadiumRequest = new SearchStadiumRequest(searchQuery, page, size);

        return ResponseEntity.ok(stadiumService.searchStadiums(searchStadiumRequest.getSearchQuery(), searchStadiumRequest.getPage(), searchStadiumRequest.getSize()));
    }
}
