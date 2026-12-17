package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.ring.BigDecimalRing
import java.math.BigDecimal

class BigDecimalRingTests {

    @Test
    fun `the addition is exact`() {
        assertEquals(
            BigDecimal("0.6"),
            BigDecimalRing.addition.over(BigDecimal("0.1"), BigDecimal("0.2"), BigDecimal("0.3")),
        )
        assertEquals(BigDecimal.ZERO, BigDecimalRing.addition.over(emptyList()))
        assertEquals(BigDecimal("-1.50"), BigDecimalRing.addition.inverse.over(BigDecimal("1.50")))
    }

    @Test
    fun `the multiplication keeps every digit of the scale`() {
        assertEquals(BigDecimal("3.000"), BigDecimalRing.multiplication.over(BigDecimal("1.50"), BigDecimal("2.0")))
        assertEquals(BigDecimal.ONE, BigDecimalRing.multiplication.over(emptyList()))
    }

    @Test
    fun `a product with a zero of another scale is still zero`() {
        assertEquals(0, BigDecimalRing.multiplication.over(BigDecimal("0.00"), BigDecimal("5")).signum())
    }
}
