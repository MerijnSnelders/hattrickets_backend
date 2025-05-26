package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.IStadiumService;
import fontys.sem3.individual.backend.domain.Stadium;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.StadiumResponse;
import fontys.sem3.individual.backend.persistence.IStadiumRepository;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;



@Service
public class StadiumServiceImpl implements IStadiumService {
    public StadiumServiceImpl(IStadiumRepository stadiumRepository, RestTemplate restTemplate) {
        this.stadiumRepository = stadiumRepository;
        this.restTemplate = restTemplate;
    }

    private final IStadiumRepository stadiumRepository;
    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/venues";
    @Value("${API_KEY:DEFAULT_KEY}")
    private String apiKey;
    private static final String IMAGE = "image";
    private static final String CAPACITY = "capacity";

    @Override
    public StadiumResponse getStadiumById(Long id) {
        StadiumEntity stadiumEntity = stadiumRepository.findById(id).orElse(null);
        if(stadiumEntity == null) {
            return null;
        }
        else{
            return buildStadiumResponse(stadiumEntity);
        }
    }

    @Override
    public StadiumResponse getStadiumByApiId(Long apiId) {
        StadiumEntity stadiumEntity = stadiumRepository.getStadiumByApiId(apiId).orElse(null);
        if (stadiumEntity == null) {
            return null;
        }
        else{
            return buildStadiumResponse(stadiumEntity);
        }
    }

    @Override
    public void saveStadium(StadiumEntity stadium) {
        if(stadium.getImage().isEmpty()) {
            HttpHeaders headers = new HttpHeaders();
            headers.set("x-apisports-key", apiKey);
            headers.set("x-rapidapi-host", "v3.football.api-sports.io");
            HttpEntity<String> entity = new HttpEntity<>(headers);
            String url = String.format("%s?id=%s", API_URL, stadium.getApiId());
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            stadiumRepository.save(parseStadium(extractStadiums(response.getBody()).get(0)));
        }
        else{
            stadiumRepository.save(stadium);
        }

    }

    @Override
    public SearchStadiumResponse searchStadiums(String search, int page, int size) {
        if (search.length() < 3) {
            throw new IllegalArgumentException("Search term must be at least 3 characters long.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);
        headers.set("x-rapidapi-host", "v3.football.api-sports.io");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        String url = String.format("%s?search=%s", API_URL, search);

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

        return SearchStadiumResponse.builder()
                .stadiums(paginateStadiums(extractStadiums(response.getBody()), page, size))
                .build();
    }

    private List<Stadium> extractStadiums(String jsonResponse) {
        List<Stadium> stadiums = new ArrayList<>();
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode venues = root.path("response");

            for (JsonNode venue : venues) {
                stadiums.add(parseStadium(venue));
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
        return stadiums;
    }

    private List<Stadium> paginateStadiums(List<Stadium> stadiums, int page, int size) {
        int start = Math.min(page * size, stadiums.size());
        int end = Math.min((page + 1) * size, stadiums.size());

        return stadiums.subList(start, end);
    }

    private Stadium parseStadium(JsonNode venueNode) {
        return Stadium.builder()
                .apiId(venueNode.get("id").asLong())
                .name(venueNode.get("name").asText())
                .capacity(venueNode.has(CAPACITY) && !venueNode.get(CAPACITY).isNull()
                        ? venueNode.get(CAPACITY).asLong() : 0L)
                .image(venueNode.has(IMAGE) && !venueNode.get(IMAGE).isNull()
                        ? venueNode.get(IMAGE).asText() : "")
                .build();
    }
    private StadiumResponse buildStadiumResponse(StadiumEntity stadiumEntity) {
        return StadiumResponse.builder()
                .id(stadiumEntity.getId())
                .apiId(stadiumEntity.getApiId())
                .name(stadiumEntity.getName())
                .capacity(stadiumEntity.getCapacity())
                .image(stadiumEntity.getImage())
                .build();
    }
    private StadiumEntity parseStadium(Stadium stadium) {
        return StadiumEntity.builder()
                .id(stadium.getId())
                .apiId(stadium.getApiId())
                .name(stadium.getName())
                .capacity(stadium.getCapacity())
                .image(stadium.getImage())
                .build();
    }
}
