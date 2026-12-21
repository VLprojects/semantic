package pro.vlprojects.semantic.design.add.predicate.unary.standard

internal data object IsNull : StandardPredicate<Any?>() {
    override val expression = "is null"

    override fun evaluate(target: Any?): Boolean = target == null
}
