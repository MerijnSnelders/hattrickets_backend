package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Role;
import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.BuyTicketRequest;
import fontys.sem3.individual.backend.domain.response.BuyTicketResponse;
import fontys.sem3.individual.backend.persistence.IMatchRepository;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.IUserRepository;
import fontys.sem3.individual.backend.persistence.entity.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceImplTest {
    @Mock
    private ITicketRepository ticketRepository;

    @Mock
    private IUserService userService;

    @Mock
    private IUserRepository userRepository;

    @Mock
    private IMatchRepository matchRepository;

    @InjectMocks
    private TicketServiceImpl ticketService;


  //  @Test
    void buyTicket_ShouldCreateTicketAndReturnId() {
        // Arrange
        Long userId = 1L;
        Long matchId = 2L;
        BigDecimal price = BigDecimal.valueOf(25.5);

//        BuyTicketRequest request = new BuyTicketRequest(userId, matchId, price);

        User user = new User(userId, "test@mail.com", "secret", Role.USER);
        MatchEntity matchEntity = MatchEntity.builder().id(matchId).soldTickets(5L).build();
        TicketEntity savedTicket = TicketEntity.builder().id(10L).build();

        when(userService.getUser(userId)).thenReturn(Optional.of(user));
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(matchEntity));
        when(ticketRepository.save(any(TicketEntity.class))).thenReturn(savedTicket);

        // Act
 //       BuyTicketResponse response = ticketService.buyTicket(request);

        // Assert
  //      assertNotNull(response);
    //    assertEquals(10L, response.getId());
        verify(matchRepository).save(any(MatchEntity.class));
        verify(ticketRepository).save(any(TicketEntity.class));
    }
//    @Test
    void buyTicket_UserNotFound_ThrowsException() {
        // Arrange
        Long userId = 1L;
    //    BuyTicketRequest request = new BuyTicketRequest(userId, 2L, BigDecimal.valueOf(25.5));

        when(userService.getUser(userId)).thenReturn(Optional.empty());

        // Act + Assert
      //  ResponseStatusException ex = assertThrows(ResponseStatusException.class,
        //        () -> ticketService.buyTicket(request));

       // assertEquals("404 NOT_FOUND \"User not found\"", ex.getMessage());
        verify(ticketRepository, never()).save(any());
    }
 //   @Test
    void buyTicket_MatchNotFound_ThrowsException() {
        // Arrange
        Long userId = 1L;
        Long matchId = 2L;
//        BuyTicketRequest request = new BuyTicketRequest(userId, matchId, BigDecimal.valueOf(25.5));

        User user = new User(userId, "test@mail.com", "pw", Role.USER);
        when(userService.getUser(userId)).thenReturn(Optional.of(user));
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        // Act + Assert
    //   IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
      //          () -> ticketService.buyTicket(request));

  //      assertEquals("Match not found", ex.getMessage());
        verify(ticketRepository, never()).save(any());
    }

    @Test
    void getTicket_ShouldReturnTicket() {
        // Arrange
        Long ticketId = 1L;
        Long userId = 1L;
        UserEntity user = new UserEntity(userId, "test@mail.com", "secret", RoleEntity.USER);
        MatchEntity matchEntity = MatchEntity.builder()
                .id(1L)
                .homeTeam(TeamEntity.builder().id(1L).name("Team A").logo("logoA").build())
                .awayTeam(TeamEntity.builder().id(2L).name("Team B").logo("logoB").build())
                .stadium(StadiumEntity.builder().id(3L).name("Stadium").image("image").capacity(100L).build())
                .soldTickets(5L).build();
        TicketEntity entity = TicketEntity.builder()
                .id(ticketId)
                .price(BigDecimal.valueOf(25.5))
                .user(user)
                .match(matchEntity)
                .purchaseDate(LocalDateTime.now())
                .build();
        when(ticketRepository.findById(ticketId)).thenReturn(Optional.of(entity));


        // Act
        Optional<Ticket> result = ticketService.getTicket(ticketId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(ticketId, result.get().getId());
    }
}