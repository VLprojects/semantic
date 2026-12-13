package pro.vlprojects.semantic.type.simple.spring.data.jpa

import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Column
import org.hibernate.mapping.Component
import org.hibernate.mapping.Property
import org.hibernate.mapping.Table

internal class TypedColumnNamer(
    private val embeddable: Component,
    private val context: MetadataBuildingContext,
) {

    private val column = embeddable
        .getProperty(VALUE)
        .columns
        .single()

    fun isNamedByDefault() = column.name == toPhysicalColumnName(VALUE)

    // The table keys its columns by name, so the next typed column named value would be taken for this one.
    fun reserveName() {
        rename(column, "$RESERVED_NAME_PREFIX${System.identityHashCode(column)}", embeddable.table)
    }

    // The first call for an entity renames all its reserved columns, the calls of its other typed fields find theirs renamed:
    // O(fields) time per entity, O(depth of embedding) memory.
    fun renameReservedColumns() {
        if (isReserved(column)) {
            collectEntityProperties().forEach(::renameReservedColumn)
        }
        // A typed value the walk does not reach keeps the name JPA gives it.
        if (isReserved(column)) {
            rename(column, VALUE, embeddable.table)
        }
    }

    private fun collectEntityProperties() = sequenceOf(embeddable.owner.identifierProperty)
        .filterNotNull()
        .plus(embeddable.owner.propertyClosure)
        .flatMap(::collectEmbeddedProperties)

    private fun collectEmbeddedProperties(property: Property): Sequence<Property> {
        val embedded = property.value as? Component
        val nestedProperties = embedded?.properties.orEmpty()

        return nestedProperties
            .asSequence()
            .flatMap(::collectEmbeddedProperties)
            .plus(property)
    }

    private fun renameReservedColumn(property: Property) {
        val embedded = property.value as? Component
        val valueColumn = embedded?.let(::resolveValueColumn)

        if (valueColumn?.let(::isReserved) == true) {
            rename(valueColumn, property.name, embedded.table)
        }
    }

    private fun resolveValueColumn(embedded: Component) = embedded
        .properties
        .singleOrNull { property -> property.name == VALUE }
        ?.columns
        ?.singleOrNull()

    private fun isReserved(column: Column) = column.name.startsWith(RESERVED_NAME_PREFIX)

    // Hibernate resolves a join column through the logical name of the column it refers to.
    private fun rename(column: Column, logicalName: String, table: Table) {
        column.name = toPhysicalColumnName(logicalName)
        table.columnRenamed(column)
        context.metadataCollector.addColumnNameBinding(table, logicalName, column)
    }

    private fun toPhysicalColumnName(logicalName: String): String {
        val database = context.metadataCollector.database
        val namingStrategy = context.buildingOptions.physicalNamingStrategy

        return logicalName
            .let(database::toIdentifier)
            .let { identifier -> namingStrategy.toPhysicalColumnName(identifier, database.jdbcEnvironment) }
            .text
    }

    private companion object {

        const val VALUE = "value"

        const val RESERVED_NAME_PREFIX = "typed_column_reserved_"
    }
}
