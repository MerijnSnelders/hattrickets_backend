package fontys.sem3.individual.backend.business.impl;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith( MockitoExtension.class)
class GoogleTokenVerifierImplTest {
    private GoogleIdTokenVerifier mockVerifier;
    private GoogleTokenVerifierImpl googleTokenVerifier;

    @BeforeEach
    void setUp() {
        mockVerifier = mock(GoogleIdTokenVerifier.class);
        googleTokenVerifier = new GoogleTokenVerifierImpl(mockVerifier);
    }

    @Test
    void verify_ShouldReturnPayload_WhenTokenIsValid() throws Exception {
        // Arrange
        String validToken = "validToken";
        GoogleIdToken.Payload mockPayload = new GoogleIdToken.Payload();
        GoogleIdToken mockIdToken = mock(GoogleIdToken.class);
        when(mockVerifier.verify(validToken)).thenReturn(mockIdToken);
        when(mockIdToken.getPayload()).thenReturn(mockPayload);

        // Act
        GoogleIdToken.Payload result = googleTokenVerifier.verify(validToken);

        // Assert
        assertThat(result).isEqualTo(mockPayload);
    }

    @Test
    void verify_ShouldReturnNull_WhenTokenIsInvalid() throws Exception {
        // Arrange
        String invalidToken = "invalidToken";
        when(mockVerifier.verify(invalidToken)).thenReturn(null);

        // Act
        GoogleIdToken.Payload result = googleTokenVerifier.verify(invalidToken);

        // Assert
        assertThat(result).isNull();
    }

    @Test
    void verify_ShouldReturnEmptyPayload_WhenExceptionOccurs() throws Exception {
        // Arrange
        String token = "someToken";
        when(mockVerifier.verify(token)).thenThrow(new RuntimeException("boom"));

        // Act
        GoogleIdToken.Payload result = googleTokenVerifier.verify(token);

        // Assert
        assertThat(result)
                .isNotNull()
                .isInstanceOf(GoogleIdToken.Payload.class);
    }
}