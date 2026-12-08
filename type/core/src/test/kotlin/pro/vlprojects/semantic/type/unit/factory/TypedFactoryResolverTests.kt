package pro.vlprojects.semantic.type.unit.factory

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.factory.TypedFactoryResolver
import pro.vlprojects.semantic.type.unit.Quantity

class TypedFactoryResolverTests {

    private val factoryResolver = TypedFactoryResolver()

    @Test
    fun `resolves a companion object declared as the factory`() {
        val factory = factoryResolver.resolveFactory(Sku::class.java)

        assertSame(Sku.Factory, factory)
    }

    @Test
    fun `resolves an object declared as the factory`() {
        val factory = factoryResolver.resolveFactory(Isbn::class.java)

        assertSame(IsbnFactory, factory)
    }

    @Test
    fun `creates a class declared as the factory`() {
        val factory = factoryResolver.resolveFactory(Barcode::class.java)

        assertInstanceOf(BarcodeFactory::class.java, factory)
    }

    @Test
    fun `resolves the class of the value the declared factory takes`() {
        val valueClass = factoryResolver.resolveValueClass(Sku::class.java)

        assertEquals(String::class.java, valueClass)
    }

    @Test
    fun `resolves the object class of a primitive value the declared factory takes`() {
        val valueClass = factoryResolver.resolveValueClass(Barcode::class.java)

        assertEquals(Long::class.javaObjectType, valueClass)
    }

    @Test
    fun `refuses the value class of a type that declares no factory`() {
        assertThrows<IllegalArgumentException> { factoryResolver.resolveValueClass(Quantity::class.java) }
    }

    @Test
    fun `refuses a type that declares no factory`() {
        val failure = assertThrows<IllegalArgumentException> {
            factoryResolver.resolveFactory(Quantity::class.java)
        }

        assertEquals("Typed has no declared factory, [type: ${Quantity::class.java.name}]", failure.message)
    }

    @Test
    fun `refuses a declared factory of another type`() {
        val failure = assertThrows<IllegalArgumentException> {
            factoryResolver.resolveFactory(Ean::class.java)
        }
        val message = "Declared factory creates another type, " +
            "[type: ${Ean::class.java.name}, factory: ${Sku.Factory::class.java.name}]"

        assertEquals(message, failure.message)
    }

    @Test
    fun `refuses a declared factory it cannot create`() {
        val failure = assertThrows<IllegalArgumentException> {
            factoryResolver.resolveFactory(Coupon::class.java)
        }

        assertEquals("Declared factory has no instance, [factory: ${CouponFactory::class.java.name}]", failure.message)
    }
}
