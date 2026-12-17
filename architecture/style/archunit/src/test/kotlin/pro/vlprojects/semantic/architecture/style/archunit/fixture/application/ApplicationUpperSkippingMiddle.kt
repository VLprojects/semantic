package pro.vlprojects.semantic.architecture.style.archunit.fixture.application

import pro.vlprojects.semantic.architecture.style.archunit.fixture.UpperLayer

@UpperLayer
class ApplicationUpperSkippingMiddle {
    val lower = ApplicationLower()
}
