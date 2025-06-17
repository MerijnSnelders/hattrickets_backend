package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.ChangePasswordRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;

import java.util.Optional;

public interface IUserService {
    Optional<User> getUser(Long id);
    CreateUserResponse createUser(CreateUserRequest user);
    void updateUser(Long id, UpdateUserRequest user);
    Optional<User> getUserByEmail(String email);
    boolean changePassword(ChangePasswordRequest request);

}
