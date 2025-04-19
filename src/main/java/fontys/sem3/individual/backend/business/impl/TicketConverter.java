package fontys.sem3.individual.backend.business.impl;

import fontys.sem3.individual.backend.domain.Match;
import fontys.sem3.individual.backend.domain.Stadium;
import fontys.sem3.individual.backend.domain.Team;
import fontys.sem3.individual.backend.domain.Ticket;
import fontys.sem3.individual.backend.persistence.entity.TicketEntity;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
final class TicketConverter {
    public static Ticket convertTicket(TicketEntity ticketEntity) {
        return Ticket.builder()
                .id(ticketEntity.getId())
                .user(UserConverter.convertUser(ticketEntity.getUser()))
                .match(Match.builder()
                        .id(ticketEntity.getMatch().getId())
                        .homeTeam(Team.builder()
                                .id(ticketEntity.getMatch().getHomeTeam().getId())
                                .name(ticketEntity.getMatch().getHomeTeam().getName())
                                .logo(ticketEntity.getMatch().getHomeTeam().getLogo())
                                .build())
                        .awayTeam(Team.builder()
                                .id(ticketEntity.getMatch().getAwayTeam().getId())
                                .name(ticketEntity.getMatch().getAwayTeam().getName())
                                .logo(ticketEntity.getMatch().getAwayTeam().getLogo())
                                .build())
                        .stadium(Stadium.builder()
                                .id(ticketEntity.getMatch().getStadium().getId())
                                .name(ticketEntity.getMatch().getStadium().getName())
                                .image(ticketEntity.getMatch().getStadium().getImage())
                                .capacity(ticketEntity.getMatch().getStadium().getCapacity())
                                .build())
                        .soldTickets(ticketEntity.getMatch().getSoldTickets())
                        .date(ticketEntity.getMatch().getDate())
                        .build())
                .price(ticketEntity.getPrice())
                .purchaseDate(ticketEntity.getPurchaseDate())
                .build();
    }
}
