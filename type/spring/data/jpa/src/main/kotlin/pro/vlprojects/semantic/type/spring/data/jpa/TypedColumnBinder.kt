package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.binder.TypeBinder
import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Column
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass
import org.hibernate.mapping.Property
import org.hibernate.mapping.Table

public class TypedColumnBinder : TypeBinder<TypedColumn> {

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, entity: PersistentClass): Unit = Unit

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, embeddable: Component) {
        val column = embeddable
            .getProperty(VALUE)
            .columns
            .single()

        if (column.name == toPhysicalColumnName(VALUE, context)) {
            // The table keys its columns by name, so the next typed column would be taken for this one.
            column.rename("$PENDING${System.identityHashCode(column)}", embeddable.table)
            // The field that holds the value is known only once the entity is bound.
            context.metadataCollector.addSecondPass { _ ->
                if (column.isPending()) {
                    nameColumns(embeddable.owner, context)
                }
            }
        }
    }

    // The first pass of an entity names all its typed columns in one walk, the rest find theirs named:
    // O(fields + typed fields) time, O(depth of embedding) memory.
    private fun nameColumns(entity: PersistentClass, context: MetadataBuildingContext) {
        sequenceOf(entity.identifierProperty)
            .filterNotNull()
            .plus(entity.propertyClosure)
            .flatMap(::expand)
            .forEach { property -> nameColumn(property, context) }
    }

    private fun expand(property: Property): Sequence<Property> = property.value
        .let { value -> (value as? Component)?.properties.orEmpty() }
        .asSequence()
        .flatMap(::expand)
        .plus(property)

    private fun nameColumn(property: Property, context: MetadataBuildingContext) {
        val embeddable = property.value as? Component

        embeddable
            ?.properties
            ?.singleOrNull { candidate -> candidate.name == VALUE }
            ?.columns
            ?.singleOrNull()
            ?.takeIf { column -> column.isPending() }
            ?.rename(toPhysicalColumnName(property.name, context), embeddable.table)
    }

    private fun Column.isPending() = this.name.startsWith(PENDING)

    private fun Column.rename(name: String, table: Table) {
        this.name = name
        table.columnRenamed(this)
    }

    private fun toPhysicalColumnName(name: String, context: MetadataBuildingContext): String {
        val database = context.metadataCollector.database
        val namingStrategy = context.buildingOptions.physicalNamingStrategy

        return name
            .let(database::toIdentifier)
            .let { logicalName -> namingStrategy.toPhysicalColumnName(logicalName, database.jdbcEnvironment) }
            .text
    }

    private companion object {

        const val VALUE = "value"

        const val PENDING = "pending_typed_column_"
    }
}
