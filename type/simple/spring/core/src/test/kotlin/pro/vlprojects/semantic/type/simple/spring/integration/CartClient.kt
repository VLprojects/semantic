package pro.vlprojects.semantic.type.simple.spring.integration

import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.service.annotation.GetExchange

interface CartClient {

    @GetExchange("/carts/{cartId}")
    fun getCart(@PathVariable("cartId") cartId: CartId, @RequestParam("quantity") quantity: Quantity): String

    @GetExchange("/users/{nickname}/carts")
    fun getCarts(@PathVariable("nickname") nickname: Nickname): String

    @GetExchange("/carts/current")
    fun getCurrentCart(@RequestHeader("X-Cart-Id") cartId: CartId): String

    @GetExchange("/carts/list")
    fun getCartList(@RequestParam("ids") ids: List<CartId>): String

    @GetExchange("/birthdays")
    fun getBirthday(@RequestParam("birthday") @DateTimeFormat(pattern = "dd.MM.yyyy") birthday: Birthday): String
}
