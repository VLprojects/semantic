package pro.vlprojects.semantic.ddd.tactical.aggregate

import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public interface AggregateRoot<A : AggregateRoot<A, I>, out I : Identifier> :
    Entity<A, I>
