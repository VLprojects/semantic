package pro.vlprojects.semantic.architecture.style.layered.three.layer

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [BusinessLayer::class])
public annotation class PresentationLayer
