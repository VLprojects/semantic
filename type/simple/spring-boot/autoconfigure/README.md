# semantic-type-simple-spring-boot

The auto-configuration of the type family for Spring Boot 4. It holds no logic of its own: it
registers as beans the classes of the other modules, each when its module is on the classpath
and the service has not declared a bean of its own.

| Auto-configuration | When | What it registers |
| --- | --- | --- |
| `convert.TypedConversionAutoConfiguration` | `semantic-type-simple-spring` is present | `TypedBoxingConverter` and `TypedUnboxingConverter`, marked `@ConfigurationPropertiesBinding`; `TypedBeanFactoryConversionPostProcessor` for `@Value` |
| `amqp.TypedRabbitAutoConfiguration` | `semantic-type-simple-spring` and Spring AMQP are present | `TypedRabbitListenerConfigurer` for headers of `@RabbitListener` |
| `http.TypedHttpServiceAutoConfiguration` | `semantic-type-simple-spring` and `spring-web` are present | `TypedHttpServiceGroupConfigurer` for clients of `@HttpExchange` on `RestClient` |
| `jackson.TypedJacksonAutoConfiguration` | `semantic-type-simple-jackson` is present | `SemanticTypeModule` |
| `data.jdbc.TypedDataJdbcAutoConfiguration` | `semantic-type-simple-spring-data-jdbc` is present and Spring Boot configures Spring Data JDBC | `JdbcCustomConversions` with `TypedJdbcReadingConverter` and `TypedJdbcWritingConverter` |
| `data.mongodb.TypedDataMongoAutoConfiguration` | `semantic-type-simple-spring-data-mongodb` and `spring-boot-data-mongodb` are present | `MongoCustomConversions` with `TypedMongoReadingConverter` and `TypedMongoWritingConverter` |

Spring Boot takes the beans from there itself: Spring MVC and WebFlux add every converter bean
to the conversion service of the requests, `@ConfigurationProperties` binds with the converter
beans marked `@ConfigurationPropertiesBinding`, and the `JsonMapper` adds every `JacksonModule`
bean. Without the bean the module still comes through the service loader, but not with
`spring.jackson.find-and-add-modules=false`.

## What a service gets

Nothing to configure: with the modules on the classpath a typed value works in a request, in
configuration properties and in JSON.

```kotlin
@RestController
class CartController {

    @GetMapping("/carts/{cartId}")
    fun get(@PathVariable cartId: CartId, @RequestParam quantity: Quantity): Cart = ...
}

@ConfigurationProperties("shop")
class ShopProperties(val defaultCartId: CartId, val limits: Map<CartId, Quantity>)

class Cart(val id: CartId) // {"id":"0192f0c1-7a3e-7c2d-9b1a-3f4e5d6c7b8a"}
```

## Placeholders, messages and HTTP clients

`@Value("${shop.default-cart-id}") cartId: CartId` converts with the conversion service of the bean
factory, and Spring Boot adds no converter beans to it. `TypedBeanFactoryConversionPostProcessor`
adds both converters there, when the bean factory has a conversion service: Spring Boot sets one
unless `SpringApplication.setAddConversionService(false)`.

Spring AMQP resolves `@Header("cartId") cartId: CartId` with a conversion service of its own.
`TypedRabbitListenerConfigurer` sets the factory of listener methods Spring AMQP builds by default,
with `TypedBoxingConverter` added. A `RabbitListenerConfigurer` of the service that sets a factory of
its own takes its place, and the converter then goes there by hand.

A client of `@HttpExchange` writes `@PathVariable cartId: CartId` with the conversion service of its
proxy factory. `TypedHttpServiceGroupConfigurer` gives the proxy factories of every group of
`RestClient` a `DefaultFormattingConversionService`, the one they take by default, with
`TypedUnboxingConverter` added. Groups of `WebClient` are not configured.

## Conversion inside a typed value

A converter bean cannot tell which conversion service Spring Boot adds it to, so it converts the
value inside a typed value with `ApplicationConversionService.getSharedInstance()`: the standard
converters and `@DateTimeFormat` and `@NumberFormat` apply, the formatters of the service and
`spring.mvc.format.*` do not.

## Spring Data JDBC

Spring Boot builds `JdbcCustomConversions` with no converters of a service, so
`TypedDataJdbcAutoConfiguration` declares the bean in its place, on the same conditions as
`DataJdbcRepositoriesAutoConfiguration`, and builds it the same way:
`JdbcConfiguration.createCustomConversions` with the dialect of the service. The converters take
the conversion service of the `JdbcConverter`, which is built from these conversions, on the first
conversion. The converters of the stores stay apart from the ones of requests: a store expects the
value where it expects any object, a request keeps the typed value.

A service that declares `JdbcCustomConversions` or a configuration of its own extending
`AbstractJdbcConfiguration` turns it off and adds both converters there itself, as the README of
`semantic-type-simple-spring-data-jdbc` shows.

## Spring Data MongoDB

Spring Boot builds `MongoCustomConversions` with no converters of a service, so
`TypedDataMongoAutoConfiguration` declares the bean in its place, before `DataMongoAutoConfiguration`
and `DataMongoReactiveAutoConfiguration`, and builds it the same way:
`MongoCustomConversions.create` with `spring.data.mongodb.representation.big-decimal`. The
converters take the `MappingMongoConverter`, which is built from these conversions, on the first
conversion.

A service that declares `MongoCustomConversions` of its own turns it off and adds both converters
there itself, as the README of `semantic-type-simple-spring-data-mongodb` shows.

## Turning it off

- A bean of the service, `TypedBoxingConverter`, `TypedUnboxingConverter`, `SemanticTypeModule`,
  `JdbcCustomConversions`, `MongoCustomConversions` or any of the configurers above, takes the place
  of the one registered here.
- `spring.autoconfigure.exclude` turns an auto-configuration off as a whole.

The modules it configures are `compileOnly`: an auto-configuration turns on when the service has
the module, and the auto-configuration never brings one.
