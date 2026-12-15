package pro.vlprojects.semantic.type.spring.data.jpa

import pro.vlprojects.semantic.type.Typed
import pro.vlprojects.semantic.type.factory.TypedFactory
import jakarta.persistence.AttributeConverter

public abstract class TypedAttributeConverter<T : Typed<V>, V : Any>(
    private val factory: TypedFactory<T, V>,
) : AttributeConverter<T, V> {

    override fun convertToDatabaseColumn(attribute: T?): V? = attribute?.value

    override fun convertToEntityAttribute(dbData: V?): T? = dbData?.let(this.factory::of)
}
