package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed

public interface TypedComparable<T> : Comparable<T> where T : TypedComparable<T>, T : Typed<Comparable<*>> {

    // The bound on T keeps both values of one comparable type: the cast only names it.
    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: T): Int = (this as T)
        .value
        .let { value -> value as Comparable<Any> }
        .compareTo(other.value)
}
