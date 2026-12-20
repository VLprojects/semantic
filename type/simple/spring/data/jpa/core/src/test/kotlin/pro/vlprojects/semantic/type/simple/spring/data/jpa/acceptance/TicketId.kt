package pro.vlprojects.semantic.type.simple.spring.data.jpa.acceptance

import pro.vlprojects.semantic.type.simple.factory.TypedLongFactory
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class TicketId private constructor(value: Long) : AbstractJpaTyped<Long>(value) {

    companion object Factory : TypedLongFactory<TicketId>(::TicketId)
}
