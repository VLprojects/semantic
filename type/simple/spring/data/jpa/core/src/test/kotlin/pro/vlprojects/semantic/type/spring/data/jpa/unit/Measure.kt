package pro.vlprojects.semantic.type.spring.data.jpa.unit

import java.math.BigDecimal
import jakarta.persistence.Embeddable

@Embeddable
class Measure(
    val value: BigDecimal,
    val unit: String,
)
