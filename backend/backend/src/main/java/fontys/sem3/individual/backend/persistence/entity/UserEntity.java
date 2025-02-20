package fontys.sem3.individual.backend.persistence.entity;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    private Long id;
    private String email;
    private String password;
    private RoleEntity role;
}
