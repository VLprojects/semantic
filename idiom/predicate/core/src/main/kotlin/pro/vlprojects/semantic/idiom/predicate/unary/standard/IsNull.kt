package pro.vlprojects.semantic.idiom.predicate.unary.standard

internal data object IsNull : StandardPredicate<Any?>(), EnumeratedPredicate {

    override val expression = "is null"

    override val acceptedValues = setOf(null)

    override fun evaluate(target: Any?): Boolean = target == null
}
