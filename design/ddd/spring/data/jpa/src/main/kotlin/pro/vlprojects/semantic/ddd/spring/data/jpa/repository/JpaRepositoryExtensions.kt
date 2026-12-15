package pro.vlprojects.semantic.ddd.spring.data.jpa.repository

import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.exception.AggregateNotFoundException
import pro.vlprojects.semantic.ddd.tactical.exception.EntityNotFoundException
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import java.io.Serializable

public inline fun <reified E : Entity<E, I>, I> JpaEntityRepository<E, I>.findForUpdateByIdOrThrow(
    id: I,
): E where I : Identifier, I : Serializable = this.findForUpdateByIdOrNull(id)
    ?: throw EntityNotFoundException(E::class, id)

public inline fun <
    reified A : AggregateRoot<A, I>,
    I,
> JpaAggregateRepository<A, I>.findForUpdateByIdOrThrow(id: I): A where I : Identifier, I : Serializable =
    this.findForUpdateByIdOrNull(id)
        ?: throw AggregateNotFoundException(A::class, id)
