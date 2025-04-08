package fontys.sem3.individual.backend.persistence.entity;

import fontys.sem3.individual.backend.domain.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketEntity {
    private Long id;
    private UserEntity user;
    private MatchEntity match; //futere class match here
    private BigDecimal price;
    private LocalDateTime purchaseDate;
}
