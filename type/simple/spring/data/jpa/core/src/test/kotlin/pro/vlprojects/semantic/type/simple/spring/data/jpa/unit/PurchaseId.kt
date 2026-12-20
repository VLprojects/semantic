package pro.vlprojects.semantic.type.simple.spring.data.jpa.unit

import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class PurchaseId private constructor(value: Long) : AbstractJpaTyped<Long>(value) {

    companion object Factory : TypedLongFactory<PurchaseId>(::PurchaseId)
}
