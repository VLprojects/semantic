package pro.vlprojects.semantic.architecture.style.archunit

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

internal object AllowedLayers {

    fun resolve(
        layer: Class<out Annotation>,
        policy: LayerDependencyPolicy,
    ): Set<Class<out Annotation>> = when (policy) {
        LayerDependencyPolicy.STRICT -> this.resolveDeclared(layer)
        LayerDependencyPolicy.RELAXED -> this.resolveTransitive(layer)
    }

    private fun resolveDeclared(layer: Class<out Annotation>): Set<Class<out Annotation>> = layer
        .getAnnotation(Layer::class.java)
        ?.dependsOn
        .orEmpty()
        .map { dependency -> dependency.java }
        .toSet()

    private fun resolveTransitive(layer: Class<out Annotation>): Set<Class<out Annotation>> {
        val reached = linkedSetOf<Class<out Annotation>>()
        val pending = ArrayDeque(this.resolveDeclared(layer))

        while (pending.isNotEmpty()) {
            val next = pending.removeFirst()

            if (reached.add(next)) {
                pending.addAll(this.resolveDeclared(next))
            }
        }

        return reached
    }
}
