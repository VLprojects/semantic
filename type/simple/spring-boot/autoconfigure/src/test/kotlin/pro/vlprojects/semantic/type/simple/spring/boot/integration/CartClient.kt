package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange

interface CartClient {

    @GetExchange("/carts/{cartId}")
    fun getCart(@PathVariable cartId: CartId, @RequestParam quantity: Quantity): String
}
