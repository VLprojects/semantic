package pro.vlprojects.semantic.type.simple.spring.data.jpa.acceptance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.acceptance.Database.runInTransaction
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import jakarta.persistence.EntityManager

class TicketRepositoryTests {

    private val ticketId = TicketId.of(sequence.incrementAndGet())

    private val concertId = ConcertId.of(UUID.randomUUID())

    private val seat = Seat.of(UUID.randomUUID().toString())

    @Test
    fun `a saved ticket is found by an identifier parsed from text`() {
        runInTransaction { createTickets().save(Ticket(ticketId, concertId, seat)) }

        val found = runInTransaction { createTickets().findById(TicketId.parse(ticketId.toString())) }

        assertEquals(concertId, found.get().concertId)
    }

    @Test
    fun `tickets are found by the concert they refer to`() {
        val otherTicketId = TicketId.of(sequence.incrementAndGet())
        runInTransaction {
            createTickets().save(Ticket(ticketId, concertId, seat))
            createTickets().save(Ticket(otherTicketId, ConcertId.of(UUID.randomUUID()), Seat.of("B2")))
        }

        val found = runInTransaction {
            createTickets()
                .findAllByConcertId(concertId)
                .map(Ticket::id)
        }

        assertEquals(listOf(ticketId), found)
    }

    @Test
    fun `tickets are found by a typed field stored through a converter`() {
        val otherTicketId = TicketId.of(sequence.incrementAndGet())
        runInTransaction {
            createTickets().save(Ticket(ticketId, concertId, seat))
            createTickets().save(Ticket(otherTicketId, concertId, Seat.of("B2")))
        }

        val found = runInTransaction {
            createTickets()
                .findAllBySeat(seat)
                .map(Ticket::id)
        }

        assertEquals(listOf(ticketId), found)
    }

    @Test
    fun `a ticket that is not saved does not exist`() {
        val exists = runInTransaction { createTickets().existsById(ticketId) }

        assertFalse(exists)
    }

    private fun EntityManager.createTickets() = JpaRepositoryFactory(this).getRepository(TicketRepository::class.java)

    companion object {

        private val sequence = AtomicLong()
    }
}
