package fontys.sem3.individual.backend.domain.response;

import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.Team;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponse {
    private Long id;
    private Long apiId;
    private Team homeTeam;
    private Team awayTeam;
    private Stadium stadium;
    private Long soldTickets;
    private LocalDateTime date;
}
