package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param

interface PurchaseRepository : CrudRepository<Purchase, PurchaseId> {

    fun findAllByCartId(cartId: CartId): List<Purchase>

    fun findAllByCartIdIn(cartIds: Collection<CartId>): List<Purchase>

    @Query("select * from purchase where email = :email")
    fun findAllWithEmail(@Param("email") email: Email): List<Purchase>
}
