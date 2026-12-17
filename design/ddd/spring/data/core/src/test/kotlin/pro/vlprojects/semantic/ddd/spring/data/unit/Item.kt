package pro.vlprojects.semantic.ddd.spring.data.unit

import pro.vlprojects.semantic.ddd.spring.data.AbstractSpringDataEntity
import pro.vlprojects.semantic.ddd.tactical.id.Identifier
import pro.vlprojects.semantic.type.simple.AbstractTyped

class ItemId(
    value: Long,
) : AbstractTyped<Long>(value),
    Identifier

open class Item(
    identifier: ItemId,
) : AbstractSpringDataEntity<Item, ItemId>() {

    init {
        this.identifier = identifier
    }

    fun loaded() = apply { markPersisted() }
}

class Bundle(
    identifier: ItemId,
) : AbstractSpringDataEntity<Bundle, ItemId>() {

    init {
        this.identifier = identifier
    }
}

// ProxyUtils tells a CGLIB proxy by the $$ in the name of its class.
@Suppress("ktlint:standard:class-naming")
class `Item$$Proxy`(
    identifier: ItemId,
) : Item(identifier)
