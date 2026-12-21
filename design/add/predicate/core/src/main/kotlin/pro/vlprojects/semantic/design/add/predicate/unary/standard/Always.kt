package pro.vlprojects.semantic.design.add.predicate.unary.standard

internal data object Always : StandardPredicate<Any?>() {
    override val expression = "always"

    override fun evaluate(target: Any?): Boolean = true
}
