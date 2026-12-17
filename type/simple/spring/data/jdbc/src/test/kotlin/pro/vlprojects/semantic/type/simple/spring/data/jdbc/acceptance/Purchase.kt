package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.Version
import org.springframework.data.jdbc.core.mapping.AggregateReference

// An identifier assigned up front makes a new entity only through a version that is not set yet.
data class Purchase(
    @Id
    val id: PurchaseId,
    val cartId: CartId,
    val customerId: AggregateReference<Customer, CustomerId>,
    val email: Email?,
    val paidAt: PaymentTime,
    @Version
    val version: Long? = null,
)
