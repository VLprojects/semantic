package pro.vlprojects.semantic.idiom.predicate

import pro.vlprojects.semantic.idiom.predicate.composite.CompositePredicate
import pro.vlprojects.semantic.idiom.predicate.composite.Negation
import pro.vlprojects.semantic.idiom.predicate.decorated.NamedPredicate
import pro.vlprojects.semantic.idiom.predicate.decorated.Projection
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

// An operand of two parts goes in parentheses, so a reader sees what binds to what.
internal fun Predicate<*>.describeOperand(): String = when (this) {
    is Negation<*> -> describe()
    is CompositePredicate<*> -> "(${describe()})"
    is Projection<*, *> -> "(${describe()})"
    else -> describe()
}

internal fun Function<*>.describe(): String = (this as? KCallable<*>)?.name ?: UNNAMED
