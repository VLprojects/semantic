package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

@MustBeDocumented
@Architecture
public annotation class OnionArchitecture(
    val policy: LayerDependencyPolicy,
)
