package fontys.sem3.individual.backend.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StadiumResponse {
    private Long id;
    private Long apiId;
    private String name;
    private Long capacity;
    private String image;
}
