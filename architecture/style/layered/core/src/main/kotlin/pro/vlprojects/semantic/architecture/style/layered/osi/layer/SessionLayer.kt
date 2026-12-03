package pro.vlprojects.semantic.architecture.style.layered.osi.layer

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [TransportLayer::class])
public annotation class SessionLayer
