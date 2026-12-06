package pro.vlprojects.semantic.ddd.tactical.event

import pro.vlprojects.semantic.ddd.tactical.DomainObject
import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.aggregate.Revision
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public interface Event<A : AggregateRoot<A, I>, out I : Identifier> : DomainObject {

    public val meta: EventMeta

    public val aggregateRevision: Revision<I>
}
