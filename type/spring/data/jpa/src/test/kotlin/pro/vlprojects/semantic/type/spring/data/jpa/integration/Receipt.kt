package pro.vlprojects.semantic.type.spring.data.jpa.integration

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Receipt(
    @EmbeddedId
    val identifier: ReceiptId,
)
