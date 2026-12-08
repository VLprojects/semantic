package pro.vlprojects.semantic.type.spring.data.jpa.unit

import jakarta.persistence.Embeddable

@Embeddable
class Address(
    val city: City,
    val street: String,
)
