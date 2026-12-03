package pro.vlprojects.semantic.layered.three

import pro.vlprojects.semantic.architecture.style.Layer

@MustBeDocumented
@Target(AnnotationTarget.CLASS, AnnotationTarget.FILE)
@Layer(dependsOn = [DataLayer::class])
public annotation class BusinessLayer
