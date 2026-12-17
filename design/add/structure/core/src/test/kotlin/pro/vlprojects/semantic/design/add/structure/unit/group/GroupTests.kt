package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.group.Group
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

class GroupTests {

    @Test
    fun `a group built by the factory holds its operation, neutral element and inverse`() {
        assertEquals(listOf(1, 0, 2), reorders.over(swap, reorders.neutral))
        assertEquals(listOf(0, 1, 2), reorders.neutral)
        assertEquals(listOf(2, 0, 1), reorders.inverse.over(rotate))
    }

    @Test
    fun `an element joined with its inverse gives the neutral element`() {
        assertEquals(reorders.neutral, reorders.over(rotate, reorders.inverse.over(rotate)))
        assertEquals(reorders.neutral, reorders.over(reorders.inverse.over(rotate), rotate))
    }

    @Test
    fun `a change is reversed by its inverse`() {
        assertEquals(swap, reorders.over(swap, rotate, reorders.inverse.over(rotate)))
    }

    @Test
    fun `the inverse of a composition reverses the order`() {
        assertEquals(
            reorders.inverse.over(reorders.over(swap, rotate)),
            reorders.over(reorders.inverse.over(rotate), reorders.inverse.over(swap)),
        )
    }

    @Test
    fun `a group keeps the order of a non-commutative operation`() {
        assertNotEquals(reorders.over(swap, rotate), reorders.over(rotate, swap))
    }

    @Test
    fun `a group over no operands gives the neutral element`() {
        assertEquals(reorders.neutral, reorders.over(emptyList<List<Int>>()))
    }

    private val swap = listOf(1, 0, 2)

    private val rotate = listOf(1, 2, 0)

    private val reorders = Group.of<List<Int>>(
        operation = { first, second -> first.map(second::get) },
        neutral = listOf(0, 1, 2),
        inverse = UnaryOperation { order -> order.indices.sortedBy(order::get) },
    )
}
