package pro.vlprojects.semantic.architecture.style.layered.osi

import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

@MustBeDocumented
@Target(AnnotationTarget.CLASS)
@Architecture
public annotation class OsiArchitecture(
    val layerDependencyPolicy: LayerDependencyPolicy,
)
