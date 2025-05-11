package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IAuthService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.AuthRequest;
import fontys.sem3.individual.backend.domain.request.CreateUserRequest;
import fontys.sem3.individual.backend.domain.request.SignupRequest;
import fontys.sem3.individual.backend.domain.request.UpdateUserRequest;
import fontys.sem3.individual.backend.domain.response.AuthResponse;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("api/auth/users")
@AllArgsConstructor
public class UserController {

    private final IUserService userService;
    private final IAuthService authService;

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable(value = "id") final Long id) {
        final Optional<User> userOptional = userService.getUser(id);
        return userOptional.map(user -> ResponseEntity.ok().body(user)).orElseGet(() -> ResponseEntity.notFound().build());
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
        String jwt = authService.login(request);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, getCookie(jwt).toString()).body(new AuthResponse(jwt));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        String jwt = authService.signup(request);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, getCookie(jwt).toString()).body(new AuthResponse(jwt));
    }

    @PostMapping("/googleLogin")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody String body) {
        String jwt = authService.googleLogin(body);
        if(jwt == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, getCookie(jwt).toString()).body(new AuthResponse(jwt));
    }
    @GetMapping("/isLoggedIn")
    public ResponseEntity<Long> isLoggedIn() {
        Long id = authService.isLoggedIn();
        if(id == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().body(id);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, authService.logout())
                .build();
    }


    private ResponseCookie getCookie(String jwt){
        return authService.getCookie(jwt);
    }

}
