package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> getUserByEmail(String email);
}
