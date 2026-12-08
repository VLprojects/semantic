package pro.vlprojects.semantic.type.spring.data.jpa.integration

import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class AbstractMailing(
    val sender: Phone,
)
