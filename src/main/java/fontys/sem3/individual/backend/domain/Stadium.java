package fontys.sem3.individual.backend.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Stadium {
    private Long id;
    private Long apiId;
    private String name;
    private Long capacity;
    private String image;
}
