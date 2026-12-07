package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.boot.spi.SecondPass
import org.hibernate.mapping.Column
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass
import org.hibernate.mapping.Property
import org.hibernate.mapping.Table

// The first pass of an entity names all its reserved columns, the passes of its other typed fields find theirs named:
// O(fields) time per entity, O(depth of embedding) memory.
internal class TypedColumnSecondPass(
    private val embeddable: Component,
    private val context: MetadataBuildingContext,
) : SecondPass {

    private val column = embeddable
        .getProperty(VALUE)
        .columns
        .single()

    fun isNamedByDefault() = column.name == toPhysicalColumnName(VALUE)

    // The table keys its columns by name, so the next typed column named value would be taken for this one.
    fun reserveColumn() {
        rename(column, "$RESERVED_NAME_PREFIX${System.identityHashCode(column)}", embeddable.table)
    }

    override fun doSecondPass(persistentClasses: Map<String, PersistentClass>) {
        if (isReserved(column)) {
            listProperties().forEach(::nameColumn)
        }
    }

    private fun listProperties() = sequenceOf(embeddable.owner.identifierProperty)
        .filterNotNull()
        .plus(embeddable.owner.propertyClosure)
        .flatMap(::listWithNested)

    private fun listWithNested(property: Property): Sequence<Property> = (property.value as? Component)
        ?.properties
        .orEmpty()
        .asSequence()
        .flatMap(::listWithNested)
        .plus(property)

    private fun nameColumn(property: Property) {
        val embedded = property.value as? Component
        val valueColumn = embedded?.let(::resolveValueColumn)

        if (valueColumn?.let(::isReserved) == true) {
            rename(valueColumn, toPhysicalColumnName(property.name), embedded.table)
        }
    }

    private fun resolveValueColumn(embedded: Component) = embedded.properties
        .singleOrNull { property -> property.name == VALUE }
        ?.columns
        ?.singleOrNull()

    private fun isReserved(column: Column) = column.name.startsWith(RESERVED_NAME_PREFIX)

    private fun rename(column: Column, name: String, table: Table) {
        column.name = name
        table.columnRenamed(column)
    }

    private fun toPhysicalColumnName(name: String): String {
        val database = context.metadataCollector.database
        val namingStrategy = context.buildingOptions.physicalNamingStrategy

        return name
            .let(database::toIdentifier)
            .let { logicalName -> namingStrategy.toPhysicalColumnName(logicalName, database.jdbcEnvironment) }
            .text
    }

    private companion object {

        const val VALUE = "value"

        const val RESERVED_NAME_PREFIX = "typed_column_reserved_"
    }
}
