package pro.vlprojects.semantic.type.spring.integration

import org.springframework.beans.factory.annotation.Value

class ShopSettings(@Value("\${shop.cart-id}") val cartId: CartId)
