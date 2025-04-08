package fontys.sem3.individual.backend.persistence.entity;

import fontys.sem3.individual.backend.domain.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamEntity {
    private Long id;
    private String name;
    private String logo;
}
