# semantic-type-simple-jackson

A Jackson 3 module for typed values: a typed value is written to JSON as the value it holds and read
back through the factory its type declares with `@DeclaredFactory`. One module covers every typed
value: no serializer per type.

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-jackson")
}
```

```kotlin
val mapper = JsonMapper.builder()
    .addModule(SemanticTypeModule())
    .build()

class Cart(
    val id: CartId,
    val owner: Email?,
    val items: Map<Sku, Quantity>,
)

// {"id":"0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a","owner":"buyer@example.com","items":{"sku-1":2}}
```

| Where | Written as | Read through |
| --- | --- | --- |
| a field, an element of a collection, a value of a map | the value, in its own JSON type: a string, a number, a boolean | `of` of the factory, after Jackson reads the value the factory takes |
| a key of a map | the text of the value | `parse` of the factory |

`null` stays `null`.

## Failures

| Case | Exception |
| --- | --- |
| a value the type rejects | `ValueInstantiationException` |
| a key the type rejects or the factory cannot parse | `InvalidFormatException` |
| a value of another JSON type, text in place of a number | `MismatchedInputException` |
| a type without `@DeclaredFactory`, or a factory that makes another type | `InvalidDefinitionException` |

## Registration

The module is listed for the service loader, so `findAndAddModules()` finds it. With Spring Boot
nothing to configure: `TypedJacksonAutoConfiguration` of
[`semantic-type-simple-spring-boot`](../spring-boot/autoconfigure/README.md) registers it as a bean, and
the `JsonMapper` of Spring Boot adds it.
