package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [ApplicationServicesLayer::class, DomainServicesLayer::class])
public annotation class InfrastructureLayer
