package pro.vlprojects.semantic.architecture.style

import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.ANNOTATION_CLASS)
public annotation class Layer(
    val dependencies: Array<KClass<out Annotation>> = [],
)
