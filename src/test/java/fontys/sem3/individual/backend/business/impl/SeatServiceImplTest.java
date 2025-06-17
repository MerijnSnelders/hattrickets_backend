package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.persistence.ISeatRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.SeatEntity;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SeatServiceImplTest {
    @Mock
    private ISeatRepository seatRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private SeatServiceImpl seatService;

    @Test
    void generateSeatsForMatch_shouldGenerateCorrectNumberOfSeats() {
        MatchEntity match = new MatchEntity();
        match.setId(1L);
        StadiumEntity stadium = new StadiumEntity();
        stadium.setCapacity(6400L); // 2 rows (3200 each)
        match.setStadium(stadium);

        when(seatRepository.findByMatchId(1L)).thenReturn(Collections.emptyList());

        seatService.generateSeatsForMatch(match);

        ArgumentCaptor<List<SeatEntity>> captor = ArgumentCaptor.forClass(List.class);
        verify(seatRepository).saveAll(captor.capture());
        List<SeatEntity> savedSeats = captor.getValue();

        assertEquals(6400, savedSeats.size());
        assertEquals("A", savedSeats.get(0).getRow());
        assertEquals("B", savedSeats.get(6399).getRow());
    }
    @Test
    void generateSeatsForMatch_shouldThrowWhenNoStadium() {
        MatchEntity match = new MatchEntity(); // no stadium set

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            seatService.generateSeatsForMatch(match);
        });

        assertEquals("Match has no stadium or stadium has no capacity", exception.getMessage());
    }
    @Test
    void selectSeatTemporarily_shouldAddToSelectionMapAndScheduleRelease() {
        Long matchId = 1L;
        String row = "A";
        int seatIndex = 1;
        Long userId = 10L;

        seatService.selectSeatTemporarily(matchId, row, seatIndex, userId);

        String key = matchId + "-" + row + "-" + seatIndex;
        assertTrue(seatService.isSeatSelected(matchId, row, seatIndex));
        assertEquals(userId, seatService.getSelectingUserId(matchId, row, seatIndex));
    }
    @Test
    void selectSeatTemporarily_shouldNotOverwriteIfAlreadySelectedByDifferentUser() {
        Long matchId = 1L;
        String row = "A";
        int seatIndex = 1;
        Long existingUserId = 20L;
        Long newUserId = 30L;

        String key = matchId + "-" + row + "-" + seatIndex;
        seatService.selectSeatTemporarily(matchId, row, seatIndex, existingUserId);

        // Attempt to select by different user
        seatService.selectSeatTemporarily(matchId, row, seatIndex, newUserId);

        // Still owned by original user
        assertEquals(existingUserId, seatService.getSelectingUserId(matchId, row, seatIndex));
    }

}
