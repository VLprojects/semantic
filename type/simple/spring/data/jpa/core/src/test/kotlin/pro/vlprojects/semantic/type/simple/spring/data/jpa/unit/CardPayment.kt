package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.Entity

@Entity
class CardPayment(
    id: PurchaseId,
    val cartId: CartId,
) : Payment(id)
