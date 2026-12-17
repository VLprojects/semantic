# semantic-design-add-law

The laws of an algebraic structure, checked in tests. A type that claims to be
a monoid states it once, and the laws of a monoid run over the values a test
gives, as `MonoidLaws` of Arrow and `MonoidTests` of Cats with Discipline do.

A consumer takes the module only in tests:

```kotlin
dependencies {
    testImplementation("pro.vlprojects.semantic:semantic-design-add-law")
}
```

| Package | What is there |
| --- | --- |
| `law` | `Law` with its name and `verify`, `CompositeLaw` that joins laws |
| `law.operation` | the laws of an operation: `AssociativityLaw`, `CommutativityLaw`, `IdempotencyLaw`; `FoldLaw` and `RepetitionLaw` check that `over` and `repeat` agree with the operation |
| `law.group` | `SemigroupLaw`, `MonoidLaw`; the laws of the neutral element `LeftNeutralLaw`, `RightNeutralLaw`, `NeutralFoldLaw` |

## Verify

`verify` takes samples and checks a law over every pair or triple of them, so
the check is the same on every run and needs no generator. It throws
`AssertionError` at the first counterexample:

```kotlin
@Test
fun `addition of money is a monoid`() {
    MonoidLaw(Money.addition).verify(samples = listOf(Money(0), Money(1), Money(-5), Money(100)))
}

AssociativityLaw(BinaryOperation(Double::plus)).verify(samples = listOf(0.1, 0.2, 0.3))
// AssertionError: Associativity is violated, [a: 0.1, b: 0.2, c: 0.3, left: 0.6000000000000001, right: 0.6]
```

A law of three values takes O(n³) checks for n samples: 20 samples make 8000.
A law requires at least one sample.

## Equivalence

Results are compared by `equals` unless a law is given an equivalence. Two
`BigDecimal` of one value and different scales are not equal by `equals`:

```kotlin
MonoidLaw(Amount.addition) { left, right -> left.compareTo(right) == 0 }.verify(samples = amounts)
```

## Composite laws

A structure obeys the laws of the structures it extends and laws of its own,
and its law joins them: `SemigroupLaw` is associativity, fold and repetition,
`MonoidLaw` adds to them the laws of the neutral element. A `CompositeLaw`
lists its laws, each with a name, so a test framework can report each one
apart:

```kotlin
MonoidLaw(Money.addition).laws.map { law -> law.name }
// [associativity, fold, repetition, left neutral, right neutral, neutral fold]
```

## Planned

- `law-junit`: a law as dynamic tests of JUnit, one test for each law it joins.
- The laws of the structures to come: groups, lattices, boolean algebras, rings.
