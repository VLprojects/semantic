package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import jakarta.persistence.Embeddable

@Embeddable
class Address(
    val city: City,
    val street: String,
)
