package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.ISeatService;
import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.persistence.ISeatRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.SeatEntity;
import fontys.sem3.individual.backend.persistence.entity.StadiumEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class SeatServiceImpl implements ISeatService {
    ISeatRepository seatRepository;

    @Override
    public void generateSeatsForMatch(MatchEntity match) {
        StadiumEntity stadium = match.getStadium();
        if (stadium == null || stadium.getCapacity() == null) {
            throw new IllegalArgumentException("Match has no stadium or stadium has no capacity");
        }

        if (!seatRepository.findByMatchId(match.getId()).isEmpty()) {
            throw new IllegalStateException("Seats already generated for this match");
        }
        long capacity = stadium.getCapacity();
        int seatsPerRow = 3200; // A1–A3200
        int totalRows = (int) Math.ceil((double) capacity / seatsPerRow);

        List<SeatEntity> seats = new ArrayList<>();

        for (int rowIndex = 0; rowIndex < totalRows; rowIndex++) {
            char rowLetter = (char) ('A' + rowIndex);
            for (int seatNum = 1; seatNum <= seatsPerRow; seatNum++) {
                long seatIndex = rowIndex * seatsPerRow + seatNum;
                if (seatIndex > capacity) break;

                String seatCode = rowLetter + String.valueOf(seatNum);
                seats.add(SeatEntity.builder()
                        .match(match)
                        .seatNumber(seatCode)
                        .isReserved(false)
                        .build());
            }
        }

        seatRepository.saveAll(seats);
    }
}
