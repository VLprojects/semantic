package pro.vlprojects.semantic.type.simple.spring.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.boot.context.properties.bind.BindException
import org.springframework.boot.context.properties.bind.Binder
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource
import org.springframework.boot.convert.ApplicationConversionService
import org.springframework.context.annotation.AnnotationConfigApplicationContext
import org.springframework.core.env.MapPropertySource
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import java.util.UUID

class TypedConfigurationPropertiesTests {

    private val conversionService = ApplicationConversionService()

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })
    }

    @Test
    fun `binds typed configuration properties`() {
        val source = MapConfigurationPropertySource(mapOf("shop.cart-id" to "$uuid", "shop.quantity" to "3"))
        val binder = Binder(listOf(source), null, conversionService)

        val properties = binder.bind("shop", ShopProperties::class.java).get()

        assertEquals(CartId.of(uuid), properties.cartId)
        assertEquals(Quantity.of(3), properties.quantity)
    }

    @Test
    fun `fails to bind a configuration property the typed value rejects`() {
        val source = MapConfigurationPropertySource(mapOf("account.email" to "not-an-email"))
        val binder = Binder(listOf(source), null, conversionService)

        assertThrows<BindException> { binder.bind("account", AccountProperties::class.java) }
    }

    @Test
    fun `injects a typed value of a placeholder`() {
        val properties = MapPropertySource("shop", mapOf("shop.cart-id" to "$uuid"))

        val settings = AnnotationConfigApplicationContext().use { context ->
            context.beanFactory.conversionService = conversionService
            context.environment.propertySources.addFirst(properties)
            context.register(ShopSettings::class.java)
            context.refresh()
            context.getBean(ShopSettings::class.java)
        }

        assertEquals(CartId.of(uuid), settings.cartId)
    }

    @Test
    fun `binds a map with typed keys and values`() {
        val source = MapConfigurationPropertySource(mapOf("quota.quantities[$uuid]" to "3"))
        val binder = Binder(listOf(source), null, conversionService)

        val properties = binder.bind("quota", QuotaProperties::class.java).get()

        assertEquals(mapOf(CartId.of(uuid) to Quantity.of(3)), properties.quantities)
    }
}
