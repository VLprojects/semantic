package pro.vlprojects.semantic.type.simple.comparison

import pro.vlprojects.semantic.type.simple.Typed

public class TypedComparator<T : Typed<V>, V : Any> private constructor(
    private val comparator: Comparator<in V>,
) : Comparator<T> {

    override fun compare(first: T, second: T): Int = this.comparator.compare(first.value, second.value)

    public companion object Factory {

        public fun <T : Typed<V>, V : Any> of(comparator: Comparator<in V>): TypedComparator<T, V> =
            TypedComparator(comparator)

        public fun <T : Typed<V>, V : Comparable<V>> naturalOrder(): TypedComparator<T, V> = Comparator
            .naturalOrder<V>()
            .let(::of)

        public fun <T : Typed<V>, V : Comparable<V>> reverseOrder(): TypedComparator<T, V> = Comparator
            .reverseOrder<V>()
            .let(::of)
    }
}
