package fontys.sem3.individual.backend.business.impl;


import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import fontys.sem3.individual.backend.business.IGoogleTokenVerifier;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.request.AuthRequest;
import fontys.sem3.individual.backend.domain.request.SignupRequest;
import fontys.sem3.individual.backend.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private IUserService userService;

    @Mock
    private IGoogleTokenVerifier googleTokenVerifier;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void login_ShouldReturnToken_WhenCorrectPasswordAndUserExists() {
        // Arrange
        AuthRequest request = new AuthRequest("test@example.com", "password");
        User user = new User(1L, "test@example.com", "encodedPassword", Role.USER);

        when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encodedPassword")).thenReturn(true);
        when(jwtUtil.generateToken(1L,"test@example.com", "USER")).thenReturn("jwt-token");

        // Act
        String result = authService.login(request);

        // Assert
        assertEquals("jwt-token", result);
    }

    @Test
    void login_ShouldReturnNull_WhenWrongPassword() {
        // Arrange
        AuthRequest request = new AuthRequest("test@example.com", "wrongPassword");
        User user = new User(1L, "test@example.com", "encodedPassword", Role.USER);

        when(userService.getUserByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        // Act
        String result = authService.login(request);

        // Assert
        assertNull(result);
    }

    @Test
    void login_ShouldThrowUsernameNotFoundException_WhenUserNotFound() {
        // Arrange
        AuthRequest request = new AuthRequest("notfound@example.com", "password");

        when(userService.getUserByEmail("notfound@example.com")).thenReturn(Optional.empty());

        // Act & Arrange
        assertThrows(UsernameNotFoundException.class, () -> authService.login(request));
    }

    @Test
    void googleLogin_ShouldReturnToken_WhenUserExists() {
        // Arrange
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setEmail("google@example.com");

        User user = new User(1L, "google@example.com", null, Role.USER);

        when(googleTokenVerifier.verify("valid-token")).thenReturn(payload);
        when(userService.getUserByEmail("google@example.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(1L,"google@example.com", "USER")).thenReturn("jwt-token");

        // Act
        String result = authService.googleLogin("valid-token");

        // Assert
        assertEquals("jwt-token", result);
    }

    @Test
    void googleLogin_ShouldCreateUserAndReturnToke_WhenUserDoesNotExist() {
        // Arrange
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
        payload.setEmail("newuser@example.com");

        when(googleTokenVerifier.verify("valid-token")).thenReturn(payload);
        when(userService.getUserByEmail("newuser@example.com")).thenReturn(Optional.empty())
                .thenReturn(Optional.of(new User(1L, "newuser@example.com", null, Role.USER)));
        when(jwtUtil.generateToken(1L,"newuser@example.com", "USER")).thenReturn("jwt-token");

        // Act
        String result = authService.googleLogin("valid-token");

        // Assert
        verify(userService, times(1)).createUser(any());
        assertEquals("jwt-token", result);
    }

    @Test
    void googleLogin_ShouldReturnNull_WhenEmailIsNull() {
        // Arrange
        GoogleIdToken.Payload payload = new GoogleIdToken.Payload();

        when(googleTokenVerifier.verify("invalid")).thenReturn(payload);

        // Act
        String result = authService.googleLogin("invalid");

        // Assert
        assertNull(result);
    }
    @Test
    void signup_ShouldCreateUserAndReturnToken_WhenUserDoesNotExist() {
        // Arrange
        SignupRequest request = new SignupRequest("signup@example.com", "password", Role.USER);
        User user = new User(1L, "signup@example.com", "encodedPassword", Role.USER);

        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(true);
        when(userService.getUserByEmail("signup@example.com")).thenReturn(Optional.empty()).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(1L, "signup@example.com", "USER")).thenReturn("jwt-token");

        // Act
        String token = authService.signup(request);

        // Assert
        verify(userService, times(1)).createUser(any());
        assertEquals("jwt-token", token);
    }

    @Test
    void signup_ShouldReturnNull_WhenUserExists() {
        // Arrange
        SignupRequest request = new SignupRequest("existing@example.com", "pass", Role.USER);

        when(userService.getUserByEmail("existing@example.com")).thenReturn(Optional.of(new User()));

        // Axt
        String token = authService.signup(request);

        // Assert
        assertNull(token);
    }
    @Test
    void logout_ShouldReturnCookieWithEmptyToken_WhenUserIsLoggedOut() {
        // Act
        String cookie = authService.logout();

        // Assert
        assertTrue(cookie.contains("Max-Age=0"));
        assertTrue(cookie.contains("token="));
    }
    @Test
    void getCookie_ShouldReturnCookieWithToken_WhenThereIsAToken() {
        // Arrange
        String jwt = "jwt-token";

        // Act
        ResponseCookie cookie = authService.getCookie(jwt);

        // Asset
        assertEquals("token", cookie.getName());
        assertEquals(jwt, cookie.getValue());
    }
    @Test
    void isLoggedIn_ShouldReturnId_WhenUserIsLoggedIn() {
        // Arrange
        User user = new User(42L, "auth@example.com", null, Role.USER);
        Authentication auth = mock(Authentication.class);

        SecurityContextHolder.getContext().setAuthentication(auth);

        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("auth@example.com");
        when(auth.getName()).thenReturn("auth@example.com");
        when(userService.getUserByEmail("auth@example.com")).thenReturn(Optional.of(user));

        // Act
        Long id = authService.isLoggedIn();

        // Assert
        assertEquals(42L, id);
    }

    @Test
    void isLoggedIn_ShouldReturnNull_WhenUserIsNotLoggedIn() {
        // Arrange
        Authentication auth = mock(Authentication.class);

        SecurityContextHolder.getContext().setAuthentication(auth);

        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("anonymousUser");

        // Act
        Long id = authService.isLoggedIn();

        // Assert
        assertNull(id);
    }
    @Test
    void isLoggedIn_ShouldReturnNull_WhenUserIsNotPresent(){
        // Arrange
        Authentication auth = mock(Authentication.class);

        SecurityContextHolder.getContext().setAuthentication(auth);

        when(auth.isAuthenticated()).thenReturn(true);
        when(auth.getPrincipal()).thenReturn("auth@example.com");
        when(auth.getName()).thenReturn("auth@example.com");
        when(userService.getUserByEmail("auth@example.com")).thenReturn(Optional.empty());

        // Act
        Long id = authService.isLoggedIn();

        // Assert
        assertNull(id);
    }
}