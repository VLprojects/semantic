# semantic-type-simple-spring-boot-starter-jdbc

One dependency for a Spring Data JDBC service with typed values. It holds no code, only
dependencies:

| Dependency | What it gives |
| --- | --- |
| `semantic-type-simple-spring-boot` | the auto-configuration of the type family |
| `semantic-type-simple-spring-data-jdbc` | `TypedJdbcReadingConverter` and `TypedJdbcWritingConverter` for a field, a key in `@Id` and a parameter of a query |
| `spring-boot-starter-data-jdbc` | Spring Data JDBC |

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-spring-boot-starter-jdbc")
}
```

With the starter an entity takes typed values with nothing to configure:
`TypedDataJdbcAutoConfiguration` registers both converters in `JdbcCustomConversions`.

```kotlin
data class Purchase(
    @Id
    val id: PurchaseId,
    val cartId: CartId,
    @Version
    val version: Long? = null,
)

interface PurchaseRepository : CrudRepository<Purchase, PurchaseId> {

    fun findAllByCartId(cartId: CartId): List<Purchase>
}
```

A key assigned up front needs `@Version` or `Persistable`. A service with `JdbcCustomConversions` or
an `AbstractJdbcConfiguration` of its own adds the converters there itself, as the
[README of `semantic-type-simple-spring-data-jdbc`](../../../spring/data/jdbc/README.md) shows.

## Not in the starter

Typed values in requests, in configuration properties and in JSON need `semantic-type-simple-spring` and
`semantic-type-simple-jackson`: the auto-configuration turns them on when the service adds them.
