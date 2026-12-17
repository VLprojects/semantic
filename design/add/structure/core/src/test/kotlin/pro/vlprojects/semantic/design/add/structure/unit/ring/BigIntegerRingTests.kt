package pro.vlprojects.semantic.design.add.structure.unit.ring

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.design.add.structure.ring.BigIntegerRing
import java.math.BigInteger

class BigIntegerRingTests {

    @Test
    fun `the addition sums from zero and negates`() {
        assertEquals(BigInteger.valueOf(6), BigIntegerRing.addition.over((1..3).map(Int::toBigInteger)))
        assertEquals(BigInteger.ZERO, BigIntegerRing.addition.over(emptyList()))
        assertEquals(BigInteger.valueOf(-7), BigIntegerRing.addition.inverse.over(BigInteger.valueOf(7)))
    }

    @Test
    fun `the multiplication does not overflow`() {
        assertEquals(
            BigInteger("265252859812191058636308480000000"),
            BigIntegerRing.multiplication.over((1..30).map(Int::toBigInteger)),
        )
        assertEquals(BigInteger.ONE, BigIntegerRing.multiplication.over(emptyList()))
    }
}
