package pro.vlprojects.semantic.idiom.predicate.standard

internal data object IsNull : StandardPredicate<Any?>() {
    override val expression = "isNull"

    override fun evaluate(target: Any?): Boolean = target == null
}
