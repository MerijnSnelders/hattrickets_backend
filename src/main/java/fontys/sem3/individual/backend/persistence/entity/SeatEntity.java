package fontys.sem3.individual.backend.persistence.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Seat")
public class SeatEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "match_id")
    private MatchEntity match;
    @Column(name = "is_reserved")
    private boolean isReserved;
    @ManyToOne()
    @JoinColumn(name = "ticket_id")
    private TicketEntity ticket;
    @Column(name = "seat_row")
    private String row;
    @Column(name = "seat_index")
    private int seatIndex;
}
