package fontys.sem3.individual.backend.controller;

import fontys.sem3.individual.backend.business.ITicketService;
import fontys.sem3.individual.backend.business.IUserService;
import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.domain.User;
import fontys.sem3.individual.backend.domain.request.BuyTicketRequest;
import fontys.sem3.individual.backend.domain.response.BuyTicketResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

//@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/tickets")
@AllArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class TicketController {

    private final ITicketService ticketService;
    private final IUserService userService;

    @PostMapping("/buy")
    public ResponseEntity<BuyTicketResponse> buyTicket(@RequestBody @Valid BuyTicketRequest buyTicketRequest) {
        Optional<User> user = userService.getUser(buyTicketRequest.getUserId());
        if (user.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        BuyTicketResponse response = ticketService.buyTicket(buyTicketRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable(value = "id") final Long id)
    {
        Optional<Ticket> optionalTicket = ticketService.getTicket(id);
        if (optionalTicket.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().body(optionalTicket.get());
    }

}
