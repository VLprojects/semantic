package pro.vlprojects.semantic.architecture.style.layered.three

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(
    name = "Presentation layer",
    groups = ["semantic.architecture.layered.three"],
    priority = 100,
)
@Layer(dependsOn = [BusinessLayer::class])
public annotation class PresentationLayer
