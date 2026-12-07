package pro.vlprojects.semantic.type.jackson.unit

data class Cart(val id: CartId, val owner: Email?, val items: Map<CartId, Quantity>)
