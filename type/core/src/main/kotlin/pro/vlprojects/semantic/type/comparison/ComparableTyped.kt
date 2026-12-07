package pro.vlprojects.semantic.type.comparison

import pro.vlprojects.semantic.type.Typed
import java.io.Serializable

public interface ComparableTyped<V> : Typed<V>, Comparable<Typed<V>> where V : Serializable, V : Comparable<V> {
    override fun compareTo(other: Typed<V>): Int = this.value.compareTo(other.value)
}
