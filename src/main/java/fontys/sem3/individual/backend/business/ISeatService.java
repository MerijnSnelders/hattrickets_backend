package fontys.sem3.individual.backend.business;


import fontys.sem3.individual.backend.domain.response.GetSeatsResponse;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import org.springframework.data.domain.Page;

public interface ISeatService {
    void generateSeatsForMatch(MatchEntity match);
    Page<GetSeatsResponse> getSeatsForMatch(Long matchId, String row, int page, int size);
    boolean isSeatSelected(Long matchId, String row, int seatIndex);
    Long getSelectingUserId(Long matchId, String row, int seatIndex);
    void selectSeatTemporarily(Long matchId, String row, int seatIndex, Long userId);
    void releaseSeat(Long matchId, String row, int seatIndex, Long userId);
}
