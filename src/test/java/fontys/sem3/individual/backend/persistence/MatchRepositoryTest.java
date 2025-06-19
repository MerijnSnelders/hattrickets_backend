package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class MatchRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private IMatchRepository matchRepository;

    private TeamEntity homeTeam;
    private TeamEntity awayTeam;
    private StadiumEntity stadium;
    private MatchEntity savedMatch;

    @BeforeEach
    void setUp() {
        // Create and persist required entities
        homeTeam = entityManager.persist(TeamEntity.builder()
                .name("Home FC")
                .logo("home_logo.png")
                .build());

        awayTeam = entityManager.persist(TeamEntity.builder()
                .name("Away United")
                .logo("away_logo.png")
                .build());

        stadium = entityManager.persist(StadiumEntity.builder()
                .name("Grand Stadium")
                .capacity(50000L)
                .image("stadium.jpg")
                .build());

        savedMatch = entityManager.persist(MatchEntity.builder()
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .stadium(stadium)
                .soldTickets(25000L)
                .date(LocalDateTime.now().plusDays(1))
                .build());
    }

    @Test
    void findById_shouldReturnMatch_whenMatchExists() {
        Optional<MatchEntity> foundMatch = matchRepository.findById(savedMatch.getId());

        assertTrue(foundMatch.isPresent());
        assertEquals(savedMatch.getId(), foundMatch.get().getId());
        assertEquals("Home FC", foundMatch.get().getHomeTeam().getName());
    }

    @Test
    void filterMatches_shouldReturnMatches_whenFilteringByTeamName() {
        Page<MatchEntity> matches = matchRepository.filterMatches(
                "home",
                null,
                null,
                PageRequest.of(0, 10)
        );

        assertEquals(1, matches.getTotalElements());
        assertEquals("Home FC", matches.getContent().get(0).getHomeTeam().getName());
    }

    @Test
    void filterMatches_shouldReturnMatches_whenFilteringByStadiumName() {
        Page<MatchEntity> matches = matchRepository.filterMatches(
                null,
                "grand",
                null,
                PageRequest.of(0, 10)
        );

        assertEquals(1, matches.getTotalElements());
        assertEquals("Grand Stadium", matches.getContent().get(0).getStadium().getName());
    }
    @Test
    void filterMatches_shouldReturnMatches_whenFilteringByDate() {
        LocalDateTime now = LocalDateTime.now();
        savedMatch.setDate(now);

        Page<MatchEntity> matches = matchRepository.filterMatches(
                null,  // homeTeamId
                null,  // awayTeamId
                now.toLocalDate(),  // date
                PageRequest.of(0, 10)
        );

        assertEquals(1, matches.getTotalElements());
        assertTrue(matches.getContent().get(0).getDate().toLocalDate().isEqual(now.toLocalDate()));
    }


    @Test
    void getMostPopularMatch_shouldReturnMatchWithHighestTicketSales() {
        // Create another match with fewer tickets
        entityManager.persist(MatchEntity.builder()
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .stadium(stadium)
                .soldTickets(10000L)
                .date(LocalDateTime.now().plusDays(2))
                .build());

        Optional<MatchEntity> mostPopular = matchRepository.getMostPopularMatch();

        assertTrue(mostPopular.isPresent());
        assertEquals(25000L, mostPopular.get().getSoldTickets());
    }

    @Test
    void getMatchByApiId_shouldReturnMatch_whenApiIdExists() {
        MatchEntity apiMatch = entityManager.persist(MatchEntity.builder()
                .apiId(12345L)
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .stadium(stadium)
                .soldTickets(15000L)
                .date(LocalDateTime.now().plusDays(3))
                .build());

        Optional<MatchEntity> foundMatch = matchRepository.getMatchByApiId(12345L);

        assertTrue(foundMatch.isPresent());
        assertEquals(apiMatch.getId(), foundMatch.get().getId());
    }
}