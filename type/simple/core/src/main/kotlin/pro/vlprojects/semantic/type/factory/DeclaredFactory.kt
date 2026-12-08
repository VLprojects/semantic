package pro.vlprojects.semantic.type.factory

import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.CLASS)
public annotation class DeclaredFactory(public val value: KClass<out TypedFactory<*, *>>)
