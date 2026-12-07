# semantic-type-spring

Converters of typed values for the `ConversionService` of Spring Framework. Jackson reads and
writes a typed value in JSON; Spring converts text to a type in many places without Jackson,
and there a typed value needs these converters.

| Converter | Direction | How |
| --- | --- | --- |
| `ValueToTypedConverter` | a value or text → a typed value | converts the source to the type the factory takes with the converters already registered (`String → UUID`, `Long → Int`), then calls the factory the type declares with `@DeclaredFactory` |
| `TypedToValueConverter` | a typed value → its value or text | takes `value` and converts it to the target type with the converters already registered |

Neither converts one typed value to another (`CartId` to `OrderId`), and a typed value stays
itself where any object is expected. A value the type rejects fails the conversion with
`ConversionFailedException`.

## Where Spring converts without Jackson

| Case | Example | Converter |
| --- | --- | --- |
| Parameters of an HTTP request | `@PathVariable cartId: CartId`, `@RequestParam`, `@RequestHeader`, `@CookieValue` | `ValueToTypedConverter` |
| An object bound from query parameters | `fun search(filter: CartFilter)` with `filter.cartId: CartId` | `ValueToTypedConverter` |
| Configuration properties | `@ConfigurationProperties` with `currency: CurrencyCode`, `@Value` | `ValueToTypedConverter` |
| Headers of a message | `@Header("cartId") cartId: CartId` in `@RabbitListener` or `@KafkaListener` | `ValueToTypedConverter` |
| Clients of HTTP interfaces | `@HttpExchange` with `@PathVariable cartId: CartId` | `TypedToValueConverter` |

Without the converters Spring looks for a static `valueOf`, `of` or `from` that takes the
source, or a public constructor; a typed value has neither, so the conversion fails. Text of a
typed value would fall back to `toString()`, which is not a contract of `Typed` and skips the
formatters registered for its value.

## Registration

Each converter delegates to the conversion service it is added to, so it takes the service
lazily.

```kotlin
val conversionService = DefaultConversionService()

conversionService.addConverter(ValueToTypedConverter { conversionService })
conversionService.addConverter(TypedToValueConverter { conversionService })
```

In Spring MVC the converters go to the conversion service of the requests:

```kotlin
@Configuration
class WebConfiguration(
    private val conversionService: ObjectProvider<ConversionService>,
) : WebMvcConfigurer {

    override fun addFormatters(registry: FormatterRegistry) {
        registry.addConverter(ValueToTypedConverter(conversionService::getObject))
        registry.addConverter(TypedToValueConverter(conversionService::getObject))
    }
}
```

Not here yet: auto-configuration of Spring Boot, which registers both converters for requests,
configuration properties and messages, and conversions of Spring Data, which writes a typed
value to a store and reads it back with converters of its own.
