package pro.vlprojects.semantic.architecture.style.archunit.fixture

import pro.vlprojects.semantic.architecture.style.Layer

@Layer(dependsOn = [LowerLayer::class])
annotation class MiddleLayer
