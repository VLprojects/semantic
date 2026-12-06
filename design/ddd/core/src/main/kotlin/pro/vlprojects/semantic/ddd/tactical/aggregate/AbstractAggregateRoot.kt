package pro.vlprojects.semantic.ddd.tactical.aggregate

import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.entity.AbstractEntity
import pro.vlprojects.semantic.ddd.tactical.event.Event
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.format.abbreviation.abbreviated

public abstract class AbstractAggregateRoot<A : AggregateRoot<A, I>, I : Identifier> :
    AbstractEntity<A, I>(),
    AggregateRoot<A, I> {

    protected val events: List<Event<A, I>>
        field = mutableListOf()

    protected fun A.register(event: Event<A, I>): A = apply { events.add(event) }

    protected open fun clearEvents() {
        events.clear()
    }

    override fun toString(): String =
        "${this::class.simpleName} [aggregate-root][id: ${identifier.toString().abbreviated()}]"
}
