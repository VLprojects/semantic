package pro.vlprojects.semantic.architecture.style.archunit

import com.tngtech.archunit.core.domain.JavaAnnotation
import com.tngtech.archunit.core.domain.JavaClass
import pro.vlprojects.semantic.architecture.style.Layer

internal fun JavaClass.resolveScopeAnnotations(): Sequence<JavaAnnotation<*>> = generateSequence(this) { current ->
    current.enclosingClass.orElse(null)
}
    .flatMap { enclosing -> enclosing.annotations }
    .plus(
        generateSequence(this.getPackage()) { current -> current.parent.orElse(null) }
            .flatMap { javaPackage -> javaPackage.annotations },
    )

internal fun JavaClass.resolveLayer(): Class<out Annotation>? = this
    .resolveScopeAnnotations()
    .map { annotation -> annotation.rawType.reflect().asSubclass(Annotation::class.java) }
    .firstOrNull { annotationType -> annotationType.isAnnotationPresent(Layer::class.java) }
