package fontys.sem3.individual.backend.business.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.business.IMatchService;
import fontys.sem3.individual.backend.business.ISeatService;
import fontys.sem3.individual.backend.business.IStadiumService;
import fontys.sem3.individual.backend.business.ITeamService;
import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.Team;
import fontys.sem3.individual.backend.domain.response.MatchResponse;
import fontys.sem3.individual.backend.domain.response.StadiumResponse;
import fontys.sem3.individual.backend.domain.response.TeamResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
public class MatchServiceImpl implements IMatchService {
    public MatchServiceImpl(IMatchRepository matchRepository,
                            ITeamService teamService,
                            IStadiumService stadiumService,
                            ISeatService seatService,
                            RestTemplate restTemplate) {
        this.matchRepository = matchRepository;
        this.teamService = teamService;
        this.stadiumService = stadiumService;
        this.seatService = seatService;
        this.restTemplate = restTemplate;
    }
    private IMatchRepository matchRepository;
    private ITeamService teamService;
    private IStadiumService stadiumService;
    private ISeatService seatService;
    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/fixtures";
    @Value("${API_KEY:DEFAULT_KEY}")
    private String apiKey;
    private static final String FIXTURE = "fixture";
    private static final String ERROR = "Match not found";


    @Override
    public MatchResponse getMatchById(Long id) {
        MatchEntity foundMatch = matchRepository.findById(id).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, ERROR));
        return buildMatchResponse(foundMatch);
    }

    @Override
    public MatchResponse getMatchByApiId(Long apiId) {
        MatchEntity foundMatch = matchRepository.getMatchByApiId(apiId).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, ERROR));

        return buildMatchResponse(foundMatch);
    }


    @Override
    public List<MatchResponse> getUpcomingMatches(int leagueId, int season, int limit) {
        List<MatchResponse> matchResponseList = new ArrayList<>();
        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);
        headers.set("x-rapidapi-host", "v3.football.api-sports.io");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = String.format("%s?league=%d&season=%d", API_URL, leagueId, season);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(response.getBody());
            JsonNode fixtures = root.path("response");

            for (int i = 0; i < Math.min(limit, fixtures.size()); i++) {
                JsonNode fixture = fixtures.get(i);
                Optional<MatchEntity> optionalMatch = matchRepository.getMatchByApiId(fixture.get(FIXTURE).get("id").asLong());
                if(optionalMatch.isEmpty()) {
                    // made a change on match check if match gets updated correctly
                    MatchEntity match = parseMatch(fixture);
                    // home team
                    checkHomeTeam(match);
                    // away team
                    checkAwayTeam(match);
                    // stadium
                    checkStadium(match);
                    matchRepository.save(match);
                    Optional<MatchEntity> matchEntityOptional = matchRepository.getMatchByApiId(fixture.get(FIXTURE).get("id").asLong());
                    if(matchEntityOptional.isPresent()) {
                        seatService.generateSeatsForMatch(matchEntityOptional.get());
                    }
                    matchResponseList.add(buildMatchResponse(match));
                }
                else{
                    // problem with match id not showing
                    MatchEntity match = optionalMatch.get();
                            // home team
                    checkHomeTeam(match);
                    // away team
                    checkAwayTeam(match);
                    // stadium
                    checkStadium(match);
                    seatService.generateSeatsForMatch(match);
                    matchResponseList.add(buildMatchResponse(match));
                }
            }
        }
        catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }

        return matchResponseList;
    }

    @Override
    public Page<MatchResponse> getAllMatches(Pageable pageable) {
        Page<MatchEntity> page = matchRepository.findAll(pageable);

        List<MatchResponse> responses = page.stream().map(this::buildMatchResponse).toList();
        return new PageImpl<>(responses, pageable, page.getTotalElements());
    }

    @Override
    public Page<MatchResponse> filterMatches(String teamName, String stadiumName, LocalDate matchDate, Pageable pageable) {
        Page<MatchEntity> matches = matchRepository.filterMatches(teamName, stadiumName, matchDate, pageable);

        List<MatchResponse> response = matches.stream().map(this::buildMatchResponse).toList();

        return new PageImpl<>(response, pageable, matches.getTotalElements());
    }


    private MatchResponse buildMatchResponse(MatchEntity matchEntity) {
        //make static converter for team and stadium and match
        Team homeTeam = Team.builder()
                .id(matchEntity.getHomeTeam().getId())
                .apiId(matchEntity.getHomeTeam().getApiId())
                .name(matchEntity.getHomeTeam().getName())
                .logo(matchEntity.getHomeTeam().getLogo())
                .build();
        Team awayTeam = Team.builder()
                .id(matchEntity.getAwayTeam().getId())
                .apiId(matchEntity.getAwayTeam().getApiId())
                .name(matchEntity.getAwayTeam().getName())
                .logo(matchEntity.getAwayTeam().getLogo())
                .build();
        Stadium stadium = Stadium.builder()
                .id(matchEntity.getStadium().getId())
                .apiId(matchEntity.getStadium().getApiId())
                .name(matchEntity.getStadium().getName())
                .capacity(matchEntity.getStadium().getCapacity())
                .image(matchEntity.getStadium().getImage())
                .build();

        return MatchResponse.builder()
                .id(matchEntity.getId())
                .apiId(matchEntity.getApiId())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .stadium(stadium)
                .soldTickets(matchEntity.getSoldTickets())
                .date(matchEntity.getDate())
                .build();
    }
    private MatchEntity parseMatch(JsonNode fixture) {
        return MatchEntity.builder()
                .apiId(fixture.get(FIXTURE).get("id").asLong())
                .date(parseDate(fixture.get(FIXTURE).get("date").asText()))
                .homeTeam(parseTeam(fixture.get("teams").get("home")))
                .awayTeam(parseTeam(fixture.get("teams").get("away")))
                .stadium(parseStadium(fixture.get(FIXTURE).get("venue")))
                .soldTickets(0L) // API does not provide this data, default to 0
                .build();
    }

    private TeamEntity parseTeam(JsonNode teamNode) {
        return TeamEntity.builder()
                .apiId(teamNode.get("id").asLong())
                .name(teamNode.get("name").asText())
                .logo(teamNode.get("logo").asText())
                .build();
    }

    private StadiumEntity parseStadium(JsonNode venueNode) {
        return StadiumEntity.builder()
                .apiId(venueNode.get("id").asLong())
                .name(venueNode.get("name").asText())
                .capacity(0L) // Capacity not always available, default to 0
                .image("")
                .build();
    }

    private LocalDateTime parseDate(String dateString) {
        return LocalDateTime.parse(dateString, DateTimeFormatter.ISO_DATE_TIME);
    }
    private TeamEntity parseTeam(TeamResponse team) {
        return TeamEntity.builder()
                .id(team.getId())
                .apiId(team.getApiId())
                .name(team.getName())
                .logo(team.getLogo())
                .build();
    }
    private StadiumEntity parseStadium(StadiumResponse stadium) {
        return StadiumEntity.builder()
                .id(stadium.getId())
                .apiId(stadium.getApiId())
                .name(stadium.getName())
                .capacity(stadium.getCapacity())
                .image(stadium.getImage())
                .build();
    }
    private MatchEntity checkHomeTeam(MatchEntity match) {
        TeamResponse homeTeam = teamService.getTeamByApiId(match.getHomeTeam().getApiId());
        if( homeTeam == null){
            teamService.saveTeam(match.getHomeTeam());
            match.setHomeTeam(parseTeam(teamService.getTeamByApiId(match.getHomeTeam().getApiId())));
        }
        else{
            match.setHomeTeam(parseTeam(homeTeam));
        }
        return match;
    }
    private MatchEntity checkAwayTeam(MatchEntity match) {
        TeamResponse awayTeam = teamService.getTeamByApiId(match.getAwayTeam().getApiId());
        if(awayTeam == null){
            teamService.saveTeam(match.getAwayTeam());
            match.setAwayTeam(parseTeam(teamService.getTeamByApiId(match.getAwayTeam().getApiId())));
        }
        else{
            match.setAwayTeam(parseTeam(awayTeam));
        }
        return match;
    }
    private MatchEntity checkStadium(MatchEntity match) {
        StadiumResponse stadiumResponse = stadiumService.getStadiumByApiId(match.getStadium().getApiId());
        if(stadiumResponse == null) {
            stadiumService.saveStadium(match.getStadium());
            match.setStadium(parseStadium(stadiumService.getStadiumByApiId(match.getStadium().getApiId())));
        }
        else{
            match.setStadium(parseStadium(stadiumResponse));
        }
        return match;
    }
}
