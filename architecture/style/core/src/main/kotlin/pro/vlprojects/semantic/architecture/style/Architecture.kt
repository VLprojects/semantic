package pro.vlprojects.semantic.architecture.style

import kotlin.reflect.KClass

@MustBeDocumented
@Target(AnnotationTarget.CLASS)
public annotation class Architecture(
    val style: KClass<out ArchitectureStyle>,
    val policy: DependencyPolicy = DependencyPolicy.STRICT,
)
