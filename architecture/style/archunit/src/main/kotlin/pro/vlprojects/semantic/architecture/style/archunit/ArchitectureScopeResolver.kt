package pro.vlprojects.semantic.architecture.style.archunit

import com.tngtech.archunit.core.domain.JavaAnnotation
import com.tngtech.archunit.core.domain.JavaClass
import com.tngtech.archunit.core.domain.JavaEnumConstant
import com.tngtech.archunit.core.domain.JavaPackage
import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

internal class ArchitectureScopeResolver(
    private val declaredPolicy: LayerDependencyPolicy?,
) {

    // One walk per package, then O(depth of packages) per class; memory: one entry per package.
    private val packageScopes = HashMap<String, List<ArchitectureScope>>()

    fun resolve(javaClass: JavaClass): ArchitectureScope? = this.declaredPolicy
        ?.let { policy -> ArchitectureScope(location = DECLARED_LOCATION, policy = policy) }
        ?: generateSequence(javaClass.getPackage()) { current -> current.parent.orElse(null) }
            .map(::resolvePackageScope)
            .firstOrNull { scope -> scope != null }

    private fun resolvePackageScope(javaPackage: JavaPackage): ArchitectureScope? {
        val scopes = this.packageScopes.getOrPut(javaPackage.name) { this.resolveDeclaredScopes(javaPackage) }

        return when (scopes.size) {
            0 -> null

            1 -> scopes.single()

            else -> error(
                "Package declares more than one architecture, [package: ${javaPackage.name}, scopes: $scopes]",
            )
        }
    }

    private fun resolveDeclaredScopes(javaPackage: JavaPackage): List<ArchitectureScope> = javaPackage
        .classes
        .flatMap { javaClass -> javaClass.annotations }
        .plus(javaPackage.annotations)
        .filter { annotation -> annotation.rawType.reflect().isAnnotationPresent(Architecture::class.java) }
        .map { annotation -> annotation.toScope(location = javaPackage.name) }
        .distinct()

    private fun JavaAnnotation<*>.toScope(location: String): ArchitectureScope = this
        .get(POLICY_PROPERTY)
        .orElseThrow()
        .let { policy -> policy as JavaEnumConstant }
        .name()
        .let(LayerDependencyPolicy::valueOf)
        .let { policy -> ArchitectureScope(location = location, policy = policy) }

    private companion object {

        const val POLICY_PROPERTY = "policy"
        const val DECLARED_LOCATION = "*"
    }
}
