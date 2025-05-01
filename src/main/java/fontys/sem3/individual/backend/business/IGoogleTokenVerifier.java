package fontys.sem3.individual.backend.business;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

public interface IGoogleTokenVerifier {
    GoogleIdToken.Payload verify(String idTokenString);
}
