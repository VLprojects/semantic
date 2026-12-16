package pro.vlprojects.semantic.idiom.predicate.standard

internal data object Never : StandardPredicate<Any?>() {
    override val expression = "never"

    override fun evaluate(target: Any?): Boolean = false
}
