# semantic-design-add-structure

Algebraic structures: the vocabulary of algebra-driven design. A structure is
a set with operations, and the operations obey laws; what follows from a law
becomes a method that holds for any instance. Plain Kotlin; the multiset comes
from [`semantic-collection`](../../../idiom/collection/README.md).

| Package | What is there |
| --- | --- |
| `structure.operation` | `UnaryOperation`, `BinaryOperation` and its properties `AssociativeOperation`, `CommutativeOperation`, `IdempotentOperation` |
| `structure.group` | `Semigroup`, `CommutativeSemigroup`, `Band`, `Semilattice`, `BoundedSemilattice`, `Monoid`, `CommutativeMonoid`, `Group`, `AbelianGroup` and their factories `of` |
| `structure.lattice` | `Lattice`, `BoundedLattice`, `DistributiveLattice`, `BooleanAlgebra` |
| `structure.ring` | `Semiring`, `Ring`, `CommutativeRing` |

## Operations

An operation is a `fun interface` over a function type: a lambda or a
function reference is one, and it passes wherever a function is expected.
`over` performs an operation over the operands it is given, from left to
right, and gives a value:

```kotlin
val subtraction = BinaryOperation<Int>(Int::minus)

subtraction.over(5, 3)
// 2
subtraction.over(10, 3, 2, 1)
// ((10 - 3) - 2) - 1 = 4
subtraction.over(5)
// 5: one operand needs no operation
subtraction.over(listOf(5, 3, 6))
// (5 - 3) - 6 = -4
subtraction.over(emptyList())
// IllegalArgumentException: an operation requires at least one operand
```

Operands must be at least one, listed in a call or in a collection: `over()`
and `over(emptyList())` are rejected. One or two operands take overloads of
their own, and only more of them are gathered into an array, as `maxOf` does.
A collection of a type that is itself an operand, as `Semigroup<List<Int>>`
has, is one operand, and a list of such lists is folded.

`repeat(times)` makes a new operation, `a ↦ a · a · … · a` with `times`
operations and `times + 1` copies of `a`, and `over` performs it. `times`
counts from one, and `repeat(times = 1).over(a)` is `over(a, a)`. Without a law
only one order of operands is defined, from left to right, and it takes
`times` operations:

```kotlin
subtraction.repeat(times = 2).over(5)
// (5 - 5) - 5 = -5
```

A property of an operation is a type of its own, and a law gives `repeat` a
faster way:

| Type | Law | `repeat(times = n).over(a)` |
| --- | --- | --- |
| `AssociativeOperation` | `(a · b) · c = a · (b · c)` | `O(log n)` operations by binary exponentiation: the grouping of the copies does not matter |
| `CommutativeOperation` | `a · b = b · a` | as for a binary operation |
| `IdempotentOperation` | `a · a = a` | `a` itself, with no operation |

A repetition is an operation, so it is made once and used again:

```kotlin
val line = AssociativeOperation<String>(String::plus).repeat(times = 39)

line.over("─")
// 40 dashes, in 9 operations instead of 39
```

Kotlin does not check a law: an operation keeps it by its code, and
`semantic-design-add-law` will check it in tests. `Double` breaks
associativity by rounding, so its addition is not an `AssociativeOperation`.

## Semigroup

A semigroup `(S, ·)` is a set with an associative operation. Given the set
by its type, the operation is all there is to it, so a `Semigroup` is an
`AssociativeOperation` itself:

```kotlin
val addition = Semigroup<Int>(Int::plus)

addition.over(5, 3)
// 8
addition.over(1, 2, 3)
// 6
addition.repeat(times = 2).over(5)
// 15
addition.over(listOf(1, 2, 3))
// 6
```

## Commutative semigroup and band

A semigroup with one more property of its operation is a structure of its
own, an operation with both laws:

| Structure | Laws | Example |
| --- | --- | --- |
| `CommutativeSemigroup` | associative, commutative | addition, `max` |
| `Band` | associative, idempotent | layers of Spring Boot settings: a later one overrides, `Map.plus` |

```kotlin
val overlay = Band<Map<String, String>> { left, right -> left + right }

overlay.over(application, applicationProd, environment)
// application.yaml, then application-prod.yaml, then the environment over both
overlay.over(application, applicationProd, applicationProd)
// prod,prod is the same as prod
```

