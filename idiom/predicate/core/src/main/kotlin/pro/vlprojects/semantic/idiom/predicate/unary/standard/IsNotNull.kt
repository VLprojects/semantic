package pro.vlprojects.semantic.idiom.predicate.unary.standard

internal data object IsNotNull : StandardPredicate<Any?>() {
    override val expression = "is not null"

    override fun evaluate(target: Any?): Boolean = target != null
}
