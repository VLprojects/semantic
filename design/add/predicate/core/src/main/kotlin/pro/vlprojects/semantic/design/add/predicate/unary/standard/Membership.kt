package pro.vlprojects.semantic.design.add.predicate.unary.standard

// The values sit in a set, so the answer takes O(1) time where a list would take O(n).
internal data class Membership(val values: Set<Any?>) : StandardPredicate<Any?>() {
    override val expression get() = values.joinToString(", ", "is in (", ")")

    override fun evaluate(target: Any?): Boolean = target in values
}
