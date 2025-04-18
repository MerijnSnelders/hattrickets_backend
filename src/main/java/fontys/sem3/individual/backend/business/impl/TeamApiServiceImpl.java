package fontys.sem3.individual.backend.business.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.business.ITeamApiService;
import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.Team;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeamApiServiceImpl implements ITeamApiService {
    public TeamApiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/teams";
    private static final String API_KEY = "ba65ba223af07fd1b515fae24da27124";
    @Override
    public SearchTeamResponse searchTeams(String search, int page, int size) {
        if (search.length() < 3) {
            throw new IllegalArgumentException("Search term must be at least 3 characters long.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", API_KEY);
        headers.set("x-rapidapi-host", "v3.football.api-sports.io");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = String.format("%s?search=%s", API_URL, search);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return SearchTeamResponse.builder()
                .teams(paginateTeams(extractTeams(response.getBody()), page, size))
                .build();
    }

    private List<Team> extractTeams(String jsonResponse) {
        List<Team> teamsList = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode teams = root.path("response");

            for (JsonNode team : teams) {
                teamsList.add(parseTeam(team));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return teamsList;
    }

    private List<Team> paginateTeams(List<Team> teams, int page, int size) {
        int start = Math.min(page * size, teams.size());
        int end = Math.min((page + 1) * size, teams.size());

        return teams.subList(start, end);
    }

    private Team parseTeam(JsonNode teamNode) {
        JsonNode teamData = teamNode.get("team");
        return Team.builder()
                .apiId(teamData.get("id").asLong())
                .name(teamData.get("name").asText())
                .logo(teamData.get("logo").asText())
                .build();
    }
}

