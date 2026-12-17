# semantic-type-simple

One plain value wrapped in a type of the model: a `CartId` in place of a `UUID`, an `Email` in place
of a `String`. A typed value is equal to another of the same class with an equal value, is made only
by the factory of its type and carries no dependency but Kotlin reflection.

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple")
}
```

```kotlin
@DeclaredFactory(CartId.Factory::class)
class CartId private constructor(value: UUID) : TypedUuid(value) {

    companion object Factory : TypedUuidFactory<CartId>(::CartId)
}

@DeclaredFactory(Email.Factory::class)
class Email private constructor(value: String) : TypedString(value) {

    init {
        require("@" in value) { "Email has no domain, [value: $value]" }
    }

    companion object Factory : TypedStringFactory<Email>(::Email)
}

val cartId = CartId.of(UUID.randomUUID())
val email = Email.parse("buyer@example.com")
```

| Declaration | What it is |
| --- | --- |
| `Typed` | the contract: a type of the model that holds one `value` |
| `AbstractTyped` | the base: equal by class and value, `hashCode` and `toString` of the value, `Serializable` |
| `TypedString`, `TypedUuid`, `TypedInstant` and others | aliases of `AbstractTyped` for the common values: text, `Boolean`, `Char`, numbers, `UUID`, the types of `java.time` |
| `TypedFactory` | makes a typed value with `of` from a value and with `parse` from text |
| `TypedStringFactory`, `TypedUuidFactory` and others | a factory per alias, each parsing the text of its value: ISO text for `java.time`, only `true` and `false` for `Boolean` |
| `DeclaredFactory` | names the factory of a type, so a framework makes the type without knowing it |
| `TypedResolver` | finds the declared factory of a type and the class of its value, for the adapters |
| `TypedComparable`, `TypedComparator` | order typed values by their values |

## Equality

Two typed values are equal when they are of one class and hold equal values: a `CartId` and an
`OrderId` of the same `UUID` are not equal, and a typed value is never equal to the value it holds.

## A factory and an invariant

The constructor stays private, and the factory is the only way to make a value: `of` takes the
value, `parse` takes its text and converts it first. An invariant lives in `init`, so both ways keep
it, and a value the type rejects fails with the exception of the check.

`@DeclaredFactory` is what the adapters read: Jackson, the Spring conversion service and Spring
Data make a typed value through the factory it names. The factory is a companion object, an object
or a class with a constructor without parameters, and it has to make the type that declares it.

## Order

A type that extends `TypedComparable` sorts by its value. Without it, `TypedComparator` gives an
order from outside:

```kotlin
class Priority private constructor(value: Int) : TypedInt(value), TypedComparable<Priority>

val byDate = TypedComparator.naturalOrder<DeliveryDate, LocalDate>()
val newestFirst = TypedComparator.reverseOrder<DeliveryDate, LocalDate>()
```

## Adapters

| Module | Where a typed value goes |
| --- | --- |
| [`semantic-type-simple-jackson`](../jackson/README.md) | JSON |
| [`semantic-type-simple-spring`](../spring/core/README.md) | parameters of requests, configuration properties, headers of messages |
| [`semantic-type-simple-spring-data`](../spring/data/core/README.md) | stores of Spring Data: [JPA](../spring/data/jpa/README.md), [JDBC](../spring/data/jdbc/README.md), [MongoDB](../spring/data/mongodb/README.md) |
| [`semantic-type-simple-spring-boot`](../spring-boot/autoconfigure/README.md) | all of them in a Spring Boot service, without configuration |
