package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.ITicketService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.BuyTicketRequest;
import fontys.sem3.individual.backend.domain.response.BuyTicketResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.ISeatRepository;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;


@Service
@AllArgsConstructor
public class TicketServiceImpl implements ITicketService {

    private ITicketRepository ticketRepository;
    private IUserService userService;
    private ISeatRepository seatRepository;
    private IMatchRepository matchRepository;
    @Override
    @Transactional
    public BuyTicketResponse buyTicket(BuyTicketRequest buyTicketRequest) {
        LocalDateTime currentDateTime = LocalDateTime.now();
        User foundUser = userService.getUser(buyTicketRequest.getUserId()).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        UserEntity foundUserEntity = UserEntity.builder()
                .id(foundUser.getId())
                .email(foundUser.getEmail())
                .password(foundUser.getPassword())
                .role(RoleEntity.valueOf(foundUser.getRole().toString()))
                .build();
        TicketEntity ticketEntity = TicketEntity.builder()
                .user(foundUserEntity)
                .match(MatchEntity.builder().id(buyTicketRequest.getMatchId()).build())
                .price(buyTicketRequest.getPrice())
                .purchaseDate(currentDateTime)
                .build();
        MatchEntity match = matchRepository.findById(ticketEntity.getMatch().getId())
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        Long currentSold = match.getSoldTickets() != null ? match.getSoldTickets() : 0L;
        match.setSoldTickets(currentSold + 1);


        ticketEntity.setMatch(match);

        Long ticketId = ticketRepository.save(ticketEntity).getId();
        SeatEntity seat = seatRepository.findByMatch_IdAndRowAndSeatIndex(match.getId(), buyTicketRequest.getRow(), buyTicketRequest.getSeatIndex())
                .orElseThrow(() -> new IllegalArgumentException("Seat not found"));
        if(seat.isReserved()){
            throw new IllegalStateException("Seat is reserved");
        }
        seat.setTicket(ticketEntity);
        seat.setReserved(true);
        seatRepository.save(seat);
        matchRepository.save(match);
        return BuyTicketResponse.builder()
                .id(ticketId)
                .build();
    }

    @Override
    public Optional<Ticket> getTicket(Long id) {
        return ticketRepository.findById(id).map(TicketConverter::convertTicket);
    }
}
