package pro.vlprojects.semantic.type.factory

import pro.vlprojects.semantic.type.Typed

public abstract class TypedFactory<T : Typed<V>, V : Any>(
    private val transform: (V) -> T,
    private val convert: (String) -> V,
) {

    public fun of(value: V): T = this.transform(value)

    public fun ofOrNull(value: V): T? = try {
        this.of(value)
    } catch (exception: Exception) {
        null
    }

    public fun ofOrDefault(value: V, defaultValue: T): T = this.ofOrNull(value) ?: defaultValue

    public inline fun ofOrElse(value: V, defaultValue: () -> T): T = this.ofOrNull(value) ?: defaultValue()

    public fun parse(value: String): T = value
        .let(this.convert)
        .let(::of)

    public fun parseOrNull(value: String): T? = try {
        this.parse(value)
    } catch (exception: Exception) {
        null
    }

    public fun parseOrDefault(value: String, defaultValue: T): T = this.parseOrNull(value) ?: defaultValue

    public inline fun parseOrElse(value: String, defaultValue: () -> T): T = this.parseOrNull(value) ?: defaultValue()
}
