package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Refund {

    @EmbeddedId
    lateinit var id: PurchaseId
        protected set

    lateinit var cartId: CartId
        protected set

    companion object {

        fun of(id: PurchaseId, cartId: CartId) = Refund().apply {
            this.id = id
            this.cartId = cartId
        }
    }
}
