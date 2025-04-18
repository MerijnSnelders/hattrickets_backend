package fontys.sem3.individual.backend.business.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.business.IFootballApiService;
import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.Team;
import fontys.sem3.individual.backend.domain.response.MatchResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.impl.MatchRepositoryImpl;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// this needs to be gone
@Service

public class FootballApiServiceImpl implements IFootballApiService {
    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/fixtures";
    private static final String API_KEY = "ba65ba223af07fd1b515fae24da27124"; // find more secure spot
    private static final String FIXTURE = "fixture";
    private IMatchRepository matchRepository;

    public FootballApiServiceImpl(RestTemplate restTemplate, MatchRepositoryImpl impl) {
        this.restTemplate = restTemplate;
        this.matchRepository = impl;
    }

    @Override
    public List<Match> getUpcomingFixtures(int leagueId, int season, int limit) {

        Optional<MatchEntity> m = matchRepository.getMatchByApiId(1035037L);
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", API_KEY);
        headers.set("x-rapidapi-host", "v3.football.api-sports.io");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = String.format("%s?league=%d&season=%d", API_URL, leagueId, season);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return extractLimitedFixtures(response.getBody(), limit);
    }

    private List<Match> extractLimitedFixtures(String jsonResponse, int limit) {
        List<Match> matches = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode fixtures = root.path("response");

            for (int i = 0; i < Math.min(limit, fixtures.size()); i++) {
                JsonNode fixture = fixtures.get(i);
                matches.add(parseMatch(fixture));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return matches;
    }

    @Override
    public MatchResponse getMatchById(Long matchId){
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", API_KEY);
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = API_URL + "?id=" + matchId;

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        Match match = extractLimitedFixtures(response.getBody(), 1).get(0);
        return MatchResponse.builder()
                .id(matchId)
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .stadium(match.getStadium())
                .soldTickets(match.getSoldTickets())
                .date(match.getDate())
                .build();
    }

    private Match parseMatch(JsonNode fixture) {
        return Match.builder()
                .apiId(fixture.get(FIXTURE).get("id").asLong())
                .date(parseDate(fixture.get(FIXTURE).get("date").asText()))
                .homeTeam(parseTeam(fixture.get("teams").get("home")))
                .awayTeam(parseTeam(fixture.get("teams").get("away")))
                .stadium(parseStadium(fixture.get(FIXTURE).get("venue")))
                .soldTickets(0L) // API does not provide this data, default to 0
                .build();
    }

    private Team parseTeam(JsonNode teamNode) {
        return Team.builder()
                .apiId(teamNode.get("id").asLong())
                .name(teamNode.get("name").asText())
                .logo(teamNode.get("logo").asText())
                .build();
    }

    private Stadium parseStadium(JsonNode venueNode) {
        return Stadium.builder()
                .apiId(venueNode.get("id").asLong())
                .name(venueNode.get("name").asText())
                .capacity(0L) // Capacity not always available, default to 0
                .image("")
                .build();
    }

    private LocalDateTime parseDate(String dateString) {
        return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME);
    }
}
