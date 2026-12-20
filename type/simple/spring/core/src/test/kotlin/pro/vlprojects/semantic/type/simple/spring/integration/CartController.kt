package pro.vlprojects.semantic.type.simple.spring.integration

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.CookieValue
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.Optional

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

    @GetMapping("/carts/list")
    fun getCartList(@RequestParam("ids") ids: List<CartId>): String = ids.joinToString { cartId -> "${cartId.value}" }

    @GetMapping("/carts/array")
    fun getCartArray(@RequestParam("ids") ids: Array<CartId>): String = ids.joinToString { cartId -> "${cartId.value}" }

    @GetMapping("/carts/optional")
    fun getOptionalCart(@RequestParam("cartId") cartId: Optional<CartId>): String = cartId
        .map { present -> "${present.value}" }
        .orElse("none")

    @GetMapping("/birthdays")
    fun getBirthday(@RequestParam("birthday") @DateTimeFormat(pattern = "dd.MM.yyyy") birthday: Birthday): String =
        "${birthday.value}"
}
