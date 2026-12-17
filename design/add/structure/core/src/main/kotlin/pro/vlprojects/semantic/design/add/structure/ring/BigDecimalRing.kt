package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation
import java.math.BigDecimal

/**
 * BigDecimalRing is the [CommutativeRing] of `BigDecimal` with exact arithmetic: `add` and `multiply` with
 * no `MathContext`, as rounding on a step breaks associativity. A scale only grows, `1.50 · 2.0 = 3.000`.
 *
 * `BigDecimal.equals` compares scales, `0.00 ≠ 0`, so a product stops early only at a zero of scale `0`;
 * any other zero takes all the operations and gives the same value.
 *
 * ```kotlin
 * BigDecimalRing.addition.over(payments.map(Payment::amount)) // the exact sum, BigDecimal.ZERO for none
 * BigDecimalRing.multiplication.over(price, quantity.toBigDecimal()) // price · quantity
 * ```
 */
public object BigDecimalRing : CommutativeRing<BigDecimal> by CommutativeRing.of(
    addition = AbelianGroup.of(
        operation = BigDecimal::add,
        neutral = BigDecimal.ZERO,
        inverse = UnaryOperation(BigDecimal::negate),
    ),
    multiplication = CommutativeMonoid.of(operation = BigDecimal::multiply, neutral = BigDecimal.ONE),
)
