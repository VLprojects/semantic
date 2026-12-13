# semantic-type-simple-spring-data-mongodb

Typed values in documents of Spring Data MongoDB: a field, a key in `@Id`, an element of a
collection, a key and a value of a map and a parameter of a query are written as the value they wrap
and read back through the factory the type declares with `@DeclaredFactory`. One pair of converters
covers every typed value: no list of types to keep.

```kotlin
@DeclaredFactory(CartId.Factory::class)
class CartId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}

data class Cart(
    @Id
    val id: CartId,                  // _id: UUID
    val owner: Email,                // owner: "buyer@example.com"
    val items: Map<Sku, Quantity>,   // items: { "sku-1": 2 }
    val favourites: List<Sku>,       // favourites: ["sku-1"]
    val deliveryDate: DeliveryDate,  // deliveryDate: Date, as a field of LocalDate
)

interface CartRepository : CrudRepository<Cart, CartId> {

    fun findAllByOwner(owner: Email): List<Cart>
}

@Configuration(proxyBeanMethods = false)
class MongoConfiguration {

    @Bean
    fun mongoCustomConversions(mongoConverter: ObjectProvider<MappingMongoConverter>) = MongoCustomConversions(
        listOf(
            TypedMongoReadingConverter { mongoConverter.getObject().conversionService },
            TypedMongoWritingConverter { mongoConverter.getObject() },
        ),
    )
}
```

| Converter | Direction | How |
| --- | --- | --- |
| `TypedMongoReadingConverter` | a value of a document → a typed value | delegates to `TypedReadingConverter` of `semantic-type-simple-spring-data`: converts the value to the type the factory takes (`Date → LocalDate`, `Long → Int`), then calls the factory |
| `TypedMongoWritingConverter` | a typed value → a value of a document | takes `value` and writes it as a field of its own class: `LocalDate` goes as the `Date` of Spring Data, not of the driver |

Spring Data MongoDB asks a converter of a typed value for any object and hands the result to the
driver as it is, so the writing converter of `semantic-type-simple-spring-data` alone would let the codecs
of the driver write the value. The driver writes `LocalDate` at midnight in UTC, while Spring Data
reads it in the time zone of the JVM: west of UTC the date moves a day back.
`TypedMongoWritingConverter` passes the value to `MongoConverter.convertToMongoType`, so it is
written as a field of its own class.

Both converters take the value to the document and back with the `MappingMongoConverter`. It is
built from these converters, so they take it lazily, on the first conversion.

A key of a map is written as text: Spring Data MongoDB casts the converted key to `String`, so a
typed key has to wrap a `String`. A key in `@Id` assigned up front needs no `@Version`: Spring Data
MongoDB saves the entity with an upsert. A value the type rejects fails the reading with
`ConversionFailedException`.

With Spring Boot nothing to configure: `TypedDataMongoAutoConfiguration` of
`semantic-type-simple-spring-boot` registers both converters in `MongoCustomConversions`. The configuration
above is for a service without Spring Boot.
