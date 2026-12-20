package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.OneToMany

@Entity
class Wishlist(
    @EmbeddedId
    val id: PurchaseId,
    @OneToMany
    val carts: List<Cart>,
)
