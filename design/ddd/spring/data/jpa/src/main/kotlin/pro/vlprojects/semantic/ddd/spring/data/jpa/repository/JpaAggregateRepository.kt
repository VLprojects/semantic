package pro.vlprojects.semantic.ddd.spring.data.jpa.repository

import org.springframework.data.repository.NoRepositoryBean
import pro.vlprojects.semantic.ddd.spring.data.repository.AggregateRepository
import pro.vlprojects.semantic.ddd.tactical.aggregate.AggregateRoot
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import java.io.Serializable

@NoRepositoryBean
public interface JpaAggregateRepository<A : AggregateRoot<A, I>, I> :
    JpaEntityRepository<A, I>,
    AggregateRepository<A, I>
    where I : Identifier, I : Serializable
