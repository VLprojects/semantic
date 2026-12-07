package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed

public class TypedComparator<T : Typed<V>, V : Any>(private val order: Comparator<in V>) : Comparator<T> {

    override fun compare(first: T, second: T): Int = this.order.compare(first.value, second.value)
}
