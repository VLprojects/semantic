package pro.vlprojects.semantic.design.add.structure.unit.lattice

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.lattice.DistributiveLattice

class DistributiveLatticeTests {

    @Test
    fun `the meet distributes over the join`() {
        assertEquals(
            schedule.meet.over(7, schedule.join.over(3, 9)),
            schedule.join.over(schedule.meet.over(7, 3), schedule.meet.over(7, 9)),
        )
    }

    @Test
    fun `the join distributes over the meet`() {
        assertEquals(
            schedule.join.over(7, schedule.meet.over(3, 9)),
            schedule.meet.over(schedule.join.over(7, 3), schedule.join.over(7, 9)),
        )
    }

    @Test
    fun `sets with union and intersection distribute`() {
        val a = setOf(1, 2)
        val b = setOf(2, 3)
        val c = setOf(3, 4)

        assertEquals(
            sets.meet.over(a, sets.join.over(b, c)),
            sets.join.over(sets.meet.over(a, b), sets.meet.over(a, c)),
        )
    }

    private val schedule = DistributiveLattice.of<Int>(join = ::maxOf, meet = ::minOf)

    private val sets = DistributiveLattice.of<Set<Int>>(
        join = { left, right -> left + right },
        meet = { left, right -> left intersect right },
    )
}
