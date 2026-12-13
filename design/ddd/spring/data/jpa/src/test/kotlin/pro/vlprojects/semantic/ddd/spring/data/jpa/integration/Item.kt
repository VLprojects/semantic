package pro.vlprojects.semantic.ddd.spring.data.jpa.integration

import pro.vlprojects.semantic.ddd.spring.data.jpa.AbstractJpaEntity
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity

@Embeddable
class ItemId(
    value: Long,
) : AbstractJpaTyped<Long>(value),
    Identifier

@Entity
class Item(
    identifier: ItemId,
) : AbstractJpaEntity<Item, ItemId>() {

    init {
        this.identifier = identifier
    }
}
