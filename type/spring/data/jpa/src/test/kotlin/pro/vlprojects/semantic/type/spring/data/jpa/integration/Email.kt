package pro.vlprojects.semantic.type.spring.data.jpa.integration

import pro.vlprojects.semantic.type.factory.TypedStringFactory
import pro.vlprojects.semantic.type.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class Email private constructor(value: String) : AbstractJpaTyped<String>(value) {

    companion object Factory : TypedStringFactory<Email>(::Email)
}
