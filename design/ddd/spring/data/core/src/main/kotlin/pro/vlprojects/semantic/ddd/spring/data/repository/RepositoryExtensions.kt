package pro.vlprojects.semantic.ddd.spring.data.repository

import org.springframework.data.repository.findByIdOrNull
import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.exception.AggregateNotFoundException
import pro.vlprojects.semantic.ddd.tactical.exception.EntityNotFoundException
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.ddd.tactical.specification.Specification

// Reified, since a repository of Spring Data does not tell the class of its entity.
public inline fun <reified E : Entity<E, I>, I : Identifier> EntityRepository<E, I>.findByIdOrThrow(id: I): E =
    this.findByIdOrNull(id)
        ?: throw EntityNotFoundException(E::class, id)

public inline fun <
    reified A : AggregateRoot<A, I>,
    I : Identifier,
> AggregateRepository<A, I>.findByIdOrThrow(id: I): A = this.findByIdOrNull(id)
    ?: throw AggregateNotFoundException(A::class, id)

public inline fun <reified T : Any> SpecificationExecutor<T>.findOneOrThrow(specification: Specification<T>): T =
    this.findOne(specification)
        ?: throw EntityNotFoundException(
            entityClass = T::class,
            identifier = null,
            message = "Entity is not found, [class: ${T::class.simpleName}, specification: $specification]",
        )
