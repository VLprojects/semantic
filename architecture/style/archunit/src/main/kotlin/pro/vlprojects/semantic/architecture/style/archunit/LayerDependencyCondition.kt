package pro.vlprojects.semantic.architecture.style.archunit

import com.tngtech.archunit.core.domain.Dependency
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.lang.ArchCondition
import com.tngtech.archunit.lang.ConditionEvents
import com.tngtech.archunit.lang.SimpleConditionEvent
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

internal class LayerDependencyCondition(
    private val declaredPolicy: LayerDependencyPolicy?,
) : ArchCondition<JavaClass>("depend only on the layers they declare") {

    private var scopeResolver = ArchitectureScopeResolver(this.declaredPolicy)

    override fun init(allObjects: Collection<JavaClass>) {
        this.scopeResolver = ArchitectureScopeResolver(this.declaredPolicy)
    }

    override fun check(item: JavaClass, events: ConditionEvents) {
        val layer = item.resolveLayer() ?: return
        val scope = this.scopeResolver.resolve(item)

        if (scope == null) {
            events.add(
                SimpleConditionEvent.violated(item, "Class has a layer but no architecture, [class: ${item.name}]"),
            )

            return
        }

        val allowedLayers = AllowedLayers.resolve(layer, scope.policy)

        item.directDependenciesFromSelf
            .filter { dependency -> this.isForbidden(dependency, layer, scope, allowedLayers) }
            .forEach { dependency -> events.add(SimpleConditionEvent.violated(item, dependency.description)) }
    }

    private fun isForbidden(
        dependency: Dependency,
        layer: Class<out Annotation>,
        scope: ArchitectureScope,
        allowedLayers: Set<Class<out Annotation>>,
    ): Boolean {
        val target = dependency.targetClass.baseComponentType
        val targetLayer = target.resolveLayer()

        return when {
            targetLayer == null -> false
            targetLayer == layer -> false
            this.scopeResolver.resolve(target) != scope -> false
            else -> targetLayer !in allowedLayers
        }
    }
}
