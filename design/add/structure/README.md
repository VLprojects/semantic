# semantic-design-add-structure

Algebraic structures: the vocabulary of algebra-driven design. A structure is
a set with operations, and the operations obey laws; what follows from a law
becomes a method that holds for any instance. Plain Kotlin; the multiset comes
from [`semantic-collection`](../../../idiom/collection/README.md).

| Package | What is there |
| --- | --- |
| `structure.operation` | `UnaryOperation`, `BinaryOperation` and its properties `AssociativeOperation`, `CommutativeOperation`, `IdempotentOperation`; `Action` of one set on another; `over` of the operation in context |
| `structure.group` | `Semigroup`, `CommutativeSemigroup`, `Band`, `Semilattice`, `BoundedSemilattice`, `Monoid`, `CommutativeMonoid`, `Group`, `AbelianGroup` and their factories `of`; `neutral` of the monoid in context |
| `structure.lattice` | `Lattice`, `BoundedLattice`, `DistributiveLattice`, `BooleanAlgebra` |
| `structure.ring` | `Semiring`, `Ring`, `CommutativeRing`, `Field` |
| `structure.action` | `Module`, `VectorSpace`, `Algebra`, `Torsor` |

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

## Structures in context

A context parameter is a parameter not listed in a call: the caller puts a
value in context, and every function that declares the parameter takes the
value from there. A structure is such a value. It is chosen once, where the
work starts, and the functions below perform its operation with no parameter
for it in every call.

The examples share these declarations:

```kotlin
class Money(val amount: BigDecimal) {
    operator fun plus(other: Money) = Money(amount + other.amount)

    companion object {
        val ZERO = Money(BigDecimal.ZERO)
    }
}

class CartItem(val cost: Money)

class Order(
    val items: List<CartItem>,
    val shipping: Money,
    val createdAt: Instant,
    val paidAt: Instant,
    val shippedAt: Instant,
)

val moneyAddition = Monoid.of(operation = Money::plus, neutral = Money.ZERO)
val latest = CommutativeSemigroup<Instant>(::maxOf)
val concatenation = Monoid.of(operation = String::plus, neutral = "")
```

### Step 1. `with`: the structure as a receiver

`with` makes a structure the receiver of a block, and its members need no
name there. Nothing is imported for it:

```kotlin
val subtotal = with(moneyAddition) {
    over(order.items.map(CartItem::cost))
}
// the same as moneyAddition.over(order.items.map(CartItem::cost))
```

### Step 2. A context parameter: the structure through the layers

A function that needs a structure declares it in `context(…)` instead of its
parameter list. Without context, the structure is a parameter of every
function on the way, and every call passes it on:

```kotlin
fun Order.subtotal(addition: Monoid<Money>) = addition.over(items.map(CartItem::cost))

fun Order.total(addition: Monoid<Money>) = addition.over(subtotal(addition), shipping)

fun List<Order>.revenue(addition: Monoid<Money>) = addition.over(map { order -> order.total(addition) })

val revenue = orders.revenue(moneyAddition)
```

With a context parameter, a call passes it on by itself: `total()` calls
`subtotal()` with no argument, and only the first call puts the structure in
context:

```kotlin
context(addition: Monoid<Money>)
fun Order.subtotal() = addition.over(items.map(CartItem::cost))

context(addition: Monoid<Money>)
fun Order.total() = addition.over(subtotal(), shipping)

context(addition: Monoid<Money>)
fun List<Order>.revenue() = addition.over(map { order -> order.total() })

val revenue = with(moneyAddition) { orders.revenue() }
```

A structure gets into context in one of three ways:

| Where | Code | Note |
| --- | --- | --- |
| a `with` block | `with(moneyAddition) { orders.revenue() }` | the structure is also the receiver, its members need no name |
| a `context` block | `context(moneyAddition) { orders.revenue() }` | only context, no receiver; takes several values: `context(moneyAddition, latest) { … }` |
| a context parameter of the caller | `context(addition: Monoid<Money>) fun …` | the function passes it on to whatever it calls |

### Step 3. `over` and `neutral` with no name of the structure

Inside a function, a context parameter is used by its name:
`addition.over(…)`. The functions of this module take the structure from
context, so the name is not written:

| Function | Package | Does |
| --- | --- | --- |
| `over(left, right)` | `structure.operation` | `operation.over(left, right)` |
| `over(vararg operands)` | `structure.operation` | `operation.over(operands)` |
| `over(operands: Iterable<A>)` | `structure.operation` | `operation.over(operands)` |
| `neutral()` | `structure.group` | `monoid.neutral` |

