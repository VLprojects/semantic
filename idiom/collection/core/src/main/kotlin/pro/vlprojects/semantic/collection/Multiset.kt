package pro.vlprojects.semantic.collection

/**
 * A multiset is a collection whose elements may occur many times and keep no order: each element has a
 * count of its occurrences, at least one. `{a: 3, b: 2}` stands for `a, a, a, b, b`, as Guava
 * `Multiset` does.
 *
 * Every count is checked when the multiset is built, so a multiset is always valid. Occurrences are
 * not stored: the iterator repeats each element lazily, and [count], [elements] and [entries] give
 * the counts without iterating.
 *
 * ```kotlin
 * val cart = Multiset.of("apple" to 3, "pear" to 2)
 *
 * cart.count("apple") // 3
 * cart.size // 5
 * cart.elements // [apple, pear]
 * for ((element, count) in cart.entries) { ... }
 * ```
 */
public class Multiset<A> private constructor(private val cardinalityMap: Map<A, Int>) : AbstractCollection<A>() {

    /** All occurrences, `Int.MAX_VALUE` at most, as Guava `Multiset.size` saturates. */
    override val size: Int = cardinalityMap.values
        .sumOf(Int::toLong)
        .coerceAtMost(Int.MAX_VALUE.toLong())
        .toInt()

    /** Each element once. */
    public val elements: Set<A> = cardinalityMap.keys

    /** Each element once with its count, as `Map.entries`. */
    public val entries: Set<Entry<A>> = cardinalityMap
        .map { (element, count) -> Entry(element, count) }
        .toSet()

    /** `O(1)`; zero for an element that does not occur. */
    public fun count(element: A): Int = cardinalityMap[element] ?: 0

    override fun contains(element: A): Boolean = element in cardinalityMap

    override fun iterator(): Iterator<A> = cardinalityMap
        .asSequence()
        .flatMap { (element, count) -> generateSequence { element }.take(count) }
        .iterator()

    override fun equals(other: Any?): Boolean = other is Multiset<*> && cardinalityMap == other.cardinalityMap

    override fun hashCode(): Int = cardinalityMap.hashCode()

    override fun toString(): String = "Multiset$cardinalityMap"

    public class Entry<A>(public val element: A, public val count: Int) {

        public operator fun component1(): A = element

        public operator fun component2(): Int = count

        override fun equals(other: Any?): Boolean =
            other is Entry<*> && element == other.element && count == other.count

        override fun hashCode(): Int = 31 * element.hashCode() + count

        override fun toString(): String = "$element x $count"
    }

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
