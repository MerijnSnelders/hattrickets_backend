package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.ISeatService;
import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.domain.Seat;
import fontys.sem3.individual.backend.domain.SeatSelectionMessage;
import fontys.sem3.individual.backend.domain.response.GetSeatsResponse;
import fontys.sem3.individual.backend.persistence.ISeatRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.SeatEntity;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Service
@AllArgsConstructor
public class SeatServiceImpl implements ISeatService {
    private final ISeatRepository seatRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ConcurrentMap<String, Long> seatSelectionMap = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @Override
    public void generateSeatsForMatch(MatchEntity match) {
        StadiumEntity stadium = match.getStadium();
        if (stadium == null || stadium.getCapacity() == null) {
            throw new IllegalArgumentException("Match has no stadium or stadium has no capacity");
        }

        if (!seatRepository.findByMatchId(match.getId()).isEmpty()) {
            return;
        }
        long capacity = stadium.getCapacity();
        int seatsPerRow = 3200; // A1–A3200
        int totalRows = (int) Math.ceil((double) capacity / seatsPerRow);

        List<SeatEntity> seats = new ArrayList<>();

        for (int rowIndex = 0; rowIndex < totalRows; rowIndex++) {
            char rowLetter = (char) ('A' + rowIndex);
            for (int seatNum = 1; seatNum <= seatsPerRow; seatNum++) {
                long seatIndex = (long) rowIndex * seatsPerRow + seatNum;
                if (seatIndex > capacity) break;


                seats.add(SeatEntity.builder()
                        .match(match)
                        .row(String.valueOf(rowLetter))
                        .seatIndex(seatNum)
                        .isReserved(false)
                        .build());
            }
        }
        seatRepository.saveAll(seats);
    }

    @Override
    public Page<GetSeatsResponse> getSeatsForMatch(Long matchId, String row, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<SeatEntity> entities = (row != null && !row.isEmpty())
                ? seatRepository.findByMatch_IdAndRow(matchId, row, pageable)
                : seatRepository.findByMatch_Id(matchId, pageable);

        return entities.map(this::buildSeatsResponse);
    }

    public boolean isSeatSelected(Long matchId, String row, int seatIndex) {
        // Bijvoorbeeld: check in een Map of cache
        return seatSelectionMap.containsKey(matchId + "-" + row + "-" + seatIndex);
    }

    public Long getSelectingUserId(Long matchId, String row, int seatIndex) {
        return seatSelectionMap.get(matchId + "-" + row + "-" + seatIndex);
    }


    private String getSeatKey(Long matchId, String row, int seatIndex) {
        return matchId + "-" + row + "-" + seatIndex;
    }

    public void selectSeatTemporarily(Long matchId, String row, int seatIndex, Long userId) {
        String key = getSeatKey(matchId, row, seatIndex);
        Long current = seatSelectionMap.get(key);
        if(current == null || current.equals(userId)) {
        seatSelectionMap.put(key, userId);

        // Plan automatische vrijgave na 2 minuten
        scheduler.schedule(() -> {
            Long currentUserId = seatSelectionMap.get(key);
            if (currentUserId != null && currentUserId.equals(userId)) {
                seatSelectionMap.remove(key);
                SeatSelectionMessage autoReleaseMessage = SeatSelectionMessage.builder()
                        .matchId(matchId)
                        .row(row)
                        .seatIndex(seatIndex)
                        .status("available")
                        .userId(-1L)
                        .build();

                messagingTemplate.convertAndSend("/topic/seats/" + matchId, autoReleaseMessage);
            }
        }, 2, TimeUnit.MINUTES);
    }
    }


    public void releaseSeat(Long matchId, String row, int seatIndex, Long userId) {
        String key = getSeatKey(matchId, row, seatIndex);
        Long currentUserId = seatSelectionMap.get(key);
        if (currentUserId != null && currentUserId.equals(userId)) {
            seatSelectionMap.remove(key);

        }
    }
    private GetSeatsResponse buildSeatsResponse(SeatEntity seat) {
        String key = getSeatKey(seat.getMatch().getId(), seat.getRow(), seat.getSeatIndex());
        boolean isSelected = seatSelectionMap.containsKey(key);
        Long selectingUserId = seatSelectionMap.get(key);
        return GetSeatsResponse.builder()
                .seat(Seat.builder()
                        .id(seat.getId())
                        .row(seat.getRow())
                        .seatIndex(seat.getSeatIndex())
                        .isReserved(seat.isReserved())
                        .match(Match.builder()
                                .id(seat.getMatch().getId())
                                .apiId(seat.getMatch().getApiId())
                                .build())
                        .build())
                .isSelected(isSelected)
                .selectingUserId(selectingUserId)
                .build();
    }
}
