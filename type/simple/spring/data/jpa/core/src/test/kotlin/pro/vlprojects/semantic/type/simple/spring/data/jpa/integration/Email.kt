package pro.vlprojects.semantic.type.simple.spring.data.jpa.integration

import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class Email private constructor(value: String) : AbstractJpaTyped<String>(value) {

    companion object Factory : TypedStringFactory<Email>(::Email)
}
