package pro.vlprojects.semantic.layered.osi

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [TransportLayer::class])
public annotation class SessionLayer
