package pro.vlprojects.semantic.ddd.spring.data

import org.springframework.data.domain.AfterDomainEventPublication
import org.springframework.data.domain.DomainEvents
import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.event.Event
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.format.abbreviation.abbreviated
import org.springframework.data.annotation.Transient as StoreTransient

public abstract class AbstractSpringDataAggregateRoot<A : AggregateRoot<A, I>, I : Identifier> :
    AbstractSpringDataEntity<A, I>(),
    AggregateRoot<A, I> {

    @Transient
    @field:StoreTransient
    @get:DomainEvents
    protected val events: List<Event<A, I>>
        field = mutableListOf()

    protected fun A.register(event: Event<A, I>): A = apply { events.add(event) }

    @AfterDomainEventPublication
    protected fun clearEvents() {
        events.clear()
    }

    override fun toString(): String =
        "${this::class.simpleName} [aggregate-root][id: ${identifier.toString().abbreviated()}]"
}
