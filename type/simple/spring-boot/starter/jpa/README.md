# semantic-type-simple-spring-boot-starter-jpa

One dependency for a JPA service with typed values. It holds no code, only dependencies:

| Dependency | What it gives |
| --- | --- |
| `semantic-type-simple-spring-boot` | the auto-configuration of the type family |
| `semantic-type-simple-spring-data-jpa` | `AbstractJpaTyped` for a key or a reference in an entity, `TypedAttributeConverter` for any other typed value |
| `spring-boot-starter-data-jpa` | Spring Data JPA and Hibernate |

```kotlin
dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-spring-boot-starter-jpa")
}
```

## The KSP processor

A typed value that extends `AbstractJpaTyped` and is an `@Embeddable` needs nothing more. Any other
typed value, a `TypedString` or an `AbstractTyped`, needs an `AttributeConverter` of its own, and
the KSP processor writes one for every typed value of the module. A starter cannot bring a
processor: KSP takes it from the `ksp` configuration and the plugin of the service. Without them
Hibernate stores such a field as a serialized Java object, bytes in place of its value: an
`AbstractTyped` is `Serializable`. A column of the value's type then fails the schema validation or
the insert.

```kotlin
plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    implementation("pro.vlprojects.semantic:semantic-type-simple-spring-boot-starter-jpa")
    ksp("pro.vlprojects.semantic:semantic-type-simple-spring-data-jpa-ksp")
}
```

The version of the KSP plugin follows the version of Kotlin in the service. How the processor
names the converters and which types it skips, the
[README of `semantic-type-simple-spring-data-jpa`](../../../spring/data/jpa/README.md) tells.

## Not in the starter

Typed values in requests, in configuration properties and in JSON need `semantic-type-simple-spring` and
`semantic-type-simple-jackson`: the auto-configuration turns them on when the service adds them.
