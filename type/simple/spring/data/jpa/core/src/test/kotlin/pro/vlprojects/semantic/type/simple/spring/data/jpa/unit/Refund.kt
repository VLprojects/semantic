package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Refund {

    @EmbeddedId
    lateinit var id: PurchaseId

    lateinit var cartId: CartId
}
