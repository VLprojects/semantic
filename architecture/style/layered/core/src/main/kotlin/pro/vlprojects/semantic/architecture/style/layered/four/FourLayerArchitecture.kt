package pro.vlprojects.semantic.architecture.style.layered.four

import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

@MustBeDocumented
@Architecture
public annotation class FourLayerArchitecture(
    val policy: LayerDependencyPolicy,
)
