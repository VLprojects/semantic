package pro.vlprojects.semantic.type.unit.factory

import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.factory.resolveDeclaredFactory
import pro.vlprojects.semantic.type.unit.Quantity

class DeclaredFactoryTests {

    @Test
    fun `resolves a companion object declared as the factory`() {
        val factory = Sku::class.java.resolveDeclaredFactory()

        assertSame(Sku.Factory, factory)
    }

    @Test
    fun `resolves an object declared as the factory`() {
        val factory = Isbn::class.java.resolveDeclaredFactory()

        assertSame(IsbnFactory, factory)
    }

    @Test
    fun `creates a class declared as the factory`() {
        val factory = Barcode::class.java.resolveDeclaredFactory()

        assertInstanceOf(BarcodeFactory::class.java, factory)
    }

    @Test
    fun `resolves no factory for a type that declares none`() {
        val factory = Quantity::class.java.resolveDeclaredFactory()

        assertNull(factory)
    }

    @Test
    fun `refuses a declared factory it cannot create`() {
        assertThrows<IllegalStateException> {
            Coupon::class.java.resolveDeclaredFactory()
        }
    }
}
