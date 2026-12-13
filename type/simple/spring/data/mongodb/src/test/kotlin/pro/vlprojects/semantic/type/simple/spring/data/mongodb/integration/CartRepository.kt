package pro.vlprojects.semantic.type.simple.spring.data.mongodb.integration

import org.springframework.data.repository.CrudRepository

interface CartRepository : CrudRepository<Cart, CartId> {

    fun findAllByOwner(owner: Email): List<Cart>

    fun findAllByOwnerIn(owners: Collection<Email>): List<Cart>
}
