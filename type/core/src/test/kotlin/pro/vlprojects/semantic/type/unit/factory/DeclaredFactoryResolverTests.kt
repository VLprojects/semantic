package pro.vlprojects.semantic.type.unit.factory

import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.unit.Quantity

class DeclaredFactoryResolverTests {

    @Test
    fun `resolves a companion object declared as the factory`() {
        val factory = DeclaredFactoryResolver.resolve(Sku::class.java)

        assertSame(Sku.Factory, factory)
    }

    @Test
    fun `resolves an object declared as the factory`() {
        val factory = DeclaredFactoryResolver.resolve(Isbn::class.java)

        assertSame(IsbnFactory, factory)
    }

    @Test
    fun `creates a class declared as the factory`() {
        val factory = DeclaredFactoryResolver.resolve(Barcode::class.java)

        assertInstanceOf(BarcodeFactory::class.java, factory)
    }

    @Test
    fun `resolves no factory for a type that declares none`() {
        val factory = DeclaredFactoryResolver.resolve(Quantity::class.java)

        assertNull(factory)
    }

    @Test
    fun `refuses a declared factory it cannot create`() {
        assertThrows<IllegalStateException> {
            DeclaredFactoryResolver.resolve(Coupon::class.java)
        }
    }
}
