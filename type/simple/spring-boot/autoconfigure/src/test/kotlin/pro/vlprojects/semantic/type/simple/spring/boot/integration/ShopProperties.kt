package pro.vlprojects.semantic.type.simple.spring.boot.integration

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("shop")
class ShopProperties(val cartId: CartId, val quantities: Map<CartId, Quantity>)
