package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.binder.TypeBinder
import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Column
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
            // The table keys its columns by name, so the next typed column would be taken for this one.
            column.rename("$VALUE${System.identityHashCode(column)}", embeddable)
            // The field that holds the value is known only once the entity is bound.
            context.metadataCollector.addSecondPass { _ ->
                embeddable.roleName
                    .substringAfterLast('.')
                    .let { fieldName -> toPhysicalColumnName(fieldName, context) }
                    .let { name -> column.rename(name, embeddable) }
            }
        }
    }

    private fun Column.rename(name: String, embeddable: Component) {
        this.name = name
        embeddable.table.columnRenamed(this)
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
