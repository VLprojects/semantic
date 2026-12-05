package pro.vlprojects.semantic.architecture.style.layered.four

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(
    name = "Persistence layer",
    groups = ["semantic.architecture.layered.four"],
    priority = 100,
)
@Layer(dependsOn = [DatabaseLayer::class])
public annotation class PersistenceLayer
