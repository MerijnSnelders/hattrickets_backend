package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.domain.response.StatisticsResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.IStadiumRepository;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/statistics")
@AllArgsConstructor
public class StatisticsController {
    private final IMatchRepository matchRepository;
    private final ITicketRepository ticketRepository;
    private final IStadiumRepository stadiumRepository;

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StatisticsResponse> getMatchStatistics() {
        List<Double> averages = stadiumRepository.getAllAverageTicketsPerStadium();
        double stadiumAvg = averages.isEmpty() ? 0 : averages.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        Optional<MatchEntity> popularMatch = matchRepository.getMostPopularMatch();
        MatchEntity match;
        if(popularMatch.isPresent()) {
            match = popularMatch.get();
        }
        else {
            match = new MatchEntity();
        }
        return ResponseEntity.ok( new StatisticsResponse(
                match,
                ticketRepository.getTotalRevenue(),
                stadiumAvg
        ));
    }
}
