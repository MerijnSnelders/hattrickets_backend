package fontys.sem3.individual.backend.persistence.entity;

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
public class MatchEntity {
    private Long id;
    private TeamEntity homeTeam;
    private TeamEntity awayTeam;
    private StadiumEntity stadium;
    private Long soldTickets;
    private LocalDateTime date;
}
