package fontys.sem3.individual.backend.persistence.impl;

import fontys.sem3.individual.backend.persistence.ITicketJpaRepository;
import fontys.sem3.individual.backend.persistence.ITicketRepository;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class TicketRepositoryImpl implements ITicketRepository {
    private final ITicketJpaRepository jpaRepository;

    @Override
    @Transactional
    public Long buyTicket(TicketEntity ticket) {
        TicketEntity savedTicket = jpaRepository.save(ticket);
        return savedTicket.getId();
    }

    @Override
    public Optional<TicketEntity> getTicket(Long id) {
        return jpaRepository.findById(id);
    }
}

