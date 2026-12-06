package pro.vlprojects.semantic.type

import java.io.Serializable

public abstract class TypedFactory<T : Typed<V>, V : Serializable>(private val creator: (V) -> T) {

    public fun of(value: V): T = this.creator(value)
}
