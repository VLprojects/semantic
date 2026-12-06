package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed
import java.io.Serializable

public abstract class TypedFactory<T : Typed<V>, V : Serializable>(
    private val transform: (V) -> T,
    private val convert: (String) -> V,
) {

    public fun of(value: V): T = this.transform(value)

    public fun parse(value: String): T = value
        .let(this.convert)
        .let(::of)
}
