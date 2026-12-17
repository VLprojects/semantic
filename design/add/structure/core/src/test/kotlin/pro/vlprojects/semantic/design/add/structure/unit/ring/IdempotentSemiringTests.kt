package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.ring.IdempotentSemiring

class IdempotentSemiringTests {

    @Test
    fun `a sum is the best of its terms and a duplicate changes nothing`() {
        assertEquals(3.0, shortest.addition.over(5.0, 3.0, 4.0))
        assertEquals(shortest.addition.over(5.0, 3.0), shortest.addition.over(5.0, 3.0, 3.0, 5.0))
    }

    @Test
    fun `addition orders the carrier with zero at the bottom`() {
        assertEquals(3.0, shortest.addition.over(3.0, 5.0))
        assertEquals(3.0, shortest.addition.over(shortest.addition.neutral, 3.0))
    }

    @Test
    fun `one choice of the dioid answers one path question`() {
        val routes = listOf(listOf(4.0, 2.0), listOf(1.0, 7.0), listOf(3.0, 3.0))

        assertEquals(6.0, shortest.addition.over(routes.map(shortest.multiplication::over)))
        assertEquals(3.0, widest.addition.over(routes.map(widest.multiplication::over)))
    }

    @Test
    fun `a path through a missing edge is no path`() {
        var operations = 0
        val counting = IdempotentSemiring.of(
            addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = INFINITY),
            multiplication = Monoid.of(
                operation = { left: Double, right: Double ->
                    operations++
                    left + right
                },
                neutral = 0.0,
            ),
        )

        assertEquals(INFINITY, counting.multiplication.over(listOf(2.0, INFINITY, 5.0, 7.0)))
        assertEquals(1, operations)
    }

    private val shortest = IdempotentSemiring.of(
        addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = INFINITY),
        multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
    )

    private val widest = IdempotentSemiring.of(
        addition = BoundedSemilattice.of(operation = Semilattice<Double>(::maxOf), neutral = 0.0),
        multiplication = Monoid.of(operation = ::minOf, neutral = INFINITY),
    )

    private companion object {
        const val INFINITY = Double.POSITIVE_INFINITY
    }
}
