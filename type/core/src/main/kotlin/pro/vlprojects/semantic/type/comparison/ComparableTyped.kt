package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed

public interface ComparableTyped<V : Comparable<V>> : Typed<V>, Comparable<Typed<V>> {
    override fun compareTo(other: Typed<V>): Int = this.value.compareTo(other.value)
}
