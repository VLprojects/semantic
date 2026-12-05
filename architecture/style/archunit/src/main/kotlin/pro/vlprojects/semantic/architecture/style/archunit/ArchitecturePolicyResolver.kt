package pro.vlprojects.semantic.architecture.style.archunit

import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaEnumConstant
import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

internal object ArchitecturePolicyResolver {

    private const val POLICY_PROPERTY = "policy"

    fun resolve(classes: Collection<JavaClass>): LayerDependencyPolicy {
        val policies = classes
            .asSequence()
            .flatMap(JavaClass::resolveScopeAnnotations)
            .filter { annotation -> annotation.rawType.reflect().isAnnotationPresent(Architecture::class.java) }
            .map { annotation -> annotation.get(POLICY_PROPERTY).orElseThrow() as JavaEnumConstant }
            .map { constant -> LayerDependencyPolicy.valueOf(constant.name()) }
            .distinct()
            .toList()

        return when (policies.size) {
            0 -> error("Architecture annotation is not found, [classes: ${classes.size}]")
            1 -> policies.single()
            else -> error("Architecture annotations declare different policies, [policies: $policies]")
        }
    }
}
