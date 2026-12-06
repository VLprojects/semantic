package pro.vlprojects.semantic.type

import java.io.Serializable

public abstract class TypedFactory<T : Typed<V>, V : Serializable>(
    private val transform: (V) -> T,
    private val decode: (String) -> V,
) {

    public fun of(value: V): T = this.transform(value)

    public fun parse(text: String): T = text
        .let(this.decode)
        .let(::of)
}
