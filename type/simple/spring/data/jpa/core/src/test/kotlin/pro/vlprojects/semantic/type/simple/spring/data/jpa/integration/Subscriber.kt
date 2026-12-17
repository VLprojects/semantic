package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.ElementCollection
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.FetchType

@Entity
class Subscriber(
    @EmbeddedId
    val id: PurchaseId,
    val phone: Phone,
    val bonus: Bonus?,
    @ElementCollection(fetch = FetchType.EAGER)
    val topics: Set<Topic>,
)
