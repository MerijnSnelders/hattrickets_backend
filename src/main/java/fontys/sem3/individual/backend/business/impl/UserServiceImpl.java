package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.ChangePasswordRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.persistence.IUserRepository;
import fontys.sem3.individual.backend.persistence.entity.RoleEntity;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
@AllArgsConstructor
public class UserServiceImpl implements IUserService {

    private IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Optional<User> getUser(Long id) {
        return userRepository.findById(id).map(UserConverter::convertUser);
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest userRequest) {
        UserEntity userEntity = UserEntity.builder()
                .email(userRequest.getEmail())
                .password(userRequest.getPassword())
                .role(RoleEntity.valueOf(userRequest.getRole().toString()))
                .build();
        UserEntity savedUser = userRepository.save(userEntity);
        return CreateUserResponse.builder()
                .id(savedUser.getId())
                .build();
    }

    @Override
    public void updateUser(Long id, UpdateUserRequest request) {
        UserEntity user = userRepository.findById(id).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")) ;
        if (request.getEmail() != null && !request.getEmail().isBlank()) {

            user.setEmail(request.getEmail());
        }
        if (request.getRole() != null) {
            user.setRole(RoleEntity.valueOf(request.getRole().toString()));
        }
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        return UserConverter.convertOptionalUser(userRepository.getUserByEmail(email));
    }
    @Override
    public boolean changePassword(ChangePasswordRequest request) {
        Optional<UserEntity> userOpt = userRepository.getUserByEmail(request.getEmail());
        if (userOpt.isPresent()) {
            UserEntity user = userOpt.get();
            if (passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                user.setPassword(passwordEncoder.encode(request.getNewPassword()));
                userRepository.save(user);
                return true;
            }
        }
        return false;
    }
}
