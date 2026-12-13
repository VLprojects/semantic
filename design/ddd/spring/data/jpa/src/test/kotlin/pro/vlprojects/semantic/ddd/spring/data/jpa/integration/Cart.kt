package pro.vlprojects.semantic.ddd.spring.data.jpa.integration

import pro.vlprojects.semantic.ddd.spring.data.jpa.AbstractJpaAggregateRoot
import pro.vlprojects.semantic.ddd.tactical.aggregate.BaseRevision
import pro.vlprojects.semantic.ddd.tactical.aggregate.Revision
import pro.vlprojects.semantic.ddd.tactical.event.AbstractEvent
import pro.vlprojects.semantic.ddd.tactical.event.EventMeta
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.type.simple.spring.data.jpa.AbstractJpaTyped
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity

@Embeddable
class CartId(
    value: Long,
) : AbstractJpaTyped<Long>(value),
    Identifier

class ItemAdded(
    meta: EventMeta,
    aggregateRevision: Revision<CartId>,
) : AbstractEvent<Cart, CartId>(meta, aggregateRevision)

@Entity
class Cart(
    identifier: CartId,
) : AbstractJpaAggregateRoot<Cart, CartId>() {

    init {
        this.identifier = identifier
    }

    var items = 0
        protected set

    fun add() = change {
        items += 1
        register(ItemAdded(EventMeta.of<ItemAdded>(UuidEventId.new()), BaseRevision.of(this)))
    }
}
