# semantic-type-simple-spring

Converters of typed values for the `ConversionService` of Spring Framework. Jackson reads and
writes a typed value in JSON; Spring converts text to a type in many places without Jackson,
and there a typed value needs these converters.

| Converter | Direction | How |
| --- | --- | --- |
| `TypedBoxingConverter` | a value or text → a typed value | converts the source to the type the factory takes with the converters already registered (`String → UUID`, `Long → Int`), then calls the factory the type declares with `@DeclaredFactory` |
| `TypedUnboxingConverter` | a typed value → its value or text | takes `value` and converts it to the target type with the converters already registered |

Neither converts one typed value to another (`CartId` to `OrderId`), and a typed value stays
itself where any object is expected. A value the type rejects fails the conversion with
`ConversionFailedException`.

Annotations of a typed value, such as `@DateTimeFormat` and `@NumberFormat`, apply to the value it
wraps: `@DateTimeFormat(pattern = "dd.MM.yyyy") birthday: Birthday` reads and writes `08.12.2026`.
Lists, arrays, `Optional` and map keys of typed values convert element by element.

## Where Spring converts without Jackson

| Case | Example | Converter |
| --- | --- | --- |
| Parameters of an HTTP request | `@PathVariable cartId: CartId`, `@RequestParam`, `@RequestHeader`, `@CookieValue` | `TypedBoxingConverter` |
| An object bound from query parameters | `fun search(filter: CartFilter)` with `filter.cartId: CartId` | `TypedBoxingConverter` |
| Configuration properties | `@ConfigurationProperties` with `currency: CurrencyCode`, `@Value` | `TypedBoxingConverter` |
| Headers of a message | `@Header("cartId") cartId: CartId` in `@RabbitListener` or `@KafkaListener` | `TypedBoxingConverter` |
| Clients of HTTP interfaces | `@HttpExchange` with `@PathVariable cartId: CartId` | `TypedUnboxingConverter` |

Without the converters Spring looks for a static `valueOf`, `of` or `from` that takes the
source, or a public constructor; a typed value has neither, so the conversion fails. Text of a
typed value would fall back to `toString()`, which is not a contract of `Typed` and skips the
formatters registered for its value.

## Registration

Each converter delegates to the conversion service it is added to, so it takes the service
lazily.

```kotlin
val conversionService = DefaultConversionService()

conversionService.addConverter(TypedBoxingConverter { conversionService })
conversionService.addConverter(TypedUnboxingConverter { conversionService })
```

In Spring MVC the converters go to the conversion service of the requests:

```kotlin
@Configuration
class WebConfiguration(
    private val conversionService: ObjectProvider<ConversionService>,
) : WebMvcConfigurer {

    override fun addFormatters(registry: FormatterRegistry) {
        registry.addConverter(TypedBoxingConverter(conversionService::getObject))
        registry.addConverter(TypedUnboxingConverter(conversionService::getObject))
    }
}
```

With Spring Boot, `semantic-type-simple-spring-boot` registers both converters for requests,
configuration properties, `@Value`, headers of `@RabbitListener` and clients of `@HttpExchange`.

Spring Data writes a typed value to a store and reads it back with converters of its own:
[`semantic-type-simple-spring-data`](../data/core/README.md) for `CustomConversions`,
[`-jpa`](../data/jpa/README.md), [`-jdbc`](../data/jdbc/README.md) and
[`-mongodb`](../data/mongodb/README.md) for the stores.
