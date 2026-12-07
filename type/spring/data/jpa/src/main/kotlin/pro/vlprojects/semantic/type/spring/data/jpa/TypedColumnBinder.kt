package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.binder.TypeBinder
import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass

public class TypedColumnBinder : TypeBinder<TypedColumn> {

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, entity: PersistentClass): Unit = Unit

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, embeddable: Component) {
        val column = embeddable
            .getProperty(VALUE)
            .columns
            .single()

        if (column.name == toPhysicalColumnName(VALUE, context)) {
            column.name = embeddable.roleName
                .substringAfterLast('.')
                .let { fieldName -> toPhysicalColumnName(fieldName, context) }
            embeddable.table.columnRenamed(column)
        }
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
    }
}
