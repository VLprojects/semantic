package pro.vlprojects.semantic.idiom.predicate.unary

import pro.vlprojects.semantic.idiom.predicate.unary.composite.CompositePredicate
import pro.vlprojects.semantic.idiom.predicate.unary.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.unary.decorated.NamedPredicate
import kotlin.reflect.KCallable

internal const val UNNAMED = "unnamed"

internal const val LAMBDA = "lambda"

// A lambda prints as its generated class, which tells a reader nothing and changes from run to run.
internal fun Predicate<*>.describe(): String = when {
    javaClass.isSynthetic -> UNNAMED
    this is NamedPredicate<*> -> name
    this is AbstractPredicate<*> -> expression
    else -> toString()
}

// An operand joined by a connective goes in parentheses, so a reader sees what binds to what.
internal fun Predicate<*>.describeOperand(): String = when (this) {
    is Negation<*> -> describe()
    is CompositePredicate<*> -> "(${describe()})"
    else -> describe()
}

internal fun Function<*>.describe(): String = (this as? KCallable<*>)?.name ?: UNNAMED
