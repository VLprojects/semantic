# semantic-type-simple-spring-boot-starter-mongodb

One dependency for a Spring Data MongoDB service with typed values. It holds no code, only
dependencies:

| Dependency | What it gives |
| --- | --- |
| `semantic-type-simple-spring-boot` | the auto-configuration of the type family |
| `semantic-type-simple-spring-data-mongodb` | `TypedMongoReadingConverter` and `TypedMongoWritingConverter` for a field, a key in `@Id`, an element of a collection, a key and a value of a map and a parameter of a query |
| `spring-boot-starter-data-mongodb` | Spring Data MongoDB and the driver |

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-spring-boot-starter-mongodb")
}
```

With the starter a document takes typed values with nothing to configure:
`TypedDataMongoAutoConfiguration` registers both converters in `MongoCustomConversions`, for the
blocking and the reactive repositories.

```kotlin
data class Cart(
    @Id
    val id: CartId,
    val owner: Email,
    val items: Map<Sku, Quantity>,
)

interface CartRepository : CrudRepository<Cart, CartId> {

    fun findAllByOwner(owner: Email): List<Cart>
}
```

A typed key of a map has to wrap a `String`. A service with `MongoCustomConversions` of its own adds
the converters there itself, as the
[README of `semantic-type-simple-spring-data-mongodb`](../../../spring/data/mongodb/README.md) shows.

## Not in the starter

Typed values in requests, in configuration properties and in JSON need `semantic-type-simple-spring` and
`semantic-type-simple-jackson`: the auto-configuration turns them on when the service adds them.
