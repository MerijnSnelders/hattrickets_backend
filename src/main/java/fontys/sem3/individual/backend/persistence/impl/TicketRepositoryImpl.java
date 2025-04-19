package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.IMatchJpaRepository;
import fontys.sem3.individual.backend.persistence.ITicketJpaRepository;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.MatchEntity;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TicketRepositoryImpl implements ITicketRepository {
    private final ITicketJpaRepository jpaRepository;
    private final IMatchJpaRepository matchRepository;

    @Override
    @Transactional
    public Long buyTicket(TicketEntity ticket) {
        MatchEntity match = matchRepository.findById(ticket.getMatch().getId())
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));
        Long currentSold = match.getSoldTickets() != null ? match.getSoldTickets() : 0L;
        match.setSoldTickets(currentSold + 1);
        ticket.setMatch(match);
        TicketEntity savedTicket = jpaRepository.save(ticket);
        return savedTicket.getId();
    }

    @Override
    public Optional<TicketEntity> getTicket(Long id) {
        return jpaRepository.findById(id);
    }
}

