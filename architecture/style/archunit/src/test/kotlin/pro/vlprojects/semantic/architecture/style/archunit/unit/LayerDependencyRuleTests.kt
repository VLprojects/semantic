package pro.vlprojects.semantic.architecture.style.archunit.unit

import com.tngtech.archunit.core.importer.ClassFileImporter
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.architecture.style.LayerDependencyPolicy
import pro.vlprojects.semantic.architecture.style.archunit.LayerDependencyRule
import pro.vlprojects.semantic.architecture.style.archunit.fixture.Lower
import pro.vlprojects.semantic.architecture.style.archunit.fixture.LowerCallingUpper
import pro.vlprojects.semantic.architecture.style.archunit.fixture.Middle
import pro.vlprojects.semantic.architecture.style.archunit.fixture.Upper
import pro.vlprojects.semantic.architecture.style.archunit.fixture.UpperSkippingMiddle
import pro.vlprojects.semantic.architecture.style.archunit.fixture.application.ApplicationUpperSkippingMiddle
import pro.vlprojects.semantic.architecture.style.archunit.fixture.application.FixtureApplication
import pro.vlprojects.semantic.architecture.style.archunit.fixture.application.module.ModuleLowerCallingApplicationUpper
import pro.vlprojects.semantic.architecture.style.archunit.fixture.application.module.ModuleUpperSkippingMiddle

class LayerDependencyRuleTests {

    private val importer = ClassFileImporter()

    @Test
    fun `strict policy allows a declared layer`() {
        val classes = this.importer.importClasses(Upper::class.java, Middle::class.java, Lower::class.java)

        assertFalse(LayerDependencyRule.create(LayerDependencyPolicy.STRICT).evaluate(classes).hasViolation())
    }

    @Test
    fun `strict policy rejects a layer below the declared one`() {
        val classes = this.importer.importClasses(UpperSkippingMiddle::class.java)

        assertTrue(LayerDependencyRule.create(LayerDependencyPolicy.STRICT).evaluate(classes).hasViolation())
    }

    @Test
    fun `relaxed policy allows a layer below the declared one`() {
        val classes = this.importer.importClasses(UpperSkippingMiddle::class.java)

        assertFalse(LayerDependencyRule.create(LayerDependencyPolicy.RELAXED).evaluate(classes).hasViolation())
    }

    @Test
    fun `both policies reject a layer above`() {
        val classes = this.importer.importClasses(LowerCallingUpper::class.java)

        assertTrue(LayerDependencyRule.create(LayerDependencyPolicy.STRICT).evaluate(classes).hasViolation())
        assertTrue(LayerDependencyRule.create(LayerDependencyPolicy.RELAXED).evaluate(classes).hasViolation())
    }

    @Test
    fun `a package annotated with a layer puts its classes in that layer`() {
        val classes = this.importer.importPackages("pro.vlprojects.semantic.architecture.style.archunit.fixture.marked")

        assertTrue(LayerDependencyRule.create(LayerDependencyPolicy.RELAXED).evaluate(classes).hasViolation())
    }

    @Test
    fun `an architecture on the class of an application applies to its package`() {
        val details = this.evaluateApplication()

        assertTrue(details.any { detail -> detail.contains(ApplicationUpperSkippingMiddle::class.java.name) })
    }

    @Test
    fun `an architecture on the package of a module overrides the one of the application`() {
        val details = this.evaluateApplication()

        assertFalse(details.any { detail -> detail.contains(ModuleUpperSkippingMiddle::class.java.name) })
    }

    @Test
    fun `a dependency on another architecture is left to the module boundaries`() {
        val details = this.evaluateApplication()

        assertFalse(details.any { detail -> detail.contains(ModuleLowerCallingApplicationUpper::class.java.name) })
    }

    @Test
    fun `a class with a layer and no architecture violates the rule`() {
        val classes = this.importer.importClasses(Upper::class.java)

        assertTrue(LayerDependencyRule.create().evaluate(classes).hasViolation())
    }

    private fun evaluateApplication() = this.importer
        .importPackages(FixtureApplication::class.java.packageName)
        .let(LayerDependencyRule.create()::evaluate)
        .failureReport
        .details
}
