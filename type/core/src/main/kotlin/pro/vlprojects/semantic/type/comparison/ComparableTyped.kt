package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed
import java.io.Serializable

public interface ComparableTyped<T : Typed<V>, V> : Typed<V>, Comparable<T> where V : Serializable, V : Comparable<V> {
    override fun compareTo(other: T): Int = this.value.compareTo(other.value)
}
