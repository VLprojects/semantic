package pro.vlprojects.semantic.architecture.style.archunit

import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

internal data class ArchitectureScope(
    val location: String,
    val policy: LayerDependencyPolicy,
)
