package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload

class CartListener {

    fun receive(@Payload event: String, @Header("cartId") cartId: CartId) = "$event: ${cartId.value}"
}
