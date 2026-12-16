package pro.vlprojects.semantic.idiom.predicate.standard

internal data class Equality(val value: Any) : StandardPredicate<Any?>() {
    override val expression get() = "isEqualTo($value)"

    override fun evaluate(target: Any?): Boolean = value == target
}
