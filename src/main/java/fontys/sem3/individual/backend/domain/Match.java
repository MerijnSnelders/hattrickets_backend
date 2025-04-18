package fontys.sem3.individual.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    private Long id;
    private Long apiId;
    private Team homeTeam;
    private Team awayTeam;
    private Stadium stadium;
    private Long soldTickets;
    private LocalDateTime date;
}
