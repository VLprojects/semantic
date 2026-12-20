package pro.vlprojects.semantic.type.simple.spring.integration

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.core.convert.ConversionFailedException
import org.springframework.format.support.DefaultFormattingConversionService
import org.springframework.messaging.handler.annotation.support.DefaultMessageHandlerMethodFactory
import org.springframework.messaging.handler.invocation.InvocableHandlerMethod
import org.springframework.messaging.support.MessageBuilder
import pro.vlprojects.semantic.type.simple.spring.TypedBoxingConverter
import java.util.UUID

class TypedMessageHeaderTests {

    private val conversionService = DefaultFormattingConversionService()

    private val handlerMethod: InvocableHandlerMethod

    private val uuid = UUID.fromString("0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a")

    init {
        conversionService.addConverter(TypedBoxingConverter { conversionService })

        val factory = DefaultMessageHandlerMethodFactory()
        factory.setConversionService(conversionService)
        factory.afterPropertiesSet()
        val method = CartListener::class.java.getMethod("receive", String::class.java, CartId::class.java)
        handlerMethod = factory.createInvocableHandlerMethod(CartListener(), method)
    }

    @Test
    fun `resolves a typed message header`() {
        val message = MessageBuilder
            .withPayload("added")
            .setHeader("cartId", "$uuid")
            .build()

        val result = handlerMethod.invoke(message)

        assertEquals("added: $uuid", result)
    }

    @Test
    fun `fails to resolve a message header that is not a value`() {
        val message = MessageBuilder
            .withPayload("added")
            .setHeader("cartId", "not-a-uuid")
            .build()

        assertThrows<ConversionFailedException> { handlerMethod.invoke(message) }
    }
}
