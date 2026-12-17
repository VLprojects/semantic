package pro.vlprojects.semantic.architecture.style.archunit.fixture

import pro.vlprojects.semantic.architecture.style.Architecture
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy

@Architecture
annotation class FixtureArchitecture(
    val policy: LayerDependencyPolicy,
)