Associativity and idempotence give `repeat` two ways; a band takes the one of
idempotence, the operand itself, as it is faster.

In a commutative semigroup the order of operands does not matter at all, so
equal operands may be gathered: `a · b · a · a · b = a³ · b²`. `over` of a
`Multiset`, elements with their counts, repeats each element in `O(log n)`
operations:

```kotlin
val total = CommutativeSemigroup<Long>(Long::plus)

total.over(Multiset.of(199L to 3, 50L to 1_000_000))
// 50000597, in about forty operations instead of a million
```

A list folds in `n - 1` operations, the fewest when nothing is known of its
operands. Counting a list first, `toMultiset`, pays only when the operation
costs more than hashing an operand.

## Monoid

A monoid `(S, ·, e)` is a semigroup with a neutral element:
`e · a = a · e = a`. `Monoid.neutral` is the element: `0` for addition, `1`
for multiplication, the empty string for concatenation. A monoid holds a
value besides its operation, so it is built by `Monoid.of`:

```kotlin
val addition = Monoid.of(operation = Int::plus, neutral = 0)

addition.over(1, 2, 3)
// 6
addition.over(emptyList())
// 0
addition.over()
// 0
```

The neutral element makes no operands a value: a monoid gives it for an empty
collection where a semigroup rejects it, and folds operands in `n - 1`
operations, as `e · a` changes nothing.

## Commutative monoid and semilattice

The next level joins the structures above:

| Structure | Is | Example |
| --- | --- | --- |
| `CommutativeMonoid` | `Monoid` and `CommutativeSemigroup` | addition with `0`, union with the empty set |
| `Semilattice` | `Band` and `CommutativeSemigroup` | `max`, union and intersection of sets |

A commutative monoid folds a multiset by counts, as a commutative semigroup
does, and gives the neutral element for an empty one:

```kotlin
val total = CommutativeMonoid.of(operation = Long::plus, neutral = 0L)

total.over(Multiset.of(199L to 3, 50L to 1_000_000))
// 50000597
total.over(emptyList())
// 0, an empty cart
```

In a semilattice neither the order of operands nor their repeats matter, so a
fold depends only on the set of distinct operands. Parts merged in any order
and any number of times agree, as replicas do with at-least-once delivery; a
multiset folds without its counts, in `k - 1` operations:

```kotlin
val roles = Semilattice<Set<String>> { left, right -> left + right }

roles.over(team, project, team)
// the roles of the team and the project, the team counted once
```

## Group

A group `(S, ·, e, ⁻¹)` is a monoid where each element has an inverse:
`a · a⁻¹ = a⁻¹ · a = e`. `Group.inverse` is a `UnaryOperation`, so it passes
wherever a function is expected. Every change is reversible, `x · a · a⁻¹ = x`, and
the inverse of a composition reverses the order, `(a · b)⁻¹ = b⁻¹ · a⁻¹`, as
in an undo stack:

```kotlin
val reorders = Group.of<List<Int>>(
    operation = { first, second -> first.map(second::get) },
    neutral = listOf(0, 1, 2),
    inverse = UnaryOperation { order -> order.indices.sortedBy(order::get) },
)

reorders.inverse.over(listOf(1, 2, 0))
// [2, 0, 1]
reorders.over(swap, rotate, reorders.inverse.over(rotate))
// swap: the rotation is reversed
```

A group need not be commutative: reorders of columns, rotations of a cube.

## Abelian group and bounded semilattice

Two more joins of the structures above:

| Structure | Is | Example |
| --- | --- | --- |
| `AbelianGroup` | `Group` and `CommutativeMonoid` | addition of money in one currency with negation |
| `BoundedSemilattice` | `Semilattice` and `CommutativeMonoid` | union of sets with the empty set |

In an abelian group changes are reversed in any order, `−(a + b) = (−a) + (−b)`,
so a balance is the fold of its changes however they are delivered:

```kotlin
val balance = AbelianGroup.of(operation = Long::plus, neutral = 0L, inverse = UnaryOperation(Long::unaryMinus))

balance.over(deposit, withdrawal, balance.inverse.over(deposit))
// withdrawal: the deposit is reversed
```

A bounded semilattice gives its neutral element, the least one, for no
operands: a state merged from any number of replicas, none included, has a
value.

## Two operations: lattice and semiring

