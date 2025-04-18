package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.IStadiumApiService;
import fontys.sem3.individual.backend.domain.Stadium;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.List;

@Service
public class StadiumApiServiceImpl implements IStadiumApiService {
    public StadiumApiServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private final RestTemplate restTemplate;
    private static final String API_URL = "https://v3.football.api-sports.io/venues";
    private static final String API_KEY = "ba65ba223af07fd1b515fae24da27124";
    private static final String IMAGE = "image";
    private static final String CAPACITY = "capacity";
    @Override
    public SearchStadiumResponse searchStadiums(String search, int page, int size) {
        if (search.length() < 3) {
            throw new IllegalArgumentException("Search term must be at least 3 characters long.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", API_KEY);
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
            e.printStackTrace();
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
}
