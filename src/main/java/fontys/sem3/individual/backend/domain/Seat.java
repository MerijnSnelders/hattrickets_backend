package fontys.sem3.individual.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Seat {
    private Long id;
    private Match match;
    private String row;
    private int seatIndex;
    private boolean isReserved;
    private Ticket ticket;
}
