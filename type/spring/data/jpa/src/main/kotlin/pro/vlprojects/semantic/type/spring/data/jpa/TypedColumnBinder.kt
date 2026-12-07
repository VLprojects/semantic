package pro.vlprojects.semantic.type.spring.data.jpa

import org.hibernate.binder.TypeBinder
import org.hibernate.boot.spi.MetadataBuildingContext
import org.hibernate.mapping.Component
import org.hibernate.mapping.PersistentClass

public class TypedColumnBinder : TypeBinder<TypedColumn> {

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, entity: PersistentClass): Unit = Unit

    override fun bind(annotation: TypedColumn, context: MetadataBuildingContext, embeddable: Component) {
        // Hibernate binds the elements of a collection while it runs the second passes, and those take no new ones.
        if (context.metadataCollector.isInSecondPass) {
            return
        }

        val columnNamer = TypedColumnNamer(embeddable, context)

        if (columnNamer.isNamedByDefault()) {
            columnNamer.reserveName()
            // The fields of the entity are known only once Hibernate has bound it.
            context.metadataCollector.addSecondPass { _ -> columnNamer.renameReservedColumns() }
        }
    }
}
