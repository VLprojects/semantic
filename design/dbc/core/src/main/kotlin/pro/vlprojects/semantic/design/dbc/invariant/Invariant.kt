package pro.vlprojects.semantic.design.dbc.invariant

public class Invariant<in T> private constructor(
    private val holds: T.() -> Boolean,
    private val message: T.() -> String,
) {

    public fun verify(target: T) {
        if (target.holds()) return

        throw target.message().let(::InvariantViolationException)
    }

    public companion object Factory {

        public fun <T> of(holds: T.() -> Boolean, message: T.() -> String): Invariant<T> = Invariant(holds, message)
    }
}
