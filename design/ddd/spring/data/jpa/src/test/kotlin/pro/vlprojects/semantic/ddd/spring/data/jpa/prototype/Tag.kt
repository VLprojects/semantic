package pro.vlprojects.semantic.ddd.spring.data.jpa.prototype

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Column
import jakarta.persistence.Convert
import jakarta.persistence.Entity
import jakarta.persistence.Id

class TagId(
    val value: Long,
) {

    override fun equals(other: Any?) = other is TagId && value == other.value

    override fun hashCode() = value.hashCode()
}

class TagIdConverter : AttributeConverter<TagId, Long> {

    override fun convertToDatabaseColumn(attribute: TagId) = attribute.value

    override fun convertToEntityAttribute(column: Long) = TagId(column)
}

@Entity
class Tag {

    @Id
    @Convert(converter = TagIdConverter::class)
    @Column(name = "id", updatable = false, nullable = false)
    lateinit var identifier: TagId
}
