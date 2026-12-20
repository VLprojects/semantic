package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class AbstractShipment(
    val cartId: CartId,
)
