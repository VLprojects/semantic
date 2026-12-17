package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.ManyToMany

@Entity
class Coupon(
    @EmbeddedId
    val id: PurchaseId,
    @ManyToMany
    val carts: Set<Cart>,
)
