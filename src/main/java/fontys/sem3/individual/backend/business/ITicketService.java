package fontys.sem3.individual.backend.business;

import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.domain.request.BuyTicketRequest;
import fontys.sem3.individual.backend.domain.response.BuyTicketResponse;

import java.util.Optional;

public interface ITicketService {
    BuyTicketResponse buyTicket(BuyTicketRequest buyTicketRequest);
    Optional<Ticket> GetTicket(Long id);
}
