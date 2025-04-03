package fontys.sem3.individual.backend.domain.response;

import fontys.sem3.individual.backend.domain.Stadium;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchStadiumResponse {
    List<Stadium> stadiums;
}
