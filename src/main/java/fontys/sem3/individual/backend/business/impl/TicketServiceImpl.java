package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.ITicketService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.BuyTicketRequest;
import fontys.sem3.individual.backend.domain.response.BuyTicketResponse;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.RoleEntity;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import fontys.sem3.individual.backend.persistence.entity.UserEntity;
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
    @Override
    public BuyTicketResponse buyTicket(BuyTicketRequest buyTicketRequest) {
        LocalDateTime currentDateTime = LocalDateTime.now();
        User foundUser = userService.getUser(buyTicketRequest.getUserId()).orElseThrow(()
                -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")) ;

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
        Long ticketId = ticketRepository.buyTicket(ticketEntity);
        return BuyTicketResponse.builder()
                .id(ticketId)
                .build();
    }

    @Override
    public Optional<Ticket> GetTicket(Long id) {
        return ticketRepository.getTicket(id).map(TicketConverter::convertTicket);
    }
}
