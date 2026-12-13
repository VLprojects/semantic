package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Inheritance
import jakarta.persistence.InheritanceType

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
open class Payment(
    @EmbeddedId
    val id: PurchaseId,
)
