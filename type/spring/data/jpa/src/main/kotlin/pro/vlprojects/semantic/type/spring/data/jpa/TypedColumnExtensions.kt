package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Column
import org.hibernate.mapping.Component
import org.hibernate.mapping.Table

internal const val VALUE_PROPERTY = "value"

private const val PLACEHOLDER_PREFIX = "typed_column_placeholder_"

internal fun Component.resolveValueColumn() = this.properties
    .singleOrNull { property -> property.name == VALUE_PROPERTY }
    ?.columns
    ?.singleOrNull()

internal fun Column.isPlaceholder() = this.name.startsWith(PLACEHOLDER_PREFIX)

// The table keys its columns by name, so a second typed column named value would be taken for this one.
internal fun Column.renameToPlaceholder(table: Table) = this.rename(
    "$PLACEHOLDER_PREFIX${System.identityHashCode(this)}",
    table,
)

internal fun Column.rename(name: String, table: Table) {
    this.name = name
    table.columnRenamed(this)
}

internal fun MetadataBuildingContext.toPhysicalColumnName(name: String): String {
    val database = this.metadataCollector.database
    val namingStrategy = this.buildingOptions.physicalNamingStrategy

    return name
        .let(database::toIdentifier)
        .let { logicalName -> namingStrategy.toPhysicalColumnName(logicalName, database.jdbcEnvironment) }
        .text
}
