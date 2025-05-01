package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import lombok.NoArgsConstructor;

import java.util.Optional;


@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
final class UserConverter {

    public static User convertUser(UserEntity userEntity) {
       return User.builder()
               .id(userEntity.getId())
               .email(userEntity.getEmail())
               .password(userEntity.getPassword())
               .role(Role.valueOf(userEntity.getRole().toString()))
               .build();
    }
    public static Optional<User> convertOptionalUser(Optional<UserEntity> userEntity) {
        return userEntity.map(UserConverter::convertUser);
    }
}
