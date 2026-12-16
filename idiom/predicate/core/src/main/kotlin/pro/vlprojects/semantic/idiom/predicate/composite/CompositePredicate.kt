package pro.vlprojects.semantic.idiom.predicate.composite

import pro.vlprojects.semantic.idiom.predicate.AbstractPredicate
import pro.vlprojects.semantic.idiom.predicate.Predicate

internal sealed class CompositePredicate<in T> : AbstractPredicate<T>() {
    abstract val operands: List<Predicate<T>>
}
