package pro.vlprojects.semantic.architecture.style.layered.four

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(name = "Business layer", groups = ["semantic.architecture.style.layered"], priority = 100)
@Layer(dependsOn = [PersistenceLayer::class])
public annotation class BusinessLayer
