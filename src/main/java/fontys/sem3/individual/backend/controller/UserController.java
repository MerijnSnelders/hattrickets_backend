package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.IAuthService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.*;
import fontys.sem3.individual.backend.domain.response.AuthResponse;
import fontys.sem3.individual.backend.domain.response.CreateUserResponse;
import fontys.sem3.individual.backend.domain.response.UserResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping(value = "api/auth/users", produces = MediaType.APPLICATION_JSON_VALUE)
@AllArgsConstructor
public class UserController {

    private final IUserService userService;
    private final IAuthService authService;

    @GetMapping(value ="/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> getUser(@PathVariable(value = "id") final Long id) {
        Optional<User> user = userService.getUser(id);
        if (user.isPresent()) {
            UserResponse userResponse = UserResponse.builder()
                    .id(user.get().getId())
                    .email(user.get().getEmail())
                    .password(user.get().getPassword())
                    .role(user.get().getRole())
                    .build();
            return ResponseEntity.ok(userResponse);
        }
        else
            return ResponseEntity.notFound().build();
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
        return ResponseEntity.ok(new AuthResponse(jwt));
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> signup(@RequestBody SignupRequest request) {
        String jwt = authService.signup(request);
        if (jwt == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(new AuthResponse(jwt));
    }

    @PostMapping("/googleLogin")
    public ResponseEntity<AuthResponse> googleLogin(@RequestBody GoogleLoginRequest request) {
        String jwt = authService.googleLogin(request.getToken());
        if(jwt == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(new AuthResponse(jwt));
    }
    @GetMapping("/isLoggedIn")
    public ResponseEntity<Long> isLoggedIn() {
        Long id = authService.isLoggedIn();
        if(id == null){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok().body(id);
    }
    @PutMapping("/changePassword")
    public ResponseEntity<String> changePassword(@RequestBody ChangePasswordRequest request) {
        boolean success = userService.changePassword(request);
        if (success) {
            return ResponseEntity.ok("Password changed successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Old password is incorrect.");
        }
    }
}
