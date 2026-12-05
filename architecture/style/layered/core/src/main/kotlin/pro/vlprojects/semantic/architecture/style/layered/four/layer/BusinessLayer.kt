package pro.vlprojects.semantic.architecture.style.layered.four.layer

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [PersistenceLayer::class])
public annotation class BusinessLayer
