package pro.vlprojects.semantic.ddd.spring.data.jpa.prototype

import jakarta.persistence.AttributeOverride
import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity

@Embeddable
class ShelfId(
    @field:Column(name = "id", updatable = false, nullable = false)
    val code: Long,
) {

    override fun equals(other: Any?) = other is ShelfId && code == other.code

    override fun hashCode() = code.hashCode()
}

@Entity
class Shelf {

    @EmbeddedId
    @AttributeOverride(name = "value", column = Column(name = "value_column"))
    lateinit var identifier: ShelfId
}
