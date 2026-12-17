package pro.vlprojects.semantic.design.add.structure.collection

/**
 * A multiset is a set whose elements may occur many times: each element has a count of its
 * occurrences, at least one. `{a: 3, b: 2}` stands for `a, a, a, b, b` and keeps no order, as Guava
 * `Multiset` does.
 *
 * Every count is checked when the multiset is built, so a multiset is always valid.
 *
 * ```kotlin
 * val cart = Multiset.of(price199 to 3, price50 to 1_000_000)
 *
 * cart.count(price199) // 3
 * cart.count(price10) // 0
 * ```
 */
public class Multiset<A> private constructor(public val counts: Map<A, Int>) {

    public fun count(element: A): Int = counts[element] ?: 0

    override fun equals(other: Any?): Boolean = other is Multiset<*> && counts == other.counts

    override fun hashCode(): Int = counts.hashCode()

    override fun toString(): String = "Multiset$counts"

    public companion object Factory {

        /** Counts of one element listed twice are added: `of(a to 1, a to 2)` is `{a: 3}`. */
        public fun <A> of(vararg counts: Pair<A, Int>): Multiset<A> = counts
            .onEach { (element, count) -> requirePositive(element, count) }
            .groupingBy(Pair<A, Int>::first)
            .fold(0) { total, (_, count) -> total + count }
            .let(::Multiset)

        public fun <A> of(counts: Map<A, Int>): Multiset<A> = counts
            .onEach { (element, count) -> requirePositive(element, count) }
            .toMap()
            .let(::Multiset)

        private fun <A> requirePositive(element: A, count: Int) =
            require(count >= 1) { "A count of an element must be positive, [element: $element, count: $count]" }
    }
}
