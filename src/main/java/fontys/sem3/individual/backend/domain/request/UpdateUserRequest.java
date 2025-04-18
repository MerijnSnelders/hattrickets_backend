package fontys.sem3.individual.backend.domain.request;

import fontys.sem3.individual.backend.domain.Role;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    @Email
    private String email;
    private Role role;
}
