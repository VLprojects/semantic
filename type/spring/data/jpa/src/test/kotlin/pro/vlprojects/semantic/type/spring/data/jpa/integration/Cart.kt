package pro.vlprojects.semantic.type.spring.data.jpa.integration

import jakarta.persistence.AttributeOverride
import jakarta.persistence.Column
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Entity
class Cart(
    @EmbeddedId
    @AttributeOverride(name = "value", column = Column(name = "id"))
    val identifier: CartId,
)
