# semantic-type-spring-data-jpa

Typed values in JPA entities: a key in `@EmbeddedId`, a reference to another aggregate and a value
object, all through one base. JPA builds an `@Embeddable` by a constructor with no arguments, and
`kotlin-jpa` writes one into a subclass only when its superclass has one, so a typed value of an
entity extends `AbstractJpaTyped` rather than `AbstractTyped`.

```kotlin
@Embeddable
class CartId private constructor(value: UUID) : AbstractJpaTyped<UUID>(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}

@Entity
class Purchase(
    @EmbeddedId
    val id: PurchaseId,          // id
    val cartId: CartId,          // cart_id
    val email: Email,            // email
    @AttributeOverride(name = "value", column = Column(name = "source_cart"))
    val sourceCartId: CartId,    // source_cart
)
```

## Columns

| Where the typed value lies | Column | How to name another |
| --- | --- | --- |
| a field of an entity, its key, a field of a mapped superclass or of an embeddable | the name of the field, through the physical naming strategy: `cartId` → `cart_id` | `@AttributeOverride(name = "value", column = Column(name = …))` on the field |
| an element of `@ElementCollection` | `value`, as JPA names it | `@AttributeOverride(name = "value", column = Column(name = …))` on the collection, `@CollectionTable` for its table and join column |

Join columns of `@ManyToOne`, `@OneToOne`, `@OneToMany` and `@ManyToMany` refer to a typed key by
the name of its field: `cart` → `cart_id`.

The names come from `@TypedColumn` on the base: its binder is a `TypeBinder` of Hibernate. Another
provider of JPA skips it, and the column of every typed value is `value`, as JPA names it.
