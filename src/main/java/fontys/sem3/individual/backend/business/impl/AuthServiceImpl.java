package fontys.sem3.individual.backend.business.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import fontys.sem3.individual.backend.business.IAuthService;
import fontys.sem3.individual.backend.business.IGoogleTokenVerifier;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.AuthRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.SignupRequest;
import fontys.sem3.individual.backend.security.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements IAuthService {
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final IUserService userService;
    private final IGoogleTokenVerifier tokenVerifier;
    private static final String TOKEN = "token";


    @Override
    public String login(AuthRequest request) {
        User user = userService.getUserByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return null;
        }
        return jwtUtil.generateToken(user.getEmail(), user.getRole().toString());
    }

    @Override
    public String googleLogin(String token) {
        GoogleIdToken.Payload payload = tokenVerifier.verify(token);
// look at this cause user has no password maybe able to get it from Google
        if (payload.getEmail() == null) {
            return null;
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

        return jwtUtil.generateToken(user.getEmail(), user.getRole().toString());
    }

    @Override
    public String signup(SignupRequest request) {
        if (userService.getUserByEmail(request.getEmail()).isPresent()) {
            return null;
        }
        String email = request.getEmail();
        String password = new BCryptPasswordEncoder().encode(request.getPassword());

        userService.createUser(CreateUserRequest.builder()
                .email(email)
                .password(password)
                .role(Role.USER)
                .build());

        return this.login(AuthRequest.builder()
                .email(email)
                .password(password)
                .build());
    }

    @Override
    public String logout() {
        ResponseCookie deleteCookie = ResponseCookie.from(TOKEN, "")
                .httpOnly(true)
                .secure(false)
                .path("/")
                .maxAge(0)
                .sameSite("Strict")
                .build();
        return deleteCookie.toString();
    }

    @Override
    public ResponseCookie getCookie(String jwt) {
        return ResponseCookie.from(TOKEN, jwt)
                .httpOnly(true)
                .secure(true) // alleen over HTTPS
                .path("/") // wordt bij elke request meegestuurd
                .maxAge(Duration.ofHours(12))
                .sameSite("Strict") // of "Lax", afhankelijk van je front-backend domeinen
                .build();
    }

    @Override
    public Long isLoggedIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() &&
                !"anonymousUser".equals(authentication.getPrincipal())) {

            Optional<User> currentUser = userService.getUserByEmail(authentication.getName());
            if(currentUser.isPresent()){
                return currentUser.get().getId();
            }
            else {
                return null;
            }

        }
        return null;
    }
}
