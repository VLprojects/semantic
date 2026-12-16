package pro.vlprojects.semantic.idiom.predicate.unary.standard

internal sealed interface EnumeratedPredicate {
    val acceptedValues: Set<Any?>
}
