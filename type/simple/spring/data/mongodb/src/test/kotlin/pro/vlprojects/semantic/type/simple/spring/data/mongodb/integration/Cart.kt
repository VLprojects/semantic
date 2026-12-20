package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import org.springframework.data.annotation.Id

data class Cart(
    @Id
    val id: CartId,
    val owner: Email,
    val items: Map<Sku, Quantity>,
    val favourites: List<Sku>,
    val deliveryDate: DeliveryDate,
)
