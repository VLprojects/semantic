package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.beans.factory.annotation.Value

class ShopSettings(
    @Value("\${shop.default-cart-id}")
    val defaultCartId: CartId,
)
