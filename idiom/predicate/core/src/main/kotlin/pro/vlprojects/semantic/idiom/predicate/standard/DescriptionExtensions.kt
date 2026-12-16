package pro.vlprojects.semantic.idiom.predicate.standard

import pro.vlprojects.semantic.idiom.predicate.Predicate
import kotlin.reflect.KCallable

private const val ANONYMOUS = "<lambda>"

// A lambda prints as its generated class, which tells a reader nothing and changes from run to run.
internal fun Predicate<*>.toDescription(): String = when {
    javaClass.isSynthetic -> ANONYMOUS
    else -> toString()
}

internal fun Function<*>.toDescription(): String = (this as? KCallable<*>)?.name
    ?: ANONYMOUS
