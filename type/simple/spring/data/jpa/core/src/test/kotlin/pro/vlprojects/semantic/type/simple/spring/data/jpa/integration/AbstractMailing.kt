package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class AbstractMailing(
    val sender: Phone,
)
