package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Customer(
    @EmbeddedId
    val id: PurchaseId,
    val address: Address,
)
