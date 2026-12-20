package pro.vlprojects.semantic.type.simple.unit.resolver

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import pro.vlprojects.semantic.type.simple.resolver.TypedResolver
import pro.vlprojects.semantic.type.simple.unit.Quantity
import pro.vlprojects.semantic.type.simple.unit.factory.Barcode
import pro.vlprojects.semantic.type.simple.unit.factory.BarcodeFactory
import pro.vlprojects.semantic.type.simple.unit.factory.Coupon
import pro.vlprojects.semantic.type.simple.unit.factory.CouponFactory
import pro.vlprojects.semantic.type.simple.unit.factory.Ean
import pro.vlprojects.semantic.type.simple.unit.factory.Isbn
import pro.vlprojects.semantic.type.simple.unit.factory.IsbnFactory
import pro.vlprojects.semantic.type.simple.unit.factory.Sku

class TypedResolverTests {

    @Test
    fun `resolves a companion object declared as the factory`() {
        val factory = TypedResolver.resolveFactory(Sku::class.java)

        assertSame(Sku.Factory, factory)
    }

    @Test
    fun `resolves an object declared as the factory`() {
        val factory = TypedResolver.resolveFactory(Isbn::class.java)

        assertSame(IsbnFactory, factory)
    }

    @Test
    fun `creates a class declared as the factory`() {
        val factory = TypedResolver.resolveFactory(Barcode::class.java)

        assertInstanceOf(BarcodeFactory::class.java, factory)
    }

    @Test
    fun `resolves the class of the value the type wraps`() {
        val valueClass = TypedResolver.resolveValueClass(Sku::class.java)

        assertEquals(String::class.java, valueClass)
    }

    @Test
    fun `resolves the object class of a primitive value the type wraps`() {
        val valueClass = TypedResolver.resolveValueClass(Barcode::class.java)

        assertEquals(Long::class.javaObjectType, valueClass)
    }

    @Test
    fun `resolves the value class of a type that declares no factory`() {
        val valueClass = TypedResolver.resolveValueClass(Quantity::class.java)

        assertEquals(Int::class.javaObjectType, valueClass)
    }

    @Test
    fun `refuses a type that declares no factory`() {
        val failure = assertThrows<IllegalArgumentException> {
            TypedResolver.resolveFactory(Quantity::class.java)
        }

        assertEquals("Typed has no declared factory, [type: ${Quantity::class.java.name}]", failure.message)
    }

    @Test
    fun `refuses a declared factory of another type`() {
        val failure = assertThrows<IllegalArgumentException> {
            TypedResolver.resolveFactory(Ean::class.java)
        }
        val message = "Declared factory creates another type, " +
            "[type: ${Ean::class.java.name}, factory: ${Sku.Factory::class.java.name}]"

        assertEquals(message, failure.message)
    }

    @Test
    fun `refuses a declared factory it cannot create`() {
        val failure = assertThrows<IllegalArgumentException> {
            TypedResolver.resolveFactory(Coupon::class.java)
        }

        assertEquals("Declared factory has no instance, [factory: ${CouponFactory::class.java.name}]", failure.message)
    }
}
