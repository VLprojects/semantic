package pro.vlprojects.semantic.architecture.style

import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.CLASS)
public annotation class Architecture(
    val style: KClass<out Style>,
    val dependencyPolicy: DependencyPolicy = DependencyPolicy.STRICT,
)
