package fontys.sem3.individual.backend.persistence;

import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.TeamEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
class IMatchRepositoryTest {

    @Autowired
    private IMatchRepository matchRepository;

    @Test
    void getMatchByApiId_ShouldReturnMatch_WhenFound() {
        // Arrange
        MatchEntity match = new MatchEntity();
        match.setApiId(12345L);
        match.setHomeTeam(TeamEntity.builder()
                .apiId(12345L)
                .name("Team A")
                .build());
        match.setAwayTeam(TeamEntity.builder()
                .apiId(12345L)
                .name("Team B")
                .build());
        match.setDate(LocalDateTime.now());

        matchRepository.save(match);

        // Act
        Optional<MatchEntity> found = matchRepository.getMatchByApiId(12345L);

        // Assert
        assertThat(found).isPresent();
        assertThat(found.get().getHomeTeam().getName()).isEqualTo("Team A");
        assertThat(found.get().getApiId()).isEqualTo(12345L);
    }
}