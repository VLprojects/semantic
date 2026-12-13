package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Shipment(
    @EmbeddedId
    val id: PurchaseId,
    cartId: CartId,
) : AbstractShipment(cartId)
