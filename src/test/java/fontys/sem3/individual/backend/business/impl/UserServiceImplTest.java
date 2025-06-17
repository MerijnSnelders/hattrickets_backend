package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.ChangePasswordRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.persistence.IUserRepository;
import fontys.sem3.individual.backend.persistence.entity.RoleEntity;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private IUserRepository userRepository;
    @InjectMocks
    private UserServiceImpl userService;
    @Mock
    private PasswordEncoder passwordEncoder;


    @BeforeEach
    void setUp() {
        reset(userRepository);
    }

    @Test
    void getUser_WhenUserExists_ReturnsUser() {
        // Arrange
        UserEntity mockUser = UserEntity.builder()
                .id(1L)
                .email("test@example.com")
                .password("securePassword")
                .role(RoleEntity.USER)
                .build();



        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        // Act
        Optional<User> result = userService.getUser(1L);

        // Assert
        assertTrue(result.isPresent(), "User should be found");
        assertEquals(1L, result.get().getId());
        assertEquals("test@example.com", result.get().getEmail());
        assertEquals(Role.USER, result.get().getRole());

        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUser_WhenUserDoesNotExist_ReturnsEmpty() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<User> result = userService.getUser(99L);

        // Assert
        assertFalse(result.isPresent(), "User should not be found");
        verify(userRepository, times(1)).findById(99L);
    }

    @Test
    void createUser_ShouldReturnCreatedUser() {
        // Arrange
        CreateUserRequest request = CreateUserRequest.builder()
                .email("newuser@example.com")
                .password("securePass123")
                .role(Role.USER)
                .build();
        UserEntity mockUser = UserEntity.builder()
                .id(1L)
                .email("newuser@example.com")
                .password("securePass123")
                .role(RoleEntity.USER)
                .build();

        when(userRepository.save(any(UserEntity.class))).thenReturn(mockUser);
        // Act
        CreateUserResponse response = userService.createUser(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void updateUser_WhenUserExists_ShouldUpdateUser() {
        // Arrange
        UserEntity existingUser = UserEntity.builder()
                .id(1L)
                .email("old@example.com")
                .password("oldPassword")
                .role(RoleEntity.USER)
                .build();

        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .email("updated@example.com")
                .role(Role.ADMIN)
                .build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
        // Act
        userService.updateUser(1L, updateRequest);

        // Assert

        Optional<UserEntity> updatedUser = userRepository.findById(1L);
        assertThat(updatedUser).isPresent();
        assertThat(updatedUser.get().getEmail()).isEqualTo("updated@example.com");
        assertThat(updatedUser.get().getRole()).isEqualTo(RoleEntity.ADMIN);
        assertThat(updatedUser.get().getPassword()).isEqualTo("oldPassword"); // Ensure password isn't changed
        verify(userRepository, times(2)).findById(1L);
    }

    @Test
    void updateUser_WhenUserDoesNotExist_ShouldThrowNotFound() {
        // Arrange
        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
                .email("new@example.com")
                .role(Role.USER)
                .build();
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                        userService.updateUser(99L, updateRequest),
                "Should throw ResponseStatusException when user is not found"
        );
        verify(userRepository, times(1)).findById(99L);
        verify(userRepository, never()).save(any());
    }
    @Test
    void getUserByEmail_ShouldReturnUser_WhenUserExist(){
        // Arrange
        UserEntity mockUser = UserEntity.builder()
                .id(1L)
                .email("test@example.com")
                .password("securePassword")
                .role(RoleEntity.USER)
                .build();
        when(userRepository.getUserByEmail("test@example.com")).thenReturn(Optional.of(mockUser));

        // Act
        Optional<User> user = userService.getUserByEmail("test@example.com");

        // Assert
        verify(userRepository, times(1)).getUserByEmail("test@example.com");
        assertTrue(user.isPresent());
        assertEquals(1L, user.get().getId());
        assertEquals("test@example.com", user.get().getEmail());
    }
    @Test
    void getUserByEmail_ShouldReturnEmpty_WhenUserDoesntExist(){

        when(userRepository.getUserByEmail("test@example.com")).thenReturn(Optional.empty());

        // Act
        Optional<User> user = userService.getUserByEmail("test@example.com");

        // Assert
        verify(userRepository, times(1)).getUserByEmail("test@example.com");
        assertFalse(user.isPresent());
    }
    @Test
    void changePassword_ShouldSucceed_WhenEmailAndOldPasswordAreCorrect() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest(
                "test@mail.com", "oldPassword", "newPassword"
        );

        UserEntity user = UserEntity.builder()
                .id(1L)
                .email("test@mail.com")
                .password("hashedOldPassword")
                .build();

        when(userRepository.getUserByEmail("test@mail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "hashedOldPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("hashedNewPassword");

        // Act
        boolean result = userService.changePassword(request);

        // Assert
        assertTrue(result);
        verify(userRepository).save(user);
        assertEquals("hashedNewPassword", user.getPassword());
    }
    @Test
    void changePassword_ShouldFail_WhenUserNotFound() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest(
                "notfound@mail.com", "irrelevant", "newPassword"
        );

        when(userRepository.getUserByEmail("notfound@mail.com")).thenReturn(Optional.empty());

        // Act
        boolean result = userService.changePassword(request);

        // Assert
        assertFalse(result);
        verify(userRepository, never()).save(any());
    }
    @Test
    void changePassword_ShouldFail_WhenOldPasswordDoesNotMatch() {
        // Arrange
        ChangePasswordRequest request = new ChangePasswordRequest(
                "test@mail.com", "wrongOldPassword", "newPassword"
        );

        UserEntity user = UserEntity.builder()
                .id(1L)
                .email("test@mail.com")
                .password("hashedOldPassword")
                .build();

        when(userRepository.getUserByEmail("test@mail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOldPassword", "hashedOldPassword")).thenReturn(false);

        // Act
        boolean result = userService.changePassword(request);

        // Assert
        assertFalse(result);
        verify(userRepository, never()).save(any());
    }


}