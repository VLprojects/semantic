package pro.vlprojects.semantic.architecture.style.archunit.fixture.application.module

import pro.vlprojects.semantic.architecture.style.archunit.fixture.UpperLayer

@UpperLayer
class ModuleUpperSkippingMiddle {
    val lower = ModuleLower()
}
