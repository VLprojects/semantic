package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.ring.IntRing

class IntRingTests {

    @Test
    fun `the addition sums from zero and negates`() {
        assertEquals(6, IntRing.addition.over(1, 2, 3))
        assertEquals(0, IntRing.addition.over(emptyList()))
        assertEquals(-5, IntRing.addition.inverse.over(5))
    }

    @Test
    fun `the multiplication multiplies from one`() {
        assertEquals(24, IntRing.multiplication.over(2, 3, 4))
        assertEquals(1, IntRing.multiplication.over(emptyList()))
    }

    @Test
    fun `the arithmetic wraps modulo two to the thirty-second`() {
        assertEquals(Int.MIN_VALUE, IntRing.addition.over(Int.MAX_VALUE, 1))
        assertEquals(0, IntRing.multiplication.repeat(times = 31).over(2))
    }

    @Test
    fun `a product stops at zero`() {
        assertEquals(0, IntRing.multiplication.over(3, 0, 5))
    }
}
