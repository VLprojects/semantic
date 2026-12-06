package pro.vlprojects.semantic.type

public abstract class TypedFactory<T : Typed<V>, V : Any>(
    private val creator: (V) -> T,
    private val parser: (String) -> V,
    private val formatter: (V) -> String = Any::toString,
) {

    public fun of(value: V): T = this.creator(value)

    public fun parse(text: String): T = text
        .let(this.parser)
        .let(::of)

    public fun format(typed: T): String = typed.value.let(this.formatter)
}
