package pro.vlprojects.semantic.architecture.style.onion

import pro.vlprojects.semantic.architecture.style.Layer
import pro.vlprojects.semantic.stereotype.Stereotype

@MustBeDocumented
@Stereotype(name = "Domain layer", groups = ["semantic.architecture.style.onion"], priority = 100)
@Layer
public annotation class DomainLayer
