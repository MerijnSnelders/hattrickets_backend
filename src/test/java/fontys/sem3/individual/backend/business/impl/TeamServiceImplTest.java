package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import fontys.sem3.individual.backend.domain.response.TeamResponse;
import fontys.sem3.individual.backend.persistence.ITeamRepository;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceImplTest {

    @Mock
    private ITeamRepository teamRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private TeamServiceImpl teamService;

    @BeforeEach
    void setup() {
        // Set fake API key via reflection
        ReflectionTestUtils.setField(teamService, "apiKey", "FAKE_API_KEY");
    }

    @Test
    void getTeamById_ShouldReturnTeam() {
        // Arrange
        TeamEntity entity = TeamEntity.builder().id(1L).apiId(100L).name("PSV").logo("logo-url").build();
        when(teamRepository.findById(1L)).thenReturn(Optional.of(entity));

        // Act
        TeamResponse response = teamService.getTeamById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("PSV", response.getName());
    }
    @Test
    void getTeamById_TeamNotFound_ShouldReturnNull() {
        // Arrange
        when(teamRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        TeamResponse response = teamService.getTeamById(1L);

        // Assert
        assertNull(response);
    }

    @Test
    void getTeamByApiId_ShouldReturnTeam() {
        // Arrange
        TeamEntity entity = TeamEntity.builder().id(1L).apiId(123L).name("Ajax").logo("logo.png").build();
        when(teamRepository.getTeamByApiId(123L)).thenReturn(Optional.of(entity));

        // Act
        TeamResponse response = teamService.getTeamByApiId(123L);

        // Assert
        assertNotNull(response);
        assertEquals(123L, response.getApiId());
    }
    @Test
    void getTeamByApiId_TeamNotFound_ReturnsNull() {
        // Arrange
        when(teamRepository.getTeamByApiId(999L)).thenReturn(Optional.empty());

        // Act
        TeamResponse result = teamService.getTeamByApiId(999L);

        // Assert
        assertNull(result);
    }

    @Test
    void saveTeam_ShouldSaveTeam() {
        // Arrange
        TeamEntity team = TeamEntity.builder().id(1L).name("TestTeam").build();

        // Act
        teamService.saveTeam(team);

        // Assert
        verify(teamRepository).save(team);
    }

    @Test
    void searchTeams_ShouldReturnTeams() {
        // Arrange
        String json = """
            {
              "response": [
                {"team": {"id": 1, "name": "PSV", "logo": "logo1"}}
              ]
            }
        """;

        ResponseEntity<String> responseEntity = new ResponseEntity<>(json, HttpStatus.OK);
        when(restTemplate.exchange(
                anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class))
        ).thenReturn(responseEntity);

        // Act
        SearchTeamResponse response = teamService.searchTeams("psv", 0, 1);

        // Assert
        assertEquals(1, response.getTeams().size());
        assertEquals("PSV", response.getTeams().get(0).getName());
    }
    @Test
    void searchTeams_SearchTooShort_ThrowsException() {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> teamService.searchTeams("ab", 0, 2));

        // Assert
        assertEquals("Search term must be at least 3 characters long.", exception.getMessage());
    }
    @Test
    void searchTeams_InvalidJson_ThrowsException() {
        // Arrange
        String invalidJson = "{ invalid ";

        ResponseEntity<String> responseEntity = new ResponseEntity<>(invalidJson, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(String.class)))
                .thenReturn(responseEntity);

        // Act
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> teamService.searchTeams("psv", 0, 2));

        // Assert
        assertTrue(ex.getMessage().contains("500 INTERNAL_SERVER_ERROR"));
    }
}