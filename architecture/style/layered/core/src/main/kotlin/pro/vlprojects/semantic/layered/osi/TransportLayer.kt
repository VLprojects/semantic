package pro.vlprojects.semantic.layered.osi

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [NetworkLayer::class])
public annotation class TransportLayer
