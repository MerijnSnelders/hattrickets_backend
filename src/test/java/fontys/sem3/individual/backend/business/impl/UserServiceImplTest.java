package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.persistence.IUserRepository;
import fontys.sem3.individual.backend.persistence.entity.RoleEntity;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import fontys.sem3.individual.backend.persistence.impl.FakeUserRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceImplTest {


    private IUserService userService;
    private IUserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = new FakeUserRepositoryImpl();
        userService = new UserServiceImpl(userRepository);

        // Add a test user to the fake repository
        UserEntity testUser = UserEntity.builder()
                .email("test@example.com")
                .password("securePassword")
                .role(RoleEntity.USER)
                .build();

        userRepository.save(testUser);
    }

    @Test
    void getUser_WhenUserExists_ReturnsUser() {
        // Act
        Optional<User> result = userService.getUser(1L);

        // Assert
        assertTrue(result.isPresent(), "User should be found");
        assertEquals(1L, result.get().getId());
        assertEquals("test@example.com", result.get().getEmail());
        assertEquals(Role.USER, result.get().getRole());
    }

    @Test
    void getUser_WhenUserDoesNotExist_ReturnsEmpty() {
        // Act
        Optional<User> result = userService.getUser(99L);

        // Assert
        assertFalse(result.isPresent(), "User should not be found");
    }

    @Test
    void createUser_ShouldReturnCreatedUser() {
        // Arrange
        CreateUserRequest request = CreateUserRequest.builder()
                .email("newuser@example.com")
                .password("securePass123")
                .role(Role.USER)
                .build();

        // Act
        CreateUserResponse response = userService.createUser(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isNotNull();

        Optional<UserEntity> savedUser = userRepository.findById(response.getId());
        assertThat(savedUser).isPresent();
        assertThat(savedUser.get().getEmail()).isEqualTo("newuser@example.com");
        assertThat(savedUser.get().getPassword()).isEqualTo("securePass123");
        assertThat(savedUser.get().getRole()).isEqualTo(RoleEntity.USER);
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateUser() {
        // Arrange
        UserEntity existingUser = UserEntity.builder()
                .email("old@example.com")
                .password("oldPassword")
                .role(RoleEntity.USER)
                .build();
        userRepository.save(existingUser);

        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .email("updated@example.com")
                .role(Role.ADMIN)
                .build();

        // Act
        userService.updateUser(existingUser.getId(), updateRequest);

        // Assert
        Optional<UserEntity> updatedUser = userRepository.findById(existingUser.getId());
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getEmail()).isEqualTo("updated@example.com");
        assertThat(updatedUser.get().getRole()).isEqualTo(RoleEntity.ADMIN);
        assertThat(updatedUser.get().getPassword()).isEqualTo("oldPassword"); // Ensure password isn't changed
    }

    @Test
    void updateUser_WhenUserDoesNotExist_ShouldThrowNotFound() {
        // Act & Assert
        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .email("new@example.com")
                .role(Role.USER)
                .build();

        assertThrows(ResponseStatusException.class, () ->
                        userService.updateUser(99L, updateRequest),
                "Should throw ResponseStatusException when user is not found"
        );
    }

    @Test
    void updateUser_WhenInvalidRole_ShouldThrowBadRequest() {
        // Arrange
        UserEntity existingUser = UserEntity.builder()
                .email("test@example.com")
                .password("testPass")
                .role(RoleEntity.USER)
                .build();
        userRepository.save(existingUser);

        UpdateUserRequest invalidRoleRequest = UpdateUserRequest.builder()
                .role(null) // Invalid role
                .build();

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                        userService.updateUser(existingUser.getId(), invalidRoleRequest),
                "Should throw ResponseStatusException for invalid role"
        );
    }
    @Test
    void updateUser_WhenInvalidEmail_ShouldThrowBadRequest() {
        // Arrange
        UserEntity existingUser = UserEntity.builder()
                .email("test@example.com")
                .password("testPass")
                .role(RoleEntity.USER)
                .build();
        userRepository.save(existingUser);

        UpdateUserRequest invalidRoleRequest = UpdateUserRequest.builder()
                .email(null) // Invalid role
                .build();

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                        userService.updateUser(existingUser.getId(), invalidRoleRequest),
                "Should throw ResponseStatusException for invalid role"
        );
    }
}