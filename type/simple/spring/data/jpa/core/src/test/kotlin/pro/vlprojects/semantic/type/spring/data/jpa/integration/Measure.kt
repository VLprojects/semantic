package pro.vlprojects.semantic.type.spring.data.jpa.integration

import java.math.BigDecimal
import jakarta.persistence.Embeddable

@Embeddable
class Measure(
    val value: BigDecimal,
    val unit: String,
)
