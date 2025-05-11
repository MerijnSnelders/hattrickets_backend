package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.request.AuthRequest;
import fontys.sem3.individual.backend.domain.request.SignupRequest;
import org.springframework.http.ResponseCookie;

public interface IAuthService {
    String login(AuthRequest request);
    String googleLogin(String token);
    String signup(SignupRequest request);
    String logout();
    ResponseCookie getCookie(String jwt);
    Long isLoggedIn();
}
