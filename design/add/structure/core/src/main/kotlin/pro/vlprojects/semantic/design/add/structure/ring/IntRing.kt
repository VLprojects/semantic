package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.AbelianGroup
import pro.vlprojects.semantic.design.add.structure.group.CommutativeMonoid
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * IntRing is the [CommutativeRing] of `Int` with its arithmetic: residues modulo `2³²`, as `Int.plus` and
 * `Int.times` wrap on overflow and keep every law. `Math.addExact` throws instead, so it is no operation.
 *
 * ```kotlin
 * IntRing.addition.over(1, 2, 3) // 6
 * IntRing.addition.over(Int.MAX_VALUE, 1) // Int.MIN_VALUE: the residue modulo 2³²
 * IntRing.multiplication.over(emptyList()) // 1
 * ```
 */
public object IntRing : CommutativeRing<Int> by CommutativeRing.of(
    addition = AbelianGroup.of(operation = Int::plus, neutral = 0, inverse = UnaryOperation(Int::unaryMinus)),
    multiplication = CommutativeMonoid.of(operation = Int::times, neutral = 1),
)
