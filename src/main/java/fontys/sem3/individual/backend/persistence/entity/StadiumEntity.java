package fontys.sem3.individual.backend.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StadiumEntity {
    private Long id;
    private String name;
    private Long capacity;
    private String image;
}
