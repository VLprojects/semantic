package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.ManyToOne

@Entity
class CartItem(
    @EmbeddedId
    val id: PurchaseId,
    @ManyToOne
    val cart: Cart,
)
