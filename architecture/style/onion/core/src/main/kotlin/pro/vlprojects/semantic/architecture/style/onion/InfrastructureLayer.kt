package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [ApplicationLayer::class, DomainLayer::class])
public annotation class InfrastructureLayer
