package pro.vlprojects.semantic.architecture.style.layered.three

import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

@MustBeDocumented
@Target(AnnotationTarget.CLASS)
@Architecture
public annotation class ThreeLayerArchitecture(
    val layerDependencyPolicy: LayerDependencyPolicy,
)
