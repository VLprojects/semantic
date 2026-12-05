package pro.vlprojects.semantic.architecture.style.onion.acceptance

import org.jmolecules.stereotype.catalog.support.CatalogSource
import org.jmolecules.stereotype.catalog.support.JsonPathStereotypeCatalog
import org.jmolecules.stereotype.reflection.ReflectionStereotypeFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import pro.vlprojects.semantic.architecture.style.onion.acceptance.billing.Invoice
import pro.vlprojects.semantic.architecture.style.onion.acceptance.billing.tax.TaxRate

class StereotypeCatalogTests {

    private val catalog = this::class.java.classLoader
        .let(CatalogSource::ofClassLoader)
        .let(::JsonPathStereotypeCatalog)

    private val factory = ReflectionStereotypeFactory(this.catalog)

    @Test
    fun `a class of the domain layer has the stereotype of the layer`() {
        val stereotype = this.factory
            .fromType(Order::class.java)
            .single()

        assertEquals("semantic.architecture.style.onion.DomainLayer", stereotype.identifier)
        assertEquals("Domain layer", stereotype.displayName)
        assertEquals(100, stereotype.priority)
    }

    @Test
    fun `a stereotype of a layer belongs to the group of the layers`() {
        val group = this.factory
            .fromType(PlaceOrderService::class.java)
            .single()
            .let(this.catalog::getGroupsFor)
            .single()

        assertEquals("semantic.architecture.style.onion", group.identifier)
        assertEquals("Layers", group.displayName)
    }

    @Test
    fun `a class of a package of the domain layer has the stereotype of the layer`() {
        val stereotype = this.factory
            .fromType(Invoice::class.java)
            .single()

        assertEquals("semantic.architecture.style.onion.DomainLayer", stereotype.identifier)
    }

    @Test
    fun `a class of a subpackage of a package of the domain layer has no stereotype`() {
        val stereotypes = this.factory.fromType(TaxRate::class.java)

        assertTrue(stereotypes.none())
    }
}
