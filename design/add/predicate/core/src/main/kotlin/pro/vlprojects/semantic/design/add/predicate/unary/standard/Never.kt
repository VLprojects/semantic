package pro.vlprojects.semantic.design.add.predicate.unary.standard

internal data object Never : StandardPredicate<Any?>() {
    override val expression = "never"

    override fun evaluate(target: Any?): Boolean = false
}
