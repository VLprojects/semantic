package pro.vlprojects.semantic.architecture.style.archunit.fixture.application.module

import pro.vlprojects.semantic.architecture.style.archunit.fixture.LowerLayer
import pro.vlprojects.semantic.architecture.style.archunit.fixture.application.ApplicationUpper

@LowerLayer
class ModuleLowerCallingApplicationUpper {
    val upper = ApplicationUpper()
}
