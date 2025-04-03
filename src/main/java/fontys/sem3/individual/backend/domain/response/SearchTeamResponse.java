package fontys.sem3.individual.backend.domain.response;

import fontys.sem3.individual.backend.domain.Team;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchTeamResponse {
    List<Team> teams;
}
