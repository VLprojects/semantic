package pro.vlprojects.semantic.idiom.predicate

import kotlin.reflect.KCallable

internal const val UNNAMED = "unnamed"

internal const val LAMBDA = "lambda"

internal fun Function<*>.describe(): String = (this as? KCallable<*>)?.name ?: UNNAMED
