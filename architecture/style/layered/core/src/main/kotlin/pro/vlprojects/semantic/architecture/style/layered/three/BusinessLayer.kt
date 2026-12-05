package pro.vlprojects.semantic.architecture.style.layered.three

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Layer(dependsOn = [DataLayer::class])
public annotation class BusinessLayer
