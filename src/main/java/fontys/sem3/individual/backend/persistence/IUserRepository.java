package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.UserEntity;

import java.util.Optional;

public interface IUserRepository {

    Optional<UserEntity> findById(Long userId);
    UserEntity save(UserEntity user);
    void updateUser(UserEntity user);
}
