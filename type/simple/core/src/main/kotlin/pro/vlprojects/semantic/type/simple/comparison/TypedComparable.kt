package pro.vlprojects.semantic.type.simple.comparison

import pro.vlprojects.semantic.type.simple.Typed

public interface TypedComparable<T> : Comparable<T> where T : TypedComparable<T>, T : Typed<Comparable<*>> {

    override fun compareTo(other: T): Int {
        // The bound on T keeps both values of one comparable type: the cast only names it.
        @Suppress("UNCHECKED_CAST")
        val value = (this as T).value as Comparable<Any>
        return value.compareTo(other.value)
    }
}