```kotlin
import pro.vlprojects.semantic.design.add.structure.group.neutral
import pro.vlprojects.semantic.design.add.structure.operation.over

context(addition: Monoid<Money>)
fun Order.total() = over(subtotal(), shipping)

context(addition: Monoid<Money>)
fun List<Order>.revenue() = over(map { order -> order.total() })

context(latest: Semigroup<Instant>)
fun Order.updatedAt() = over(createdAt, paidAt, shippedAt)

context(addition: Monoid<Money>)
fun Order.total(giftWrapping: Money?) = over(subtotal(), shipping, giftWrapping ?: neutral())
```

`over` performs exactly the member it calls, so a law of the structure in
context keeps its effect: `over(emptyList())` with a monoid gives its neutral
element, with a semigroup it is rejected. In a `with` block the member of the
receiver is taken first, with the same result.

`neutral` is a function, not a property, as the member is: Kotlin does not
allow a property to take a type parameter missing from its receiver.

### Step 4. One function for any structure

A function over a type parameter is written once and works with every
structure of that kind. Whoever calls it chooses the structure. The names
follow `foldByKey` and `reduceByKey` of Apache Spark:

```kotlin
context(monoid: Monoid<A>)
fun <K, A> Map<K, List<A>>.foldByKey() = mapValues { (_, values) -> over(values) }

with(moneyAddition) { paymentsByCustomer.foldByKey() }
// the revenue of each customer, Money.ZERO for one with no payments
with(concatenation) { paragraphsByChapter.foldByKey() }
// the text of each chapter, "" for an empty one
```

A function asks for the weakest structure it needs. A function in a
`Semigroup<A>` context takes a semigroup, a commutative semigroup, a band and
a monoid alike, as each of them is a semigroup:

```kotlin
context(semigroup: Semigroup<A>)
fun <K, A> Map<K, List<A>>.reduceByKey() = mapValues { (_, values) -> over(values) }

with(latest) { loginsByUser.reduceByKey() }
// a commutative semigroup
with(moneyAddition) { paymentsByCustomer.reduceByKey() }
// a monoid
```

A semigroup has no value for no operands, so `reduceByKey` rejects a key with
an empty list, as `over(emptyList())` does.

The other way round does not compile. `foldByKey` needs a neutral element
for an empty list, and `latest` has none:

```kotlin
with(latest) { loginsByUser.foldByKey() }
// error: No context argument for 'monoid: Monoid<A>' found
```

### Two structures of one type

`Int` has two monoids, addition with `0` and multiplication with `1`. In
context the compiler tells structures apart only by type, and here it sees
two of the same:

| Code | Result |
| --- | --- |
| a function with `context(addition: Monoid<Int>, multiplication: Monoid<Int>)` | its body may use the names, but no call of it compiles, `context(intAddition, intMultiplication) { … }` included: *Multiple potential context arguments* |
| `over(2, 3)` inside such a function | does not compile: *Multiple potential context arguments* |
| `with(intAddition) { with(intMultiplication) { over(2, 3) } }` | compiles and gives `6`: the innermost `with` wins, with no warning |

So two structures of one type are ordinary parameters, named at the call:

```kotlin
fun squarePlusOne(x: Int, addition: Monoid<Int>, multiplication: Monoid<Int>) =
    addition.over(multiplication.over(x, x), 1)

squarePlusOne(3, addition = intAddition, multiplication = intMultiplication)
// 10
```

and a `with` block holds one structure of a type. A structure with two
operations, a ring or a lattice, is one value in context, and its operations
are named in it:

```kotlin
context(integers: Ring<Long>)
fun Long.squarePlusOne() = integers.addition.over(integers.multiplication.over(this, this), 1L)

with(integers) { 3L.squarePlusOne() }
// 10
```

### What is left out, and why

| Syntax | Why not |
| --- | --- |
| an operator, `a + b` in context | a member of the type wins over it, with no warning: with `longest`, the longest of two strings, `"ab" + "c"` is still `String.plus`, `"abc"`. An imported one wins over the standard library: with an intersection of sets, `setOf(1, 2) + setOf(2, 3)` would become `{2}` |
| an infix `a over b` | reads as division; on the JVM it has the signature of `over(left, right)` and needs a name of its own |
| `fold()` and `reduce()` with no arguments | `over(operands)` already folds; new overloads of standard names would be read as the standard ones |

### Java

