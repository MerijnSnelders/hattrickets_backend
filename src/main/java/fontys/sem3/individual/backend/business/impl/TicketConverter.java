package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import lombok.NoArgsConstructor;

@NoArgsConstructor
final class TicketConverter {
    public static Ticket convertTicket(TicketEntity ticketEntity) {
        return Ticket.builder()
                .id(ticketEntity.getId())
                .user(UserConverter.convertUser(ticketEntity.getUser()))
                .matchId(ticketEntity.getMatchId())
                .price(ticketEntity.getPrice())
                .purchaseDate(ticketEntity.getPurchaseDate())
                .build();
    }
}
