package pro.vlprojects.semantic.type.spring.data.jpa.unit

import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class AbstractShipment(
    val cartId: CartId,
)
