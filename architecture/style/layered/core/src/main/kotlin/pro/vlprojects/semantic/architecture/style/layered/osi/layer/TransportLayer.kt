package pro.vlprojects.semantic.architecture.style.layered.osi.layer

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [NetworkLayer::class])
public annotation class TransportLayer
