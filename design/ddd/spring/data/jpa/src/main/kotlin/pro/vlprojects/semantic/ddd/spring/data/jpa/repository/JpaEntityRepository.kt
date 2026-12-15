package pro.vlprojects.semantic.ddd.spring.data.jpa.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.NoRepositoryBean
import pro.vlprojects.semantic.ddd.spring.data.repository.EntityRepository
import pro.vlprojects.semantic.ddd.tactical.entity.Entity
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import java.io.Serializable
import jakarta.persistence.LockModeType

@NoRepositoryBean
public interface JpaEntityRepository<E : Entity<E, I>, I> :
    JpaRepository<E, I>,
    EntityRepository<E, I>
    where I : Identifier, I : Serializable {

    // A derived query would split the name at Or; Hibernate reads id as the identifier whatever the attribute is named.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM #{#entityName} e WHERE e.id = ?1")
    public fun findForUpdateByIdOrNull(id: I): E?
}