A structure with two operations of one type tells them apart by name, not by
type: each operation is a structure of its own, held under the name algebra
gives it.

A lattice `(L, ∨, ∧)` is two semilattices, the join and the meet, bound by
absorption: `a ∨ (a ∧ b) = a`, `a ∧ (a ∨ b) = a`. The two operations define one
order, `a ≤ b` exactly when `a ∨ b = b`:

```kotlin
val rights = Lattice.of<Set<String>>(
    join = { left, right -> left + right },
    meet = { left, right -> left intersect right },
)

rights.join.over(editor, reviewer)
// what either role may do
rights.meet.over(editor, reviewer)
// what both roles may do
```

A semiring `(R, +, ·, 0, 1)` is a commutative monoid of addition and a monoid
of multiplication, where multiplication distributes over addition and `0`
annihilates. One algorithm over a semiring answers many questions: paths in a
graph are counted over `(+, ·)`, found over `(∨, ∧)`, the shortest one over
`(min, +)`:

```kotlin
val reachability = Semiring.of(
    addition = CommutativeMonoid.of(operation = Boolean::or, neutral = false),
    multiplication = Monoid.of(operation = Boolean::and, neutral = true),
)

reachability.addition.over(routes.map(reachability.multiplication::over))
// is any route open: a route is open when all its legs are
```

A product stops at the first zero, as `0 · a = 0`: no operation is made past
it, at the cost of one `equals` per operand.

## Bounded and distributive lattices, ring

| Structure | Is | Example |
| --- | --- | --- |
| `BoundedLattice` | `Lattice` whose join and meet are bounded semilattices | subsets of a finite set, with `∅` and the whole set |
| `DistributiveLattice` | `Lattice` where `a ∧ (b ∨ c) = (a ∧ b) ∨ (a ∧ c)` | sets, `max` and `min` of a total order |
| `Ring` | `Semiring` whose addition is an `AbelianGroup` | integers, residues modulo `n`, square matrices |

In a bounded lattice the bottom `0` is neutral in the join and the top `1` in
the meet, and each absorbs in the other operation: `1 ∨ a = 1`, `0 ∧ a = 0`. So
the join stops at the first top, the meet at the first bottom, and no operands
give a bound:

```kotlin
val rights = BoundedLattice.of<Set<String>>(
    join = BoundedSemilattice.of(operation = { left, right -> left + right }, neutral = emptySet()),
    meet = BoundedSemilattice.of(operation = { left, right -> left intersect right }, neutral = everything),
)

rights.meet.over(policies)
// what every policy allows, everything when there are no policies
```

In a distributive lattice every expression of `∨` and `∧` has a normal form, a
join of meets, as a condition is brought to a disjunctive normal form.

In a ring addition has an inverse, so subtraction is defined and the signs
follow the rules of school: `(−a) · b = −(a · b)`, `(−a) · (−b) = a · b`.
Annihilation is no longer a law but follows from the others, and a product
still stops at the first zero.

## Boolean algebra and commutative ring

| Structure | Is | Example |
| --- | --- | --- |
| `BooleanAlgebra` | bounded distributive lattice with a complement, `a ∨ ¬a = 1`, `a ∧ ¬a = 0` | booleans, bit masks of flags, subsets of a finite set |
| `CommutativeRing` | `Ring` whose multiplication is a `CommutativeMonoid` | integers, residues modulo `n`, polynomials |

In a Boolean algebra De Morgan's laws hold, `¬(a ∨ b) = ¬a ∧ ¬b`, and the
difference is `a ∧ ¬b`:

```kotlin
val flags = BooleanAlgebra.of(
    join = BoundedSemilattice.of(operation = Long::or, neutral = 0L),
    meet = BoundedSemilattice.of(operation = Long::and, neutral = -1L),
    complement = UnaryOperation(Long::inv),
)

flags.meet.over(granted, flags.complement.over(revoked))
// granted and not revoked
```

In a commutative ring equal factors may be gathered, so a product of a
`Multiset` takes `O(k log n)` operations, and none when it holds zero: one hash
lookup finds it. A bounded lattice folds a multiset that holds a bound in the
same way, with no operation.

## Planned

- `structure.ring`: `Field`.
- `structure.action`: `Torsor`, `Module`, `VectorSpace`, `Algebra`.
- Instances for the standard types.
