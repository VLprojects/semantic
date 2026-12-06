package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed
import java.io.Serializable

public fun <T : Typed<V>, V> compareByValue(): Comparator<T> where V : Serializable, V : Comparable<V> =
    naturalOrder<V>().let(::compareByValue)

public fun <T : Typed<V>, V : Serializable> compareByValue(order: Comparator<in V>): Comparator<T> =
    compareBy(order) { typed -> typed.value }
