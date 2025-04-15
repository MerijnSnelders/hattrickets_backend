package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IStadiumApiService;
import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.request.SearchStadiumRequest;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

//@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/stadiums")
@AllArgsConstructor
public class StadiumController {
    private final IStadiumApiService stadiumApiService;

    @GetMapping("/search")
    public ResponseEntity<SearchStadiumResponse> searchTeams(@RequestParam String searchQuery,
                                                             @RequestParam int page,
                                                             @RequestParam int size) {
        SearchStadiumRequest searchStadiumRequest = new SearchStadiumRequest(searchQuery, page, size);

        return ResponseEntity.ok(stadiumApiService.searchStadiums(searchStadiumRequest.getSearchQuery(), searchStadiumRequest.getPage(), searchStadiumRequest.getSize()));
    }
}
