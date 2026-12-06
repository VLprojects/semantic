package pro.vlprojects.semantic.ddd.spring.data.jpa.prototype

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Column
import jakarta.persistence.Converter
import jakarta.persistence.Entity
import jakarta.persistence.Id

class LabelId(
    val value: Long,
) {

    override fun equals(other: Any?) = other is LabelId && value == other.value

    override fun hashCode() = value.hashCode()
}

@Converter(autoApply = true)
class LabelIdConverter : AttributeConverter<LabelId, Long> {

    override fun convertToDatabaseColumn(attribute: LabelId) = attribute.value

    override fun convertToEntityAttribute(column: Long) = LabelId(column)
}

@Entity
class Label {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    lateinit var identifier: LabelId
}
