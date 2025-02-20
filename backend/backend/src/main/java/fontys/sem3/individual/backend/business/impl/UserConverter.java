package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;

final class UserConverter {
    public UserConverter() {}

    public static User convertUser(UserEntity userEntity) {
       return User.builder()
               .id(userEntity.getId())
               .email(userEntity.getEmail())
               .password(userEntity.getPassword())
               .role(Role.valueOf(userEntity.getRole().toString()))
               .build();
    }
}
