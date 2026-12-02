package pro.vlprojects.semantic.architecture.style

import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.ANNOTATION_CLASS)
public annotation class Layer(
    val depends: Array<KClass<out Annotation>> = [],
)
