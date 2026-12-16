package pro.vlprojects.semantic.idiom.predicate.standard

internal data object Always : StandardPredicate<Any?>() {
    override val expression = "always"

    override fun evaluate(target: Any?): Boolean = true
}
