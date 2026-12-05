package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [InfrastructureLayer::class])
public annotation class PresentationLayer
