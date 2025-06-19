package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.ISeatService;
import fontys.sem3.individual.backend.domain.SeatSelectionMessage;
import fontys.sem3.individual.backend.domain.response.GetSeatsResponse;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("api/auth/seats")
@AllArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class SeatController {
    private final ISeatService seatService;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping("/{matchId}")
    public Page<GetSeatsResponse> getSeatsForMatch(
            @PathVariable Long matchId,
            @RequestParam(required = false) String row,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "200") int size) {

        return seatService.getSeatsForMatch(matchId, row, page, size)
                .map(seat ->
                        new GetSeatsResponse(
                                seat.getSeat(),
                                seatService.isSeatSelected(matchId, seat.getSeat().getRow(), seat.getSeat().getSeatIndex()),
                                seatService.getSelectingUserId(matchId, seat.getSeat().getRow(), seat.getSeat().getSeatIndex())));
    }
    @MessageMapping("/select")
    public void selectSeat(@Payload SeatSelectionMessage message) {
        if (message.getStatus().equals("selected")) {
            seatService.selectSeatTemporarily(message.getMatchId(), message.getRow(), message.getSeatIndex(), message.getUserId());
            LocalDateTime selectedUntil = LocalDateTime.now().plusMinutes(2);
            message.setSelectedUntil(selectedUntil);
        } else if (message.getStatus().equals("available")) {
            seatService.releaseSeat(message.getMatchId(), message.getRow(), message.getSeatIndex(), message.getUserId());
        }
        messagingTemplate.convertAndSend("/topic/seats/" + message.getMatchId(), message);
    }
}
