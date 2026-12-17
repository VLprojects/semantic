package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import pro.vlprojects.semantic.type.simple.factory.TypedStringFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class City private constructor(value: String) : AbstractJpaTyped<String>(value) {

    companion object Factory : TypedStringFactory<City>(::City)
}
