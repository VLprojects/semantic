package pro.vlprojects.semantic.idiom.predicate.binary.composite

import pro.vlprojects.semantic.idiom.predicate.binary.AbstractPredicate
import pro.vlprojects.semantic.idiom.predicate.binary.Predicate

internal sealed class CompositePredicate<in T, in U> : AbstractPredicate<T, U>() {
    abstract val operands: List<Predicate<T, U>>
}
