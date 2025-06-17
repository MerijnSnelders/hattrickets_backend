package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.response.SearchStadiumResponse;
import fontys.sem3.individual.backend.domain.response.StadiumResponse;
import fontys.sem3.individual.backend.persistence.IStadiumRepository;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StadiumServiceImplTest {
    @Mock
    private IStadiumRepository stadiumRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private StadiumServiceImpl stadiumService;

    @Test
    void getStadiumById_ShouldReturnStadiumResponse() {
        // Arrange
        StadiumEntity stadiumEntity = new StadiumEntity(1L, 101L, "Bernabeu", 75000L, "img.png");
        when(stadiumRepository.findById(1L)).thenReturn(Optional.of(stadiumEntity));

        // Act
        StadiumResponse response = stadiumService.getStadiumById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Bernabeu", response.getName());
    }
    @Test
    void getStadiumById_ShouldReturnNull_WhenNotFound() {
        // Arrange
        when(stadiumRepository.findById(2L)).thenReturn(Optional.empty());

        // Act
        StadiumResponse response = stadiumService.getStadiumById(2L);

        // Assert
        assertNull(response);
    }

    @Test
    void getStadiumByApiId_ShouldReturnStadiumResponse() {
        // Arrange
        StadiumEntity stadiumEntity = new StadiumEntity(1L, 101L, "Bernabeu", 75000L, "img.png");
        when(stadiumRepository.getStadiumByApiId(101L)).thenReturn(Optional.of(stadiumEntity));

        // Act
        StadiumResponse response = stadiumService.getStadiumByApiId(101L);

        // Assert
        assertNotNull(response);
        assertEquals(101L, response.getApiId());
    }
    @Test
    void getStadiumByApiId_ShouldReturnNull_WhenNotFound() {
        // Arrange
        when(stadiumRepository.getStadiumByApiId(999L)).thenReturn(Optional.empty());

        // Act
        StadiumResponse response = stadiumService.getStadiumByApiId(999L);

        // Assert
        assertNull(response);
    }


    @Test
    void saveStadium_WithImage_ShouldSaveToRepository() {
        StadiumEntity stadium = StadiumEntity.builder()
                .id(1L)
                .apiId(100L)
                .name("TestStadium")
                .image("some-image-url")
                .capacity(1000L)
                .build();

        stadiumService.saveStadium(stadium);

        verify(stadiumRepository).save(stadium);
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(String.class));
    }
    @Test
    void saveStadium_WithoutImage_ShouldFetchFromApiAndSave() {
        // Arrange
        StadiumEntity stadium = StadiumEntity.builder()
                .id(1L)
                .apiId(200L)
                .name("API Stadium")
                .image("") // no image
                .build();

        String apiResponse = """
    {
      "response": [
        {
          "id": 200,
          "name": "API Stadium",
          "capacity": 25000,
          "image": "api-stadium.jpg"
        }
      ]
    }
    """;

        when(restTemplate.exchange(
                ArgumentMatchers.contains("id=200"),
                ArgumentMatchers.eq(HttpMethod.GET),
                ArgumentMatchers.any(HttpEntity.class),
                ArgumentMatchers.eq(String.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        // Act
        stadiumService.saveStadium(stadium);

        // Assert
        ArgumentCaptor<StadiumEntity> stadiumCaptor = ArgumentCaptor.forClass(StadiumEntity.class);
        verify(stadiumRepository).save(stadiumCaptor.capture());

        StadiumEntity saved = stadiumCaptor.getValue();
        assertEquals("API Stadium", saved.getName());
        assertEquals(25000L, saved.getCapacity());
        assertEquals("api-stadium.jpg", saved.getImage());
    }
    @Test
    void saveStadium_WithoutImage_EmptyApiResponse_ShouldThrowException() {
        // Arrange
        StadiumEntity stadium = StadiumEntity.builder()
                .id(1L)
                .apiId(999L)
                .name("EmptyResponse")
                .image("")
                .build();

        String apiResponse = """
    {
      "response": []
    }
    """;

        when(restTemplate.exchange(
                ArgumentMatchers.contains("id=999"),
                ArgumentMatchers.eq(HttpMethod.GET),
                ArgumentMatchers.any(HttpEntity.class),
                ArgumentMatchers.eq(String.class)
        )).thenReturn(new ResponseEntity<>(apiResponse, HttpStatus.OK));

        // Act + Assert
        assertThrows(IndexOutOfBoundsException.class, () -> stadiumService.saveStadium(stadium));
        verify(stadiumRepository, never()).save(any());
    }
    @Test
    void saveStadium_WithoutImage_ApiThrowsException_ShouldPropagate() {
        // Arrange
        StadiumEntity stadium = StadiumEntity.builder()
                .id(1L)
                .apiId(888L)
                .name("Failing")
                .image("")
                .build();

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                any(HttpEntity.class),
                eq(String.class)
        )).thenThrow(new RuntimeException("API failure"));

        // Act + Assert
        assertThrows(RuntimeException.class, () -> stadiumService.saveStadium(stadium));
        verify(stadiumRepository, never()).save(any());
    }


    @Test
    void searchStadiums_ShouldReturnStadiums() {
        // Arrange
        String json = """
        {
          "response": [
            {"id": 1,"name": "Bernabeu","capacity": 75000,"image": "http://example.com/image.png"}
          ]
        }
    """;
        ResponseEntity<String> mockResponse = new ResponseEntity<>(json, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(String.class)))
                .thenReturn(mockResponse);

        // Act
        SearchStadiumResponse response = stadiumService.searchStadiums("Bernabeu", 0, 10);

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getStadiums().size());
        assertEquals("Bernabeu", response.getStadiums().get(0).getName());
    }
    @Test
    void searchStadiums_ShouldThrowException_WhenSearchTermTooShort() {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            stadiumService.searchStadiums("Al", 0, 10);
        });

        // Assert
        assertEquals("Search term must be at least 3 characters long.", exception.getMessage());
    }
    @Test
    void extractStadiums_ShouldThrowException_WhenInvalidJson() {
        // Arrange
        String invalidJson = "not a valid json";
        ResponseEntity<String> mockResponse = new ResponseEntity<>(invalidJson, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(), eq(String.class)))
                .thenReturn(mockResponse);

        // Act
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            stadiumService.searchStadiums("Test", 0, 10);
        });

        // Assert
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, exception.getStatusCode());
    }

}