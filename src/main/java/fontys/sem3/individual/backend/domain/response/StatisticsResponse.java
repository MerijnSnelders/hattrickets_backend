package fontys.sem3.individual.backend.domain.response;

import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StatisticsResponse {
    MatchEntity popularMatch;
    BigDecimal totalRevenue;
    Double averageTicketsPerStadium;
}
