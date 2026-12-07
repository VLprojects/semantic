package pro.vlprojects.semantic.type.spring.integration

import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
class CartController {

    @GetMapping("/carts/{cartId}")
    fun getCart(@PathVariable("cartId") cartId: CartId): String = cartId.value.toString()

    @GetMapping("/carts")
    fun getCarts(@RequestParam("quantity") quantity: Quantity): String = quantity.value.toString()

    @GetMapping("/carts/by-email")
    fun getCartsByEmail(@RequestParam("email") email: Email): String = email.value

    @GetMapping("/carts/current")
    fun getCurrentCart(@RequestHeader("X-Cart-Id") cartId: CartId): String = cartId.value.toString()

    @GetMapping("/carts/remembered")
    fun getRememberedCart(@CookieValue("cartId") cartId: CartId): String = cartId.value.toString()

    @GetMapping("/carts/search")
    fun searchCarts(filter: CartFilter): String = "${filter.cartId.value}, ${filter.quantity.value}"
}
