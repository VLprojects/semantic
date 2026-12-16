package pro.vlprojects.semantic.idiom.predicate.standard

internal data object IsNotNull : StandardPredicate<Any?>() {
    override val expression = "isNotNull"

    override fun evaluate(target: Any?): Boolean = target != null
}
