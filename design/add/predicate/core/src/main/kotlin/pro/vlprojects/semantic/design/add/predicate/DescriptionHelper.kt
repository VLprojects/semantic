package pro.vlprojects.semantic.design.add.predicate

import kotlin.reflect.KCallable

internal const val UNNAMED = "unnamed"

internal const val LAMBDA = "lambda"

internal fun Function<*>.describe(): String = (this as? KCallable<*>)?.name ?: UNNAMED
