package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import pro.vlprojects.semantic.design.add.structure.ring.KleeneAlgebra

class KleeneAlgebraTests {

    @Test
    fun `the star of zero is one and takes no star`() {
        var stars = 0
        val counting = KleeneAlgebra.of(
            addition = BoundedSemilattice.of(operation = Semilattice<Boolean>(Boolean::or), neutral = false),
            multiplication = Monoid.of(operation = Boolean::and, neutral = true),
            star = UnaryOperation { _ ->
                stars++
                true
            },
        )

        assertEquals(true, counting.star.over(false))
        assertEquals(0, stars)
    }

    @Test
    fun `the star of a matrix holds the shortest distance between every pair of vertices`() {
        val distances = KleeneAlgebra
            .ofMatrices(shortest, size = 4)
            .star
            .over(roads)

        assertEquals(
            listOf(
                listOf(0.0, 4.0, 3.0, 6.0),
                listOf(INFINITY, 0.0, INFINITY, 2.0),
                listOf(INFINITY, 1.0, 0.0, 3.0),
                listOf(INFINITY, INFINITY, INFINITY, 0.0),
            ),
            distances,
        )
    }

    @Test
    fun `another dioid over the same edges answers another question`() {
        val widest = KleeneAlgebra.of(
            addition = BoundedSemilattice.of(operation = Semilattice<Double>(::maxOf), neutral = 0.0),
            multiplication = Monoid.of(operation = ::minOf, neutral = INFINITY),
            star = UnaryOperation { INFINITY },
        )
        val widths = roads.map { row ->
            row.map { length ->
                when (length) {
                    INFINITY -> 0.0
                    else -> length
                }
            }
        }

        val bottlenecks = KleeneAlgebra
            .ofMatrices(widest, size = 4)
            .star
            .over(widths)

        assertEquals(3.0, bottlenecks[0][3])
    }

    @Test
    fun `the star of a matrix unfolds`() {
        val matrices = KleeneAlgebra.ofMatrices(shortest, size = 4)
        val closure = matrices.star.over(roads)

        assertEquals(
            closure,
            matrices.addition.over(matrices.multiplication.neutral, matrices.multiplication.over(roads, closure)),
        )
    }

    private val shortest = KleeneAlgebra.of(
        addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = INFINITY),
        multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
        star = UnaryOperation { 0.0 },
    )

    private val roads = listOf(
        listOf(INFINITY, 5.0, 3.0, INFINITY),
        listOf(INFINITY, INFINITY, INFINITY, 2.0),
        listOf(INFINITY, 1.0, INFINITY, 4.0),
        listOf(INFINITY, INFINITY, INFINITY, INFINITY),
    )

    private companion object {
        const val INFINITY = Double.POSITIVE_INFINITY
    }
}
