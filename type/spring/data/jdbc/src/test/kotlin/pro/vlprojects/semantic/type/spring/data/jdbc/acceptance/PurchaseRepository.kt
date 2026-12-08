package pro.vlprojects.semantic.type.spring.data.jdbc.acceptance

import org.springframework.data.repository.CrudRepository

interface PurchaseRepository : CrudRepository<Purchase, PurchaseId> {

    fun findAllByCartId(cartId: CartId): List<Purchase>
}
