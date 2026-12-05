package pro.vlprojects.semantic.architecture.style.layered.three

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(
    name = "Data layer",
    groups = ["semantic.architecture.layered.three"],
    priority = 100,
)
@Layer
public annotation class DataLayer
