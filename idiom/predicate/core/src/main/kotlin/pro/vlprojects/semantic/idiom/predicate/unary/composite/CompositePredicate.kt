package pro.vlprojects.semantic.idiom.predicate.unary.composite

import pro.vlprojects.semantic.idiom.predicate.unary.AbstractPredicate
import pro.vlprojects.semantic.idiom.predicate.unary.Predicate

internal sealed class CompositePredicate<in T> : AbstractPredicate<T>() {
    abstract val operands: List<Predicate<T>>
}
