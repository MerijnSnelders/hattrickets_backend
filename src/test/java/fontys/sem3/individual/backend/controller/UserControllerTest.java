package fontys.sem3.individual.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.business.IAuthService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.*;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.security.JwtRequestFilter;
import fontys.sem3.individual.backend.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Optional;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IUserService userService;

    @MockBean
    private IAuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
    private JwtRequestFilter jwtRequestFilter;


    @Test
    @WithMockUser
    void getUser_shouldReturn200WhenUserExists() throws Exception {
        User mockResponse = User.builder()
                .id(1L)
                .email("test@test.com")
                .password("pass")
                .role(Role.USER)
                .build();

        when(userService.getUser(anyLong())).thenReturn(Optional.of(mockResponse));

        mockMvc.perform(get("/api/auth/users/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("test@test.com"));
        verify(userService).getUser(1L);
    }

    @Test
    @WithMockUser
    void getUser_shouldReturn404WhenUserDoesNotExist() throws Exception {
        // Arrange
        Long userId = 99L;
        when(userService.getUser(userId)).thenReturn(Optional.empty());

        String fakeJwt = "token";
        // Act & Assert
        mockMvc.perform(get("/api/auth/users/{id}", userId).header("Authorization", fakeJwt))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void createUser_shouldReturn201WithResponse() throws Exception {
        // Arrange
        CreateUserRequest request = new CreateUserRequest("test@example.com", "password", Role.USER);
        CreateUserResponse response = new CreateUserResponse(1L);
        when(userService.createUser(request)).thenReturn(response);
        String fakeJwt = "token";
        // Act & Assert
        mockMvc.perform(post("/api/auth/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)).header("Authorization", fakeJwt))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    @WithMockUser
    void login_shouldReturn200WithJwtWhenSuccessful() throws Exception {
        // Arrange
        AuthRequest request = new AuthRequest("test@example.com", "password");
        String jwt = "token";
        when(authService.login(request)).thenReturn(jwt);

        // Act & Assert
        mockMvc.perform(post("/api/auth/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(jwt));
    }

    @Test
    @WithMockUser
    void login_shouldReturn401WhenCredentialsInvalid() throws Exception {
        // Arrange
        AuthRequest request = new AuthRequest("wrong@example.com", "wrong");
        when(authService.login(request)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(post("/api/auth/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }
}