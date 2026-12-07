package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.boot.spi.SecondPass
import org.hibernate.mapping.Column
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass
import org.hibernate.mapping.Property

// The first pass of an entity names all its placeholder columns, the passes of its other typed fields find theirs named:
// O(fields) time per entity, O(depth of embedding) memory.
internal class TypedColumnSecondPass(
    private val entity: PersistentClass,
    private val column: Column,
    private val context: MetadataBuildingContext,
) : SecondPass {

    override fun doSecondPass(persistentClasses: Map<String, PersistentClass>) {
        if (column.isPlaceholder()) {
            listProperties().forEach(::nameColumnAfter)
        }
    }

    private fun listProperties() = sequenceOf(entity.identifierProperty)
        .filterNotNull()
        .plus(entity.propertyClosure)
        .flatMap(::listWithNested)

    private fun listWithNested(property: Property): Sequence<Property> = (property.value as? Component)
        ?.properties
        .orEmpty()
        .asSequence()
        .flatMap(::listWithNested)
        .plus(property)

    private fun nameColumnAfter(property: Property) {
        val embeddable = property.value as? Component
        val column = embeddable?.resolveValueColumn()

        if (column?.isPlaceholder() == true) {
            column.rename(context.toPhysicalColumnName(property.name), embeddable.table)
        }
    }
}
