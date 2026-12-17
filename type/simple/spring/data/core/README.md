# semantic-type-simple-spring-data

Converters of typed values for `CustomConversions` of Spring Data, shared by the stores that map
values through it: JDBC, MongoDB, R2DBC, Cassandra. A store writes a typed value as the value it
wraps and reads it back through the factory the type declares with `@DeclaredFactory`.

| Converter | Direction | How |
| --- | --- | --- |
| `TypedReadingConverter` | a value of the store → a typed value | converts the value to the type the factory takes with the conversion service of the store (`Timestamp → Instant`, `Integer → Long`), then calls the factory |
| `TypedWritingConverter` | a typed value → a value of the store | takes `value` where the store asks for any value or for the type of the value; another target, such as `String` for a `UUID`, is left to the converters of the store |

Both stay apart from the converters of `semantic-type-simple-spring` for Spring MVC and messages: there
a typed value stays itself where any object is expected, while a store asks for any object to get
the value it writes. Only the factory and the type it takes come from one place,
`TypedResolver` of `semantic-type-simple`.

One pair covers every typed value: no list of types to keep. `CustomConversions` takes a typed
value for a simple type, as it takes the source of any writing converter, so a store maps it to a
column or a field rather than to a nested entity. A value the type rejects fails the reading with
`ConversionFailedException`.

```kotlin
val conversions = CustomConversions(
    StoreConversions.NONE,
    listOf(TypedReadingConverter { conversionService }, TypedWritingConverter()),
)
```

A store hands the written value to its driver as it is, with no second pass through its converters,
so `TypedWritingConverter` suits a store whose driver takes the value itself. The modules of the
stores, `jdbc` and `mongodb`, read through `TypedReadingConverter` and write the value as a field of its own
class is written: `Instant` goes to JDBC as a `Timestamp`, `LocalDate` to MongoDB as the `Date` of
Spring Data.

JPA does not use this module: there the provider of JPA maps the columns, not `CustomConversions`,
and a typed value extends `AbstractJpaTyped` of `semantic-type-simple-spring-data-jpa`.
