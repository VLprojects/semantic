package pro.vlprojects.semantic.ddd.spring.data.repository

import org.springframework.data.repository.ListCrudRepository
import org.springframework.data.repository.ListPagingAndSortingRepository
import org.springframework.data.repository.NoRepositoryBean
import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.id.Identifier

@NoRepositoryBean
public interface EntityRepository<E : Entity<E, I>, I : Identifier> :
    ListCrudRepository<E, I>,
    ListPagingAndSortingRepository<E, I>
