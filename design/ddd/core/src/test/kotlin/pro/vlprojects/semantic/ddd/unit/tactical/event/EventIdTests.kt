package pro.vlprojects.semantic.ddd.unit.tactical.event

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.ddd.tactical.event.EventId
import java.util.UUID

class EventIdTests {

    private val uuid = UUID.fromString("0192f0c4-0000-7000-8000-000000000001")

    @Test
    fun `event ids with one value are equal`() {
        assertEquals(EventId.of(uuid), EventId.of(uuid))
        assertEquals(EventId.of(uuid).hashCode(), EventId.of(uuid).hashCode())
    }

    @Test
    fun `new event ids differ`() {
        assertNotEquals(EventId.new(), EventId.new())
    }

    @Test
    fun `an event id shows its value`() {
        assertEquals(uuid.toString(), EventId.of(uuid).toString())
    }
}
