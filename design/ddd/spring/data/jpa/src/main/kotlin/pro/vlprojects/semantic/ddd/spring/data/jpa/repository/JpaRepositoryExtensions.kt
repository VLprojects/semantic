package pro.vlprojects.semantic.ddd.spring.data.jpa.repository

import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.exception.AggregateNotFoundException
import pro.vlprojects.semantic.ddd.tactical.exception.EntityNotFoundException
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

public inline fun <reified E : Entity<E, I>, I : Identifier> JpaEntityRepository<E, I>.findForUpdateByIdOrThrow(
    id: I,
): E = this.findForUpdateByIdOrNull(id)
    ?: throw EntityNotFoundException(E::class, id)

public inline fun <
    reified A : AggregateRoot<A, I>,
    I : Identifier,
> JpaAggregateRepository<A, I>.findForUpdateByIdOrThrow(id: I): A = this.findForUpdateByIdOrNull(id)
    ?: throw AggregateNotFoundException(A::class, id)
