package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.binder.TypeBinder
import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass

public class TypedColumnBinder : TypeBinder<TypedColumn> {

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, entity: PersistentClass): Unit = Unit

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, embeddable: Component) {
        val column = embeddable.resolveValueColumn()

        if (column?.name == context.toPhysicalColumnName(VALUE_PROPERTY)) {
            column.renameToPlaceholder(embeddable.table)
            TypedColumnSecondPass(embeddable.owner, column, context)
                .let(context.metadataCollector::addSecondPass)
        }
    }
}
