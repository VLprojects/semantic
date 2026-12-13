package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.Embeddable

@Embeddable
class Schedule(
    val topic: Topic,
    val hour: Int,
)
