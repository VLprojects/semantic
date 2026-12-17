# semantic-design-add-law

The laws of an algebraic structure, checked in tests. A type that claims to be
a monoid or a boolean algebra states it once, and the laws of that structure
run over values that a test generates, as `MonoidLaws` of Arrow and
`MonoidTests` of Cats with Discipline do.

A consumer takes the module only in tests:

```kotlin
dependencies {
    testImplementation("pro.vlprojects.semantic:semantic-design-add-law")
}
```

| Package | What is there |
| --- | --- |
| `law` | planned: the laws of each structure of `semantic-design-add-structure` — `SemigroupLaw`, `MonoidLaw`, `BooleanAlgebraLaw` and others |

## Status

Planned. The laws of the operations, the semigroup and the monoid of
`semantic-design-add-structure` come first; the API is agreed first with
code of end use.
