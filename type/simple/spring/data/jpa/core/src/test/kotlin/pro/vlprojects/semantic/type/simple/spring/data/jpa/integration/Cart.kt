package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.ElementCollection
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.OneToMany

@Entity
class Cart(
    @EmbeddedId
    val id: CartId,
    val email: Email,
    val weight: Measure,
    @ElementCollection(fetch = FetchType.EAGER)
    val recipients: Set<Email>,
    @OneToMany(mappedBy = "cart")
    val items: List<CartItem> = emptyList(),
)
