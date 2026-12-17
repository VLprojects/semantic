# type/simple/spring/data/jpa

Typed values in JPA entities, in two ways:

| Module | Artifact | The typed value | What it gives |
| --- | --- | --- | --- |
| [`core`](core) | `semantic-type-simple-spring-data-jpa` | extends `AbstractJpaTyped` and is an `@Embeddable` | a key in `@EmbeddedId`, a reference to another aggregate, a value object; the column is named after the field |
| [`ksp`](ksp) | `semantic-type-simple-spring-data-jpa-ksp` | any `Typed` with a factory, `TypedString` or `AbstractTyped` among them | a field of an entity stored in a column of its value by an `AttributeConverter` that KSP generates |

A key stays an `@Embeddable`: Hibernate 7 applies no converter to `@Id`.

## A typed value as an embeddable

JPA builds an `@Embeddable` by a constructor with no arguments, and `kotlin-jpa` writes one into a
subclass only when its superclass has one, so a typed value of an entity extends `AbstractJpaTyped`
rather than `AbstractTyped`.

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

### Columns

| Where the typed value lies | Column | How to name another |
| --- | --- | --- |
| a field of an entity, its key, a field of a mapped superclass or of an embeddable | the name of the field, through the physical naming strategy: `cartId` → `cart_id` | `@AttributeOverride(name = "value", column = Column(name = …))` on the field |
| an element of `@ElementCollection` | `value`, as JPA names it | `@AttributeOverride(name = "value", column = Column(name = …))` on the collection, `@CollectionTable` for its table and join column |

Join columns of `@ManyToOne`, `@OneToOne`, `@OneToMany` and `@ManyToMany` refer to a typed key by
the name of its field: `cart` → `cart_id`.

The names come from `@TypedColumn` on the base: its binder is a `TypeBinder` of Hibernate. Another
provider of JPA skips it, and the column of every typed value is `value`, as JPA names it.

## A typed value without JPA

The problem: a typed value of the domain often knows nothing of JPA. It extends `TypedString` or
`AbstractTyped`, it is no `@Embeddable`, and Hibernate cannot store a field of it. JPA stores such a
field through an `AttributeConverter`, one per type: one converter for all typed values cannot work,
because JPA makes one instance of a converter and never tells it the type of the field, so the
converter does not know which typed value to build from a column. The other ways of Hibernate 7
need the same line for every type as well: `@JavaTypeRegistration` and `@ConverterRegistration`
name each type, and a `TypeContributor` runs before Hibernate reads the entities, so it does not
know the types to register.

The answer: `TypedAttributeConverter` of `core` holds the conversion, and the KSP processor of `ksp`
writes the line for every typed value at build time.

```kotlin
// build.gradle.kts
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-spring-data-jpa")
    ksp("pro.vlprojects.semantic:semantic-type-simple-spring-data-jpa-ksp")
}
```

```kotlin
class Phone private constructor(value: String) : TypedString(value) {

    companion object Factory : TypedStringFactory<Phone>(::Phone)
}

// Generated next to Phone, in its package.
@Converter(autoApply = true)
public class PhoneConverter : TypedAttributeConverter<Phone, String>(Phone.Factory)

@Entity
class Subscriber(
    @EmbeddedId
    val id: SubscriberId,
    val phone: Phone,            // phone varchar
    @ElementCollection
    val topics: Set<Topic>,      // subscriber_topics.topics varchar
)

interface SubscriberRepository : JpaRepository<Subscriber, SubscriberId> {

    fun findByPhone(phone: Phone): Subscriber?
}
```

The processor writes a converter for every class of the module that implements `Typed` and has a
factory: the one in `@DeclaredFactory`, an object as it is and a class through its constructor, or
else a companion that extends `TypedFactory`. It skips an object, an enum, an interface, an
`@Embeddable`, an abstract or open class, a generic class, and a private or protected one; a typed
value that is internal, or lies in an internal class, gets an internal converter. A nested type
gets the names of its outer classes: `Order.Number` → `OrderNumberConverter`.

Spring Boot finds a `@Converter` in the packages of its entities. A typed value in another package
needs that package in `@EntityScan`, and plain JPA needs the converter among its managed classes.
KSP sees only the sources of its module, so a typed value of another module gets its converter in
that module, or a hand-written line in this one:

```kotlin
@Converter(autoApply = true)
class PhoneConverter : TypedAttributeConverter<Phone, String>(Phone.Factory)
```
