package fontys.sem3.individual.backend.domain.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuyTicketRequest {
    @NotNull
    @Positive
    private Long userId;
    @NotNull
    @Positive
    private Long matchId;
    @NotNull
    @Positive
    private BigDecimal price;
    @NotNull
    private String row;
    @NotNull
    private int seatIndex;
}
