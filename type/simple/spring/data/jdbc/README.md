# semantic-type-simple-spring-data-jdbc

Typed values in entities of Spring Data JDBC: a field, a key in `@Id` and a parameter of a query are
written to a column as the value they wrap and read back through the factory the type declares
with `@DeclaredFactory`. One set of converters covers every typed value: no list of types to keep.

```kotlin
@DeclaredFactory(CartId.Factory::class)
class CartId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}

data class Purchase(
    @Id
    val id: PurchaseId,       // id, bigint
    val cartId: CartId,       // cart_id, uuid
    val email: Email?,        // email, text
    val paidAt: PaymentTime,  // paid_at, timestamptz
    @Version
    val version: Long? = null,
)

interface PurchaseRepository : CrudRepository<Purchase, PurchaseId> {

    fun findAllByCartId(cartId: CartId): List<Purchase>
}

@Configuration(proxyBeanMethods = false)
@EnableJdbcRepositories
class JdbcConfiguration(
    private val jdbcConverter: ObjectProvider<JdbcConverter>,
) : AbstractJdbcConfiguration() {

    override fun userConverters() = listOf(
        TypedJdbcReadingConverter(::resolveConversionService),
        TypedJdbcWritingConverter(::resolveConversionService),
    )

    private fun resolveConversionService() = jdbcConverter
        .getObject()
        .conversionService
}
```

| Converter | Direction | How |
| --- | --- | --- |
| `TypedJdbcReadingConverter` | a value of a column → a typed value | delegates to `TypedReadingConverter` of `semantic-type-simple-spring-data`: converts the value to the type the factory takes (`Timestamp → Instant`, `Integer → Long`), then calls the factory |
| `TypedJdbcWritingConverter` | a typed value → a value of a column | takes `value` and gives it the column type of a field of its own class: `Instant` goes as a `Timestamp` |

Spring Data JDBC asks a converter of a typed value for any object and binds a `JdbcValue` as it
is, so the writing converter of `semantic-type-simple-spring-data` alone would leave the type of the
column unknown. `TypedJdbcWritingConverter` resolves it as Spring Data JDBC does for a field:
`JdbcColumnTypes` and `JdbcUtil.targetSqlTypeFor`.

Both converters take the value to the column and back with the conversion service of the
`JdbcConverter`: the converters of Spring Data JDBC and of the dialect. The `JdbcConverter` is built
from these converters, so they take its conversion service lazily, on the first conversion.

A key assigned up front makes Spring Data JDBC take a new entity for a saved one, so an entity with
a typed `@Id` needs `@Version` or `Persistable`. A value the type rejects fails the reading with
`ConversionFailedException`.

With Spring Boot nothing to configure: `TypedDataJdbcAutoConfiguration` of
`semantic-type-simple-spring-boot` registers both converters in `JdbcCustomConversions`. The configuration
above is for a service without Spring Boot or with an `AbstractJdbcConfiguration` of its own.
