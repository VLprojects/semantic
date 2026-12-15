package pro.vlprojects.semantic.type.spring.data.jpa.acceptance

import org.springframework.data.jpa.repository.JpaRepository

interface TicketRepository : JpaRepository<Ticket, TicketId> {

    fun findAllByConcertId(concertId: ConcertId): List<Ticket>

    fun findAllBySeat(seat: Seat): List<Ticket>
}
