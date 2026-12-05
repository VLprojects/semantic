package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(name = "Presentation layer", groups = ["semantic.architecture.style.onion"], priority = 100)
@Layer(dependsOn = [ApplicationLayer::class])
public annotation class PresentationLayer
