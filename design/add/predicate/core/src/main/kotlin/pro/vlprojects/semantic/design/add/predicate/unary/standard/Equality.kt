package pro.vlprojects.semantic.design.add.predicate.unary.standard

internal data class Equality(val value: Any) : StandardPredicate<Any?>() {
    override val expression get() = "is equal to $value"

    override fun evaluate(target: Any?): Boolean = value == target
}
