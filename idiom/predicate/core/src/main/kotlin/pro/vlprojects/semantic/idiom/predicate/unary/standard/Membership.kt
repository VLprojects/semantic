package pro.vlprojects.semantic.idiom.predicate.unary.standard

// The values sit in a set, so the answer takes O(1) time where a list would take O(n).
internal data class Membership(override val acceptedValues: Set<Any?>) :
    StandardPredicate<Any?>(),
    EnumeratedPredicate {

    override val expression get() = acceptedValues.joinToString(", ", "is in (", ")")

    override fun evaluate(target: Any?): Boolean = target in acceptedValues
}
