package pro.vlprojects.semantic.idiom.predicate.unary.standard

internal data class Equality(val value: Any) : StandardPredicate<Any?>(), EnumeratedPredicate {

    override val expression get() = "is equal to $value"

    override val acceptedValues get() = setOf(value)

    override fun evaluate(target: Any?): Boolean = value == target
}
