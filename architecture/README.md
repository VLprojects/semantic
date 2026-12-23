# architecture

The layers of a service for Kotlin and Java: a class says which layer it
belongs to, and the rules of a project can check that the layers depend on
each other the right way. The family does not depend on `ddd` or `cqrs`.

The core holds the four layers so far. The rule that checks them for every
style is `semantic-architecture-style-archunit`.

## The core

Package `pro.vlprojects.semantic.explicit.layer` of `semantic-explicit`:

| Type | What it is |
| --- | --- |
| `@PresentationLayer` | where requests come in: REST controllers, message listeners, CLI, schedulers |
| `@ApplicationLayer` | the use cases: it runs the domain and depends on it alone |
| `@DomainLayer` | the model and the rules of the business, depending on no other layer |
| `@InfrastructureLayer` | databases, brokers, clients of other services: what the inner layers ask for |

A layer is an annotation, not an interface: it says where a class lives and
asks nothing of it, so it stays out of the supertypes of the class. A package
takes it in `package-info.java`, and every class of the package belongs to the
layer. A subpackage does not: it takes the layer in its own `package-info.java`.

```kotlin
@DomainLayer
class Order(...)

@ApplicationLayer
class PlaceOrderService(private val orders: Orders)

@InfrastructureLayer
class JpaOrders(private val repository: OrderRepository) : Orders

@PresentationLayer
class OrderController(private val placeOrder: PlaceOrderService)
```

## The rule

Package `pro.vlprojects.semantic.architecture.style.archunit` of
`semantic-architecture-style-archunit`: `LayerDependencyRule.create()` is an
ArchUnit rule saying that a class, a file or a package marked with a layer
depends only on the layers its `@Layer(dependsOn)` lists. `STRICT` allows
these alone, `RELAXED` allows the layers below them too.

The policy comes from the nearest annotation marked `@Architecture` up the
packages of a class: on the class of an application it covers the package of
the class and everything under it, on `package-info.java` it covers a module
and overrides the one of the application, so each module can have a style of
its own. A dependency on a class of another architecture is left to the
boundaries of the modules, Spring Modulith for one. `create(policy)` gives one
policy to every class instead.

The rule sees an architecture only in the classes it imports, so import the
packages of the application rather than single classes:

```kotlin
LayerDependencyRule.create().check(ClassFileImporter().importPackages("com.example"))
```

## Integration

Package `pro.vlprojects.semantic.boundary` of `semantic-boundary`:

| Type | What it is |
| --- | --- |
| `@Integrated` | a class other code depends on by its shape: an event, a DTO, a message of an API |
| `Scope` | who depends on it: `COMPONENT_INTERNAL` for the modules of the same application, `SYSTEM_INTERNAL` for the other applications of the same system, `EXTERNAL` for other systems |
| `@IntroducedIn` | a property of an integrated class, with the `version` it appeared in |

The annotation holds what the class name cannot: a `namespace` and a `name`
that stay when the class is renamed, the `scope` of the integration, a
`version` that grows with each change of the contract and whether that version
`breaksBackwardCompatibility`: the consumers of the previous version can no
longer read it. `@IntroducedIn` marks the properties introduced after the first version.

```kotlin
@Integrated(
    namespace = "orders",
    name = "placed",
    scope = Scope.EXTERNAL,
    version = 3,
    breaksBackwardCompatibility = true,
)
class OrderPlaced(
    val orderId: String,
    @IntroducedIn(version = 3)
    val currency: String,
)
```

## Modules

Five artifacts with code so far, group `pro.vlprojects.semantic`:

| Artifact | For | Depends on |
| --- | --- | --- |
| `semantic-architecture-style` | any JVM code: the `@Layer` mark with the layers directly below it in `dependsOn`, and the `@Architecture` mark of an annotation that names the architecture of an application with its `LayerDependencyPolicy`: `STRICT` allows only the layers in `dependsOn`, `RELAXED` also every layer below them | nothing |
| `semantic-architecture-style-layered` | any JVM code: the three-layer and four-layer architectures, each with its layers depending only on the one below, and the stereotypes of the layers in the catalog of the JAR | `semantic-architecture-style`, `semantic-stereotype` |
| `semantic-architecture-style-onion` | any JVM code: the onion architecture, with the domain in the centre, the application around it, the infrastructure and the presentation in the outer ring, each depending only on the inner ones, and the stereotypes of the layers in the catalog of the JAR | `semantic-architecture-style`, `semantic-stereotype` |
| `semantic-explicit` | any JVM code: the layers of a service | nothing |
| `semantic-boundary` | any JVM code: the contracts of a component with other systems | nothing |

```
architecture/
├── style/
│   ├── core/              semantic-architecture-style
│   ├── layered/core/      semantic-architecture-style-layered
│   └── explicit/core/     semantic-explicit
└── boundary/core/         semantic-boundary
```
