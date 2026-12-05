package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(name = "Infrastructure layer", groups = ["semantic.architecture.style.onion"], priority = 100)
@Layer(dependsOn = [ApplicationLayer::class, DomainLayer::class])
public annotation class InfrastructureLayer
