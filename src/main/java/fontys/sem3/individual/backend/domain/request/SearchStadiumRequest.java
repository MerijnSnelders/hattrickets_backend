package fontys.sem3.individual.backend.domain.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchStadiumRequest {
    @NotBlank
    String searchQuery;
    @NotNull
    int page;
    @NotNull
    int size;

}
