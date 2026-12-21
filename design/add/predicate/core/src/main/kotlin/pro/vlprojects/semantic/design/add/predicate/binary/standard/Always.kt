package pro.vlprojects.semantic.design.add.predicate.binary.standard

internal data object Always : StandardPredicate<Any?, Any?>() {
    override val expression = "always"

    override fun evaluate(first: Any?, second: Any?): Boolean = true
}
