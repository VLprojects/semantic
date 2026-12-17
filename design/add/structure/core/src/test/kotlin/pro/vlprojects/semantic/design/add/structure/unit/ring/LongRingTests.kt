package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.ring.LongRing

class LongRingTests {

    @Test
    fun `the addition sums from zero and negates`() {
        assertEquals(600L, LongRing.addition.over(listOf(100L, 200L, 300L)))
        assertEquals(0L, LongRing.addition.over(emptyList()))
        assertEquals(-150L, LongRing.addition.inverse.over(150L))
    }

    @Test
    fun `the multiplication repeats a factor`() {
        assertEquals(1024L, LongRing.multiplication.repeat(times = 9).over(2L))
        assertEquals(1L, LongRing.multiplication.over(emptyList()))
    }

    @Test
    fun `the arithmetic wraps modulo two to the sixty-fourth`() {
        assertEquals(Long.MIN_VALUE, LongRing.addition.over(Long.MAX_VALUE, 1L))
    }
}