Java has no context parameters. A context parameter compiles to the first
ordinary one, `BinaryOperationContextKt.over(moneyAddition, price, shipping)`,
and Java calls the member instead: `moneyAddition.over(price, shipping)`.

## Field, module and torsor

| Structure | Is | Example |
| --- | --- | --- |
| `Field` | `CommutativeRing` whose multiplication of `a ≠ 0` is an `AbelianGroup`, `a · a⁻¹ = 1` | rationals, residues modulo a prime |
| `Module` | `AbelianGroup` of vectors with a scalar multiplication by a `Ring` | vectors, stock by item, amounts scaled by a rate |
| `Torsor` | points moved by a `Group` with one difference between any two | instants and durations, offsets in a file |

The last two hold two sets, so their operation is an `Action<L, R>`, a map
`L × R → R`: an element of `L` moves an element of `R`, and the types keep the
operands from being swapped. A module is scaled by its scalars, a torsor is
shifted by its group.

In a field division is defined, `a / b = a · b⁻¹`, and a product is zero only
when a factor is. A module defines linear combinations; by the scalar zero
or one its scaling takes no operation. A torsor never adds points
to each other, only moves them, and the differences along a path add up to the
difference of its ends:

```kotlin
val time = Torsor.of<Duration, Instant>(
    group = AbelianGroup.of(operation = Duration::plus, neutral = Duration.ZERO, inverse = UnaryOperation(Duration::negated)),
    shift = Action { duration, instant -> instant.plus(duration) },
    difference = { later, earlier -> Duration.between(earlier, later) },
)

time.difference(finishedAt, startedAt) // how long it took
time.shift.over(Duration.ofDays(30), issuedAt) // the expiry
```

## Vector space and algebra

| Structure | Is | Example |
| --- | --- | --- |
| `VectorSpace` | `Module` whose scalars form a `Field` | points of a plane, budgets scaled by a share |
| `Algebra` | `Module` over a `CommutativeRing` that is a `Ring` too, `r • (a · b) = (r • a) · b` | square matrices, polynomials, complex numbers |

In a vector space a scaling by `r ≠ 0` is undone by `r⁻¹`, so it loses nothing.
In an algebra vectors are also multiplied, and scalars pass through a product:
`(r • a) · (s • b) = (r · s) • (a · b)`. A Boolean algebra seen as a ring is an
algebra over `{0, 1}`.

## Commutative and idempotent semirings

| Structure | Is | Example |
| --- | --- | --- |
| `CommutativeSemiring` | `Semiring` whose multiplication is a `CommutativeMonoid`; `CommutativeRing` is one | natural numbers, `(∨, ∧)`, `(min, +)` |
| `IdempotentSemiring` | `Semiring` whose addition is a `BoundedSemilattice`, `a + a = a` | `(min, +)` — shortest paths, `(max, min)` — widest, `(max, ·)` — most reliable |

An idempotent semiring, or dioid, is ordered by its addition: `a ≤ b ⇔ a + b = b`.
A sum is the best of its terms, so a duplicate changes nothing, and one path
algorithm answers a new question with a new dioid:

```kotlin
val shortest = IdempotentSemiring.of(
    addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = Double.POSITIVE_INFINITY),
    multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
)

shortest.addition.over(routes.map(shortest.multiplication::over)) // the length of the shortest route
```

Addition of a dioid has no inverse, so a dioid is never a `Ring`.

## Kleene algebra

| Structure | Is | Example |
| --- | --- | --- |
| `KleeneAlgebra` | `IdempotentSemiring` with a star `a* = 1 + a + a² + …`, the least solution of `x = 1 + a · x` | `(min, +)` with `a* = 0`, booleans with `a* = true`, regular languages |

Square matrices over a Kleene algebra are a Kleene algebra too, and the star of
the matrix of edges holds the best path between every pair of vertices. The star
is the Floyd–Warshall method in `O(n³)`, and the dioid picks the question:

```kotlin
val shortest = KleeneAlgebra.of(
    addition = BoundedSemilattice.of(operation = Semilattice<Double>(::minOf), neutral = Double.POSITIVE_INFINITY),
    multiplication = Monoid.of(operation = Double::plus, neutral = 0.0),
    star = UnaryOperation { 0.0 },
)

KleeneAlgebra.ofMatrices(shortest, size = 3).star.over(roads) // the shortest distance between all cities
```

With `(max, min)` the same call finds the widest paths, with `(max, ·)` the most
reliable ones, with booleans whether a path exists.

## Planned

- Instances for the standard types.
