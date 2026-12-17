# semantic-design-add-structure

Algebraic structures: the vocabulary of algebra-driven design. A structure is
a set with operations, and the operations obey laws; what follows from a law
becomes a method that holds for any instance. Plain Kotlin, no dependencies.

| Package | What is there |
| --- | --- |
| `structure.operation` | `UnaryOperation`, `BinaryOperation`, its properties `AssociativeOperation`, `CommutativeOperation`, `IdempotentOperation`, and `RepeatableOperation` |
| `structure.group` | `Semigroup` and the fold of a collection in `SemigroupExtensions` |

## Operations

An operation is a `fun interface` over a function type: a lambda or a
function reference is one, and it passes wherever a function is expected.
`over` performs a binary operation on two operands, or fixes one operand to
repeat the operation on it:

```kotlin
val subtraction = BinaryOperation<Int>(Int::minus)

subtraction.over(5, 3)
// 2
subtraction.over(5).repeat(times = 2)
// (5 - 5) - 5 = -5
```

`repeat` counts the operations, from one: `over(a).repeat(times = n)` is
`a · a · … · a` with `n + 1` copies of `a`. Without a law only one order of
operands is defined, from left to right, and it takes `n` operations.

A property of an operation is a type of its own, and a law gives `repeat` a
faster way:

| Type | Law | `over(a).repeat(times = n)` |
| --- | --- | --- |
| `AssociativeOperation` | `(a · b) · c = a · (b · c)` | `O(log n)` operations by binary exponentiation: the grouping of the copies does not matter |
| `CommutativeOperation` | `a · b = b · a` | as for a binary operation |
| `IdempotentOperation` | `a · a = a` | `a` itself, with no operation |

```kotlin
val concatenation = AssociativeOperation<String>(String::plus)

concatenation.over("ab").repeat(times = 2)
// "ababab"
```

Kotlin does not check a law: an operation keeps it by its code, and
`semantic-design-add-laws` will check it in tests. `Double` breaks
associativity by rounding, so its addition is not an `AssociativeOperation`.

## Semigroup

A semigroup `(S, ·)` is a set with an associative operation. Given the set
by its type, the operation is all there is to it, so a `Semigroup` is an
`AssociativeOperation` itself:

```kotlin
val addition = Semigroup<Int>(Int::plus)

addition.over(5, 3)
// 8
addition.over(5).repeat(times = 2)
// 15
listOf(1, 2, 3).combineAllOrNull(addition)
// 6
emptyList<Int>().combineAllOrNull(addition)
// null
```

`combineAllOrNull` folds a collection in its order; a semigroup has no
neutral element, so no values give `null`.

## Planned

- `structure.group`: `Monoid`, `CommutativeSemigroup`, `CommutativeMonoid`, `Group`, `AbelianGroup`, `Band`, `Semilattice`, `BoundedSemilattice`.
- `structure.lattice`: `Lattice`, `BoundedLattice`, `DistributiveLattice`, `BooleanAlgebra`.
- `structure.ring`: `Semiring`, `Ring`, `CommutativeRing`, `Field`.
- `structure.action`: `Torsor`, `Module`, `VectorSpace`.
- Instances for the standard types.
