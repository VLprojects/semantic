package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import java.math.BigInteger

/**
 * BigIntegerRing is the [CommutativeRing] of `BigInteger`: the integers `ℤ` themselves, with no overflow.
 *
 * ```kotlin
 * BigIntegerRing.multiplication.over((1..30).map(Int::toBigInteger)) // 30!
 * BigIntegerRing.addition.over(emptyList()) // BigInteger.ZERO
 * ```
 */
public object BigIntegerRing : CommutativeRing<BigInteger> by CommutativeRing.of(
    addition = AbelianGroup.of(
        operation = BigInteger::add,
        neutral = BigInteger.ZERO,
        inverse = UnaryOperation(BigInteger::negate),
    ),
    multiplication = CommutativeMonoid.of(operation = BigInteger::multiply, neutral = BigInteger.ONE),
)
