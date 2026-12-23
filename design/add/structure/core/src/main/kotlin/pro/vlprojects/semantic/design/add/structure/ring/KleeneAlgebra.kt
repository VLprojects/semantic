package pro.vlprojects.semantic.design.add.structure.ring

import pro.vlprojects.semantic.design.add.structure.group.BoundedSemilattice
import pro.vlprojects.semantic.design.add.structure.group.Monoid
import pro.vlprojects.semantic.design.add.structure.group.Semilattice
import pro.vlprojects.semantic.design.add.structure.operation.UnaryOperation

/**
 * KleeneAlgebra is an algebraic structure `(K, +, ·, *, 0, 1)` such that `(K, +, ·, 0, 1)` is an
 * [IdempotentSemiring] and the star `a* = 1 + a + a² + …` sums all powers of `a`.
 *
 * Laws, for all `a, b, x ∈ K`, with the order `a ≤ b ⇔ a + b = b` of the [IdempotentSemiring]:
 * - the laws of an [IdempotentSemiring];
 * - unfolding: `1 + a · a* ≤ a*` and `1 + a* · a ≤ a*`;
 * - induction: `b + a · x ≤ x ⇒ a* · b ≤ x` and `b + x · a ≤ x ⇒ b · a* ≤ x`, so `a* · b` is the least
 *   solution of `x = b + a · x`.
 *
 * Consequences:
 * - the unfolding is an equality: `a* = 1 + a · a* = 1 + a* · a`;
 * - `0* = 1`, `1* = 1`, `(a*)* = a*`, `a* · a* = a*`, and `(a + b)* = a* · (b · a*)*`;
 * - square matrices over a Kleene algebra form a Kleene algebra, and the star of the matrix of edges
 *   holds the best path between every pair of vertices: one Floyd–Warshall method in `O(n³)` answers
 *   any path question of the dioid, see [Factory.ofMatrices];
 * - when `1` is the top, `1 + a = 1`, as with nonnegative lengths, widths or probabilities, a cycle never
 *   helps and `a* = 1`.
 *
 * Examples: `(min, +)` over nonnegative numbers with `+∞`, `a* = 0`; `(max, min)` with `a* = +∞`;
 * booleans with `∨` and `∧`, `a* = true`; binary relations with union, composition and the
 * reflexive-transitive closure; regular languages with union, concatenation and the star of a
 * regular expression.
 *
 * ```kotlin
 * val shortest = KleeneAlgebra.of(
 *     addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = Double.POSITIVE_INFINITY),
 *     multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
 *     star = UnaryOperation { 0.0 },
 * )
 *
 * KleeneAlgebra.ofMatrices(shortest, size = 3).star.over(roads) // the shortest distance between all cities
 * ```
 */
public interface KleeneAlgebra<A> : IdempotentSemiring<A> {

    public val star: UnaryOperation<A>

    public companion object Factory {

        /**
         * Its [multiplication] makes use of the zero element, as `0 · a = a · 0 = 0`, and its [star] of the
         * zero element is the one, as `0* = 1`:
         * - `multiplication.over(operands)` takes at most `n − 1` operations and none past the first zero,
         *   at the cost of one `equals` per operand;
         * - `multiplication.repeat(times).over(0)` takes no operation instead of `O(log times)`, at the cost
         *   of one `equals`;
         * - `star.over(0)` takes no star, at the cost of one `equals`.
         */
        public fun <A> of(
            addition: BoundedSemilattice<A>,
            multiplication: Monoid<A>,
            star: UnaryOperation<A>,
        ): KleeneAlgebra<A> = object : KleeneAlgebra<A> {
            private val semiring = IdempotentSemiring.of(addition, multiplication)

            override val addition = semiring.addition

            override val multiplication = semiring.multiplication

            override val star = UnaryOperation<A> { operand ->
                when (operand) {
                    addition.neutral -> multiplication.neutral
                    else -> star.over(operand)
                }
            }
        }

        /**
         * The Kleene algebra of square matrices of the given size over [entries], a matrix being the list of
         * its rows. Its addition is entrywise, its multiplication is the product of matrices, its zero is the
         * matrix of zeros and its one is the identity matrix. Its star is the Floyd–Warshall–Kleene method:
         * a path through the vertices `0..k` either avoids `k` or goes to `k`, loops at `k` any number of
         * times and leaves it, `d(i, j) + d(i, k) · d(k, k)* · d(k, j)`.
         *
         * For `n` vertices:
         * - `addition` takes `n²` operations;
         * - `multiplication` takes `n³` multiplications and `n²(n − 1)` additions of [entries];
         * - `star` takes `2n³` multiplications, `n³ + n²` additions and `n` stars of [entries], instead of
         *   summing the powers of the matrix;
         * - `star.over` of the matrix of zeros takes no star, at the cost of `n²` `equals`, as in [of].
         */
        public fun <A> ofMatrices(entries: KleeneAlgebra<A>, size: Int): KleeneAlgebra<List<List<A>>> = of(
            addition = BoundedSemilattice.of(
                operation = Semilattice(entries::addMatrices),
                neutral = entries.createZeroMatrix(size),
            ),
            multiplication = Monoid.of(
                operation = entries::multiplyMatrices,
                neutral = entries.createIdentityMatrix(size),
            ),
            star = UnaryOperation(entries::starMatrix),
        )
    }
}
