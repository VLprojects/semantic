package pro.vlprojects.semantic.type.simple.spring.data.jdbc.acceptance

import org.springframework.data.annotation.Id

data class Customer(
    @Id
    val id: CustomerId,
)
