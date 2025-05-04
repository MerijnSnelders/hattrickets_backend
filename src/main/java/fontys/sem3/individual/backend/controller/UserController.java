package fontys.sem3.individual.backend.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import fontys.sem3.individual.backend.business.IGoogleTokenVerifier;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.AuthRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.SignupRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.AuthResponse;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/auth/users")
@AllArgsConstructor
public class UserController {

    private final IUserService userService;
    private final IGoogleTokenVerifier tokenVerifier;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private static final String TOKEN = "token";

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable(value = "id") final Long id) {
        final Optional<User> userOptional = userService.getUser(id);
        if (userOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(userOptional.get());
    }
    @PostMapping()
    public ResponseEntity<CreateUserResponse> createUser(@RequestBody @Valid CreateUserRequest userRequest) {
        CreateUserResponse response = userService.createUser(userRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable(value = "id") final Long id,
                                           @RequestBody @Valid UpdateUserRequest userRequest) {
        userService.updateUser(id, userRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        User user = userService.getUserByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String jwt = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, getCookie(jwt).toString()).body(new AuthResponse(jwt));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> register(@RequestBody SignupRequest request) {
        if (userService.getUserByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }

        String email = request.getEmail();
        String password = new BCryptPasswordEncoder().encode(request.getPassword());

        userService.createUser(CreateUserRequest.builder()
                .email(email)
                .password(password)
                .role(Role.USER)
                .build());
        return login(AuthRequest.builder()
                .email(email)
                .password(password)
                .build());
    }

    @PostMapping("/googleLogin")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody Map<String, String> body) {
        String token = body.get(TOKEN);
        GoogleIdToken.Payload payload = tokenVerifier.verify(token);

        if (payload.getEmail() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = payload.getEmail();
        User user = userService.getUserByEmail(email).orElseGet(() -> {
            // Auto-register new user
            userService.createUser(CreateUserRequest.builder()
                    .email(email)
                    .role(Role.USER)
                    .build());
            return userService.getUserByEmail(email).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        });

        String jwt = jwtUtil.generateToken(user.getEmail(), user.getRole().toString());
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, getCookie(jwt).toString()).body(new AuthResponse(jwt));
    }
    @GetMapping("/isLoggedIn")
    public ResponseEntity<Long> isLoggedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
                !"anonymousUser".equals(authentication.getPrincipal())) {

            Optional<User> currentUser = userService.getUserByEmail(authentication.getName());
            if(currentUser.isPresent()){
                Long id = currentUser.get().getId();
                return ResponseEntity.ok().body(id);
            }
            else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        ResponseCookie deleteCookie = ResponseCookie.from(TOKEN, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }


    private ResponseCookie getCookie(String jwt){
        return ResponseCookie.from(TOKEN, jwt)
                .httpOnly(true)
                .secure(false) // alleen over HTTPS
                .path("/") // wordt bij elke request meegestuurd
                .maxAge(Duration.ofHours(12))
                .sameSite("Strict") // of "Lax", afhankelijk van je front-backend domeinen
                .build();
    }

}
