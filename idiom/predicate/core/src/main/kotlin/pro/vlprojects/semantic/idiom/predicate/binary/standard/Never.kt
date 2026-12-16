package pro.vlprojects.semantic.idiom.predicate.binary.standard

internal data object Never : StandardPredicate<Any?, Any?>() {
    override val expression = "never"

    override fun evaluate(first: Any?, second: Any?): Boolean = false
}
