package fontys.sem3.individual.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatSelectionMessage {
    private Long matchId;
    private String row;
    private int seatIndex;
    private String status;
    private Long userId;
    private LocalDateTime selectedUntil;
}
