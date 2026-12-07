package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed

public fun <T : Typed<V>, V : Comparable<V>> compareByValue(): Comparator<T> = naturalOrder<V>().let(::compareByValue)

public fun <T : Typed<V>, V : Any> compareByValue(order: Comparator<in V>): Comparator<T> =
    compareBy(order) { typed -> typed.value }
