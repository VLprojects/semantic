package pro.vlprojects.semantic.idiom.predicate.unary.standard

internal data object IsNull : StandardPredicate<Any?>() {
    override val expression = "is null"

    override fun evaluate(target: Any?): Boolean = target == null
}
