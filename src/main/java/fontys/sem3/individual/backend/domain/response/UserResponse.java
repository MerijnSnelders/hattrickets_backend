package fontys.sem3.individual.backend.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import fontys.sem3.individual.backend.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String email;
    private String password;
    private Role role;
}
