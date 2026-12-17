package pro.vlprojects.semantic.design.add.structure.unit.action

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.action.Torsor
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.operation.Action
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import java.time.Duration
import java.time.Instant

class TorsorTests {

    @Test
    fun `the difference moves one point to the other`() {
        assertEquals(finishedAt, time.translation.over(time.difference(finishedAt, startedAt), startedAt))
    }

    @Test
    fun `the differences of a path add up to the difference of its ends`() {
        val deliveredAt = finishedAt.plus(Duration.ofMinutes(5))

        assertEquals(
            time.difference(deliveredAt, startedAt),
            time.group.over(time.difference(deliveredAt, finishedAt), time.difference(finishedAt, startedAt)),
        )
    }

    @Test
    fun `translations compose as the group operation`() {
        val hour = Duration.ofHours(1)
        val minute = Duration.ofMinutes(1)

        assertEquals(
            time.translation.over(time.group.over(hour, minute), startedAt),
            time.translation.over(hour, time.translation.over(minute, startedAt)),
        )
    }

    @Test
    fun `a translation by the neutral element and the difference of a point with itself take no operation`() {
        var operations = 0
        val counting = Torsor.of(
            group = durations,
            translation = Action { duration: Duration, instant: Instant ->
                operations++
                instant.plus(duration)
            },
            difference = { later: Instant, earlier: Instant ->
                operations++
                Duration.between(earlier, later)
            },
        )

        assertEquals(startedAt, counting.translation.over(Duration.ZERO, startedAt))
        assertEquals(Duration.ZERO, counting.difference(startedAt, startedAt))
        assertEquals(0, operations)
        assertEquals(Duration.ofSeconds(90), counting.difference(finishedAt, startedAt))
        assertEquals(1, operations)
    }

    private val startedAt = Instant.parse("2026-12-17T10:00:00Z")

    private val finishedAt = Instant.parse("2026-12-17T10:01:30Z")

    private val durations = AbelianGroup.of(
        operation = Duration::plus,
        neutral = Duration.ZERO,
        inverse = UnaryOperation(Duration::negated),
    )

    private val time = Torsor.of(
        group = durations,
        translation = Action { duration: Duration, instant: Instant -> instant.plus(duration) },
        difference = { later: Instant, earlier: Instant -> Duration.between(earlier, later) },
    )
}
