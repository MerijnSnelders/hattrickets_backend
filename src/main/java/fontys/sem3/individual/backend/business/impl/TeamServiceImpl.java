package fontys.sem3.individual.backend.business.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.business.ITeamService;
import fontys.sem3.individual.backend.domain.Team;
import fontys.sem3.individual.backend.domain.response.SearchTeamResponse;
import fontys.sem3.individual.backend.domain.response.TeamResponse;
import fontys.sem3.individual.backend.persistence.ITeamRepository;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;


@Service
public class TeamServiceImpl implements ITeamService {
    public TeamServiceImpl(ITeamRepository teamRepository, RestTemplate restTemplate) {
        this.teamRepository = teamRepository;
        this.restTemplate = restTemplate;
    }
    private final ITeamRepository teamRepository;
    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/teams";
    @Value("${API_KEY:DEFAULT_KEY}")
    private String apiKey;


    @Override
    public TeamResponse getTeamById(Long id) {
        TeamEntity teamEntity = teamRepository.getTeamById(id).orElse(null);
        if(teamEntity == null) {
            return null;
        }
        else {
            return buildTeamResponse(teamEntity);
        }
    }

    @Override
    public TeamResponse getTeamByApiId(Long apiId) {
        TeamEntity teamEntity = teamRepository.getTeamByApiId(apiId).orElse(null);
        if(teamEntity == null) {
            return null;
        }
        else{
            return buildTeamResponse(teamEntity);
        }
    }

    @Override
    public void saveTeam(TeamEntity team) {
        teamRepository.saveTeam(team);
    }

    @Override
    public SearchTeamResponse searchTeams(String search, int page, int size) {
        if (search.length() < 3) {
            throw new IllegalArgumentException("Search term must be at least 3 characters long.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);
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
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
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

    private TeamResponse buildTeamResponse(TeamEntity teamEntity) {
        return TeamResponse.builder()
                .id(teamEntity.getId())
                .apiId(teamEntity.getApiId())
                .name(teamEntity.getName())
                .logo(teamEntity.getLogo())
                .build();
    }
}

