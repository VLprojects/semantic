package pro.vlprojects.semantic.architecture.style.layered.four.layer

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [BusinessLayer::class])
public annotation class PresentationLayer
