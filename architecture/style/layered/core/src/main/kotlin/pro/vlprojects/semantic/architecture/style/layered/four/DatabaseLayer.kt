package pro.vlprojects.semantic.architecture.style.layered.four

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(
    name = "Database layer",
    groups = ["semantic.architecture.layered.four"],
    priority = 100,
)
@Layer
public annotation class DatabaseLayer
