package pro.vlprojects.semantic.design.add.predicate.binary

import pro.vlprojects.semantic.design.add.predicate.UNNAMED
import pro.vlprojects.semantic.design.add.predicate.binary.composite.CompositePredicate
import pro.vlprojects.semantic.design.add.predicate.binary.composite.Negation
import pro.vlprojects.semantic.design.add.predicate.binary.decorated.NamedPredicate

// A lambda prints as its generated class, which tells a reader nothing and changes from run to run.
internal fun Predicate<*, *>.describe(): String = when {
    javaClass.isSynthetic -> UNNAMED
    this is NamedPredicate<*, *> -> name
    this is AbstractPredicate<*, *> -> expression
    else -> toString()
}

// An operand joined by a connective goes in parentheses, so a reader sees what binds to what.
internal fun Predicate<*, *>.describeOperand(): String = when (this) {
    is Negation<*, *> -> describe()
    is CompositePredicate<*, *> -> "(${describe()})"
    else -> describe()
}
