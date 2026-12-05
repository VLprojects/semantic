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

    private lateinit var policy: LayerDependencyPolicy

    override fun init(allObjects: Collection<JavaClass>) {
        this.policy = this.declaredPolicy ?: ArchitecturePolicyResolver.resolve(allObjects)
    }

    override fun check(item: JavaClass, events: ConditionEvents) {
        val layer = item.resolveLayer() ?: return
        val allowedLayers = AllowedLayers.resolve(layer, this.policy)

        item.directDependenciesFromSelf
            .filter { dependency -> dependency.isForbidden(layer, allowedLayers) }
            .forEach { dependency -> events.add(SimpleConditionEvent.violated(item, dependency.description)) }
    }

    private fun Dependency.isForbidden(
        layer: Class<out Annotation>,
        allowedLayers: Set<Class<out Annotation>>,
    ): Boolean {
        val targetLayer = this.targetClass.baseComponentType.resolveLayer()

        return when {
            targetLayer == null -> false
            targetLayer == layer -> false
            else -> targetLayer !in allowedLayers
        }
    }
}
