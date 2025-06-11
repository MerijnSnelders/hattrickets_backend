package fontys.sem3.individual.backend.domain.response;

import fontys.sem3.individual.backend.domain.Seat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSeatsResponse {
    private Seat seat;
    private boolean isSelected;
    private Long selectingUserId;
}
