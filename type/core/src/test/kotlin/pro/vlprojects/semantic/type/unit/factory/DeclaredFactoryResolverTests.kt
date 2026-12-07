package pro.vlprojects.semantic.type.unit.factory

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.factory.DeclaredFactoryResolver
import pro.vlprojects.semantic.type.unit.Quantity

class DeclaredFactoryResolverTests {

    private val factoryResolver = DeclaredFactoryResolver()

    @Test
    fun `resolves a companion object declared as the factory`() {
        val factory = factoryResolver.resolve(Sku::class.java)

        assertSame(Sku.Factory, factory)
    }

    @Test
    fun `resolves an object declared as the factory`() {
        val factory = factoryResolver.resolve(Isbn::class.java)

        assertSame(IsbnFactory, factory)
    }

    @Test
    fun `creates a class declared as the factory`() {
        val factory = factoryResolver.resolve(Barcode::class.java)

        assertInstanceOf(BarcodeFactory::class.java, factory)
    }

    @Test
    fun `refuses a type that declares no factory`() {
        val failure = assertThrows<IllegalArgumentException> {
            factoryResolver.resolve(Quantity::class.java)
        }

        assertEquals("Typed has no declared factory, [type: ${Quantity::class.java.name}]", failure.message)
    }

    @Test
    fun `refuses a declared factory of another type`() {
        val failure = assertThrows<IllegalArgumentException> {
            factoryResolver.resolve(Ean::class.java)
        }
        val message = "Declared factory creates another type, " +
            "[type: ${Ean::class.java.name}, factory: ${Sku.Factory::class.java.name}]"

        assertEquals(message, failure.message)
    }

    @Test
    fun `refuses a declared factory it cannot create`() {
        assertThrows<IllegalArgumentException> {
            factoryResolver.resolve(Coupon::class.java)
        }
    }

    @Test
    fun `resolves the primitive type of a factory`() {
        val primitiveType = factoryResolver.resolvePrimitiveType(Sku.Factory)

        assertEquals(String::class.java, primitiveType)
    }

    @Test
    fun `resolves the object type of a primitive the factory wraps`() {
        val primitiveType = factoryResolver.resolvePrimitiveType(BarcodeFactory())

        assertEquals(Long::class.javaObjectType, primitiveType)
    }
}
