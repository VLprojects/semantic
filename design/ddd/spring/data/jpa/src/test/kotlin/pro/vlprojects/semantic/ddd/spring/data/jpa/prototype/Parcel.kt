package pro.vlprojects.semantic.ddd.spring.data.jpa.prototype

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.MappedSuperclass

@MappedSuperclass
abstract class ColumnId(
    @field:Column(name = "id", updatable = false, nullable = false)
    val value: Long,
) {

    override fun equals(other: Any?) =
        other != null && this::class == other::class && value == (other as ColumnId).value

    override fun hashCode() = value.hashCode()
}

@Embeddable
class ParcelId(
    value: Long,
) : ColumnId(value)

@Entity
class Parcel {

    @EmbeddedId
    lateinit var identifier: ParcelId
}
