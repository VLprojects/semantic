package pro.vlprojects.semantic.type.spring.data.jpa.acceptance

import pro.vlprojects.semantic.type.factory.TypedLongFactory
import pro.vlprojects.semantic.type.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable

@Embeddable
class TicketId private constructor(value: Long) : AbstractJpaTyped<Long>(value) {

    companion object Factory : TypedLongFactory<TicketId>(::TicketId)
}
