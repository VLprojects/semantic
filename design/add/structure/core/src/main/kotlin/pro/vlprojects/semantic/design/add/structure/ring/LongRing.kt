package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * LongRing is the [CommutativeRing] of `Long` with its arithmetic: residues modulo `2⁶⁴`, as `Long.plus`
 * and `Long.times` wrap on overflow and keep every law.
 *
 * ```kotlin
 * LongRing.addition.over(cart.map(CartLine::cents)) // the total in cents, 0 for an empty cart
 * LongRing.addition.inverse.over(refund) // −refund
 * LongRing.multiplication.repeat(times = 9).over(2L) // 2¹⁰ in six operations instead of nine
 * ```
 */
public object LongRing : CommutativeRing<Long> by CommutativeRing.of(
    addition = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus)),
    multiplication = CommutativeMonoid.of(operation = Long::times, neutral = 1L),
)
