package pro.vlprojects.semantic.type.spring.data.jpa.acceptance

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Ticket(
    @EmbeddedId
    val id: TicketId,
    val concertId: ConcertId,
    val seat: Seat,
)
