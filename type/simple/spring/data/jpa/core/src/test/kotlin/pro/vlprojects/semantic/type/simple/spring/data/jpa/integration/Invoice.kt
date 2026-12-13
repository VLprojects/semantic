package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.OneToOne

@Entity
class Invoice(
    @EmbeddedId
    val id: PurchaseId,
    @OneToOne
    val cart: Cart,
)
