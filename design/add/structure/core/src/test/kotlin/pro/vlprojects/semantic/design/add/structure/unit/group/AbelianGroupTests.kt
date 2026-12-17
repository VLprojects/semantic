package pro.vlprojects.semantic.design.add.structure.unit.group

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.collection.Multiset
import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

class AbelianGroupTests {

    @Test
    fun `an abelian group built by the factory holds its operation, neutral element and inverse`() {
        assertEquals(70L, balance.over(100L, -30L))
        assertEquals(0L, balance.neutral)
        assertEquals(-100L, balance.inverse.over(100L))
    }

    @Test
    fun `a change is reversed in any order`() {
        assertEquals(-30L, balance.over(100L, -30L, balance.inverse.over(100L)))
        assertEquals(-30L, balance.over(balance.inverse.over(100L), -30L, 100L))
    }

    @Test
    fun `the inverse of a sum is the sum of the inverses in any order`() {
        assertEquals(
            balance.inverse.over(balance.over(100L, -30L)),
            balance.over(balance.inverse.over(100L), balance.inverse.over(-30L)),
        )
    }

    @Test
    fun `an abelian group folds a multiset by counts and no operands to the neutral element`() {
        assertEquals(50_000_597L, balance.over(Multiset.of(199L to 3, 50L to 1_000_000)))
        assertEquals(0L, balance.over(emptyList()))
    }

    private val balance = AbelianGroup.of(
        operation = Long::plus,
        neutral = 0L,
        inverse = UnaryOperation(Long::unaryMinus),
    )
}
