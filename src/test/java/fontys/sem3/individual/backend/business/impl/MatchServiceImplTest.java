package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.ISeatService;
import fontys.sem3.individual.backend.business.IStadiumService;
import fontys.sem3.individual.backend.business.ITeamService;
import fontys.sem3.individual.backend.domain.response.MatchResponse;
import fontys.sem3.individual.backend.domain.response.StadiumResponse;
import fontys.sem3.individual.backend.domain.response.TeamResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.ITeamRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MatchServiceImplTest {
    @Mock
    private IMatchRepository matchRepository;
    @Mock
    private ITeamService teamService;
    @Mock
    private ITeamRepository teamRepository;
    @Mock
    private IStadiumService stadiumService;
    @Mock
    private RestTemplate restTemplate;
    @Mock
    ISeatService seatService;

    @InjectMocks
    private MatchServiceImpl matchService;

    @Test
    void getMatchById_ShouldReturnMatchResponse_WhenMatchExists() {
        // Arrange
        MatchEntity mockMatch = MatchEntity.builder()
                .id(1L)
                .apiId(101L)
                .homeTeam(new TeamEntity(1L, 201L, "Home", "logo1"))
                .awayTeam(new TeamEntity(2L, 202L, "Away", "logo2"))
                .stadium(new StadiumEntity(1L, 301L, "Stadium", 50000L, "img"))
                .soldTickets(100L)
                .date(LocalDateTime.now())
                .build();

        when(matchRepository.findById(1L)).thenReturn(Optional.of(mockMatch));

        // Act
        MatchResponse result = matchService.getMatchById(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getApiId()).isEqualTo(101L);
        assertThat(result.getHomeTeam().getName()).isEqualTo("Home");
    }
    @Test
    void getMatchById_ShouldThrowException_WhenMatchNotFound() {
        // Arrange
        when(matchRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            matchService.getMatchById(99L);
        });

        // Assert
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exception.getReason()).isEqualTo("Match not found");
    }
    @Test
    void getMatchByApiId_ShouldReturnMatchResponse_WhenMatchExist(){
        // Arrange
        MatchEntity mockMatch = MatchEntity.builder()
                .id(1L)
                .apiId(101L)
                .homeTeam(new TeamEntity(1L, 201L, "Home", "logo1"))
                .awayTeam(new TeamEntity(2L, 202L, "Away", "logo2"))
                .stadium(new StadiumEntity(1L, 301L, "Stadium", 50000L, "img"))
                .soldTickets(100L)
                .date(LocalDateTime.now())
                .build();

        when(matchRepository.getMatchByApiId(1L)).thenReturn(Optional.of(mockMatch));

        // Act
        MatchResponse result = matchService.getMatchByApiId(1L);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getApiId()).isEqualTo(101L);
        assertThat(result.getHomeTeam().getName()).isEqualTo("Home");
    }

    @Test
    void getMatchByApiId_ShouldThrowException_WhenMatchNotFound() {
        // Arrange
        when(matchRepository.getMatchByApiId(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            matchService.getMatchByApiId(99L);
        });

        // Assert
        assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(exception.getReason()).isEqualTo("Match not found");
    }

    @Test
    void getUpcomingMatches_ShouldReturnLimitedMatches_WhenApiResponseIsValid() throws Exception {
        // Arrange
        String apiResponse = """
    {
      "response": [
        {
          "fixture": {
            "id": 555,
            "date": "2025-06-01T20:00:00+00:00",
            "venue": {
              "id": 301,
              "name": "Stadium"
            }
          },
          "teams": {
            "home": { "id": 201, "name": "Team A", "logo": "logoA" },
            "away": { "id": 202, "name": "Team B", "logo": "logoB" }
          }
        }
      ]
    }
    """;

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        TeamResponse savedTeamA = new TeamResponse(1L, 201L, "Team A", "logoA");
        TeamResponse savedTeamB = new TeamResponse(2L, 202L, "Team B", "logoB");

        // Simulate first call returns null (team doesn't exist), second call returns saved team
        when(teamService.getTeamByApiId(201L))
                .thenReturn(null)
                .thenReturn(savedTeamA);

        when(teamService.getTeamByApiId(202L))
                .thenReturn(null)
                .thenReturn(savedTeamB);

        when(stadiumService.getStadiumByApiId(301L))
                .thenReturn(null)
                .thenReturn(new StadiumResponse(1L, 301L, "Stadium", 0L, ""));

        doNothing().when(seatService).generateSeatsForMatch(any(MatchEntity.class));

        MatchEntity mockMatch = MatchEntity.builder()
                .id(1L)
                .apiId(555L)
                .homeTeam(new TeamEntity(1L, 201L, "Team A", "logoA"))
                .awayTeam(new TeamEntity(2L, 202L, "Team B", "logoB"))
                .stadium(new StadiumEntity(1L, 301L, "Stadium", 0L, ""))
                .soldTickets(0L)
                .date(LocalDateTime.of(2025, 6, 1, 20, 0))
                .build();

        when(matchRepository.getMatchByApiId(555L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(mockMatch));;

        // Act
        List<MatchResponse> matches = matchService.getUpcomingMatches(1, 2025, 1);

        // Assert
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).getApiId()).isEqualTo(555L);
    }

    @Test
    void getUpcomingMatches_ShouldThrowException_WhenJsonIsInvalid() {
        // Arrange
        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(),
                eq(String.class)
        )).thenReturn(new ResponseEntity<>("invalid_json", HttpStatus.OK));

        // Act & Assert
        assertThrows(ResponseStatusException.class, () ->
                matchService.getUpcomingMatches(1, 2025, 1));
    }
    @Test
    void getUpcomingMatches_ShouldReturnLimitedMatches_WhenApiResponseIsValidAndTeamsAndStadiumsAreInRepository() throws Exception {
        // Arrange
        String apiResponse = """
    {
      "response": [
        {
          "fixture": {
            "id": 555,
            "date": "2025-06-01T20:00:00+00:00",
            "venue": {
              "id": 301,
              "name": "Stadium"
            }
          },
          "teams": {
            "home": { "id": 201, "name": "Team A", "logo": "logoA" },
            "away": { "id": 202, "name": "Team B", "logo": "logoB" }
          }
        }
      ]
    }
    """;

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        TeamResponse savedTeamA = new TeamResponse(1L, 201L, "Team A", "logoA");
        TeamResponse savedTeamB = new TeamResponse(2L, 202L, "Team B", "logoB");

        when(teamService.getTeamByApiId(201L)).thenReturn(savedTeamA);
        when(teamService.getTeamByApiId(202L)).thenReturn(savedTeamB);

        when(stadiumService.getStadiumByApiId(301L))
                .thenReturn(new StadiumResponse(1L, 301L, "Stadium", 0L, ""));

        doNothing().when(seatService).generateSeatsForMatch(any(MatchEntity.class));

        MatchEntity mockMatch = MatchEntity.builder()
                .id(1L)
                .apiId(555L)
                .homeTeam(new TeamEntity(1L, 201L, "Team A", "logoA"))
                .awayTeam(new TeamEntity(2L, 202L, "Team B", "logoB"))
                .stadium(new StadiumEntity(1L, 301L, "Stadium", 0L, ""))
                .soldTickets(0L)
                .date(LocalDateTime.of(2025, 6, 1, 20, 0))
                .build();

        when(matchRepository.getMatchByApiId(555L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(mockMatch));

        // Act
        List<MatchResponse> matches = matchService.getUpcomingMatches(1, 2025, 1);

        // Assert
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).getApiId()).isEqualTo(555L);
    }


    @Test
    void getUpcomingMatches_ShouldReturnLimitedMatches_WhenApiResponseIsValidAndMatchAreInRepository() throws Exception {
        // Arrange
        String apiResponse = """
    {
      "response": [
        {
          "fixture": {
            "id": 555,
            "date": "2025-06-01T20:00:00+00:00",
            "venue": {
              "id": 301,
              "name": "Stadium"
            }
          },
          "teams": {
            "home": { "id": 201, "name": "Team A", "logo": "logoA" },
            "away": { "id": 202, "name": "Team B", "logo": "logoB" }
          }
        }
      ]
    }
    """;

        MatchEntity mockMatch = MatchEntity.builder()
                .id(1L)
                .apiId(555L)
                .homeTeam(new TeamEntity(1L, 201L, "Home", "logo1"))
                .awayTeam(new TeamEntity(2L, 202L, "Away", "logo2"))
                .stadium(new StadiumEntity(1L, 301L, "Stadium", 50000L, "img"))
                .soldTickets(100L)
                .date(LocalDateTime.now())
                .build();

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        when(matchRepository.getMatchByApiId(555L)).thenReturn(Optional.of(mockMatch));

        doNothing().when(seatService).generateSeatsForMatch(any(MatchEntity.class));

        TeamResponse teamResponse = TeamResponse.builder()
                .id(1L)
                .apiId(201L)
                .name("Home")
                .logo("logo1")
                .build();

        when(teamService.getTeamByApiId(201L)).thenReturn(teamResponse);
        when(teamService.getTeamByApiId(202L)).thenReturn(
                TeamResponse.builder()
                        .id(2L)
                        .apiId(202L)
                        .name("Away")
                        .logo("logo2")
                        .build()
        );

        when(stadiumService.getStadiumByApiId(301L)).thenReturn(null);
        StadiumResponse stadiumResponse = StadiumResponse.builder()
                .id(1L)
                .apiId(301L)
                .name("Cool Stadium")
                .capacity(50000L)
                .image("stadium.jpg")
                .build();
        when(stadiumService.getStadiumByApiId(301L)).thenReturn(stadiumResponse);
        // Act
        List<MatchResponse> matches = matchService.getUpcomingMatches(1, 2025, 1);

        // Assert
        assertThat(matches).hasSize(1);
        assertThat(matches.get(0).getApiId()).isEqualTo(555L);
    }
}
