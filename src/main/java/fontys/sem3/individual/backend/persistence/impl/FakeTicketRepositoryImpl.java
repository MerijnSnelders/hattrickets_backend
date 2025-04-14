package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import org.springframework.stereotype.Repository;

import java.util.Dictionary;
import java.util.Hashtable;
import java.util.Optional;

@Repository
public class FakeTicketRepositoryImpl {//implements ITicketRepository {

    private Dictionary<Long, TicketEntity> savedTickets;
    public FakeTicketRepositoryImpl() {savedTickets = new Hashtable<>();}
   // @Override
    public Long buyTicket(TicketEntity ticket) {
        ticket.setId(Long.valueOf(savedTickets.size() + 1));
        savedTickets.put(ticket.getId(), ticket);
        return ticket.getId();
    }

   // @Override
    public Optional<TicketEntity> getTicket(Long id) {
        return Optional.ofNullable(this.savedTickets.get(id));
    }
}
