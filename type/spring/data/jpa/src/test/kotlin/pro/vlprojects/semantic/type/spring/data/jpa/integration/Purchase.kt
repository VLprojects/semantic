package pro.vlprojects.semantic.type.spring.data.jpa.integration

import jakarta.persistence.AttributeOverride
import jakarta.persistence.Column
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Purchase(
    @EmbeddedId
    val id: PurchaseId,
    val cartId: CartId,
    val previousCartId: CartId?,
    @AttributeOverride(name = "value", column = Column(name = "source_cart"))
    val sourceCartId: CartId,
)
