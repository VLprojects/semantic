# semantic-type-spring-data

Converters of typed values for `CustomConversions` of Spring Data, shared by the stores that map
values through it: JDBC, MongoDB, R2DBC, Cassandra. A store writes a typed value as the value it
wraps and reads it back through the factory the type declares with `@DeclaredFactory`.

| Converter | Direction | How |
| --- | --- | --- |
| `TypedReadingConverter` | a value of the store → a typed value | converts the value to the type the factory takes with the conversion service of the store (`Timestamp → Instant`, `Integer → Long`), then calls the factory; the same as `TypedBoxingConverter` of `semantic-type-spring` |
| `TypedWritingConverter` | a typed value → a value of the store | takes `value`; the store writes it as it writes that value |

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

The modules of the stores, `jdbc` and `mongodb`, put both converters into the set for their own
`CustomConversions` and pass the conversion service of the store to the reading one.

JPA does not use this module: there the provider of JPA maps the columns, not `CustomConversions`,
and a typed value extends `AbstractJpaTyped` of `semantic-type-spring-data-jpa`.
